package com.springernature.http4k.template

import com.springernature.http4k.idp.IdpFilters
import com.springernature.http4k.idp.fakes.IdpFakes
import com.springernature.http4k.service.Service
import com.springernature.http4k.service.ServiceName
import com.springernature.http4k.template.Settings.RUN_WITH_FAKES
import com.springernature.http4k.template.external.ContentHubApi
import com.springernature.http4k.template.external.GitHubApi
import com.springernature.http4k.template.handlers.FrontendResources
import com.springernature.http4k.template.handlers.Home
import com.springernature.http4k.template.handlers.ModelLoader
import com.springernature.http4k.template.handlers.Repositories
import com.springernature.http4k.template.handlers.Subjects
import com.springernature.http4k.template.menu.MenuApiHandler
import com.springernature.http4k.template.menu.MenuPageHandler
import com.springernature.http4k.template.menu.MenuStore
import org.http4k.config.Environment
import org.http4k.core.Body
import org.http4k.core.ContentType
import org.http4k.core.Filter
import org.http4k.core.HttpHandler
import org.http4k.core.Method
import org.http4k.core.then
import org.http4k.format.Jackson
import org.http4k.routing.RoutingHttpHandler
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.routing.static
import org.http4k.template.viewModel
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object TemplateApp {

    private val LOG: Logger = LoggerFactory.getLogger(TemplateApp::class.java)

    val APPLICATION = Service(
        ServiceName("http4k-sn-template"),
        dependencies = listOf(Services.CONTENTHUB_API.serviceName)
    )

    operator fun invoke(
        contentHubApiHttpClient: HttpHandler,
        gitHubApiHttpClient: HttpHandler,
        idpApiHandler: HttpHandler,
        environment: Environment
    ): RoutingHttpHandler {
        LOG.info("Starting application with ${environment[Settings.AMOUNT_OF_CAKES]} cakes")

        val frontendResources = FrontendResources(environment)

        val contentHubApi = ContentHubApi(contentHubApiHttpClient, Jackson)
        val gitHubApi = GitHubApi(gitHubApiHttpClient, Jackson)
        val templateViewModelLens = Body.viewModel(frontendResources.templateRenderer, ContentType.TEXT_HTML).toLens()
        val modelLoader = ModelLoader(frontendResources.contextDataResourceLoader)
        val menuStore = MenuStore()
        val menuApiHandler = MenuApiHandler(menuStore)
        val menuPageHandler = MenuPageHandler(modelLoader, templateViewModelLens, menuStore)
        val home = Home(modelLoader, templateViewModelLens)
        val subjects = Subjects(contentHubApi)
        val repositories = Repositories(gitHubApi)
        val idpFilters = idpFilters(idpApiHandler, environment)

        return routes(
            "/" bind idpFilters.then(home::root),
            "/cafe/menu" bind Method.GET to menuPageHandler::showMenu,
            "/api/menu" bind Method.GET to menuApiHandler::list,
            "/assets" bind Method.GET to static(frontendResources.assetsResourceLoader),
            "/subjects/labels" bind Method.GET to subjects::preferredLabels
        )
    }

    private fun idpFilters(
        idpApiHandler: HttpHandler,
        environment: Environment
    ): Filter =
        if (environment[RUN_WITH_FAKES])
            IdpFakes.sessionRequiredWithGlobalHeaderModelFilter(environment)
        else
            IdpFilters.sessionRequiredWithGlobalHeaderModelFilter(idpApiHandler, environment)
}
