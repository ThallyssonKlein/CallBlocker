package com.tk.callblocker.domain

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.NullAndEmptySource
import org.junit.jupiter.params.provider.ValueSource
import kotlin.time.Duration.Companion.seconds

private const val OUTSIDE_NUMBER = "+5511999999999"

private fun makeMockSettings(isEnabled: Boolean): BlockingSettings = mockk { coEvery { isBlockingEnabled() } returns isEnabled }

private fun makeMockContactsChecker(): ContactsChecker = mockk()

class CallScreenerTest {
    @Test
    fun `should allow the call when blocking is disabled`() =
        runTest {
            val contactsChecker = makeMockContactsChecker()
            val screener = CallScreener(makeMockSettings(isEnabled = false), contactsChecker)

            val decision = screener.decide(OUTSIDE_NUMBER)

            assertEquals(ScreeningDecision.Allow, decision)
            coVerify(exactly = 0) { contactsChecker.lookup(any()) }
        }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = ["   "])
    fun `should allow the call when the number is missing`(number: String?) =
        runTest {
            val contactsChecker = makeMockContactsChecker()
            val screener = CallScreener(makeMockSettings(isEnabled = true), contactsChecker)

            val decision = screener.decide(number)

            assertEquals(ScreeningDecision.Allow, decision)
            coVerify(exactly = 0) { contactsChecker.lookup(any()) }
        }

    @Test
    fun `should allow the call when the number is in the contacts`() =
        runTest {
            val contactsChecker = makeMockContactsChecker()
            coEvery { contactsChecker.lookup(OUTSIDE_NUMBER) } returns ContactLookupResult.InContacts
            val screener = CallScreener(makeMockSettings(isEnabled = true), contactsChecker)

            val decision = screener.decide(OUTSIDE_NUMBER)

            assertEquals(ScreeningDecision.Allow, decision)
        }

    @Test
    fun `should block the call when the number is not in the contacts`() =
        runTest {
            val contactsChecker = makeMockContactsChecker()
            coEvery { contactsChecker.lookup(OUTSIDE_NUMBER) } returns ContactLookupResult.NotInContacts
            val screener = CallScreener(makeMockSettings(isEnabled = true), contactsChecker)

            val decision = screener.decide(OUTSIDE_NUMBER)

            assertEquals(ScreeningDecision.Block(OUTSIDE_NUMBER), decision)
        }

    @Test
    fun `should allow the call when the contacts permission is missing`() =
        runTest {
            val contactsChecker = makeMockContactsChecker()
            coEvery { contactsChecker.lookup(OUTSIDE_NUMBER) } returns ContactLookupResult.PermissionMissing
            val screener = CallScreener(makeMockSettings(isEnabled = true), contactsChecker)

            val decision = screener.decide(OUTSIDE_NUMBER)

            assertEquals(ScreeningDecision.Allow, decision)
        }

    @Test
    fun `should allow the call when the contacts lookup fails`() =
        runTest {
            val contactsChecker = makeMockContactsChecker()
            coEvery { contactsChecker.lookup(OUTSIDE_NUMBER) } throws ContactsLookupException("no cursor")
            val screener = CallScreener(makeMockSettings(isEnabled = true), contactsChecker)

            val decision = screener.decide(OUTSIDE_NUMBER)

            assertEquals(ScreeningDecision.Allow, decision)
        }

    @Test
    fun `should allow the call when the contacts lookup times out`() =
        runTest {
            val contactsChecker = makeMockContactsChecker()
            coEvery { contactsChecker.lookup(OUTSIDE_NUMBER) } coAnswers {
                delay(60.seconds)
                ContactLookupResult.NotInContacts
            }
            val screener = CallScreener(makeMockSettings(isEnabled = true), contactsChecker)

            val decision = screener.decide(OUTSIDE_NUMBER)

            assertEquals(ScreeningDecision.Allow, decision)
        }
}
