package kotlinx.library.watchdog.handlers

import org.jetbrains.kotlin.diagnostics.DiagnosticUtils
import org.jetbrains.kotlin.diagnostics.KtDiagnostic

actual val KtDiagnostic.firstRangeCompat: IntRange
    get() = DiagnosticUtils.firstRange(textRanges).let { it.startOffset..it.endOffset }
