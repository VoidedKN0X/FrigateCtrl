package com.vknxworks.frigatectrl.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class FacesTest {
    @Test fun libraryListsPeopleByNameAndAttemptsNewestFirst() {
        val lib = Faces.library(
            mapOf(
                "bob" to listOf("b.webp", "a.webp", "notes.txt"),
                "Alice" to listOf("alice_1718000000.5.webp"),
                "train" to listOf(
                    "1718000000.123456-abc123-1718000010.5-alice-0.92.webp",
                    "1718000100.654321-def456-1718000110.25-unknown-0.0.webp",
                    "odd-name.webp",
                ),
                "../etc" to listOf("x.webp"),
            ),
        )
        assertEquals(listOf("Alice", "bob"), lib.people.map { it.name })
        assertEquals(listOf("a.webp", "b.webp"), lib.people[1].images)
        assertEquals(3, lib.attempts.size)
        val newest = lib.attempts[0]
        assertEquals("1718000100.654321-def456", newest.eventId)
        assertNull(newest.guess)
        assertEquals(0.0, newest.score!!, 0.0)
        val recognised = lib.attempts[1]
        assertEquals("alice", recognised.guess)
        assertEquals(0.92, recognised.score!!, 1e-9)
        assertEquals(1718000010.5, recognised.time!!, 1e-9)
        // A file in another form is still listed, last, without details.
        assertEquals(FaceAttempt("odd-name.webp", null, null, null, null), lib.attempts[2])
        assertFalse(lib.isEmpty)
        assertTrue(Faces.library(emptyMap()).isEmpty)
    }

    @Test fun aGuessedNameWithDashesIsReadWhole() {
        val a = Faces.attempt("1718000000.123456-abc123-1718000010.5-anne-marie-0.71.webp")
        assertEquals("anne-marie", a.guess)
        assertEquals(0.71, a.score!!, 1e-9)
    }

    @Test fun namesAndFilesThatCouldLeaveTheFolderAreRefused() {
        for (bad in listOf("", " ", "train", "..", ".", "a/b", "a\\b", "x?y", "x#y", "50%", " alice", "alice ", "a\nb", "x".repeat(65))) {
            assertFalse(bad, Faces.nameOk(bad))
            try {
                Faces.renamePath(bad)
                fail("$bad was put in a path")
            } catch (_: IllegalArgumentException) {
            }
        }
        for (good in listOf("alice", "Anne-Marie", "José", "mr smith", "o'neil")) assertTrue(good, Faces.nameOk(good))
        for (bad in listOf("", "a.txt", "../a.webp", "a/b.webp", ".webp", ".hidden.webp", "a?.webp", "a\\b.jpg")) assertFalse(bad, Faces.fileOk(bad))
        assertNull(Faces.imagePath("alice", "../../config.yml"))
        assertNull(Faces.imagePath("../alice", "a.webp"))
    }

    @Test fun requestPaths() {
        assertEquals("/clips/faces/mr%20smith/a%20b.webp", Faces.imagePath("mr smith", "a b.webp"))
        assertEquals("/clips/faces/train/x-1.webp", Faces.imagePath("train", "x-1.webp"))
        assertEquals("/api/faces/Jos%C3%A9/create", Faces.createPath("José"))
        assertEquals("/api/faces/alice/rename", Faces.renamePath("alice"))
        assertEquals("/api/faces/alice/delete", Faces.deletePath("alice"))
        assertEquals("/api/faces/train/delete", Faces.deletePath("train"))
        assertEquals("/api/faces/train/alice/classify", Faces.classifyPath("alice"))
    }

    @Test fun exploreAsksForAPersonOrAPlate() {
        val now = 1_700_000_000.0
        val plain = ExploreRequests.list(ExploreFilter(), now)
        assertFalse(plain.contains("sub_labels") || plain.contains("recognized_license_plate"))
        val person = ExploreRequests.list(ExploreFilter(subLabel = "mr smith"), now)
        assertTrue(person, person.contains("&sub_labels=mr%20smith"))
        val plate = ExploreRequests.list(ExploreFilter(plate = "1-ABC-123"), now)
        assertTrue(plate, plate.contains("&recognized_license_plate=1-ABC-123"))
        // A comma would be read as two values by the server: such a value is not sent.
        assertFalse(ExploreRequests.list(ExploreFilter(plate = "A,B"), now).contains("recognized_license_plate"))
    }
}
