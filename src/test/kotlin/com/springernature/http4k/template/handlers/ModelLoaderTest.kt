package com.springernature.http4k.template.handlers

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.isEmpty
import org.http4k.routing.ResourceLoader
import kotlin.test.Test

class ModelLoaderTest {

    @Test
    fun `loads a model from the root path`() {
        val loader = ModelLoader(ResourceLoader.Classpath())
        val result = loader.from("test-context", "context-data")
        assertThat(result.entries, !isEmpty)
    }

    @Test
    fun `loads a model from a sub-path path`() {
        val loader = ModelLoader(ResourceLoader.Classpath("context-data"))
        val result = loader.from("test-context", "")
        assertThat(result.entries, !isEmpty)
    }

    @Test
    fun `loads a model from the root path using a resource loader from a directory`() {
        val loader = ModelLoader(ResourceLoader.Directory("src/test/resources"))
        val result = loader.from("test-context", "/context-data")
        assertThat(result.entries, !isEmpty)
    }
}