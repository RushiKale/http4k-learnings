package com.springernature.http4k.template

import com.springernature.http4k.Stack
import com.springernature.http4k.config.StackSettings
import com.springernature.http4k.template.TemplateApp.APPLICATION
import com.springernature.http4k.http.JettyServer
import com.springernature.http4k.idp.IdpFilters.idpHttpHandler
import net.logstash.logback.argument.StructuredArguments.keyValue
import org.http4k.config.Environment
import org.http4k.core.HttpHandler
import org.http4k.server.asServer
import org.slf4j.LoggerFactory

object TemplateAppStack {
    operator fun invoke(environment: Environment): HttpHandler {
        return Stack(APPLICATION, environment).let {
            it.server(
                TemplateApp(
                    it.httpClient(Services.CONTENTHUB_API),
                    it.httpClient(Services.GITHUB_API),
                    it.idpHttpHandler(),
                    environment
                )
            )
        }
    }
}

private val LOG = LoggerFactory.getLogger("com.springernature.http4k.template.main")

fun main() {
    try {
        val environment = Environment.ENV.overrides(Settings.defaults)
        TemplateAppStack(environment)
            .asServer(JettyServer(port = environment[StackSettings.PORT].value))
            .start()
            .block()
    } catch (e: Throwable) {
        LOG.error("Error starting the application; {}", keyValue("error", e.message), e)
        throw e
    }
}
