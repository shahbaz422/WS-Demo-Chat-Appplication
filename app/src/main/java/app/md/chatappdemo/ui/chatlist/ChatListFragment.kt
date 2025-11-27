package app.md.chatappdemo.ui.chatlist

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import app.md.chatappdemo.R
import app.md.chatappdemo.databinding.FragmentChatListBinding
import app.md.chatappdemo.domain.model.ConnectionStatus
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ChatListFragment : Fragment() {

    private var _binding: FragmentChatListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ChatListViewModel by viewModels()
    private lateinit var adapter: ChatListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        inits()
        onClicks()
        observers()
    }

    private fun observers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.chats.collect { list ->
                Log.d("ChatListFragment", "chats size = ${list.size}")
                binding.emptyView.isVisible = list.isEmpty()
                binding.recyclerChats.isVisible = list.isNotEmpty()
                adapter.submitList(list)
            }
        }


        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.status, viewModel.isOnline) { status, isOnline ->
                status to isOnline
            }.collect { (status, isOnline) ->
                binding.statusChip.text = when {
                    !isOnline -> "Offline"
                    status is ConnectionStatus.Connected -> "Online"
                    status is ConnectionStatus.Connecting -> "Connecting…"
                    status is ConnectionStatus.Error -> "Error"
                    else -> "Offline"
                }

                binding.reconnectBtn.isVisible = isOnline && status is ConnectionStatus.Error
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.events.collect { msg ->
                Snackbar.make(requireView(), msg, Snackbar.LENGTH_SHORT).show()
            }
        }

    }

    private fun onClicks() {
        binding.reconnectBtn.setOnClickListener {
            lifecycleScope.launch {
                viewModel.reconnectSocket()
            }
        }
    }

    private fun inits() {
        adapter = ChatListAdapter { chat ->
            viewModel.onChatOpened(chat.id)
            findNavController().navigate(
                R.id.action_chatList_to_chatDetail,
                bundleOf("chatId" to chat.id)
            )
        }
        binding.recyclerChats.adapter = adapter
        binding.recyclerChats.layoutManager = LinearLayoutManager(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
