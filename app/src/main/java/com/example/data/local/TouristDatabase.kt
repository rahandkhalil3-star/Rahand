package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.PlaceUserState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "place_user_state")
data class PlaceUserStateEntity(
    @PrimaryKey val placeId: String,
    val isFavorite: Boolean = false,
    val isVisited: Boolean = false,
    val personalNote: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface TouristDao {
    @Query("SELECT * FROM place_user_state")
    fun observeAllStates(): Flow<List<PlaceUserStateEntity>>

    @Query("SELECT * FROM place_user_state WHERE placeId = :placeId LIMIT 1")
    suspend fun getState(placeId: String): PlaceUserStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertState(entity: PlaceUserStateEntity)
}

@Database(entities = [PlaceUserStateEntity::class], version = 1, exportSchema = false)
abstract class TouristDatabase : RoomDatabase() {
    abstract fun touristDao(): TouristDao

    companion object {
        @Volatile
        private var INSTANCE: TouristDatabase? = null

        fun getInstance(context: Context): TouristDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TouristDatabase::class.java,
                    "halabja_tourist_guide.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class TouristRepository(private val dao: TouristDao) {
    fun observeUserStates(): Flow<Map<String, PlaceUserState>> =
        dao.observeAllStates().map { list ->
            list.associate { entity ->
                entity.placeId to PlaceUserState(
                    placeId = entity.placeId,
                    isFavorite = entity.isFavorite,
                    isVisited = entity.isVisited,
                    personalNote = entity.personalNote
                )
            }
        }

    suspend fun toggleFavorite(placeId: String) {
        val current = dao.getState(placeId) ?: PlaceUserStateEntity(placeId = placeId)
        dao.upsertState(
            current.copy(
                isFavorite = !current.isFavorite,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleVisited(placeId: String) {
        val current = dao.getState(placeId) ?: PlaceUserStateEntity(placeId = placeId)
        dao.upsertState(
            current.copy(
                isVisited = !current.isVisited,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun savePersonalNote(placeId: String, note: String) {
        val current = dao.getState(placeId) ?: PlaceUserStateEntity(placeId = placeId)
        dao.upsertState(
            current.copy(
                personalNote = note.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
