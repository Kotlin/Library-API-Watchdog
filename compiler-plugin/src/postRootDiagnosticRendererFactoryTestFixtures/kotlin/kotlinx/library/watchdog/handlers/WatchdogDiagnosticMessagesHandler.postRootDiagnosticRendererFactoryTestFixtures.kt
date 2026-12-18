package kotlinx.library.watchdog.handlers

import org.jetbrains.kotlin.diagnostics.KtDiagnostic

actual fun KtDiagnostic.renderMessageCompat(): String = renderMessage()
