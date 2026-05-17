package com.springernature.http4k.template.handlers

import com.natpryce.hamkrest.and
import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.contains
import com.natpryce.hamkrest.containsSubstring
import com.natpryce.hamkrest.startsWith
import com.springernature.http4k.idp.fakes.FakeIdpApiHandler
import com.springernature.http4k.template.TestEnvironment
import org.http4k.core.ContentType
import org.http4k.core.Method
import org.http4k.core.Request
import org.http4k.core.Status
import org.http4k.core.cookie.Cookie
import org.http4k.core.cookie.cookie
import org.http4k.hamkrest.hasContentType
import org.http4k.hamkrest.hasStatus
import org.junit.jupiter.api.Test

class HomeTest {

    private val homePageRequestWithCookie = Request(Method.GET, "/")
        .cookie(Cookie("idp_session", "someSessionCookie"))

    @Test
    fun `the root page should greet the world`() {
        val response = TestEnvironment().app(homePageRequestWithCookie)

        assertThat(
            response, hasStatus(Status.OK)
                    and hasContentType(ContentType.TEXT_HTML)
        )
        val body = response.bodyString().replace("\t", "    ")
        assertThat(
            body,
            startsWith(
                """
                <!DOCTYPE html>
                <html lang="en" class="core-browser">
                """.trimIndent()
            ),
        )
        assertThat(
            body,
            contains(
                """
                <link rel="stylesheet" href="/assets/main-core-(.*)"
                """.trimIndent().toRegex()
            ),
        )
        assertThat(
            body,
            containsSubstring(
                """
                <img src="/assets/img/logo-sn-vertical.svg" alt="Springer Nature">
                """.trimIndent()
            ),
        )
        assertThat(
            body,
            containsSubstring(
                """
                               <main id="main-content">
                               <h1 data-test="page-main-heading">Hello world!</h1>
                               </main>
                           """.trimIndent()
            )
        )
    }

    @Test
    fun `the root page should have the global header`() {
        val idpApiHandler = FakeIdpApiHandler(
            userInfoV4Body = FakeIdpApiHandler.notLoggedInUserInfoResponseBody,
            globalHeaderModelBody = FakeIdpApiHandler.notLoggedInGlobalHeaderModelResponseBody,
        )
        val response = TestEnvironment(idpApiHandler).app(homePageRequestWithCookie)

        val body = response.bodyString().replace("\t", "    ")
        assertThat(
            body, containsSubstring(
                """yourResearchUrl""".trimIndent()
            )
        )
    }

}
