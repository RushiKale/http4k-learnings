package com.springernature.http4k.template.external

import com.springernature.http4k.template.Services
import com.springernature.http4k.template.TemplateApp.APPLICATION
import com.springernature.http4k.testing.RealService
import org.http4k.core.HttpHandler

class ContentHubApiIntegrationTest : ContentHubApiContract() {

    override val client: HttpHandler = RealService(APPLICATION).client(Services.CONTENTHUB_API)

}