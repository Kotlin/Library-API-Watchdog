package kotlinx.library.watchdog.fir

import org.jetbrains.kotlin.KtSourceElement
import org.jetbrains.kotlin.fir.SessionHolder
import org.jetbrains.kotlin.fir.syntax.syntaxService
import org.jetbrains.kotlin.syntax.KotlinSyntaxTokenIds
import org.jetbrains.kotlin.syntax.getChild

context(c: SessionHolder)
internal actual fun KtSourceElement.childToken(token: SourceToken): KtSourceElement? {
    val syntaxId = when (token) {
        SourceToken.IDENTIFIER -> KotlinSyntaxTokenIds.IDENTIFIER
        SourceToken.CONSTRUCTOR_KEYWORD -> KotlinSyntaxTokenIds.CONSTRUCTOR_KEYWORD
        SourceToken.KDOC -> KotlinSyntaxTokenIds.DOC_COMMENT
    }
    return context(c.session.syntaxService) { getChild(syntaxId, depth = 1) }
}
