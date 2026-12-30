package com.vknxworks.frigatectrl.data

import com.vknxworks.frigatectrl.data.lock.LockVault
import com.vknxworks.frigatectrl.data.lock.PretendPhone
import com.vknxworks.frigatectrl.data.lock.PretendPhone.Companion.PIN
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** The saved sign-in when the app locks right before or while its lock is turned off, with the real lock. */
class LockOffKeepsSignInTest {
    private val phone = PretendPhone()
    private val vault = phone.lock()
    private var atDecrypt = {}
    private val texts = SavedTexts(object : SecretBox {
        override fun encrypt(plain: String) = "box:$plain"
        override fun decrypt(encoded: String) = Secret.Text(encoded.removePrefix("box:")).also { atDecrypt() }
        override fun isOld(encoded: String) = false
        override fun pause() = Unit
    }, object : Sealer {
        override val isOn get() = vault.enabled
        override val isOpen get() = vault.isOpen
        override fun isSealed(plain: String) = LockVault.isSealed(plain)
        override fun seal(plain: String) = vault.seal(plain)
        override fun open(sealed: String) = vault.open(sealed)
    })
    private var saved: String? = null

    @After fun stop() = phone.stop()

    private fun turnOff() = vault.turnOff(sealAgain = { saved = texts.again(saved, true) }) { saved = texts.again(saved, false) }

    private fun signedIn() {
        vault.unlockWithPin(PIN)
        saved = texts.write("cookie", seal = true)
        assertTrue(LockVault.isSealed(saved!!.removePrefix("box:")))
    }

    private fun stillOnAndThere(before: String?) {
        assertTrue(vault.enabled)
        assertEquals(before, saved)
        assertEquals(Secret.Locked, texts.read(saved))
        assertEquals(LockVault.PinResult.Ok, vault.unlockWithPin(PIN))
        assertEquals(Secret.Text("cookie"), texts.read(saved))
    }

    @Test fun lockedRightBefore() {
        signedIn()
        val before = saved
        vault.close()
        assertThrows(Exception::class.java) { turnOff() }
        stillOnAndThere(before)
    }

    @Test fun lockedWhileTheSignInIsRead() {
        signedIn()
        val before = saved
        atDecrypt = { atDecrypt = {}; vault.close() }
        assertThrows(Exception::class.java) { turnOff() }
        stillOnAndThere(before)
    }

    @Test fun openAllTheTimeItGoesOff() {
        signedIn()
        turnOff()
        assertFalse(vault.enabled)
        assertEquals("box:cookie", saved)
    }
}
