package convention

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

/**
 * Whether iOS targets are enabled. `-Pwalenje.ios=true` or `false` on the command line decides (CI
 * and the Xcode build phase pass it). Without it, a requested iOS task turns them on, else the
 * `walenje.ios` property does. Without iOS Gradle skips Kotlin/Native, so Android and desktop work
 * stays fast.
 */
val Project.iosTargetsEnabled: Boolean
    get() {
        val startParameter = gradle.startParameter
        startParameter.projectProperties["walenje.ios"]?.let {
            return it.toBoolean()
        }
        return requestsIos(startParameter.taskNames) ||
            providers.gradleProperty("walenje.ios").map(String::toBoolean).getOrElse(false)
    }

/**
 * Whether [taskNames], as typed on the command line, has an iOS task. `build`, `check` and
 * abbreviated names do not count: they need `-Pwalenje.ios=true`.
 */
private fun requestsIos(taskNames: List<String>): Boolean =
    taskNames
        .filterIndexed { index, name ->
            !name.startsWith("-") && taskNames.getOrNull(index - 1) != "--tests"
        }
        .any { iosTask.containsMatchIn(it.substringAfterLast(':')) }

private val iosTask =
    Regex("(^ios|Ios)(?=[A-Z]|$)|Xcode|XCFramework|AppleFramework|(Apple|Native)Main")

/**
 * Configures each iOS target, e.g. with an app's `binaries.framework`. iOS targets exist only when
 * [iosTargetsEnabled] is true, so without them this does nothing.
 */
fun KotlinMultiplatformExtension.iosTargets(configure: KotlinNativeTarget.() -> Unit) {
    targets.withType(KotlinNativeTarget::class.java).configureEach(configure)
}
