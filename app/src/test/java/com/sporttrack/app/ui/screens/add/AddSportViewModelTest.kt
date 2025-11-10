package com.sporttrack.app.ui.screens.add

import androidx.lifecycle.SavedStateHandle
import com.sporttrack.app.domain.model.FilterType
import com.sporttrack.app.domain.model.SportRecord
import com.sporttrack.app.domain.model.StorageType
import com.sporttrack.app.domain.repository.SportRecordRepository
import com.sporttrack.app.domain.sports.SportsRepository
import com.sporttrack.app.domain.usecase.DeleteSportRecordUseCase
import com.sporttrack.app.domain.usecase.SaveSportRecordUseCase
import com.sporttrack.app.domain.usecase.UpdateSportRecordUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeRepository : SportRecordRepository {
    val saved = mutableListOf<SportRecord>()
    val updated = mutableListOf<SportRecord>()
    val deleted = mutableListOf<Pair<String, StorageType>>()
    private val flow: MutableStateFlow<List<SportRecord>> = MutableStateFlow(emptyList())

    override suspend fun saveSportRecord(record: SportRecord, target: StorageType): Result<Unit> {
        val r = record.copy(storage = target)
        saved += r
        flow.value = listOf(r) + flow.value
        return Result.success(Unit)
    }

    override suspend fun updateSportRecord(record: SportRecord, target: StorageType): Result<Unit> {
        val r = record.copy(storage = target)
        updated += r
        flow.value = flow.value.map { if (it.id == r.id) r else it }
        return Result.success(Unit)
    }

    override suspend fun deleteSportRecord(id: String, target: StorageType): Result<Unit> {
        deleted += id to target
        flow.value = flow.value.filterNot { it.id == id && it.storage == target }
        return Result.success(Unit)
    }

    override fun observeSportRecords(filter: FilterType): Flow<List<SportRecord>> = flow
}

private class FakeSportsRepository : SportsRepository {
    private val sports = MutableStateFlow(listOf("Running", "Cycling"))
    private val favorites = MutableStateFlow(setOf("Cycling"))
    override fun observeSports() = sports
    override fun observeFavorites() = favorites
    override suspend fun addCustomSport(name: String) {
        sports.value = (sports.value + name).distinct()
    }
    override suspend fun toggleFavorite(name: String) {
        favorites.value = favorites.value.toMutableSet().apply {
            if (!add(name)) remove(name)
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AddSportViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun updateSelectedSport_doesNotOverwriteTitle_whenTitleNotBlank() = runTest {
        val repo = FakeRepository()
        val vm = AddSportViewModel(
            saveUseCase = SaveSportRecordUseCase(repo),
            updateUseCase = UpdateSportRecordUseCase(repo),
            deleteUseCase = DeleteSportRecordUseCase(repo),
            sportsRepository = FakeSportsRepository(),
            savedStateHandle = SavedStateHandle()
        )
        vm.updateTitle("Morning run")
        vm.updateSelectedSport("Cycling")
        assertEquals("Morning run", vm.state.value.title)
        assertEquals("Cycling", vm.state.value.selectedSport)
    }

    @Test
    fun save_validates_required_fields() = runTest {
        val repo = FakeRepository()
        val vm = AddSportViewModel(
            saveUseCase = SaveSportRecordUseCase(repo),
            updateUseCase = UpdateSportRecordUseCase(repo),
            deleteUseCase = DeleteSportRecordUseCase(repo),
            sportsRepository = FakeSportsRepository(),
            savedStateHandle = SavedStateHandle()
        )
        var navigated = false
        vm.save { navigated = true }
        assertFalse(navigated)
        assertTrue(vm.state.value.errorMessageResId != null)
    }

    @Test
    fun save_local_callsOnSuccess_optimistically_andPersists() = runTest {
        val repo = FakeRepository()
        val vm = AddSportViewModel(
            saveUseCase = SaveSportRecordUseCase(repo),
            updateUseCase = UpdateSportRecordUseCase(repo),
            deleteUseCase = DeleteSportRecordUseCase(repo),
            sportsRepository = FakeSportsRepository(),
            savedStateHandle = SavedStateHandle()
        )
        vm.updateTitle("Cycling in city")
        vm.updateLocation("Bratislava")
        vm.updateDurationSlider(45)
        vm.updateIntensity(4)
        vm.updateTargetStorage(StorageType.Local)
        var navigated = false
        vm.save { navigated = true }
        assertTrue(navigated)
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(repo.saved.any { it.title == "Cycling in city" && it.storage == StorageType.Local && it.intensityLevel == 4 })
    }

    @Test
    fun init_readsIntensityArg_intoState() = runTest {
        val repo = FakeRepository()
        val handle = SavedStateHandle(
            mapOf(
                "id" to "id-2",
                "title" to "Swim",
                "location" to "Pool",
                "duration" to "25",
                "intensity" to "5",
                "storage" to StorageType.Remote.name
            )
        )
        val vm = AddSportViewModel(
            saveUseCase = SaveSportRecordUseCase(repo),
            updateUseCase = UpdateSportRecordUseCase(repo),
            deleteUseCase = DeleteSportRecordUseCase(repo),
            sportsRepository = FakeSportsRepository(),
            savedStateHandle = handle
        )
        assertTrue(vm.state.value.isEditing)
        assertEquals(5, vm.state.value.intensityLevel)
    }

    @Test
    fun edit_changeIntensity_thenSave_updatesRecordWithNewIntensity() = runTest {
        val repo = FakeRepository()
        val handle = SavedStateHandle(
            mapOf(
                "id" to "id-3",
                "title" to "Run",
                "location" to "Park",
                "duration" to "20",
                "intensity" to "2",
                "storage" to StorageType.Local.name
            )
        )
        val vm = AddSportViewModel(
            saveUseCase = SaveSportRecordUseCase(repo),
            updateUseCase = UpdateSportRecordUseCase(repo),
            deleteUseCase = DeleteSportRecordUseCase(repo),
            sportsRepository = FakeSportsRepository(),
            savedStateHandle = handle
        )
        vm.updateIntensity(5)
        var navigated = false
        vm.save { navigated = true }
        assertTrue(navigated)
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(repo.updated.any { it.id == "id-3" && it.intensityLevel == 5 })
    }
}


