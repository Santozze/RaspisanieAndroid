package ru.sanya.raspisanie.shared

import kotlin.test.Test
import kotlin.test.assertTrue

class NativeScaffoldTest {
    @Test
    fun nativeScaffoldModuleIsPresent() {
        assertTrue(App::class.simpleName == "App")
    }
}
