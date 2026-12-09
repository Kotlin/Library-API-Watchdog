package kotlinx.library.watchdog.fir

import java.nio.file.Path
import org.jetbrains.kotlin.KtSourceElement
import org.jetbrains.kotlin.descriptors.SourceElement
import org.jetbrains.kotlin.fir.SessionHolder
import org.jetbrains.kotlin.fir.declarations.FirClassLikeDeclaration
import org.jetbrains.kotlin.fir.declarations.FirProperty
import org.jetbrains.kotlin.fir.expressions.FirExpression
import org.jetbrains.kotlin.fir.expressions.FirStatement
import org.jetbrains.kotlin.fir.types.ConeKotlinType
import org.jetbrains.kotlin.load.kotlin.KotlinJvmBinaryClass

internal expect fun SourceElement.klibPathCompat(): Path?

internal expect val FirProperty.isLocalCompat: Boolean

internal expect val FirClassLikeDeclaration.isLocalCompat: Boolean

internal expect val KotlinJvmBinaryClass.containingLibraryPathCompat: String?

internal expect val FirStatement.functionTypeConversionArgument: FirExpression?

internal enum class SourceToken { IDENTIFIER, CONSTRUCTOR_KEYWORD, KDOC }

// The first direct child of the token type, from the light tree (CLI) or from PSI (Analysis API).
context(c: SessionHolder)
internal expect fun KtSourceElement.childToken(token: SourceToken): KtSourceElement?

/** `renderReadable` shows a function type as `Function1<String, Boolean>` before Kotlin 2.3.20. */
internal expect fun ConeKotlinType.renderReadableCompat(): String
