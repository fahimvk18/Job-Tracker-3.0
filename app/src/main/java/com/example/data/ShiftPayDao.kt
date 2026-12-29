package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftPayDao {

    @Query("SELECT * FROM monthly_settings ORDER BY monthKey DESC")
    fun observeAllMonthlySettings(): Flow<List<MonthlySettingsEntity>>

    @Query("SELECT * FROM monthly_settings WHERE monthKey = :monthKey")
    suspend fun getMonthlySettings(monthKey: String): MonthlySettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMonthlySettings(settings: MonthlySettingsEntity)

    @Query("SELECT * FROM week_shifts ORDER BY weekStartDateIso ASC")
    fun observeAllWeekShifts(): Flow<List<WeekShiftEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeekShift(weekShift: WeekShiftEntity)

    @Query("SELECT * FROM daily_entries ORDER BY dateIso ASC")
    fun observeAllDailyEntries(): Flow<List<DailyEntryEntity>>

    @Query("SELECT * FROM daily_entries WHERE dateIso = :dateIso")
    suspend fun getDailyEntry(dateIso: String): DailyEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyEntry(entry: DailyEntryEntity)

    @Query("DELETE FROM daily_entries WHERE dateIso = :dateIso")
    suspend fun deleteDailyEntry(dateIso: String)

    @Query("SELECT value FROM app_preferences WHERE `key` = :key")
    fun observePreference(key: String): Flow<String?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreference(pref: AppPreferenceEntity)
}
