package com.deakin.eventplanner.ui.edit

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.deakin.eventplanner.R
import com.deakin.eventplanner.data.Event
import com.deakin.eventplanner.databinding.FragmentEventEditBinding
import com.deakin.eventplanner.ui.EventViewModel
import com.deakin.eventplanner.util.DateUtils
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar

class EventEditFragment : Fragment() {

    private var _binding: FragmentEventEditBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EventViewModel by activityViewModels()

    private var editingId: Long = 0L
    private val selectedCalendar: Calendar = Calendar.getInstance()
    private var dateChosen = false
    private var timeChosen = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editingId = arguments?.getLong("eventId", 0L) ?: 0L

        setupCategoryDropdown()
        setupListeners()

        if (editingId != 0L) {
            binding.btnDelete.visibility = View.VISIBLE
            binding.txtScreenTitle.text = getString(R.string.edit_event)
            loadExistingEvent(editingId)
        } else {
            binding.btnDelete.visibility = View.GONE
            binding.txtScreenTitle.text = getString(R.string.add_event)
        }
    }

    private fun setupCategoryDropdown() {
        val categories = resources.getStringArray(R.array.category_options)
        val adapter = android.widget.ArrayAdapter(
            requireContext(), android.R.layout.simple_list_item_1, categories
        )
        binding.dropdownCategory.setAdapter(adapter)
        binding.dropdownCategory.setText(categories[0], false)
    }

    private fun setupListeners() {
        binding.editDate.setOnClickListener { showDatePicker() }
        binding.editTime.setOnClickListener { showTimePicker() }
        binding.layoutDate.setEndIconOnClickListener { showDatePicker() }
        binding.layoutTime.setEndIconOnClickListener { showTimePicker() }

        binding.btnSave.setOnClickListener { onSavePressed() }
        binding.btnDelete.setOnClickListener { onDeletePressed() }
    }

    private fun loadExistingEvent(id: Long) {
        viewModel.loadEvent(id) { event ->
            if (event == null) return@loadEvent
            binding.editTitle.setText(event.title)
            binding.editLocation.setText(event.location)
            binding.dropdownCategory.setText(event.category, false)

            selectedCalendar.timeInMillis = event.dateTimeMillis
            binding.editDate.setText(DateUtils.formatDate(event.dateTimeMillis))
            binding.editTime.setText(DateUtils.formatTime(event.dateTimeMillis))
            dateChosen = true
            timeChosen = true
        }
    }

    private fun showDatePicker() {
        val now = Calendar.getInstance()
        val initYear = if (dateChosen) selectedCalendar.get(Calendar.YEAR) else now.get(Calendar.YEAR)
        val initMonth = if (dateChosen) selectedCalendar.get(Calendar.MONTH) else now.get(Calendar.MONTH)
        val initDay = if (dateChosen) selectedCalendar.get(Calendar.DAY_OF_MONTH) else now.get(Calendar.DAY_OF_MONTH)

        val dialog = DatePickerDialog(
            requireContext(),
            { _, y, m, d ->
                selectedCalendar.set(Calendar.YEAR, y)
                selectedCalendar.set(Calendar.MONTH, m)
                selectedCalendar.set(Calendar.DAY_OF_MONTH, d)
                dateChosen = true
                binding.editDate.setText(DateUtils.formatDate(selectedCalendar.timeInMillis))
                binding.layoutDate.error = null
            },
            initYear, initMonth, initDay
        )
        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        dialog.datePicker.minDate = todayStart.timeInMillis
        dialog.show()
    }

    private fun showTimePicker() {
        val now = Calendar.getInstance()
        val initHour = if (timeChosen) selectedCalendar.get(Calendar.HOUR_OF_DAY) else now.get(Calendar.HOUR_OF_DAY)
        val initMin = if (timeChosen) selectedCalendar.get(Calendar.MINUTE) else now.get(Calendar.MINUTE)

        TimePickerDialog(
            requireContext(),
            { _, h, m ->
                selectedCalendar.set(Calendar.HOUR_OF_DAY, h)
                selectedCalendar.set(Calendar.MINUTE, m)
                selectedCalendar.set(Calendar.SECOND, 0)
                timeChosen = true
                binding.editTime.setText(DateUtils.formatTime(selectedCalendar.timeInMillis))
            },
            initHour, initMin, false
        ).show()
    }

    private fun onSavePressed() {
        val title = binding.editTitle.text.toString().trim()
        val category = binding.dropdownCategory.text.toString().trim()
        val location = binding.editLocation.text.toString().trim()

        var valid = true
        if (title.isEmpty()) {
            binding.layoutTitle.error = getString(R.string.error_title_required)
            valid = false
        } else {
            binding.layoutTitle.error = null
        }

        if (!dateChosen) {
            binding.layoutDate.error = getString(R.string.error_date_required)
            valid = false
        } else {
            binding.layoutDate.error = null
        }

        if (!valid) {
            Snackbar.make(binding.root, R.string.error_check_fields, Snackbar.LENGTH_SHORT).show()
            return
        }

        if (editingId == 0L && selectedCalendar.timeInMillis < System.currentTimeMillis()) {
            binding.layoutDate.error = getString(R.string.error_past_date)
            Snackbar.make(binding.root, R.string.error_past_date, Snackbar.LENGTH_SHORT).show()
            return
        }

        val event = Event(
            id = editingId,
            title = title,
            category = category.ifBlank { "Other" },
            location = location,
            dateTimeMillis = selectedCalendar.timeInMillis
        )

        if (editingId == 0L) {
            viewModel.saveEvent(event) {
                requireActivity().runOnUiThread {
                    Snackbar.make(binding.root, R.string.event_saved, Snackbar.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.action_edit_to_list)
                }
            }
        } else {
            viewModel.updateEvent(event) {
                requireActivity().runOnUiThread {
                    Snackbar.make(binding.root, R.string.event_updated, Snackbar.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.action_edit_to_list)
                }
            }
        }
    }

    private fun onDeletePressed() {
        viewModel.loadEvent(editingId) { existing ->
            if (existing != null) {
                viewModel.deleteEvent(existing) {
                    requireActivity().runOnUiThread {
                        Snackbar.make(binding.root, R.string.event_deleted, Snackbar.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_edit_to_list)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
