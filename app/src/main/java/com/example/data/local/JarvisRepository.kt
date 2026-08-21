package com.example.data.local

import kotlinx.coroutines.flow.Flow

class JarvisRepository(private val database: JarvisDatabase) {
    private val chatDao = database.chatDao()
    private val memoryDao = database.memoryDao()
    private val taskDao = database.taskDao()

    // Chat History
    val allMessages: Flow<List<ChatMessageEntity>> = chatDao.getAllMessages()

    suspend fun saveMessage(text: String, isUser: Boolean, type: String = "TEXT", payload: String? = null): Long {
        return chatDao.insertMessage(
            ChatMessageEntity(
                text = text,
                isUser = isUser,
                messageType = type,
                payload = payload
            )
        )
    }

    suspend fun clearChatHistory() {
        chatDao.clearHistory()
    }

    suspend fun deleteMessage(id: Long) {
        chatDao.deleteMessageById(id)
    }

    // Neural Memories
    val allMemories: Flow<List<MemoryEntity>> = memoryDao.getAllMemories()

    suspend fun storeMemory(key: String, value: String, category: String = "GENERAL"): Long {
        return memoryDao.insertMemory(MemoryEntity(key = key.trim(), value = value.trim(), category = category))
    }

    suspend fun searchMemories(query: String): List<MemoryEntity> {
        return memoryDao.searchMemories(query)
    }

    suspend fun getMemoryByKey(key: String): MemoryEntity? {
        return memoryDao.getMemoryByKey(key)
    }

    suspend fun deleteMemory(id: Long) {
        memoryDao.deleteMemory(id)
    }

    suspend fun deleteMemoryByKey(key: String) {
        memoryDao.deleteMemoryByKey(key)
    }

    // Tasks & Directives
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()

    suspend fun addTask(title: String, priority: String = "MEDIUM"): Long {
        return taskDao.insertTask(TaskEntity(title = title.trim(), priority = priority))
    }

    suspend fun toggleTask(task: TaskEntity) {
        taskDao.updateTask(task.copy(isCompleted = !task.isCompleted))
    }

    suspend fun deleteTask(id: Long) {
        taskDao.deleteTask(id)
    }

    suspend fun clearCompletedTasks() {
        taskDao.clearCompletedTasks()
    }
}
