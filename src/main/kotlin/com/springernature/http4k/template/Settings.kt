package com.springernature.http4k.template

import com.springernature.http4k.config.StackSettings.PORT
import com.springernature.http4k.idp.IdpSettings
import org.http4k.config.Environment
import org.http4k.config.EnvironmentKey
import org.http4k.config.Port
import org.http4k.core.Uri
import org.http4k.lens.boolean
import org.http4k.lens.int

object Settings {
    private val DEFAULT_PORT = Port(8000)

    val defaults = Environment.defaults(
        PORT of DEFAULT_PORT,
        IdpSettings.IDP_URL of Uri.of("https://staging-idp.springernature.com"),
        IdpSettings.IDP_CLIENT_ID of "example",
        IdpSettings.IDP_CLIENT_SECRET of "!example!",
    )
    val RUN_WITH_FAKES = EnvironmentKey.boolean().defaulted("RUN_WITH_FAKES", true)
    val AMOUNT_OF_CAKES = EnvironmentKey.int().defaulted("AMOUNT_OF_CAKES", 2)

}
