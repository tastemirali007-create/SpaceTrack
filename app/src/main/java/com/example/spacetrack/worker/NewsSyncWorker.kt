package com.example.spacetrack.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.spacetrack.data.SpaceDatabase
import com.example.spacetrack.data.SpaceRepository
import kotlinx.coroutines.CancellationException

class NewsSyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {

        return try {

            // Room деректер базасын алу
            val database = SpaceDatabase
                .getDatabase(applicationContext)

            // Repository құру
            val repository = SpaceRepository(
                database.articleDao()
            )

            // API арқылы жаңалықтарды жаңарту
            val result = repository.refreshArticles()

            val error = result.exceptionOrNull()

            if (error is CancellationException) {
                throw error
            }

            if (result.isSuccess) {

                Log.d(
                    "NewsSyncWorker",
                    "News updated successfully"
                )

                Result.success()

            } else {

                Log.e(
                    "NewsSyncWorker",
                    "Unable to update news",
                    error
                )

                if (runAttemptCount < 3) {
                    Result.retry()
                } else {
                    Result.failure()
                }
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            Log.e(
                "NewsSyncWorker",
                "Background update error",
                e
            )

            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}