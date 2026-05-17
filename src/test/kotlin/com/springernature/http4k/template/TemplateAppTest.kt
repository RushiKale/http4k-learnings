package com.springernature.http4k.template

import com.natpryce.hamkrest.and
import com.natpryce.hamkrest.assertion.assertThat
import org.http4k.core.ContentType
import org.http4k.core.Method
import org.http4k.core.Request
import org.http4k.core.Request.Companion.invoke
import org.http4k.core.Status
import org.http4k.hamkrest.hasContentType
import org.http4k.hamkrest.hasStatus
import org.junit.jupiter.api.Test

class TemplateAppTest {
    private val env = TestEnvironment()

    @Test
    fun `hosts a manifest json`() {
        val response = env.app(Request(Method.GET, "/assets/manifest.json"))

        assertThat(
            response,
            hasStatus(Status.OK)
                    and hasContentType(ContentType.APPLICATION_JSON.copy(directives = emptyList()))
        )
    }
}