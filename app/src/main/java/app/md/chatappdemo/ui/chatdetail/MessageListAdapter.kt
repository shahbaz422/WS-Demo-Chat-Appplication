package app.md.chatappdemo.ui.chatdetail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import app.md.chatappdemo.R
import app.md.chatappdemo.databinding.ItemMessageIncomingBinding
import app.md.chatappdemo.databinding.ItemMessageOutgoingBinding
import app.md.chatappdemo.domain.model.Message

class MessageListAdapter(
    private val onRetry: (Message) -> Unit
) : ListAdapter<Message, RecyclerView.ViewHolder>(Diff) {

    companion object {
        private const val TYPE_OUT = 1
        private const val TYPE_IN = 2

        object Diff : DiffUtil.ItemCallback<Message>() {
            override fun areItemsTheSame(oldItem: Message, newItem: Message) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Message, newItem: Message) = oldItem == newItem
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (getItem(position).isIncoming) TYPE_IN else TYPE_OUT
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_OUT) {
            val b = ItemMessageOutgoingBinding.inflate(inflater, parent, false)
            OutVH(b)
        } else {
            val b = ItemMessageIncomingBinding.inflate(inflater, parent, false)
            InVH(b)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = getItem(position)
        when (holder) {
            is OutVH -> holder.bind(msg, onRetry)
            is InVH -> holder.bind(msg)
        }
    }

    class OutVH(private val binding: ItemMessageOutgoingBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(msg: Message, onRetry: (Message) -> Unit) {
            binding.messageText.text = msg.content
            binding.statusIcon.setImageResource(
                when (msg.status) {
                    "SENDING" -> R.drawable.ic_time
                    "FAILED" -> R.drawable.ic_error
                    else -> R.drawable.ic_check
                }
            )
            if (msg.status == "FAILED") {
                binding.root.setOnClickListener { onRetry(msg) }
            } else {
                binding.root.setOnClickListener(null)
            }
        }
    }

    class InVH(private val binding: ItemMessageIncomingBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(msg: Message) {
            binding.messageText.text = msg.content
        }
    }
}
