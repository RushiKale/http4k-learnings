package com.springernature.http4k.template.external

import com.springernature.http4k.template.Services
import com.springernature.http4k.template.TemplateApp.APPLICATION
import com.springernature.http4k.testing.RealService

class GitHubApiIntegrationTest : GitHubApiContract() {

    override val client = RealService(APPLICATION).client(Services.GITHUB_API)

}
