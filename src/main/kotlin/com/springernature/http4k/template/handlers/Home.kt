package com.springernature.http4k.template.handlers

import com.springernature.elements.EdsCHeaderNew
import com.springernature.elements.ModelFromJsonLoader
import com.springernature.elements.PageViewModel
import com.springernature.http4k.idp.IdpFilters
import com.springernature.http4k.idp.IdpModel
import dev.forkhandles.result4k.get
import dev.forkhandles.result4k.map
import dev.forkhandles.result4k.mapFailure
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status
import org.http4k.core.with
import org.http4k.lens.BiDiBodyLens
import org.http4k.template.ViewModel

class Home(private val modelLoader: ModelLoader, private val viewModelLens: BiDiBodyLens<ViewModel>) {

    @Suppress("UNUSED_PARAMETER")
    fun root(request: Request): Response =
        IdpFilters.sessionResultLens.extract(request).map {
            Response(Status.OK).with(viewModelLens of homePageWithGlobalHeader(it))
        }.mapFailure {
            Response(Status.INTERNAL_SERVER_ERROR).body(it.toString())
        }.get()

    private fun homePageWithGlobalHeader(session: IdpModel.Session): HomePage {
        val model = modelLoader.from("home", "/pages")
        val assets = mutableMapOf(
            "assets" to modelLoader.from("assets", "")
        )
        val layout = modelLoader.from("layout", "/layouts")

        return HomePage(
            listOf(model.toList(), assets.toList(), layout.toList()).flatten().toMap().toMutableMap()
        ).applyGlobalHeader(session)
    }
}


private class HomePage(data: MutableMap<String, Any?>) : PageViewModel(data) {
    var `eds-c-header-new`: EdsCHeaderNew by requiredObj(::EdsCHeaderNew)

    fun applyGlobalHeader(session: IdpModel.Session): HomePage {
        apply {
            `eds-c-header-new` = EdsCHeaderNew(
                ModelFromJsonLoader.from("EdsCHeaderNewWithMinimalNav", "/elements")
            ).addFrom(session.globalHeaderModel!!)
            `eds-c-header-new`.logo.srcSmall = "/assets/img/logo-sn-stacked.svg"
            `eds-c-header-new`.logo.srcLarge = "/assets/img/logo-sn-vertical.svg"
        }
        return this
    }
}


