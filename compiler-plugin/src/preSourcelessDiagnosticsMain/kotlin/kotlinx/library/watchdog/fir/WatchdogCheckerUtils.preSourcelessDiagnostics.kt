package kotlinx.library.watchdog.fir

import org.jetbrains.kotlin.diagnostics.DiagnosticUtils
import org.jetbrains.kotlin.diagnostics.KtDiagnostic

internal actual val KtDiagnostic.firstRangeCompat: IntRange
    get() {
        val ranges = TEXT_RANGES.invoke(this)
        val range = FIRST_RANGE.invoke(null, ranges)
        val start = range.javaClass.getMethod("getStartOffset").invoke(range) as Int
        val end = range.javaClass.getMethod("getEndOffset").invoke(range) as Int
        return start..end
    }

private val TEXT_RANGES = KtDiagnostic::class.java.getMethod("getTextRanges")
private val FIRST_RANGE = DiagnosticUtils::class.java.getMethod("firstRange", List::class.java)
