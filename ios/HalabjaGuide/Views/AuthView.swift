import SwiftUI
import AuthenticationServices

struct AuthView: View {
    @EnvironmentObject private var store: TouristStore

    @State private var isLoading = false
    @State private var errorMessage: String? = nil
    @State private var currentNonce: String = ""
    @State private var showClientIdEditor = false
    @State private var customClientIdInput: String = FirebaseConfig.iosClientId

    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                Spacer(minLength: 36)

                VStack(spacing: 14) {
                    ZStack {
                        Circle()
                            .fill(HalabjaTheme.emerald)
                            .frame(width: 88, height: 88)
                            .overlay(Circle().stroke(HalabjaTheme.gold, lineWidth: 3))
                        Image(systemName: "safari.fill")
                            .font(.system(size: 40))
                            .foregroundColor(HalabjaTheme.gold)
                    }

                    Text("ڕێبەری هەڵەبجە")
                        .font(.largeTitle.bold())
                        .foregroundColor(.white)
                        .multilineTextAlignment(.center)

                    Text("ناسینی تەواوی شوێنە گەشتیاری، سروشتی و مێژووییەکانی پارێزگای هەڵەبجەی شەهید بە هاوکاتکردنی زیندوو")
                        .font(.body)
                        .foregroundColor(.white.opacity(0.92))
                        .multilineTextAlignment(.center)
                        .fixedSize(horizontal: false, vertical: true)
                }

                Spacer(minLength: 16)

                VStack(spacing: 12) {
                    Text("چوونەژوورەوە بۆ ڕێبەر")
                        .font(.headline)
                        .foregroundColor(HalabjaTheme.emerald)

                    Text("بۆ بینینی زانیارییە زیندووەکان و پاشەکەوتکردنی شوێنە دڵخوازەکانت بە گووگڵ یان ئایكڵاود (Apple) بچۆ ژوورەوە.")
                        .font(.subheadline)
                        .foregroundColor(.secondary)
                        .multilineTextAlignment(.center)
                        .fixedSize(horizontal: false, vertical: true)

                    if let errorMessage {
                        Text(errorMessage)
                            .font(.caption)
                            .foregroundColor(.red)
                            .multilineTextAlignment(.center)
                            .fixedSize(horizontal: false, vertical: true)
                            .padding(10)
                            .frame(maxWidth: .infinity)
                            .background(Color.red.opacity(0.10))
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                    }

                    Button {
                        startGoogleSignIn()
                    } label: {
                        HStack(spacing: 8) {
                            if isLoading {
                                ProgressView()
                                    .tint(.white)
                            } else {
                                Image(systemName: "g.circle.fill")
                                    .font(.title3)
                                Text("چوونەژوورەوە بە گووگڵ (Google)")
                                    .font(.headline)
                            }
                        }
                        .frame(maxWidth: .infinity)
                        .frame(height: 50)
                        .background(HalabjaTheme.emerald)
                        .foregroundColor(.white)
                        .clipShape(RoundedRectangle(cornerRadius: 14))
                    }
                    .disabled(isLoading)

                    SignInWithAppleButton(.signIn) { request in
                        let nonce = FirebaseService.shared.randomNonceString()
                        currentNonce = nonce
                        request.requestedScopes = [.fullName, .email]
                        request.nonce = FirebaseService.shared.sha256Hex(nonce)
                    } onCompletion: { result in
                        handleAppleSignIn(result)
                    }
                    .signInWithAppleButtonStyle(.black)
                    .frame(maxWidth: .infinity)
                    .frame(height: 50)
                    .clipShape(RoundedRectangle(cornerRadius: 14))
                    .disabled(isLoading)

                    Button {
                        showClientIdEditor.toggle()
                    } label: {
                        Label(
                            FirebaseConfig.iosClientId.isEmpty
                                ? "دانانی iOS Client ID بۆ گووگڵ"
                                : "ڕێکخستنی iOS Client ID",
                            systemImage: "gearshape.fill"
                        )
                        .font(.caption.weight(.semibold))
                        .foregroundColor(HalabjaTheme.emerald)
                        .padding(.top, 4)
                    }

                    if showClientIdEditor {
                        VStack(alignment: .leading, spacing: 8) {
                            Text("لە Firebase Console پڕۆژەی gen-lang-client-0763510157 ئەپی iOS بە ناونیشانی com.aistudio.halabjaguide.krdhja زیاد بکە و کۆدی CLIENT_ID لێرە دابنێ:")
                                .font(.caption2)
                                .foregroundColor(.secondary)
                                .fixedSize(horizontal: false, vertical: true)

                            TextField("CLIENT_ID (کۆتایی دێت بە .apps.googleusercontent.com)", text: $customClientIdInput)
                                .textFieldStyle(.roundedBorder)
                                .autocorrectionDisabled()
                                .textInputAutocapitalization(.never)
                                .font(.caption)

                            Button {
                                FirebaseConfig.saveCustomIOSClientId(customClientIdInput)
                                showClientIdEditor = false
                                errorMessage = nil
                                if !FirebaseConfig.iosClientId.isEmpty {
                                    startGoogleSignIn()
                                }
                            } label: {
                                Text("پاشەکەوتکردن و چوونەژوورەوە بە گووگڵ")
                                    .font(.caption.bold())
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 9)
                                    .background(HalabjaTheme.gold)
                                    .foregroundColor(.black)
                                    .clipShape(RoundedRectangle(cornerRadius: 10))
                            }
                        }
                        .padding(10)
                        .background(Color.black.opacity(0.05))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                    }

                    Divider()
                        .padding(.vertical, 2)

                    Button {
                        store.enterGuestMode()
                    } label: {
                        Text("چوونەناوەوە وەک میوان (بینینی ٢٤ شوێنەکە)")
                            .font(.subheadline.weight(.semibold))
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 10)
                            .background(Color.black.opacity(0.06))
                            .foregroundColor(HalabjaTheme.emerald)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                }
                .padding(20)
                .background(Color.white.opacity(0.96))
                .clipShape(RoundedRectangle(cornerRadius: 22))
                .environment(\.colorScheme, .light)
            }
            .padding(.horizontal, 20)
            .padding(.bottom, 24)
            .frame(maxWidth: .infinity)
        }
        .background {
            ZStack {
                BundleImageView(imageName: "img_hawraman_ahmadawa")
                LinearGradient(
                    colors: [Color.black.opacity(0.40), Color(red: 0.04, green: 0.14, blue: 0.10).opacity(0.95)],
                    startPoint: .top,
                    endPoint: .bottom
                )
            }
            .ignoresSafeArea()
        }
        .onAppear {
            if FirebaseConfig.iosClientId.isEmpty {
                showClientIdEditor = false
            }
        }
    }

    private func startGoogleSignIn() {
        errorMessage = nil
        if FirebaseConfig.iosClientId.isEmpty {
            showClientIdEditor = true
            errorMessage = "لە Firebase ئەپی iOS (com.aistudio.halabjaguide.krdhja) زیاد بکە و کۆدی CLIENT_ID لێرە دابنێ تا ڕاستەوخۆ بە گووگڵ بچیتە ژوورەوە."
            return
        }
        isLoading = true
        Task {
            do {
                let session = try await FirebaseService.shared.signInWithGoogleViaBrowser()
                isLoading = false
                store.onSignedIn(session)
            } catch {
                isLoading = false
                errorMessage = error.localizedDescription
            }
        }
    }

    private func handleAppleSignIn(_ result: Result<ASAuthorization, Error>) {
        switch result {
        case .success(let auth):
            guard let credential = auth.credential as? ASAuthorizationAppleIDCredential,
                  let tokenData = credential.identityToken,
                  let idToken = String(data: tokenData, encoding: .utf8) else {
                errorMessage = "ناسنامەی ئەپڵ/ئایكڵاود نەخوێندرایەوە"
                return
            }
            errorMessage = nil
            isLoading = true
            Task {
                do {
                    let session = try await FirebaseService.shared.signInWithApple(
                        idToken: idToken,
                        rawNonce: currentNonce
                    )
                    isLoading = false
                    store.onSignedIn(session)
                } catch {
                    isLoading = false
                    errorMessage = "ئەپڵ نەیتوانی لە Firebase تۆمار بکات (پێویستە Apple لە Firebase Authentication چالاک بکرێت)."
                }
            }
        case .failure(let error):
            let nsErr = error as NSError
            if nsErr.code == ASAuthorizationError.canceled.rawValue {
                return
            }
            errorMessage = "Sign in with Apple پێویستی بە بڕوانامەی گەشەپێدەری پارەدراوی ئەپڵ (Sign in with Apple capability) و چالاککردنی Apple لە Firebase هەیە؛ ئەگەر ئەپەکە بە هەژماری خۆڕایی دابەزێنراوە، لەجیاتی ئەوە چوونەژوورەوەی گووگڵ بەکاربهێنە."
        }
    }
}
