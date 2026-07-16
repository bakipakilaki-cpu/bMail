package com.example.data

import kotlinx.coroutines.flow.Flow

class MailRepository(private val mailDao: MailDao) {
    val allAccounts: Flow<List<MailAccount>> = mailDao.getAllAccounts()
    val allMessages: Flow<List<MailMessage>> = mailDao.getAllMessages()

    fun getMessagesForAccount(accountEmail: String): Flow<List<MailMessage>> {
        return mailDao.getMessagesForAccount(accountEmail)
    }

    suspend fun insertAccount(account: MailAccount) {
        mailDao.insertAccount(account)
    }

    suspend fun deleteAccount(account: MailAccount) {
        mailDao.deleteAccount(account)
    }

    suspend fun insertMessage(message: MailMessage) {
        mailDao.insertMessage(message)
    }

    suspend fun insertMessages(messages: List<MailMessage>) {
        mailDao.insertMessages(messages)
    }

    suspend fun updateReadStatus(id: Int, isRead: Boolean) {
        mailDao.updateReadStatus(id, isRead)
    }

    suspend fun updateStarredStatus(id: Int, isStarred: Boolean) {
        mailDao.updateStarredStatus(id, isStarred)
    }

    suspend fun deleteMessageById(id: Int) {
        mailDao.deleteMessageById(id)
    }
}
