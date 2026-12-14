package eu.belgium.perevoznyk.home.clean.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromSubtasks(value: List<SubtaskItem>): String = json.encodeToString(value)

    @TypeConverter
    fun toSubtasks(value: String): List<SubtaskItem> =
        runCatching { json.decodeFromString<List<SubtaskItem>>(value) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromRepeat(value: RepeatConfig): String = json.encodeToString(value)

    @TypeConverter
    fun toRepeat(value: String): RepeatConfig =
        runCatching { json.decodeFromString<RepeatConfig>(value) }.getOrDefault(RepeatConfig())

    @TypeConverter
    fun fromReminder(value: ReminderConfig): String = json.encodeToString(value)

    @TypeConverter
    fun toReminder(value: String): ReminderConfig =
        runCatching { json.decodeFromString<ReminderConfig>(value) }.getOrDefault(ReminderConfig())
}

@Database(
    entities = [RoomEntity::class, TaskGroupEntity::class, TaskEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class HomeCleanDatabase : RoomDatabase() {
    abstract fun dao(): HomeCleanDao

    companion object {
        @Volatile
        private var INSTANCE: HomeCleanDatabase? = null

        fun getInstance(context: Context): HomeCleanDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    HomeCleanDatabase::class.java,
                    "home_clean.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
