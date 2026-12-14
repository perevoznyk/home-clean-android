package eu.belgium.perevoznyk.home.clean.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HomeCleanDao {

    @Query("SELECT * FROM rooms ORDER BY name ASC")
    fun observeRooms(): Flow<List<RoomEntity>>

    @Query("SELECT * FROM rooms")
    suspend fun getAllRoomsOnce(): List<RoomEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoom(room: RoomEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRooms(rooms: List<RoomEntity>)

    @Update
    suspend fun updateRoom(room: RoomEntity)

    @Delete
    suspend fun deleteRoom(room: RoomEntity)

    @Query("SELECT * FROM task_groups ORDER BY name ASC")
    fun observeGroups(): Flow<List<TaskGroupEntity>>

    @Query("SELECT * FROM task_groups")
    suspend fun getAllGroupsOnce(): List<TaskGroupEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: TaskGroupEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(groups: List<TaskGroupEntity>)

    @Delete
    suspend fun deleteGroup(group: TaskGroupEntity)

    @Update
    suspend fun updateGroup(group: TaskGroupEntity)

    @Query("SELECT * FROM tasks WHERE isArchived = 0 ORDER BY dueDateEpochDay ASC, name ASC")
    fun observeActiveTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isArchived = 1 ORDER BY name ASC")
    fun observeArchivedTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks")
    suspend fun getAllTasksOnce(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks")
    suspend fun clearAllTasks()

    @Query("DELETE FROM rooms")
    suspend fun clearAllRooms()

    @Query("DELETE FROM task_groups")
    suspend fun clearAllGroups()

    @Transaction
    suspend fun replaceAllData(
        rooms: List<RoomEntity>,
        groups: List<TaskGroupEntity>,
        tasks: List<TaskEntity>
    ) {
        clearAllTasks()
        clearAllRooms()
        clearAllGroups()
        insertRooms(rooms)
        insertGroups(groups)
        insertTasks(tasks)
    }

    @Transaction
    suspend fun mergeData(
        rooms: List<RoomEntity>,
        groups: List<TaskGroupEntity>,
        tasks: List<TaskEntity>
    ) {
        val roomIds = HashMap<Long, Long>()
        for (room in rooms) {
            roomIds[room.id] = insertRoom(room.copy(id = 0))
        }
        val groupIds = HashMap<Long, Long>()
        for (group in groups) {
            groupIds[group.id] = insertGroup(group.copy(id = 0))
        }
        insertTasks(
            tasks.map { task ->
                task.copy(
                    id = 0,
                    roomId = task.roomId?.let { old -> roomIds[old] },
                    groupId = task.groupId?.let { old -> groupIds[old] }
                )
            }
        )
    }
}
