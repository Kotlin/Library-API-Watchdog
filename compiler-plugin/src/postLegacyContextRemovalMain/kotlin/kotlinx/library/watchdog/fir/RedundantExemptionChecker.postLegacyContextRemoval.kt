package kotlinx.library.watchdog.fir

import org.jetbrains.kotlin.fir.types.FirFunctionTypeRef
import org.jetbrains.kotlin.fir.types.FirTypeRef

internal actual val FirFunctionTypeRef.contextParameterTypeRefsCompat: List<FirTypeRef>
    get() = contextParameters.map { it.returnTypeRef }
