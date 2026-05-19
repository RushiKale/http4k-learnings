package com.springernature.http4k.template.menu

import com.springernature.elements.PageViewModel
import com.springernature.http4k.template.handlers.ModelLoader
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.with
import org.http4k.lens.BiDiBodyLens
import org.http4k.template.ViewModel

class MenuPageHandler(
    private val modelLoader: ModelLoader,
    private val viewModelLens: BiDiBodyLens<ViewModel>,
    private val menuStore: MenuStore
) {
    @Suppress("UNUSED_PARAMETER")
    fun showMenu(request: Request): Response {
        val pageModel = modelLoader.from("cafe-menu", "/pages")
        val assets = mutableMapOf("assets" to modelLoader.from("assets", ""))
        val layout = modelLoader.from("layout", "/layouts")
        val menu = mutableMapOf("menuItems" to menuStore.list())

        val data = listOf(pageModel.toList(), assets.toList(), layout.toList(), menu.toList())
            .flatten()
            .toMap()
            .toMutableMap()

        return Response(Status.OK).with(viewModelLens of MenuPage(data))
    }
}

private class MenuPage(data: MutableMap<String, Any?>) : PageViewModel(data)

