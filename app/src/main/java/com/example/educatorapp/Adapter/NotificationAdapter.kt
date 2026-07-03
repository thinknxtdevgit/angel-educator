package com.example.educatorapp.Adapter

import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.example.educatorapp.domain.Model.NotificationItem
import com.example.educatorapp.ui.components.NotificationItemCard
import com.example.educatorapp.ui.theme.EducatorAppTheme

class NotificationAdapter(
    private var notifications: MutableList<NotificationItem>
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    inner class NotificationViewHolder(private val composeView: ComposeView) :
        RecyclerView.ViewHolder(composeView) {
        fun bind(notification: NotificationItem) {
            composeView.setContent {
                EducatorAppTheme {
                    NotificationItemCard(notification = notification)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val composeView = ComposeView(parent.context)
        composeView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return NotificationViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(notifications[position])
    }

    override fun getItemCount(): Int = notifications.size

    fun addNotification(notification: NotificationItem) {
        notifications.add(0, notification)
        notifyItemInserted(0)
    }

    fun clearAll() {
        notifications.clear()
        notifyDataSetChanged()
    }

    fun getNotifications(): List<NotificationItem> = notifications
}
