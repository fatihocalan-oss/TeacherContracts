package com.example.teachercontractnotifier.data

import kotlinx.coroutines.flow.Flow

class TeacherRepository(private val teacherDao: TeacherDao) {
    val allTeachers: Flow<List<TeacherContract>> = teacherDao.getAllTeachers()

    suspend fun getTeacher(id: Int): TeacherContract? {
        return teacherDao.getTeacherById(id)
    }

    suspend fun insertTeacher(teacher: TeacherContract) {
        teacherDao.insertTeacher(teacher)
    }

    suspend fun updateTeacher(teacher: TeacherContract) {
        teacherDao.updateTeacher(teacher)
    }

    suspend fun deleteTeacher(teacher: TeacherContract) {
        teacherDao.deleteTeacher(teacher)
    }
    
    suspend fun getTeachersExpiringSoon(start: Long, end: Long): List<TeacherContract> {
        return teacherDao.getTeachersWithContractEndingBetween(start, end)
    }
}
