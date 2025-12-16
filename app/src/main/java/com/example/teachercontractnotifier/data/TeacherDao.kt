package com.example.teachercontractnotifier.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TeacherDao {
    @Query("SELECT * FROM teachers ORDER BY endDate ASC")
    fun getAllTeachers(): Flow<List<TeacherContract>>

    @Query("SELECT * FROM teachers WHERE id = :id")
    suspend fun getTeacherById(id: Int): TeacherContract?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: TeacherContract)

    @Update
    suspend fun updateTeacher(teacher: TeacherContract)

    @Delete
    suspend fun deleteTeacher(teacher: TeacherContract)

    @Query("SELECT * FROM teachers WHERE endDate BETWEEN :start AND :end")
    suspend fun getTeachersWithContractEndingBetween(start: Long, end: Long): List<TeacherContract>
}
