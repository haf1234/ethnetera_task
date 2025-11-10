package com.sporttrack.app.ui.screens.list

import com.sporttrack.app.domain.model.FilterType
import com.sporttrack.app.domain.model.SportRecord
import com.sporttrack.app.domain.model.StorageType
import com.sporttrack.app.domain.repository.SportRecordRepository
import com.sporttrack.app.domain.usecase.DeleteSportRecordUseCase
import com.sporttrack.app.domain.usecase.ObserveSportRecordsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class RepoForListVM : SportRecordRepository {
    val deletes = mutableListOf<Pair<String, StorageType>>()
    private val dataAll = MutableStateFlow<List<SportRecord>>(emptyList())
    override suspend fun saveSportRecord(record: SportRecord, target: StorageType) = Result.success(Unit)
    override suspend fun updateSportRecord(record: SportRecord, target: StorageType) = Result.success(Unit)
    override suspend fun deleteSportRecord(id: String, target: StorageType): Result<Unit> {
        deletes += id to target
        dataAll.value = dataAll.value.filterNot { it.id == id && it.storage == target }
        return Result.success(Unit)
    }
    override fun observeSportRecords(filter: FilterType): Flow<List<SportRecord>> {
        return when (filter) {
            FilterType.All -> dataAll
            FilterType.Local -> MutableStateFlow(dataAll.value.filter { it.storage == StorageType.Local })
            FilterType.Remote -> MutableStateFlow(dataAll.value.filter { it.storage == StorageType.Remote })
        }
    }
    fun setRecords(list: List<SportRecord>) { dataAll.value = list }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SportListViewModelTest {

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
    fun state_emits_records_for_selected_filter() = runTest {
        val repo = RepoForListVM()
        val observe = ObserveSportRecordsUseCase(repo)
        val delete = DeleteSportRecordUseCase(repo)
        val vm = SportListViewModel(observe, delete)
        val list = listOf(
            SportRecord("1", "Run", "Park", 30, 3, 1_000, StorageType.Local),
            SportRecord("2", "Swim", "Pool", 40, 4, 2_000, StorageType.Remote)
        )
        repo.setRecords(list)
        val initial = vm.state.first()
        assertTrue(initial.isLoading || initial.records.isEmpty())
        // Switch to All and collect
        vm.updateFilter(FilterType.All)
        val all = vm.state.first { !it.isLoading }
        assertEquals(2, all.records.size)
        // Switch to Local only
        vm.updateFilter(FilterType.Local)
        val local = vm.state.first { !it.isLoading }
        assertEquals(1, local.records.size)
        assertEquals(StorageType.Local, local.records.first().storage)
    }

    @Test
    fun deleteRecord_invokesRepositoryWithCorrectArgs() = runTest {
        val repo = RepoForListVM()
        val observe = ObserveSportRecordsUseCase(repo)
        val delete = DeleteSportRecordUseCase(repo)
        val vm = SportListViewModel(observe, delete)
        val rec = SportRecord("1", "Run", "Park", 30, 3, 1_000, StorageType.Remote)
        repo.setRecords(listOf(rec))
        vm.deleteRecord(rec)
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(repo.deletes.any { it.first == "1" && it.second == StorageType.Remote })
    }
}


