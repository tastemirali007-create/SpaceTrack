package com.example.spacetrack.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WorkScheduler {

    private const val WORK_NAME = "space_news_sync"

    // Әр 6 сағат сайын автоматты жаңарту
    fun scheduleNewsSync(context: Context) {

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(
                NetworkType.CONNECTED
            )
            .build()

        val workRequest =
            PeriodicWorkRequestBuilder<NewsSyncWorker>(
                6,
                TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build()

        WorkManager
            .getInstance(context)
            .enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
    }

    // Бір реттік тест тапсырмасы
    fun testNewsSync(context: Context) {

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(
                NetworkType.CONNECTED
            )
            .build()

        val testRequest =
            OneTimeWorkRequestBuilder<NewsSyncWorker>()
                .setConstraints(constraints)
                .addTag("news_sync_test")
                .build()

        WorkManager
            .getInstance(context)
            .enqueueUniqueWork(
                "space_news_sync_test",
                ExistingWorkPolicy.KEEP,
                testRequest
            )
    }
}