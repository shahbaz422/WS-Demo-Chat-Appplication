package app.md.chatappdemo.ui.chatdetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import app.md.chatappdemo.databinding.FragmentChatDetailBinding
import app.md.chatappdemo.domain.model.ConnectionStatus
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ChatDetailFragment : Fragment() {

    private var _binding: FragmentChatDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ChatDetailViewModel by viewModels()
    private lateinit var adapter: MessageListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        inits()
        observers()
    }


    private fun observers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.messages.collect { list ->
                binding.emptyView.isVisible = list.isEmpty()
                adapter.submitList(list)
                if (list.isNotEmpty()) {
                    binding.recyclerMessages.post {
                        binding.recyclerMessages.scrollToPosition(list.lastIndex)
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.status, viewModel.isOnline) { status, isOnline ->
                status to isOnline
            }.collect { (status, isOnline) ->
                binding.statusText.text = when {
                    !isOnline -> "Offline"
                    status is ConnectionStatus.Connected -> "Online"
                    status is ConnectionStatus.Connecting -> "Connecting…"
                    status is ConnectionStatus.Error -> "Error"
                    else -> "Offline"
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.events.collect { msg ->
                Snackbar.make(requireView(), msg, Snackbar.LENGTH_SHORT).show()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.input.collect { current ->
                if (binding.input.text.toString() != current) {
                    binding.input.setText(current)
                    binding.input.setSelection(current.length)
                }
            }
        }

        binding.input.addTextChangedListener {
            viewModel.input.value = it?.toString() ?: ""
        }
    }

    private fun inits() {
        adapter = MessageListAdapter { _ ->
            viewModel.retryFailed()
            Toast.makeText(requireContext(), "Message will be retried", Toast.LENGTH_SHORT).show()
        }
        binding.recyclerMessages.adapter = adapter
        binding.recyclerMessages.layoutManager =
            LinearLayoutManager(requireContext()).apply { stackFromEnd = true }

        // binding.sendButton.setOnClickListener { viewModel.send() }

        binding.inputLayout.setEndIconOnClickListener {
            viewModel.send()
        }

        adapter.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
                val itemCountNow = adapter.itemCount
                if (itemCountNow > 0) {
                    binding.recyclerMessages.scrollToPosition(itemCountNow - 1)
                }
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
