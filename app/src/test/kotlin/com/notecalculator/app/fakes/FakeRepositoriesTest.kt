package com.notecalculator.app.fakes

import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.ThemeMode
import com.notecalculator.app.domain.validation.InputLimits
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeRepositoriesTest {
    @Test
    fun fakeHistoryRepositoryStartsEmptyAndHandlesMissingIds() = runTest {
        val repo = FakeHistoryRepository()
        assertTrue(repo.observeSessions().first().isEmpty())
        assertNull(repo.getSessionById(99L))
        repo.deleteSession(99L)
        assertTrue(repo.observeSessions().first().isEmpty())
    }

    @Test
    fun fakeHistoryRepositorySavesOrdersBreaksTiesUpdatesAndDeletes() = runTest {
        val repo = FakeHistoryRepository(listOf(session(id = 10L, title = "Seed", createdAt = 100L)))
        val firstSameTime = repo.saveSession(session(title = "First", createdAt = 200L))
        val secondSameTime = repo.saveSession(session(title = "Second", createdAt = 200L))
        assertEquals(11L, firstSameTime)
        assertEquals(12L, secondSameTime)
        assertEquals(
            listOf(secondSameTime, firstSameTime, 10L),
            repo.observeSessions().first().map(CashSession::id)
        )

        repo.saveSession(session(id = 50L, title = "Explicit", createdAt = 50L))
        val afterExplicit = repo.saveSession(session(title = "After Explicit", createdAt = 300L))
        assertEquals(51L, afterExplicit)

        repo.saveSession(session(id = 10L, title = "Seed Updated", createdAt = 400L))
        assertEquals("Seed Updated", repo.getSessionById(10L)?.title)
        assertEquals(10L, repo.observeSessions().first().first().id)

        repo.deleteSession(secondSameTime)
        assertNull(repo.getSessionById(secondSameTime))
    }

    @Test(expected = IllegalArgumentException::class)
    fun fakeHistoryRepositoryRejectsNegativeSessionId() = runTest {
        FakeHistoryRepository().saveSession(session(id = -1L, title = "Invalid", createdAt = 100L))
    }

    @Test(expected = IllegalArgumentException::class)
    fun fakeHistoryRepositoryRejectsDuplicateInitialIds() {
        FakeHistoryRepository(
            listOf(
                session(id = 1L, title = "A", createdAt = 100L),
                session(id = 1L, title = "B", createdAt = 200L)
            )
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun fakeHistoryRepositoryRejectsNonPositiveInitialId() {
        FakeHistoryRepository(listOf(session(id = 0L, title = "Zero", createdAt = 100L)))
    }

    @Test
    fun fakeHistoryRepositoryAssignsUniqueIdsUnderConcurrency() = runTest {
        val repo = FakeHistoryRepository()
        val ids = (1..25).map { idx ->
            async(Dispatchers.Default) { repo.saveSession(session(title = "S$idx", createdAt = idx.toLong())) }
        }.awaitAll()
        assertEquals(25, ids.toSet().size)
        assertEquals(25, repo.observeSessions().first().size)
    }

    @Test
    fun fakePreferencesRepositoryDefaultsAndUpdatesAllFields() = runTest {
        val custom = AppSettings(
            language = Language.EN,
            themeMode = ThemeMode.LIGHT,
            defaultBundleSize = 25,
            useBengaliNumerals = false
        )
        val repo = FakePreferencesRepository(custom)
        assertEquals(custom, repo.settings.first())

        repo.updateLanguage(Language.BN)
        repo.updateThemeMode(ThemeMode.DARK)
        repo.updateDefaultBundleSize(InputLimits.MIN_BUNDLE_SIZE)
        repo.updateDefaultBundleSize(InputLimits.MAX_BUNDLE_SIZE)
        repo.updateUseBengaliNumerals(true)

        val updated = repo.settings.first()
        assertEquals(Language.BN, updated.language)
        assertEquals(ThemeMode.DARK, updated.themeMode)
        assertEquals(InputLimits.MAX_BUNDLE_SIZE, updated.defaultBundleSize)
        assertTrue(updated.useBengaliNumerals)
    }

    @Test
    fun fakePreferencesRepositoryRejectsInvalidBundleSizesWithoutMutatingState() = runTest {
        val repo = FakePreferencesRepository()
        val invalidValues = listOf(-1, 0, InputLimits.MAX_BUNDLE_SIZE + 1)
        for (invalid in invalidValues) {
            val failed = runCatching { repo.updateDefaultBundleSize(invalid) }.isFailure
            assertTrue("Expected failure for bundleSize=$invalid", failed)
        }
        assertEquals(InputLimits.DEFAULT_BUNDLE_SIZE, repo.settings.first().defaultBundleSize)
    }

    private fun session(id: Long = 0L, title: String?, createdAt: Long): CashSession = CashSession(
        id = id,
        title = title,
        createdAt = createdAt,
        entries = emptyList(),
        totalNotes = 0L,
        grandTotal = 0L,
        targetAmount = null
    )
}
