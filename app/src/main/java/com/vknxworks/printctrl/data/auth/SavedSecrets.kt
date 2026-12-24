package com.vknxworks.printctrl.data.auth

import com.vknxworks.printctrl.data.lock.LockVault

/**
 * The saved API key and passwords: encrypted with a key held in the Android Keystore ([KeystoreCrypto]), and with the
 * app lock sealing them also with the lock's vault key, so they can't be read while PrintCtrl is locked.
 */
object SavedSecrets {
    /** The app lock's vault (set by AppContainer). */
    @Volatile
    var vault: LockVault? = null

    /** Whether newly saved secrets are sealed with the app lock (set by AppContainer). */
    @Volatile
    var sealing: () -> Boolean = { false }

    val texts = SavedTexts(
        KeystoreCrypto,
        object : Sealer {
            override val isOpen get() = vault?.isOpen == true
            override fun isSealed(plain: String) = LockVault.isSealed(plain)
            override fun seal(plain: String) = vault?.seal(plain)
            override fun open(sealed: String) = vault?.open(sealed)
        },
    )

    /** The text to save for [plain]. Throws when it can't be encrypted, or sealed when it should be: never a weaker copy. */
    fun encrypt(plain: String): String? = texts.write(plain, sealing())

    /** Whether [encoded] is, or could be, sealed with the app lock: one that can't be read now counts too. */
    fun maybeSealed(encoded: String): Boolean = (KeystoreCrypto.decrypt(encoded) as? Secret.Text)?.let { LockVault.isSealed(it.value) } != false
}
