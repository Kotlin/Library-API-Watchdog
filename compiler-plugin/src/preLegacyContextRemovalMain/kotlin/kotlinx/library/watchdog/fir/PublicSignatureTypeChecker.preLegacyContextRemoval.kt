package kotlinx.library.watchdog.fir

import org.jetbrains.kotlin.fir.declarations.FirRegularClass
import org.jetbrains.kotlin.fir.declarations.FirValueParameter

internal actual val FirRegularClass.contextParametersCompat: List<FirValueParameter>
    get() = contextParameters
