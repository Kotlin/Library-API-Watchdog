package kotlinx.library.watchdog.fir

import org.jetbrains.kotlin.fir.analysis.checkers.context.CheckerContext
import org.jetbrains.kotlin.fir.symbols.FirBasedSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirFileSymbol

internal actual val CheckerContext.containingDeclarationsCompat: List<FirBasedSymbol<*>>
    get() = containingDeclarations.map { it.symbol }

internal actual val CheckerContext.containingFileSymbolCompat: FirFileSymbol?
    get() = containingFile?.symbol
