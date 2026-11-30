package com.jurisgames.tasks.desktop

import java.io.File
import org.junit.Test

class LinkWordsTest {
    /** APP-RULES 275 (Cada U-K9 sweep): one name for each link action everywhere, the core's message included. */
    @Test
    fun linkActionsHaveOneNameEach() {
        val ui = File("../shared/src/com/jurisgames/tasks/ui").listFiles()!!.filter { it.extension == "kt" && it.name != "Strings.kt" }.joinToString("\n") { it.readText() }
        // pinned: APP-RULES 275 wording
        for (old in listOf("Link to my other device", "Link another device", "Link to my own other", "Link this device", "Link to it")) check(old !in ui) { "old link wording left: $old" }
        check("Link to my other device" !in File("../../crates/kt-ffi/src/lib.rs").readText()) { "the core's not-an-invite message names Enter a link code" }
    }
}
