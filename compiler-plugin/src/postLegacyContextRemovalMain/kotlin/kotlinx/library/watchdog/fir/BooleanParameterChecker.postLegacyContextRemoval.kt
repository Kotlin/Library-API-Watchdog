package kotlinx.library.watchdog.fir

import org.jetbrains.kotlin.fir.declarations.FirValueParameter

internal actual val FirValueParameter.isLegacyContextReceiver: Boolean
    get() = false
