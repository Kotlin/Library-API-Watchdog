package kotlinx.library.watchdog.fir

import org.jetbrains.kotlin.diagnostics.KtDiagnostic

internal actual val KtDiagnostic.firstRangeCompat: IntRange
    get() {
        val range = FIRST_RANGE.invoke(this)
        val start = range.javaClass.getMethod("getStartOffset").invoke(range) as Int
        val end = range.javaClass.getMethod("getEndOffset").invoke(range) as Int
        return start..end
    }

private val FIRST_RANGE = KtDiagnostic::class.java.getMethod("getFirstRange")
