package com.springernature.http4k.template.menu

import org.http4k.core.Body
import org.http4k.core.ContentType
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.with
import org.http4k.format.Jackson.auto
import org.http4k.lens.Header

class MenuApiHandler(private val menuStore: MenuStore) {

    @Suppress("UNUSED_PARAMETER")
    fun list(request: Request): Response =
        Response(Status.OK)
            .with(Header.CONTENT_TYPE of ContentType.APPLICATION_JSON)
            .with(MENU_ITEMS_BODY of menuStore.list())

    companion object {
        private val MENU_ITEMS_BODY = Body.auto<List<MenuItem>>().toLens()
    }
}

