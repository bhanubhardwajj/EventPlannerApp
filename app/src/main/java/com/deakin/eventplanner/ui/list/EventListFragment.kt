package com.deakin.eventplanner.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.deakin.eventplanner.R
import com.deakin.eventplanner.databinding.FragmentEventListBinding
import com.deakin.eventplanner.ui.EventViewModel
import com.google.android.material.snackbar.Snackbar

class EventListFragment : Fragment() {

    private var _binding: FragmentEventListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EventViewModel by activityViewModels()
    private lateinit var adapter: EventListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = EventListAdapter(
            onClick = { event ->
                val bundle = Bundle().apply { putLong("eventId", event.id) }
                findNavController().navigate(R.id.action_list_to_edit, bundle)
            },
            onDelete = { event ->
                viewModel.deleteEvent(event) {
                    Snackbar.make(
                        binding.root,
                        "Event \"${event.title}\" deleted",
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
            }
        )

        binding.recyclerEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerEvents.adapter = adapter

        viewModel.events.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.txtEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_list_to_edit)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
