const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_1";
const HELPER_UID = "helper_uid_2";
const USER_A_UID = "user_a_123";
const USER_B_UID = "user_b_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validPlacePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    nameKu: "تاڤگەی ئەحمەدئاوا",
    subtitleKu: "بەناوبانگترین هاوینەهەوار",
    region: "AHMADAWA_ZALM",
    category: "WATERFALL_SPRING",
    bestSeasonKu: "بەهار و هاوین",
    distanceFromCenterKu: "٢٢ کم",
    latitude: 35.3086,
    longitude: 46.0667,
    featured: true,
    published: true,
    descriptionKu: "وەسفی تەواوی شوێنەکە",
    guideOverviewKu: "کورتەی ڕێبەری هەڵەبجە",
    highlightsKu: ["تاڤگەی سەرەکی", "باخی گوێز"],
    visitorTipsKu: "بەیانی زوو سەردانی بکە",
    bannerKey: "img_hawraman_ahmadawa",
    sortOrder: 0,
    updatedBy: uid,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validUserAccountPayload(overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    email: "member@example.com",
    displayName: "Member One",
    provider: "google",
    role: "MEMBER",
    lastLoginAt: now,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validRegionPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    titleKu: "هەورامانی دڵگیر",
    published: true,
    sortOrder: 1,
    updatedBy: uid,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write tourist_places, regions, user_accounts, or place_states", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("tourist_places").where("published", "==", true).get());
  await assertFails(unauthDb.collection("tourist_places").doc("ahmad_awa").set(validPlacePayload(ADMIN_UID)));
  await assertFails(unauthDb.collection("tourist_regions").where("published", "==", true).get());
  await assertFails(unauthDb.collection("user_accounts").get());
  await assertFails(unauthDb.collection("users").doc(USER_A_UID).collection("place_states").get());
});

test("Email spoofing with email_verified false cannot write tourist_places or list user_accounts", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: "rahand.plus1@gmail.com",
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofDb.collection("tourist_places").doc("ahmad_awa").set(validPlacePayload("spoof_uid"))
  );
  await assertFails(spoofDb.collection("user_accounts").get());
});

test("Bootstrapped Admin can create/update/list/delete tourist_places with customImageBase64 & customImageUrl", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rahand.plus1@gmail.com",
    email_verified: true,
  }).firestore();

  const created = new Date(Date.now() - 5000);
  await assertSucceeds(
    adminDb.collection("tourist_places").doc("ahmad_awa").set(
      validPlacePayload(ADMIN_UID, {
        customImageBase64: "AAAA",
        customImageUrl: "https://example.com/photo.jpg",
        createdAt: created,
        updatedAt: created,
      })
    )
  );

  // Partial update preserving createdAt and updating location + image
  await assertSucceeds(
    adminDb.collection("tourist_places").doc("ahmad_awa").update({
      nameKu: "تاڤگەی ئەحمەدئاوای نوێ",
      latitude: 35.3111,
      longitude: 46.0777,
      customImageUrl: null,
      published: false,
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject insecure http:// URL
  await assertFails(
    adminDb.collection("tourist_places").doc("ahmad_awa").update({
      customImageUrl: "http://insecure.example.com/photo.jpg",
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    adminDb.collection("tourist_places").doc("ahmad_awa").update({
      ghostField: "hack",
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(adminDb.collection("tourist_places").get());
  await assertSucceeds(adminDb.collection("tourist_places").doc("ahmad_awa").delete());
});

test("Helper promoted by Admin can edit places and regions, but CANNOT list user_accounts or manage roles", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rahand.plus1@gmail.com",
    email_verified: true,
  }).firestore();

  const helperDb = testEnv.authenticatedContext(HELPER_UID, {
    email: "helper@gmail.com",
    email_verified: true,
  }).firestore();

  const userADb = testEnv.authenticatedContext(USER_A_UID, {
    email: "member@gmail.com",
    email_verified: true,
  }).firestore();

  // Regular user & Helper register their own user_accounts as MEMBER
  await assertSucceeds(
    userADb.collection("user_accounts").doc(USER_A_UID).set(validUserAccountPayload({ email: "member@gmail.com" }))
  );
  await assertSucceeds(
    helperDb.collection("user_accounts").doc(HELPER_UID).set(validUserAccountPayload({ email: "helper@gmail.com" }))
  );

  // Self-promotion must fail!
  await assertFails(
    helperDb.collection("user_accounts").doc(HELPER_UID).update({ role: "HELPER", updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(
    helperDb.collection("helpers").doc(HELPER_UID).set({
      email: "helper@gmail.com",
      addedBy: HELPER_UID,
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Before promotion, helper cannot write places or regions
  await assertFails(
    helperDb.collection("tourist_places").doc("new_spot").set(validPlacePayload(HELPER_UID))
  );
  await assertFails(
    helperDb.collection("tourist_regions").doc("HAWRAMAN").set(validRegionPayload(HELPER_UID))
  );

  // Admin lists all signed-in user_accounts and promotes HELPER_UID to HELPER
  await assertSucceeds(adminDb.collection("user_accounts").get());
  await assertSucceeds(
    adminDb.collection("helpers").doc(HELPER_UID).set({
      email: "helper@gmail.com",
      addedBy: ADMIN_UID,
      createdAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("user_accounts").doc(HELPER_UID).update({
      role: "HELPER",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Now Helper CAN create/edit/list/delete tourist_places and tourist_regions
  await assertSucceeds(
    helperDb.collection("tourist_places").doc("helper_spot").set(validPlacePayload(HELPER_UID, { published: false }))
  );
  await assertSucceeds(helperDb.collection("tourist_places").get());
  await assertSucceeds(
    helperDb.collection("tourist_regions").doc("HAWRAMAN").set(validRegionPayload(HELPER_UID))
  );
  await assertSucceeds(helperDb.collection("tourist_regions").get());

  // CRITICAL: Helper MUST NOT be able to list user_accounts, read another user's account, or promote anyone!
  await assertFails(helperDb.collection("user_accounts").get());
  await assertFails(helperDb.collection("user_accounts").doc(USER_A_UID).get());
  await assertFails(helperDb.collection("helpers").get());
  await assertFails(
    helperDb.collection("helpers").doc(USER_A_UID).set({
      email: "member@gmail.com",
      addedBy: HELPER_UID,
      createdAt: new Date(Date.now() - 500),
    })
  );
});

test("Regular signed-in user can only list published places/regions and cannot write them or list users", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("tourist_places").doc("pub_place").set(validPlacePayload(ADMIN_UID, { published: true }));
    await db.collection("tourist_places").doc("hidden_place").set(validPlacePayload(ADMIN_UID, { published: false }));
    await db.collection("tourist_regions").doc("HAWRAMAN").set(validRegionPayload(ADMIN_UID, { published: true }));
  });

  const userDb = testEnv.authenticatedContext(USER_A_UID, {
    email: "visitor@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(userDb.collection("tourist_places").where("published", "==", true).get());
  await assertSucceeds(userDb.collection("tourist_regions").where("published", "==", true).get());
  await assertFails(userDb.collection("tourist_places").get());
  await assertFails(userDb.collection("tourist_places").doc("hidden_place").get());
  await assertFails(userDb.collection("tourist_places").doc("new_place").set(validPlacePayload(USER_A_UID)));
  await assertFails(userDb.collection("tourist_regions").doc("HAWRAMAN").set(validRegionPayload(USER_A_UID)));
  await assertFails(userDb.collection("user_accounts").get());
});

test("User place_states are strictly isolated per userId", async () => {
  const userADb = testEnv.authenticatedContext(USER_A_UID).firestore();
  const userBDb = testEnv.authenticatedContext(USER_B_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    userADb.collection("users").doc(USER_A_UID).collection("place_states").doc("ahmad_awa").set({
      favorite: true,
      visited: false,
      personalNote: "زۆر خۆش بوو",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    userADb.collection("users").doc(USER_A_UID).collection("place_states").doc("ahmad_awa").update({
      visited: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(userADb.collection("users").doc(USER_A_UID).collection("place_states").get());
  await assertFails(userBDb.collection("users").doc(USER_A_UID).collection("place_states").get());
});
