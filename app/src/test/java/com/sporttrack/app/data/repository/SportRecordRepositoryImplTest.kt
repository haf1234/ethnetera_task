package com.sporttrack.app.data.repository

import com.sporttrack.app.data.local.dao.SportRecordDao
import com.sporttrack.app.data.local.entity.LocalSportRecordEntity
import com.sporttrack.app.data.remote.InMemoryRemoteDataSource
import com.sporttrack.app.domain.model.FilterType
import com.sporttrack.app.domain.model.SportRecord
import com.sporttrack.app.domain.model.StorageType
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

private class FakeDao : SportRecordDao {
    private val flow = MutableStateFlow<List<LocalSportRecordEntity>>(emptyList())
    override suspend fun insert(entity: LocalSportRecordEntity) {
        flow.value = listOf(entity) + flow.value.filterNot { it.id == entity.id }
    }
    override fun observeAll(): Flow<List<LocalSportRecordEntity>> = flow
    override suspend fun update(entity: LocalSportRecordEntity) {
        flow.value = flow.value.map { if (it.id == entity.id) entity else it }
    }
    override suspend fun deleteById(id: String) {
        flow.value = flow.value.filterNot { it.id == id }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SportRecordRepositoryImplTest {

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
    fun save_and_observe_local_records() = runTest {
        val dao = FakeDao()
        val remote = InMemoryRemoteDataSource()
        val repo = SportRecordRepositoryImpl(dao, remote, testDispatcher)
        val now = System.currentTimeMillis()
        val rec = SportRecord("1", "Run", "Park", 30, 3, now, StorageType.Local)
        val result = repo.saveSportRecord(rec, StorageType.Local)
        assertTrue(result.isSuccess)
        val list = repo.observeSportRecords(FilterType.Local).first()
        assertEquals(1, list.size)
        assertEquals("Run", list.first().title)
        assertEquals(3, list.first().intensityLevel)
        assertEquals(StorageType.Local, list.first().storage)
    }

    @Test
    fun save_remote_and_combine_all() = runTest {
        val dao = FakeDao()
        val remote = InMemoryRemoteDataSource()
        val repo = SportRecordRepositoryImpl(dao, remote, testDispatcher)
        val ts1 = 1_000L
        val ts2 = 2_000L
        val local = SportRecord("1", "Run", "Park", 30, 3, ts1, StorageType.Local)
        val cloud = SportRecord("2", "Swim", "Pool", 45, 4, ts2, StorageType.Remote)
        repo.saveSportRecord(local, StorageType.Local)
        repo.saveSportRecord(cloud, StorageType.Remote)
        val all = repo.observeSportRecords(FilterType.All).first()
        assertEquals(2, all.size)
        assertEquals("Swim", all[0].title)
        assertEquals(4, all[0].intensityLevel)
        assertEquals("Run", all[1].title)
        assertEquals(3, all[1].intensityLevel)
    }

    @Test
    fun update_local_and_delete_remote() = runTest {
        val dao = FakeDao()
        val remote = InMemoryRemoteDataSource()
        val repo = SportRecordRepositoryImpl(dao, remote, testDispatcher)
        val now = System.currentTimeMillis()
        val local = SportRecord("1", "Run", "Park", 30, 2, now, StorageType.Local)
        val cloud = SportRecord("2", "Swim", "Pool", 45, 5, now, StorageType.Remote)
        repo.saveSportRecord(local, StorageType.Local)
        repo.saveSportRecord(cloud, StorageType.Remote)

        val updated = local.copy(title = "Run fast", intensityLevel = 4)
        val updateResult = repo.updateSportRecord(updated, StorageType.Local)
        assertTrue(updateResult.isSuccess)
        val localList = repo.observeSportRecords(FilterType.Local).first()
        assertEquals("Run fast", localList.first().title)
        assertEquals(4, localList.first().intensityLevel)

        val delResult = repo.deleteSportRecord("2", StorageType.Remote)
        assertTrue(delResult.isSuccess)
        val remoteList = repo.observeSportRecords(FilterType.Remote).first()
        assertTrue(remoteList.isEmpty())
    }
}


