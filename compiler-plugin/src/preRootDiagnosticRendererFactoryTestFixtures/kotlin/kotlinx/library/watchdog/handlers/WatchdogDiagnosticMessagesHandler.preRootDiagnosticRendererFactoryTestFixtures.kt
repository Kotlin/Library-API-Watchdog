package kotlinx.library.watchdog.handlers

import org.jetbrains.kotlin.diagnostics.KtDiagnostic
import org.jetbrains.kotlin.diagnostics.rendering.RootDiagnosticRendererFactory

actual fun KtDiagnostic.renderMessageCompat(): String = RootDiagnosticRendererFactory(this).render(this)
