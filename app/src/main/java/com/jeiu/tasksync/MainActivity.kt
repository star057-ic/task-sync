package com.jeiu.tasksync

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.ui.AppBarConfiguration
import com.jeiu.tasksync.databinding.ActivityMainBinding
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import androidx.work.ExistingWorkPolicy

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        scheduleDeadlineReminder()
    }

    private fun scheduleDeadlineReminder() {
        val workManager = WorkManager.getInstance(applicationContext)

        // 앱을 열 때 한 번 확인
        workManager.enqueueUniqueWork(
            "tasksync_deadline_reminder_once",
            ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<DeadlineReminderWorker>().build()
        )

        // 이후 12시간마다 자동 확인
        workManager.enqueueUniquePeriodicWork(
            "tasksync_deadline_reminder_periodic",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<DeadlineReminderWorker>(12, TimeUnit.HOURS).build()
        )
    }
}