package ru.rsue.kup.bookdepository

import android.app.Dialog
import android.os.Bundle
import android.widget.DatePicker
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import ru.rsue.sainov.bookdepository.R
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar

class DatePickerFragment : DialogFragment() {

    private lateinit var datePicker: DatePicker

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val date = arguments?.getSerializable(ARG_DATE) as Date

        val calendar = Calendar.getInstance()
        calendar.time = date
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val view = layoutInflater.inflate(R.layout.dialog_date, null)
        datePicker = view.findViewById(R.id.dialog_date_date_picker)
        datePicker.init(year, month, day, null)

        return AlertDialog.Builder(requireActivity())
            .setView(view)
            .setTitle(R.string.date_picker_title)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val selectedDate = GregorianCalendar(
                    datePicker.year,
                    datePicker.month,
                    datePicker.dayOfMonth
                ).time
                sendResult(selectedDate)
            }
            .create()
    }

    private fun sendResult(date: Date) {
        val result = Bundle().apply {
            putSerializable(EXTRA_DATE, date)
        }
        setFragmentResult(REQUEST_DATE, result)
    }

    companion object {
        const val REQUEST_DATE = "REQUEST_DATE"
        const val EXTRA_DATE = "ru.rsue.sainov.bookdepository.date"
        private const val ARG_DATE = "date"

        fun newInstance(date: Date): DatePickerFragment {
            return DatePickerFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ARG_DATE, date)
                }
            }
        }
    }
}