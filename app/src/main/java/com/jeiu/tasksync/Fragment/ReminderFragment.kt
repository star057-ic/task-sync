package com.jeiu.tasksync.Fragment

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jeiu.tasksync.R
import com.jeiu.tasksync.data.Assignment
import com.jeiu.tasksync.data.TaskSyncDatabase
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.recyclerview.widget.PagerSnapHelper
import com.jeiu.tasksync.adapter.ReminderAdapter

class ReminderFragment : Fragment(R.layout.fragment_reminder) {

    private val channelId = "tasksync_reminder_channel"
    private var latestUrgentCount = 0

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                showTestNotification(latestUrgentCount)
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        createNotificationChannel()

        val rvReminders = view.findViewById<RecyclerView>(R.id.rvReminders)
        val tvEmptyReminder = view.findViewById<TextView>(R.id.tvEmptyReminder)
        val btnTestReminder = view.findViewById<Button>(R.id.btnTestReminder)

        val adapter = ReminderAdapter()
        rvReminders.adapter = adapter
        PagerSnapHelper().attachToRecyclerView(rvReminders)

        btnTestReminder.setOnClickListener {
            triggerReminderNotificationWithPermission()
        }

        val assignmentDao = TaskSyncDatabase.getInstance(requireContext()).assignmentDao()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                assignmentDao.getIncompleteReminderItems().collect { assignments ->
                    val urgentList = assignments.filter { isWithinThreeDays(it.dueDate) }
                    latestUrgentCount = urgentList.size
                    adapter.submitList(urgentList)

                    if (urgentList.isEmpty()) {
                        tvEmptyReminder.visibility = View.VISIBLE
                        rvReminders.visibility = View.GONE
                    } else {
                        tvEmptyReminder.visibility = View.GONE
                        rvReminders.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "과제 마감 알림"
            val descriptionText = "마감이 임박한 과제를 알려줍니다."
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            val notificationManager =
                requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun triggerReminderNotificationWithPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        showTestNotification(latestUrgentCount)
    }

    private fun showTestNotification(urgentCount: Int) {
        val contentText = if (urgentCount > 0) {
            "3일 이내 마감 과제가 ${urgentCount}개 있습니다."
        } else {
            "마감이 다가온 과제가 없습니다."
        }

        val builder = NotificationCompat.Builder(requireContext(), channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("TaskSync 마감 알림")
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            val notificationManager =
                requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(1001, builder.build())
        }
    }

    private fun isWithinThreeDays(dueDateStr: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.KOREA)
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
            false
        }
    }

    private class SimpleReminderAdapter : RecyclerView.Adapter<SimpleReminderAdapter.ViewHolder>() {
        private var items: List<Assignment> = emptyList()

        fun submitList(newItems: List<Assignment>) {
            items = newItems
            notifyDataSetChanged()
        }

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val text1: TextView = view.findViewById(android.R.id.text1)
            val text2: TextView = view.findViewById(android.R.id.text2)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_2, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.text1.text = item.title
            holder.text2.text = "마감일: ${item.dueDate}"
        }

        override fun getItemCount(): Int = items.size
    }
}