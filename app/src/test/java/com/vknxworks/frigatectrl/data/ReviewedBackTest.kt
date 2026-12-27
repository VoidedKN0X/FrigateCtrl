package com.vknxworks.frigatectrl.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewedBackTest {
    private fun item(id: String, reviewed: Boolean) = ReviewItem(id, "front_door", 1.0, 2.0, "alert", emptyList(), null, reviewed)
    private fun List<ReviewItem>.seen() = filter { it.reviewed }.joinToString("") { it.id }

    @Test fun onlyTheRefusedItemsGoBack() {
        val now = listOf(item("a", true), item("b", true), item("c", true))
        assertEquals("c", ReviewedBack.undo(now, listOf(item("a", false), item("b", false)), true).seen())
    }

    @Test fun anItemThatWasReviewedBeforeStaysReviewed() {
        assertEquals("a", ReviewedBack.undo(listOf(item("a", true), item("b", true)), listOf(item("a", true), item("b", false)), true).seen())
    }

    @Test fun anItemChangedAgainMeanwhileIsLeftAlone() {
        assertEquals("a", ReviewedBack.undo(listOf(item("a", true)), listOf(item("a", true)), false).seen())
        assertEquals("a", ReviewedBack.asServer(listOf(item("a", true)), listOf(item("a", false)), listOf(item("a", false))).seen())
    }

    @Test fun afterAPartRefusedTheListIsWhatTheServerHas() {
        val before = listOf(item("a", true), item("b", true))
        val undone = ReviewedBack.undo(listOf(item("a", false), item("b", false), item("c", false)), before, false)
        assertEquals("ab", undone.seen())
        assertEquals("b", ReviewedBack.asServer(undone, before, listOf(item("a", false), item("b", true), item("c", true))).seen())
    }

    @Test fun anItemTheServerDoesNotNameStaysAsItWas() {
        assertEquals("a", ReviewedBack.asServer(listOf(item("a", true)), listOf(item("a", true)), emptyList()).seen())
    }
}
