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

test("Unauthenticated user cannot read or write tourist_places or user place_states", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("tourist_places").where("published", "==", true).get());
  await assertFails(unauthDb.collection("tourist_places").doc("ahmad_awa").set(validPlacePayload(ADMIN_UID)));
  await assertFails(unauthDb.collection("users").doc(USER_A_UID).collection("place_states").get());
});

test("Email spoofing with email_verified false cannot write tourist_places", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: "rahand.plus1@gmail.com",
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofDb.collection("tourist_places").doc("ahmad_awa").set(validPlacePayload("spoof_uid"))
  );
});

test("Bootstrapped Admin can create, update, list all, and delete tourist_places", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rahand.plus1@gmail.com",
    email_verified: true,
  }).firestore();

  const created = new Date(Date.now() - 5000);
  await assertSucceeds(
    adminDb.collection("tourist_places").doc("ahmad_awa").set(
      validPlacePayload(ADMIN_UID, { createdAt: created, updatedAt: created })
    )
  );

  // Partial update preserving createdAt
  await assertSucceeds(
    adminDb.collection("tourist_places").doc("ahmad_awa").update({
      nameKu: "تاڤگەی ئەحمەدئاوای نوێ",
      published: false,
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field (Shadow Update test)
  await assertFails(
    adminDb.collection("tourist_places").doc("ahmad_awa").update({
      ghostField: "hack",
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    adminDb.collection("tourist_places").doc("ahmad_awa").update({
      createdAt: new Date(Date.now() - 500),
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(adminDb.collection("tourist_places").get());
  await assertSucceeds(adminDb.collection("tourist_places").doc("ahmad_awa").delete());
});

test("Regular signed-in user can only list published tourist_places and cannot write them", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("tourist_places").doc("pub_place").set(validPlacePayload(ADMIN_UID, { published: true }));
    await db.collection("tourist_places").doc("hidden_place").set(validPlacePayload(ADMIN_UID, { published: false }));
  });

  const userDb = testEnv.authenticatedContext(USER_A_UID, {
    email: "visitor@example.com",
    email_verified: true,
  }).firestore();

  // Filtered query matches rule
  await assertSucceeds(userDb.collection("tourist_places").where("published", "==", true).get());
  // Unfiltered query or hidden doc fails for non-admin
  await assertFails(userDb.collection("tourist_places").get());
  await assertFails(userDb.collection("tourist_places").doc("hidden_place").get());
  // Regular user cannot create/update/delete
  await assertFails(userDb.collection("tourist_places").doc("new_place").set(validPlacePayload(USER_A_UID)));
  await assertFails(userDb.collection("tourist_places").doc("pub_place").update({ nameKu: "Hacked", updatedBy: USER_A_UID }));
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

  // Cross-user read/write must fail
  await assertFails(userBDb.collection("users").doc(USER_A_UID).collection("place_states").get());
  await assertFails(
    userBDb.collection("users").doc(USER_A_UID).collection("place_states").doc("ahmad_awa").update({
      favorite: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
