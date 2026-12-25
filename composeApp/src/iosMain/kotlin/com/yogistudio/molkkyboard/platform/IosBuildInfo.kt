package com.yogistudio.molkkyboard.platform

import platform.Foundation.NSBundle
import kotlin.experimental.ExperimentalNativeApi

/** Version et build lus dans l'`Info.plist` de l'app (`CFBundleShortVersionString`, `CFBundleVersion`). */
@OptIn(ExperimentalNativeApi::class)
internal val iosBuildInfo: BuildInfo by lazy {
    val bundle = NSBundle.mainBundle
    val debug = Platform.isDebugBinary
    BuildInfo(
        versionName = bundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "",
        versionCode = (bundle.objectForInfoDictionaryKey("CFBundleVersion") as? String)?.toIntOrNull() ?: 0,
        debug = debug,
        // « Envoyer un retour » : versions de debug pour l'instant ; les builds TestFlight seront tranchés en I4.
        feedback = debug,
    )
}
