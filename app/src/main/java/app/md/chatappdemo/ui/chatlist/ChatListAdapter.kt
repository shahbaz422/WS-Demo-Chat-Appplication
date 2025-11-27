package app.md.chatappdemo.ui.chatlist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import app.md.chatappdemo.databinding.ItemChatBinding
import app.md.chatappdemo.domain.model.Chat

class ChatListAdapter(
    private val onClick: (Chat) -> Unit
) : ListAdapter<Chat, ChatListAdapter.ViewHolder>(Diff) {

    object Diff : DiffUtil.ItemCallback<Chat>() {
        override fun areItemsTheSame(oldItem: Chat, newItem: Chat) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Chat, newItem: Chat) = oldItem == newItem
    }

    inner class ViewHolder(private val binding: ItemChatBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(chat: Chat) {
            binding.title.text = chat.title
            binding.preview.text = chat.lastMessagePreview ?: "No messages yet"
            binding.unreadBadge.isVisible = chat.unreadCount > 0
            binding.unreadBadge.text = chat.unreadCount.toString()
            binding.root.setOnClickListener { onClick(chat) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val b = ItemChatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(b)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
