package kotlinx.library.watchdog.fir

import org.jetbrains.kotlin.fir.declarations.FirValueParameter
import org.jetbrains.kotlin.fir.declarations.isLegacyContextReceiver

internal actual val FirValueParameter.isLegacyContextReceiver: Boolean
    get() = isLegacyContextReceiver()
