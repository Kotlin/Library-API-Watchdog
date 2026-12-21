package kotlinx.library.watchdog.benchmark

import kotlinx.library.watchdog.fir.BooleanParameterChecker
import kotlinx.library.watchdog.fir.CompanionJvmExposureChecker
import kotlinx.library.watchdog.fir.DataClassChecker
import kotlinx.library.watchdog.fir.DependencyExposureCheckConfiguration
import kotlinx.library.watchdog.fir.DslMarkerTargetsChecker
import kotlinx.library.watchdog.fir.DslMarkerTypePositionChecker
import kotlinx.library.watchdog.fir.EnclosingExemptionProbes
import kotlinx.library.watchdog.fir.EnclosingExemptionRedundancyChecker
import kotlinx.library.watchdog.fir.ExemptingChecker
import kotlinx.library.watchdog.fir.ExemptionExplanationChecker
import kotlinx.library.watchdog.fir.ExhaustiveApiChecker
import kotlinx.library.watchdog.fir.ExpectExemptionRedundancyChecker
import kotlinx.library.watchdog.fir.FunctionTypeAliasChecker
import kotlinx.library.watchdog.fir.InlineFunctionLogicChecker
import kotlinx.library.watchdog.fir.InternalApiTypeExposureChecker
import kotlinx.library.watchdog.fir.JvmOverloadsChecker
import kotlinx.library.watchdog.fir.KotlinOnlyApiChecker
import kotlinx.library.watchdog.fir.MangledJvmNameChecker
import kotlinx.library.watchdog.fir.MutableCollectionChecker
import kotlinx.library.watchdog.fir.NonTransitiveDependencyChecker
import kotlinx.library.watchdog.fir.NullableBooleanChecker
import kotlinx.library.watchdog.fir.OpenApiChecker
import kotlinx.library.watchdog.fir.OverloadParameterOrderChecker
import kotlinx.library.watchdog.fir.PairOrTripleChecker
import kotlinx.library.watchdog.fir.RedundantExemptionProbingChecker
import kotlinx.library.watchdog.fir.RequiredParameterAfterOptionalChecker
import kotlinx.library.watchdog.fir.StatefulClassWithoutGeneratedMembersChecker
import kotlinx.library.watchdog.fir.TopLevelJvmNameChecker
import kotlinx.library.watchdog.fir.UndocumentedApiChecker
import kotlinx.library.watchdog.fir.WatchdogDiagnosticSeverities
import org.jetbrains.kotlin.compiler.plugin.devkit.FirBasicDeclarationCheckerCompat
import org.jetbrains.kotlin.compiler.plugin.devkit.FirCallableDeclarationCheckerCompat
import org.jetbrains.kotlin.compiler.plugin.devkit.FirClassCheckerCompat
import org.jetbrains.kotlin.compiler.plugin.devkit.FirDeclarationCheckerCompat
import org.jetbrains.kotlin.compiler.plugin.devkit.FirFileCheckerCompat
import org.jetbrains.kotlin.compiler.plugin.devkit.FirFunctionCheckerCompat
import org.jetbrains.kotlin.compiler.plugin.devkit.FirTypeAliasCheckerCompat
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.DeclarationCheckers
import org.jetbrains.kotlin.fir.analysis.checkers.type.FirResolvedTypeRefChecker
import org.jetbrains.kotlin.fir.analysis.checkers.type.TypeCheckers
import org.jetbrains.kotlin.fir.declarations.FirDeclaration

/**
 * [configurableDiagnostics] is empty for `ExemptionExplanationChecker`, which always runs, and
 * for `NonTransitiveDependencyChecker`, which the dependency-path options enable.
 *
 * An [isolatedOnly] subject has no whole-compilation mode, because the plugin options can't select it.
 */
internal class CheckerSubject(
    val name: String,
    val configurableDiagnostics: List<String>,
    val needsDependencyPaths: Boolean = false,
    val isolatedOnly: Boolean = false,
    val createCheckers: (environment: CheckerEnvironment) -> IsolatedCheckers,
)

internal abstract class DeclarationCheckersCompat : DeclarationCheckers() {
    override val classCheckers: Set<FirClassCheckerCompat> = setOf()
    override val basicDeclarationCheckers: Set<FirBasicDeclarationCheckerCompat> = setOf()
    override val functionCheckers: Set<FirFunctionCheckerCompat> = setOf()
    override val fileCheckers: Set<FirFileCheckerCompat> = setOf()
    override val typeAliasCheckers: Set<FirTypeAliasCheckerCompat> = setOf()
    override val callableDeclarationCheckers: Set<FirCallableDeclarationCheckerCompat> = setOf()

    companion object {
        val EMPTY: DeclarationCheckersCompat = object : DeclarationCheckersCompat() {}
    }
}

internal class IsolatedCheckers(
    val declarations: DeclarationCheckersCompat = DeclarationCheckersCompat.EMPTY,
    val types: TypeCheckers = TypeCheckers.EMPTY,
)

internal class CheckerEnvironment(
    val corpusClasspath: List<String>,
    val session: FirSession,
)

/**
 * Every checker. `InternalApiTypeExposureChecker` is isolated only: its diagnostic is always an error,
 * so the plugin options can't select it as a mode, and the corpus exempts its only triggering shape.
 */
internal object CheckerSubjects {
    private val severities = WatchdogDiagnosticSeverities.DEFAULT

    val all: List<CheckerSubject> = listOf(
        CheckerSubject(
            "OpenApiChecker",
            listOf("OPEN_API_WITHOUT_SUBCLASS_OPT_IN", "SUBCLASS_OPT_IN_WITHOUT_MARKERS"),
        ) { ofClass(OpenApiChecker(severities)) },
        CheckerSubject("ExhaustiveApiChecker", listOf("EXHAUSTIVE_PUBLIC_API")) {
            ofClass(ExhaustiveApiChecker(severities))
        },
        CheckerSubject("DataClassChecker", listOf("DATA_CLASS_PUBLIC_API")) {
            ofClass(DataClassChecker(severities))
        },
        CheckerSubject(
            "StatefulClassWithoutGeneratedMembersChecker",
            listOf(
                "STATEFUL_CLASS_WITHOUT_EQUALS",
                "STATEFUL_CLASS_WITHOUT_HASH_CODE",
                "STATEFUL_CLASS_WITHOUT_TO_STRING",
            ),
        ) { ofClass(StatefulClassWithoutGeneratedMembersChecker(severities)) },
        CheckerSubject(
            "DslMarkerTargetsChecker",
            listOf("DSL_MARKER_NOOP_TARGET", "DSL_MARKER_WITHOUT_EXPLICIT_TARGETS"),
        ) { ofClass(DslMarkerTargetsChecker(severities)) },

        CheckerSubject("UndocumentedApiChecker", listOf("UNDOCUMENTED_PUBLIC_API")) {
            ofBasic(UndocumentedApiChecker(severities, reportClassProperties = true))
        },
        CheckerSubject("ExemptionExplanationChecker", emptyList()) {
            IsolatedCheckers(
                declarations = object : DeclarationCheckersCompat() {
                    override val basicDeclarationCheckers: Set<FirBasicDeclarationCheckerCompat> =
                        setOf(ExemptionExplanationChecker.declarationChecker)
                },
                types = object : TypeCheckers() {
                    override val resolvedTypeRefCheckers: Set<FirResolvedTypeRefChecker> =
                        setOf(ExemptionExplanationChecker.typeChecker)
                },
            )
        },
        CheckerSubject("MutableCollectionChecker", listOf("MUTABLE_COLLECTION_PUBLIC_API")) { environment ->
            ofBasic(MutableCollectionChecker(environment.session, severities))
        },
        CheckerSubject("PairOrTripleChecker", listOf("PAIR_OR_TRIPLE_PUBLIC_API")) {
            ofBasic(PairOrTripleChecker(severities))
        },
        CheckerSubject("NullableBooleanChecker", listOf("NULLABLE_BOOLEAN_PUBLIC_API")) {
            ofBasic(NullableBooleanChecker(severities))
        },
        CheckerSubject(
            "NonTransitiveDependencyChecker",
            emptyList(),
            needsDependencyPaths = true,
        ) { environment ->
            val corpusClasspath = environment.corpusClasspath
            ofBasic(
                NonTransitiveDependencyChecker(
                    environment.session,
                    DependencyExposureCheckConfiguration(
                        compileDependencies = corpusClasspath.toSet(),
                        transitiveDependencies = corpusClasspath.filterTo(linkedSetOf()) {
                            it.contains("kotlin-stdlib")
                        },
                    ),
                ),
            )
        },

        CheckerSubject("BooleanParameterChecker", listOf("BOOLEAN_PARAMETER_PUBLIC_API")) {
            ofFunction(BooleanParameterChecker(severities))
        },
        CheckerSubject(
            "RequiredParameterAfterOptionalChecker",
            listOf("REQUIRED_PARAMETER_AFTER_OPTIONAL"),
        ) { ofFunction(RequiredParameterAfterOptionalChecker(severities)) },
        CheckerSubject(
            "OverloadParameterOrderChecker",
            listOf("INCONSISTENT_PARAMETER_ORDER_IN_OVERLOADS"),
        ) { ofFunction(OverloadParameterOrderChecker(severities)) },
        CheckerSubject("KotlinOnlyApiChecker", listOf("KOTLIN_ONLY_API_WITHOUT_JVM_SYNTHETIC")) {
            ofFunction(KotlinOnlyApiChecker(severities))
        },
        CheckerSubject("JvmOverloadsChecker", listOf("DEFAULT_PARAMETERS_WITHOUT_JVM_OVERLOADS")) {
            ofFunction(JvmOverloadsChecker(severities))
        },

        CheckerSubject("TopLevelJvmNameChecker", listOf("TOP_LEVEL_API_WITHOUT_JVM_NAME")) {
            ofFile(TopLevelJvmNameChecker(severities))
        },

        CheckerSubject("FunctionTypeAliasChecker", listOf("FUNCTION_TYPE_ALIAS_PUBLIC_API")) {
            ofTypeAlias(FunctionTypeAliasChecker(severities))
        },

        CheckerSubject("DslMarkerTypePositionChecker", listOf("DSL_MARKER_NOOP_TYPE_POSITION")) {
            ofCallable(DslMarkerTypePositionChecker(severities))
        },
        CheckerSubject("InlineFunctionLogicChecker", listOf("INLINE_FUNCTION_WITH_LOGIC")) {
            ofCallable(InlineFunctionLogicChecker(severities))
        },
        CheckerSubject("MangledJvmNameChecker", listOf("MANGLED_JVM_NAME_PUBLIC_API")) {
            ofCallable(MangledJvmNameChecker(severities))
        },
        CheckerSubject(
            "CompanionJvmExposureChecker",
            listOf("COMPANION_API_WITHOUT_JVM_STATIC", "COMPANION_PROPERTY_WITHOUT_STATIC_ACCESS"),
        ) { ofCallable(CompanionJvmExposureChecker(severities)) },

        CheckerSubject("InternalApiTypeExposureChecker", emptyList(), isolatedOnly = true) {
            ofBasic(InternalApiTypeExposureChecker())
        },

        CheckerSubject("ExemptingCheckers", emptyList(), isolatedOnly = true) { environment ->
            exemptingCheckers(environment)
        },
        CheckerSubject("RedundantExemptionProbingChecker", emptyList(), isolatedOnly = true) { environment ->
            exemptingCheckers(environment).probingRedundantExemptions()
        },
    )

    private val exemptionSubjects = setOf("ExemptingCheckers", "RedundantExemptionProbingChecker")

    private fun exemptingCheckers(environment: CheckerEnvironment): IsolatedCheckers {
        val created = all.filter { it.name !in exemptionSubjects }.map { it.createCheckers(environment).declarations }
        fun <C : Any> exempting(select: (DeclarationCheckersCompat) -> Set<C>): Set<C> =
            created.flatMapTo(linkedSetOf()) { checkers -> select(checkers).filter { it is ExemptingChecker } }
        return IsolatedCheckers(
            declarations = object : DeclarationCheckersCompat() {
                override val classCheckers: Set<FirClassCheckerCompat> = exempting { it.classCheckers }
                override val basicDeclarationCheckers: Set<FirBasicDeclarationCheckerCompat> =
                    exempting { it.basicDeclarationCheckers }
                override val functionCheckers: Set<FirFunctionCheckerCompat> = exempting { it.functionCheckers }
                override val fileCheckers: Set<FirFileCheckerCompat> = exempting { it.fileCheckers }
                override val typeAliasCheckers: Set<FirTypeAliasCheckerCompat> = exempting { it.typeAliasCheckers }
                override val callableDeclarationCheckers: Set<FirCallableDeclarationCheckerCompat> =
                    exempting { it.callableDeclarationCheckers }
            },
        )
    }

    /** Mirrors the wrapping in `WatchdogFirCheckers` with every configurable diagnostic on. */
    private fun IsolatedCheckers.probingRedundantExemptions(): IsolatedCheckers {
        val source = declarations
        val enclosingProbes = EnclosingExemptionProbes(
            source.basicDeclarationCheckers,
            source.functionCheckers,
            source.callableDeclarationCheckers,
            disabled = emptyList(),
        )
        val expectChecker = ExpectExemptionRedundancyChecker(
            basicCheckers = source.basicDeclarationCheckers,
            functionCheckers = source.functionCheckers,
            callableCheckers = source.callableDeclarationCheckers,
            classCheckers = source.classCheckers,
            typeAliasCheckers = source.typeAliasCheckers,
            disabled = emptyList(),
            enclosing = enclosingProbes,
        )
        fun <D : FirDeclaration> Set<FirDeclarationCheckerCompat<D>>.probed(): Set<FirDeclarationCheckerCompat<D>> =
            if (isEmpty()) emptySet() else setOf(RedundantExemptionProbingChecker(toList()))
        return IsolatedCheckers(
            declarations = object : DeclarationCheckersCompat() {
                override val classCheckers: Set<FirClassCheckerCompat> =
                    source.classCheckers.probed() + EnclosingExemptionRedundancyChecker(enclosingProbes)
                override val basicDeclarationCheckers: Set<FirBasicDeclarationCheckerCompat> =
                    source.basicDeclarationCheckers.probed() + expectChecker
                override val functionCheckers: Set<FirFunctionCheckerCompat> = source.functionCheckers.probed()
                override val fileCheckers: Set<FirFileCheckerCompat> = source.fileCheckers.probed()
                override val typeAliasCheckers: Set<FirTypeAliasCheckerCompat> = source.typeAliasCheckers.probed()
                override val callableDeclarationCheckers: Set<FirCallableDeclarationCheckerCompat> =
                    source.callableDeclarationCheckers.probed()
            },
        )
    }

    val byName: Map<String, CheckerSubject> = all.associateBy { it.name }

    val emptyCheckers: IsolatedCheckers = IsolatedCheckers()

    private fun ofClass(checker: FirClassCheckerCompat): IsolatedCheckers =
        IsolatedCheckers(
            declarations = object : DeclarationCheckersCompat() {
                override val classCheckers: Set<FirClassCheckerCompat> = setOf(checker)
            },
        )

    private fun ofBasic(checker: FirBasicDeclarationCheckerCompat): IsolatedCheckers =
        IsolatedCheckers(
            declarations = object : DeclarationCheckersCompat() {
                override val basicDeclarationCheckers: Set<FirBasicDeclarationCheckerCompat> = setOf(checker)
            },
        )

    private fun ofFunction(checker: FirFunctionCheckerCompat): IsolatedCheckers =
        IsolatedCheckers(
            declarations = object : DeclarationCheckersCompat() {
                override val functionCheckers: Set<FirFunctionCheckerCompat> = setOf(checker)
            },
        )

    private fun ofFile(checker: FirFileCheckerCompat): IsolatedCheckers =
        IsolatedCheckers(
            declarations = object : DeclarationCheckersCompat() {
                override val fileCheckers: Set<FirFileCheckerCompat> = setOf(checker)
            },
        )

    private fun ofTypeAlias(checker: FirTypeAliasCheckerCompat): IsolatedCheckers =
        IsolatedCheckers(
            declarations = object : DeclarationCheckersCompat() {
                override val typeAliasCheckers: Set<FirTypeAliasCheckerCompat> = setOf(checker)
            },
        )

    private fun ofCallable(checker: FirCallableDeclarationCheckerCompat): IsolatedCheckers =
        IsolatedCheckers(
            declarations = object : DeclarationCheckersCompat() {
                override val callableDeclarationCheckers: Set<FirCallableDeclarationCheckerCompat> = setOf(checker)
            },
        )
}
