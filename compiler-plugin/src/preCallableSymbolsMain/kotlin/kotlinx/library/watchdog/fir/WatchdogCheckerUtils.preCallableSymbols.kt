package kotlinx.library.watchdog.fir

import org.jetbrains.kotlin.fir.symbols.impl.FirCallableSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirReceiverParameterSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirValueParameterSymbol

internal actual val FirCallableSymbol<*>.contextParameterSymbolsCompat: List<FirValueParameterSymbol>
    get() = resolvedContextParameters.map { it.symbol }

internal actual val FirCallableSymbol<*>.receiverParameterSymbolCompat: FirReceiverParameterSymbol?
    get() = receiverParameter?.symbol
