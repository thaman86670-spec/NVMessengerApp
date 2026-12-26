// xcode: set sdk=iOS

import SwiftUI

struct ContentView: View {
    private let appURL = URL(string: "https://nvmessenger.lovable.app")!

    @State private var isLoading = true
    @State private var errorMessage: String?
    @State private var reloadToken = UUID()

    var body: some View {
        ZStack {
            WebView(
                url: appURL,
                isLoading: $isLoading,
                errorMessage: $errorMessage,
                reloadToken: reloadToken
            )
            .ignoresSafeArea(.container, edges: .bottom)

            if isLoading && errorMessage == nil {
                ProgressView("Loading...")
                    .padding(16)
                    .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: 12))
            }

            if let errorMessage {
                VStack(spacing: 16) {
                    Image(systemName: "wifi.exclamationmark")
                        .font(.system(size: 40))
                        .foregroundStyle(.secondary)

                    Text("Couldn't Load NV Messenger")
                        .font(.headline)

                    Text(errorMessage)
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                        .multilineTextAlignment(.center)
                        .padding(.horizontal)

                    Button("Try Again") {
                        self.errorMessage = nil
                        isLoading = true
                        reloadToken = UUID()
                    }
                    .buttonStyle(.borderedProminent)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background(Color(.systemBackground))
            }
        }
    }
}

#Preview {
    ContentView()
}
