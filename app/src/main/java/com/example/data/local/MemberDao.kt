package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.EqubMember
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY serial ASC")
    fun observeAllMembers(): Flow<List<EqubMember>>

    @Query("SELECT * FROM members ORDER BY serial ASC")
    suspend fun getAllMembersOnce(): List<EqubMember>

    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    fun observeMemberById(id: Long): Flow<EqubMember?>

    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    suspend fun getMemberById(id: Long): EqubMember?

    @Query("SELECT * FROM members WHERE LOWER(TRIM(memberId)) = LOWER(TRIM(:memberId)) LIMIT 1")
    suspend fun findByMemberId(memberId: String): EqubMember?

    @Query("SELECT * FROM members WHERE LOWER(TRIM(memberId)) = LOWER(TRIM(:memberId)) AND TRIM(phone) = TRIM(:phone) LIMIT 1")
    suspend fun findByCredentials(memberId: String, phone: String): EqubMember?

    @Query("SELECT COUNT(*) FROM members")
    suspend fun countMembers(): Int

    @Query("SELECT COALESCE(MAX(serial), 0) FROM members")
    suspend fun getMaxSerial(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: EqubMember): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(members: List<EqubMember>)

    @Update
    suspend fun updateMember(member: EqubMember)

    @Delete
    suspend fun deleteMember(member: EqubMember)

    @Query("DELETE FROM members")
    suspend fun deleteAll()
}
