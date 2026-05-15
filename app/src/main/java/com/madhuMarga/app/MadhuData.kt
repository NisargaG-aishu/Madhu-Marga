package com.madhumarga.app

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// 1. The Entity (Table)
@Entity(tableName = "hive_logs")
data class HiveLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hiveId: String,
    val location: String,
    val date: String, // Storing the Year for the YoY chart
    val isQueenPresent: Boolean,
    val hasPests: Boolean,
    val activityLevel: String,
    val harvestAmountKg: Float
)

// 2. The DAO (Queries)
@Dao
interface HiveDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: HiveLog)

    @Query("SELECT * FROM hive_logs ORDER BY id DESC")
    fun getAllLogs(): Flow<List<HiveLog>>
}

// 3. The Database
@Database(entities = [HiveLog::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun hiveDao(): HiveDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "madhu_marga_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// 4. The ViewModel (Business Logic)
class MadhuViewModel(private val dao: HiveDao) : ViewModel() {

    val allLogs: Flow<List<HiveLog>> = dao.getAllLogs()

    private val _analysisResult = MutableStateFlow(AnalysisResult("Ready to analyze.", 0xFF3E2723))
    val analysisResult: StateFlow<AnalysisResult> = _analysisResult

    fun analyzeAndSave(
        hiveId: String, location: String, queen: Boolean,
        pests: Boolean, activity: String, harvestKg: Float = 0f,
        customYear: String
    ) {
        // Run the Logic
        val result = when {
            activity == "Low" -> AnalysisResult("🚨 ALERT: Low Activity! Inspect for starvation/disease immediately.", 0xFFD32F2F)
            pests -> AnalysisResult("⚠️ WARNING: Pests found! Apply organic mite treatment.", 0xFFD32F2F)
            !queen -> AnalysisResult("⚠️ WARNING: Queen missing. Check for emergency queen cells.", 0xFFE65100)
            else -> AnalysisResult("✅ Hive $hiveId is Healthy! Log saved successfully.", 0xFF2E7D32)
        }
        _analysisResult.value = result

        // Use custom year if provided, otherwise default to current year
        val finalYear = customYear.ifBlank {
            SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        }

        // Save to Database
        val log = HiveLog(
            hiveId = hiveId, location = location, date = finalYear,
            isQueenPresent = queen, hasPests = pests,
            activityLevel = activity, harvestAmountKg = harvestKg
        )
        viewModelScope.launch { dao.insertLog(log) }
    }
}

data class AnalysisResult(val text: String, val colorLong: Long)

class MadhuViewModelFactory(private val dao: HiveDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MadhuViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MadhuViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}