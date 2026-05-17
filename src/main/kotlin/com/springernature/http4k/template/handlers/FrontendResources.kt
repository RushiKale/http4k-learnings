package com.springernature.http4k.template.handlers

import com.github.jknack.handlebars.io.ClassPathTemplateLoader
import com.github.jknack.handlebars.io.FileTemplateLoader
import com.github.jknack.handlebars.io.TemplateLoader
import com.springernature.http4k.config.ApplicationEnvironment
import com.springernature.http4k.config.StackSettings
import net.logstash.logback.argument.StructuredArguments.keyValue
import org.http4k.config.Environment
import org.http4k.config.EnvironmentKey
import org.http4k.format.Jackson
import org.http4k.lens.string
import org.http4k.routing.ResourceLoader
import org.http4k.template.HandlebarsTemplates
import org.http4k.template.TemplateRenderer
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.File
import java.io.InputStreamReader
import java.net.URL
import java.util.jar.JarFile

data class FrontendResources(
    val templateRenderer: TemplateRenderer,
    val assetsResourceLoader: ResourceLoader,
    val contextDataResourceLoader: ResourceLoader
) {

    companion object {
        val HOT_RELOAD_ROOT_DIRECTORY =
            EnvironmentKey
                .string()
                .optional(
                    "HOT_RELOAD_ROOT_DIRECTORY",
                    "Usually an absolute path to the root directory of the subproject.",
                )

        private val LOG: Logger = LoggerFactory.getLogger(FrontendResources::class.java)

        operator fun invoke(environment: Environment): FrontendResources {
            val helpers = listOf("helpers/helpers.js")
            return if (environment.useHotReload()) {
                val hotReloadRootPath = environment[HOT_RELOAD_ROOT_DIRECTORY]
                val resourcesDir = "src/main/frontend"
                val resourcesRoot = "$hotReloadRootPath/$resourcesDir/generated"
                val templatesRoot = "$hotReloadRootPath/$resourcesDir/handlebars"

                val flatTemplateDirectories =
                    File(templatesRoot)
                        .allDirectories()
                        .map { it.normalize().absoluteFile.toString() }
                val flatTemplateDirectoryLoaders = flatTemplateDirectories.map { FileTemplateLoader(File(it)) }

                LOG.info(
                    "Using hot-reload: {}, {}, {}",
                    keyValue("flatTemplateDirectories", flatTemplateDirectories),
                    keyValue("resourcesRoot", resourcesRoot),
                    keyValue("templatesRoot", templatesRoot)
                )

                FrontendResources(
                    templateRenderer = handlebars(flatTemplateDirectoryLoaders, helpers).HotReload(templatesRoot),
                    assetsResourceLoader = ResourceLoader.Directory(baseDir = "$resourcesRoot/assets"),
                    contextDataResourceLoader =
                        CompositeResourceLoader(
                            listOf(
                                ResourceLoader.Directory(baseDir = "$resourcesRoot/context-data"),
                                ResourceLoader.Directory(baseDir = "$templatesRoot/context-data"),
                            )
                        ),
                )
            } else {
                val templateDir = "templates" // The templates directory inside the "handlebars" source set directory
                val flatTemplateDirectories = listOfAllDirectoriesFromClassPath(templateDir)
                val flatTemplateDirectoryLoaders = flatTemplateDirectories.map { ClassPathTemplateLoader(it) }
                LOG.info(
                    "Using classpath: {}",
                    keyValue("flatTemplateDirectories", flatTemplateDirectories),
                )
                FrontendResources(
                    templateRenderer = handlebars(flatTemplateDirectoryLoaders, helpers).CachingClasspath(templateDir),
                    assetsResourceLoader = ResourceLoader.Classpath("assets"),
                    contextDataResourceLoader = ResourceLoader.Classpath("context-data"),
                )
            }
        }

        fun listOfAllDirectoriesFromClassPath(rootDir: String): List<String> =
            FrontendResources::class.java.classLoader.getResources(rootDir).toList().map { rootTemplateDir ->
                LOG.info("Using root directory; {}", keyValue("rootTemplateDirURL", rootTemplateDir), keyValue("rootTemplateDirURI", rootTemplateDir.toURI()))
                if (rootTemplateDir.protocol == "jar") {
                    // Find resources in the JAR files
                    val jar =
                        JarFile(
                            rootTemplateDir
                                .toURI()
                                .toString()
                                .replaceAfterLast("!", "")
                                .removeSuffix("!")
                                .replace("jar:file:", "")
                        )
                    val rootInJar =
                        rootTemplateDir
                            .toURI()
                            .toString()
                            .replaceBeforeLast("!", "")
                            .removePrefix("!/") + "/"
                    jar.entries()
                        .asSequence()
                        .filter { it.isDirectory }
                        .map { it.name }
                        .toList()
                        .filter { it.startsWith(rootInJar) }
                        .map { "/$it" }
                } else {
                    // Unit tests use this as our template directory is not in a JAR, only after the distribution is build
                    File(rootTemplateDir.toURI())
                        .allDirectories()
                        .map { subTemplateDir ->
                            val relativeSubTemplateDir =
                                subTemplateDir
                                    .toURI()
                                    .toString()
                                    .removePrefix(rootTemplateDir.toString())
                            "/$rootDir/${relativeSubTemplateDir.removePrefix("/")}"
                        }
                }
            }.flatten().distinct()

        private fun handlebars(templates: List<TemplateLoader>, helpers: List<String>) = HandlebarsTemplates { handlebars ->
            handlebars
                .with(*(arrayOf(handlebars.loader) + templates))
                .also {
                    helpers.forEach { helper ->
                        handlebars.registerHelpers(helper, loadJsHelper(helper))
                    }
                }
        }

        private fun loadJsHelper(filename: String) =
            FrontendResources::class.java.getResource("/$filename")?.readText()?.lines()?.filter {
                !it.contains("require(") && !it.contains("module.exports")
            }?.joinToString("\n")

        private fun File.allDirectories() =
            this.walk()
                .filter { it.isDirectory }
                .toList()
    }
}

private class CompositeResourceLoader(private val delegates: Iterable<ResourceLoader>) : ResourceLoader {
    override fun load(path: String): URL? = delegates.firstNotNullOfOrNull { it.load(path) }
}

private fun Environment.useHotReload(): Boolean = this[StackSettings.APP_ENV] == ApplicationEnvironment.LOCAL && this[FrontendResources.HOT_RELOAD_ROOT_DIRECTORY] != null

class ModelLoader(private val resourceLoader: ResourceLoader) {
    fun from(modelName: String, pathToModels: String): MutableMap<String, Any?> {
        val cleanedPath= pathToModels.removePrefix("/").removeSuffix("/")
        val path = if (cleanedPath.isEmpty()) "" else "$cleanedPath/"
        val model = modelName.removePrefix("/").removeSuffix("/")
        val fileToLoad = "$path$model.json"
        return (resourceLoader.load(fileToLoad) ?: error("Model not found modelName='$modelName', pathToModels='$pathToModels', fileToLoad='$fileToLoad'"))
            .openStream()
            .use { stream ->
                InputStreamReader(
                    stream,
                    Charsets.UTF_8
                ).use { it.readText() }
            }
            .toMutableMap()
    }


    private fun String.toMutableMap(): MutableMap<String, Any?> = Jackson.convert(Jackson.parse(this))
}
