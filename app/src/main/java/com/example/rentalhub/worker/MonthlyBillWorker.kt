package com.example.rentalhub.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.rentalhub.domain.usecase.GenerateMonthlyBillsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class MonthlyBillWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val generateMonthlyBillsUseCase: GenerateMonthlyBillsUseCase
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return runCatching {
            generateMonthlyBillsUseCase.invokeIfFirstOfMonth(sendNotifications = true)
            Result.success()
        }.getOrElse { Result.retry() }
    }

    companion object {
        private const val WORK_NAME = "monthly_bill_generation"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<MonthlyBillWorker>(1, TimeUnit.DAYS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
