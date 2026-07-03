package com.example.educatorapp.Adapter

import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.example.educatorapp.domain.Model.User
import com.example.educatorapp.ui.components.UserListItem
import com.example.educatorapp.ui.theme.EducatorAppTheme

class UserAdapter(
    private var userList: List<User>,
    private var batchMap: Map<String, String> = emptyMap(),
    private val onClick: (User) -> Unit = {},
    private val onOptionsClick: (User) -> Unit = {}
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    inner class UserViewHolder(private val composeView: ComposeView) :
        RecyclerView.ViewHolder(composeView) {
        fun bind(user: User) {
            composeView.setContent {
                EducatorAppTheme {
                    UserListItem(
                        user = user,
                        batchName = batchMap[user.email] ?: "Loading...",
                        onClick = { onClick(user) },
                        onOptionsClick = { onOptionsClick(user) }
                    )
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val composeView = ComposeView(parent.context)
        composeView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return UserViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(userList[position])
    }

    override fun getItemCount(): Int = userList.size

    fun updateData(newUserList: List<User>, newBatchMap: Map<String, String> = batchMap) {
        this.userList = newUserList
        this.batchMap = newBatchMap
        notifyDataSetChanged()
    }

    fun updateBatchMap(newBatchMap: Map<String, String>) {
        this.batchMap = newBatchMap
        notifyDataSetChanged()
    }

    fun getUserList(): List<User> = userList
    fun getBatchMap(): Map<String, String> = batchMap
}
