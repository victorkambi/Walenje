package convention

import org.gradle.api.Project
import org.gradle.language.base.plugins.LifecycleBasePlugin

private val fastChecks =
    setOf(
        "jvmTest",
        "testAndroidHostTest",
        "ktfmtCheck",
        "compileAndroidMain",
        "compileDebugKotlin",
    )

/**
 * Registers `checkFast`, the check for daily work: JVM and Android host tests, ktfmt and the
 * Android debug compile. `build` adds release variants and lint. One fixed task also reuses one
 * configuration cache entry.
 */
internal fun Project.registerCheckFast() {
    tasks.register("checkFast") {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description =
            "Runs the tests, ktfmt and the Android debug compile, without release or lint."
        dependsOn(tasks.named { it in fastChecks })
    }
}
