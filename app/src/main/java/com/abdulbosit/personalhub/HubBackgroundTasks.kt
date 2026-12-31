package com.abdulbosit.personalhub

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

object HubBackgroundTasks {
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val persistenceMutex = Mutex()

    suspend fun <T> runIo(context: Context, block: (Context) -> T): T =
        withContext(Dispatchers.IO) {
            block(context.applicationContext)
        }

    fun persist(context: Context, block: (Context) -> Unit) {
        ioScope.launch {
            persistenceMutex.withLock {
                block(context.applicationContext)
            }
        }
    }
}
