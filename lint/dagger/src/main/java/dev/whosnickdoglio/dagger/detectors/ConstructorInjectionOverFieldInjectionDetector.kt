// Copyright (C) 2026 Nicholas Doglio
// SPDX-License-Identifier: MIT
package dev.whosnickdoglio.dagger.detectors

import com.android.tools.lint.client.api.UElementHandler
import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Incident
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import com.android.tools.lint.detector.api.StringOption
import com.android.tools.lint.detector.api.TextFormat
import com.intellij.psi.PsiField
import dev.whosnickdoglio.lint.annotations.Priority
import dev.whosnickdoglio.lint.annotations.dagger.INJECT
import org.jetbrains.uast.UAnnotation
import org.jetbrains.uast.UElement
import org.jetbrains.uast.UField

/**
 * A [Detector] that checks to ensure when possible constructor injection is used over field
 * injection.
 */
internal class ConstructorInjectionOverFieldInjectionDetector : Detector(), SourceCodeScanner {
    override fun getApplicableUastTypes(): List<Class<out UElement>> =
        listOf(UAnnotation::class.java)

    override fun createUastHandler(context: JavaContext): UElementHandler {
        return object : UElementHandler() {
            override fun visitAnnotation(node: UAnnotation) {
                if (node.qualifiedName == INJECT) {
                    val annotatedElement = node.uastParent as? UField ?: return
                    //                        val fullAllowList: List<String> =
                    //                            if (context.mainProject.minSdk >= MIN_SDK) {
                    //
                    // allowList.defaultValue?.split(",").orEmpty()
                    //                            } else {
                    //
                    // allowList.defaultValue?.split(",").orEmpty() + androidComponents
                    //                            }

                    val containingClass =
                        (annotatedElement.javaPsi as? PsiField)?.containingClass ?: return
                    val isAllowedFieldInjection = androidComponents.any { className ->
                        context.evaluator.extendsClass(
                            cls = containingClass,
                            className = className,
                            strict = true,
                        )
                    }

                    //                        minSdkLessThan(28)
                    if (!isAllowedFieldInjection) {
                        context.report(
                            Incident(
                                issue = ISSUE,
                                scope = annotatedElement,
                                location = context.getLocation(annotatedElement),
                                message = ISSUE.getExplanation(TextFormat.TEXT),
                            ),
                        )
                    }
                }
            }
        }
    }

    companion object {
        //        private const val MIN_SDK = 28

        // TODO make this configurable
        @Suppress("UnusedPrivateProperty")
        private val allowList =
            StringOption(
                name = "allowList",
                description =
                    "Classes that are allowed to use field injection instead of constructor injection.",
                explanation = "",
            )

        //
        private val androidComponents =
            setOf(
                // https://developer.android.com/reference/android/app/AppComponentFactory
                "android.app.Activity",
                "android.app.Fragment",
                "android.app.Application",
                "android.app.Service",
                "android.content.BroadcastReceiver",
                "android.content.ContentProvider",
                // https://developer.android.com/reference/androidx/fragment/app/FragmentFactory
                "androidx.fragment.app.Fragment",
            )

        private val implementation =
            Implementation(
                ConstructorInjectionOverFieldInjectionDetector::class.java,
                Scope.JAVA_FILE_SCOPE,
            )

        internal val ISSUE =
            Issue.create(
                id = "ConstructorOverField",
                briefDescription = "Class is using field injection over constructor injection",
                explanation =
                    """
                    Constructor injection should be favored over field injection for classes that support it.

                    See https://whosnickdoglio.dev/dagger-rules/rules/#prefer-constructor-injection-over-field-injection for more information.
                """,
                category = Category.CORRECTNESS,
                priority = Priority.WARNING,
                severity = Severity.WARNING,
                implementation = implementation,
            )
    }
}
