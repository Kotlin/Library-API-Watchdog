package kotlinx.library.watchdog

import kotlinx.library.watchdog.Diagnostic.OPEN_API_WITHOUT_SUBCLASS_OPT_IN
import kotlinx.library.watchdog.Diagnostic.TOP_LEVEL_API_WITHOUT_JVM_NAME
import org.gradle.testkit.runner.BuildResult
import org.jetbrains.kotlin.compiler.plugin.devkit.test.TEST_COMPILER_VERSION
import org.jetbrains.kotlin.tooling.core.toKotlinVersion

abstract class SourceSetOwnershipTestBase {
    protected fun ModuleSpec.api(name: String, sourceSet: String) {
        source(
            """
                /** An open API. */
                public open class $name

                /** A top-level function. */
                public fun ${name.replaceFirstChar(Char::lowercase)}(): Int = 0
            """,
            name,
            sourceSet = sourceSet,
            defaultImports = false,
        )
    }

    protected fun BuildResult.assertOpenApiBy(vararg reports: Pair<String, String>) =
        assertReportedBy(OPEN_API_WITHOUT_SUBCLASS_OPT_IN, *reports)

    protected fun BuildResult.assertJvmNameBy(vararg reports: Pair<String, String>) =
        assertReportedBy(TOP_LEVEL_API_WITHOUT_JVM_NAME, *reports)

    protected companion object {
        const val EXEMPT_TASK = "exemptExistingApi"
        const val REPORT_TASK = "generateApiWatchdogReport"
        const val JVM = ":compileKotlinJvm"
        const val JS = ":compileKotlinJs"
        const val WASM = ":compileKotlinWasmJs"
        const val COMMON_METADATA = ":compileCommonMainKotlinMetadata"
        const val WEB_METADATA = ":compileWebMainKotlinMetadata"
        const val JVM_AND_JS_TARGETS = "jvm()\njs { nodejs() }"

        // KGP shares `js` and `wasmJs` through a `web` group of the default hierarchy template
        // from Kotlin 2.2.20 on. Older versions need the same source set and edges by hand.
        val JVM_JS_AND_WASM_TARGETS: String
            get() = if (TEST_COMPILER_VERSION.toKotlinVersion() < KotlinVersion(2, 2, 20)) {
                """
                    jvm()
                    js { nodejs() }
                    wasmJs { nodejs() }
                    sourceSets {
                        val webMain by creating { dependsOn(commonMain.get()) }
                        jsMain.get().dependsOn(webMain)
                        wasmJsMain.get().dependsOn(webMain)
                    }
                """.trimIndent()
            } else {
                "jvm()\njs { nodejs() }\nwasmJs { nodejs() }"
            }
    }
}
