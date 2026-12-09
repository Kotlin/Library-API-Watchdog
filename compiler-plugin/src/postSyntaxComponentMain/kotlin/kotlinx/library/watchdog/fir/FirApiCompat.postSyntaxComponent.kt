package kotlinx.library.watchdog.fir

import org.jetbrains.kotlin.KtSourceElement
import org.jetbrains.kotlin.fir.SessionHolder
// Kotlin 2.5.20-dev-7447 has `getChild` in `fir.syntax`. Kotlin 2.5.20-dev-6958 has it in `fir.analysis`.
import org.jetbrains.kotlin.fir.analysis.*
import org.jetbrains.kotlin.fir.syntax.*
import org.jetbrains.kotlin.syntax.KotlinSyntaxTokenIds

context(c: SessionHolder)
internal actual fun KtSourceElement.childToken(token: SourceToken): KtSourceElement? {
    val syntaxId = when (token) {
        SourceToken.IDENTIFIER -> KotlinSyntaxTokenIds.IDENTIFIER
        SourceToken.CONSTRUCTOR_KEYWORD -> KotlinSyntaxTokenIds.CONSTRUCTOR_KEYWORD
        SourceToken.KDOC -> KotlinSyntaxTokenIds.DOC_COMMENT
    }
    return with(c.session.syntaxComponent) { getChild(syntaxId, depth = 1) }
}
