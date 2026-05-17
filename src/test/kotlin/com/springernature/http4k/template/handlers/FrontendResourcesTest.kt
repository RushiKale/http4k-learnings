package com.springernature.http4k.template.handlers

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.endsWith
import com.natpryce.hamkrest.equalTo
import com.natpryce.hamkrest.isEmpty
import com.natpryce.hamkrest.present
import org.http4k.config.Environment
import org.http4k.template.ViewModel
import org.junit.jupiter.api.Nested
import java.io.File
import java.nio.file.Paths
import kotlin.test.Test

class FrontendResourcesTest {

    @Nested
    inner class WithHotReload {
        private val environment =
            Environment.from(
                "HOT_RELOAD_ROOT_DIRECTORY" to Paths.get("./src/test/resources/hot-reload-handlebars").toAbsolutePath().toString()
            )

        private val frontendResources = FrontendResources(environment)

        @Test
        fun `makes templates in nested hierarchy available with just the file name`() {
            val renderedTemplate = frontendResources.templateRenderer(TestIndex())
            val expectedTemplate =
                """
                BEGIN HOT RELOAD
                Test Header from Hot Reload
                END
                """.trimIndent()
            assertThat(renderedTemplate, equalTo(expectedTemplate))
        }

        @Test
        fun `includes a helper function to include assets with their generated names`() {
            val renderedTemplate =
                frontendResources.templateRenderer(
                    TestIndexWithAssetsHelper(
                        mutableMapOf(
                            "assets" to
                                    mapOf(
                                        "test-main-core" to mapOf(
                                            "css" to "bli-bla-blub-12345.css"
                                        )
                                    )
                        )
                    )
                )
            val expectedTemplate =
                """
                BEGIN HOT RELOAD
                        FILE=bli-bla-blub-12345.css
                END
                """.trimIndent()
            assertThat(renderedTemplate, equalTo(expectedTemplate))
        }

        @Test
        fun `creates an assets loader that looks them up in the file system`() {
            val result = frontendResources.assetsResourceLoader.load("test-asset.css")

            assertThat(
                result?.toString(),
                present(
                    endsWith("/src/test/resources/hot-reload-handlebars/src/main/frontend/generated/assets/test-asset.css"),
                ),
            )
        }

        @Test
        fun `creates an context data loader that looks them up view model context data`() {
            val result = frontendResources.contextDataResourceLoader.load("test-context.json")

            assertThat(
                result?.toString(),
                present(
                    endsWith("/src/test/resources/hot-reload-handlebars/src/main/frontend/handlebars/context-data/test-context.json"),
                ),
            )
        }
    }


    @Nested
    inner class WithClasspath {
        private val environment = Environment.EMPTY
        private val frontendResources = FrontendResources(environment)

        @Test
        fun `includes a helper function to include assets with their generated names`() {
            val renderedTemplate =
                frontendResources.templateRenderer(
                    TestIndexWithAssetsHelper(
                        mutableMapOf(
                            "assets" to
                                    mapOf(
                                        "test-main-core" to mapOf(
                                            "css" to "bli-bla-blub-12345.css"
                                        )
                                    )
                        )
                    )
                )
            val expectedTemplate =
                """
                BEGIN CLASSPATH
                        FILE=bli-bla-blub-12345.css
                END
                """.trimIndent()
            assertThat(renderedTemplate, equalTo(expectedTemplate))
        }

        @Test
        fun `creates an assets loader that looks them up in the file system`() {
            val result = frontendResources.assetsResourceLoader.load("test-asset.css")

            assertThat(
                result?.toString(),
                present(
                    endsWith("/assets/test-asset.css"),
                ),
            )
        }

        @Test
        fun `creates an context data loader that looks them up view model context data`() {
            val result = frontendResources.contextDataResourceLoader.load("test-context.json")

            assertThat(
                result?.toString(),
                present(
                    endsWith("/context-data/test-context.json"),
                ),
            )
        }

        @Test
        fun `can load list of directories from classpath within JAR files`() {
            val dirs = FrontendResources.listOfAllDirectoriesFromClassPath("org/http4k")
            assertThat(dirs, !isEmpty)
        }

        @Test
        fun `can load list of directories from classpath within build directories`() {
            val dirs = FrontendResources.listOfAllDirectoriesFromClassPath("com/springernature/http4k/template/handlers")
            assertThat(dirs, !isEmpty)
        }
    }

    open class TestView(private val name: String, data: MutableMap<String, Any> = mutableMapOf()) : ViewModel, MutableMap<String, Any> by data {
        override fun template(): String = name
    }


    class TestIndex : TestView("pages/test-index")
    class TestIndexWithAssetsHelper(data: MutableMap<String, Any>) : TestView("pages/test-index-with-assets-helper", data)
}