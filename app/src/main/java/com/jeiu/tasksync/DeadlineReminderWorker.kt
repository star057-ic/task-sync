package com.jeiu.tasksync

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavDeepLinkBuilder
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.jeiu.tasksync.data.TaskSyncDatabase
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DeadlineReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val channelId = "tasksync_reminder_channel"
    private val tag = "DeadlineReminderWorker"

    override suspend fun doWork(): Result {
        return try {
            val dao = TaskSyncDatabase.getInstance(applicationContext).assignmentDao()
            val incompleteAssignments = dao.getIncompleteAssignments().first()
            val urgentList = incompleteAssignments.filter { isWithinThreeDays(it.dueDate) }

            Log.d(tag, "미완료=${incompleteAssignments.size}, 3일이내=${urgentList.size}")

            if (urgentList.isNotEmpty()) {
                createNotificationChannelIfNeeded()
                showDeadlineNotification(urgentList.size, urgentList.first().title)
            }
            Result.success()
        } catch (e: Exception) {
            Log.e(tag, "doWork 실행 중 오류 발생", e)
            Result.retry()
        }
    }

    private fun createNotificationChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "과제 마감 알림"
            val descriptionText = "마감이 임박한 과제를 알려줍니다."
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            val manager =
                applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    @SuppressLint("MissingPermission")
    private fun showDeadlineNotification(count: Int, firstTitle: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                Log.w(tag, "POST_NOTIFICATIONS 권한이 없어 알림을 띄우지 않음")
                return
            }
        }

        val contentText = if (count == 1) {
            "'$firstTitle' 과제 마감이 3일 이내입니다."
        } else {
            "'$firstTitle' 외 ${count - 1}개 과제 마감이 3일 이내입니다."
        }

        val pendingIntent = NavDeepLinkBuilder(applicationContext)
            .setComponentName(MainActivity::class.java)
            .setGraph(R.navigation.nav_graph)
            .setDestination(R.id.reminderFragment)
            .createPendingIntent()

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("TaskSync 마감 임박 알림")
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(1001, notification)
        Log.d(tag, "알림 발송 완료: $contentText")
    }

    private fun isWithinThreeDays(dueDateStr: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.KOREA).apply {
                isLenient = false
            }
            val dueDate = sdf.parse(dueDateStr) ?: return false

            val todayCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val limitCal = (todayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, 3)
            }

            !dueDate.before(todayCal.time) && !dueDate.after(limitCal.time)
        } catch (e: Exception) {
            Log.w(tag, "날짜 파싱 실패: $dueDateStr", e)
            false
        }
    }
}