package kotlinx.library.watchdog.handlers

import org.jetbrains.kotlin.diagnostics.KtDiagnostic

actual val KtDiagnostic.firstRangeCompat: IntRange
    get() = firstRange.startOffset..firstRange.endOffset
