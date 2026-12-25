import ComposeApp
import SwiftUI

/// App iOS : une seule fenêtre qui affiche l'interface Compose Multiplatform (module composeApp).
@main
struct iOSApp: App {
    var body: some Scene {
        WindowGroup {
            // Compose gère lui-même les marges de l'encoche, de la barre d'accueil et du clavier.
            ComposeView().ignoresSafeArea()
        }
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
