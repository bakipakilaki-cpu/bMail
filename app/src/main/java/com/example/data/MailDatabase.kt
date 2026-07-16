package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "mail_accounts")
data class MailAccount(
    @PrimaryKey val email: String,
    val displayName: String,
    val provider: String, // "Gmail", "Outlook", "FTP", "Yahoo", "Zoho"
    val serverAddress: String? = null,
    val serverPort: String? = null,
    val username: String? = null,
    val isConnected: Boolean = true,
    val syncLogs: String? = "Sync successful."
)

@Entity(
    tableName = "mail_messages",
    foreignKeys = [
        ForeignKey(
            entity = MailAccount::class,
            parentColumns = ["email"],
            childColumns = ["accountEmail"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["accountEmail"])]
)
data class MailMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val accountEmail: String,
    val senderName: String,
    val senderEmail: String,
    val recipientEmail: String,
    val subject: String,
    val body: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val isStarred: Boolean = false,
    val isSent: Boolean = false,
    val isSpam: Boolean = false,
    val attachmentsJson: String? = null // e.g. "[\"world_save.zip\", \"mods_config.txt\"]"
)

@Dao
interface MailDao {
    @Query("SELECT * FROM mail_accounts")
    fun getAllAccounts(): Flow<List<MailAccount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: MailAccount)

    @Delete
    suspend fun deleteAccount(account: MailAccount)

    @Query("SELECT * FROM mail_messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<MailMessage>>

    @Query("SELECT * FROM mail_messages WHERE accountEmail = :accountEmail ORDER BY timestamp DESC")
    fun getMessagesForAccount(accountEmail: String): Flow<List<MailMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MailMessage)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MailMessage>)

    @Query("UPDATE mail_messages SET isRead = :isRead WHERE id = :id")
    suspend fun updateReadStatus(id: Int, isRead: Boolean)

    @Query("UPDATE mail_messages SET isStarred = :isStarred WHERE id = :id")
    suspend fun updateStarredStatus(id: Int, isStarred: Boolean)

    @Query("DELETE FROM mail_messages WHERE id = :id")
    suspend fun deleteMessageById(id: Int)
}

@Database(entities = [MailAccount::class, MailMessage::class], version = 2, exportSchema = false)
abstract class MailDatabase : RoomDatabase() {
    abstract fun mailDao(): MailDao
}
