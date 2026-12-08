import SwiftUI
import UIKit

struct BundleImageView: View {
    let imageName: String
    var customImageBase64: String? = nil
    var customImageUrl: String? = nil

    var body: some View {
        GeometryReader { geo in
            Group {
                if let customBase64 = customImageBase64?.trimmingCharacters(in: .whitespacesAndNewlines),
                   !customBase64.isEmpty,
                   let data = Data(base64Encoded: customBase64),
                   let uiImage = UIImage(data: data) {
                    Image(uiImage: uiImage)
                        .resizable()
                        .scaledToFill()
                } else if let urlStr = customImageUrl?.trimmingCharacters(in: .whitespacesAndNewlines),
                          urlStr.hasPrefix("https://"),
                          let url = URL(string: urlStr) {
                    AsyncImage(url: url) { phase in
                        switch phase {
                        case .success(let image):
                            image
                                .resizable()
                                .scaledToFill()
                        default:
                            fallbackBundleImage
                        }
                    }
                } else {
                    fallbackBundleImage
                }
            }
            .frame(width: geo.size.width, height: geo.size.height)
            .clipped()
        }
    }

    @ViewBuilder
    private var fallbackBundleImage: some View {
        if let uiImage = Self.loadImage(named: imageName) {
            Image(uiImage: uiImage)
                .resizable()
                .scaledToFill()
        } else {
            LinearGradient(
                colors: [HalabjaTheme.emerald, Color(red: 0.04, green: 0.15, blue: 0.10)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        }
    }

    private static func loadImage(named name: String) -> UIImage? {
        if let url = Bundle.main.url(forResource: name, withExtension: "jpg"),
           let data = try? Data(contentsOf: url) {
            return UIImage(data: data)
        }
        return UIImage(named: name)
    }
}
