package ru.rsue.kup.bookdepository

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import ru.rsue.sainov.bookdepository.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class BookFragment : Fragment() {

    private lateinit var book: Book
    private lateinit var titleField: EditText
    private lateinit var dateButton: Button
    private lateinit var readedCheckBox: CheckBox
    private val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("ru"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
        val bookId = arguments?.getSerializable(ARG_BOOK_ID) as UUID
        book = BookLab.get(requireContext()).getBook(bookId)!!
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_book, container, false)

        titleField = view.findViewById(R.id.book_title)
        dateButton = view.findViewById(R.id.book_date)
        readedCheckBox = view.findViewById(R.id.book_readed)

        dateButton.text = dateFormat.format(book.date)
        dateButton.setOnClickListener {
            val dialog = DatePickerFragment.newInstance(book.date)
            childFragmentManager.setFragmentResultListener(
                DatePickerFragment.REQUEST_DATE,
                viewLifecycleOwner
            ) { _, bundle ->
                book.date = bundle.getSerializable(DatePickerFragment.EXTRA_DATE) as Date
                dateButton.text = dateFormat.format(book.date)
            }
            dialog.show(childFragmentManager, "DatePicker")
        }

        titleField.setText(book.title)
        titleField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                book.title = s.toString()
            }
        })

        readedCheckBox.isChecked = book.isReaded
        readedCheckBox.setOnCheckedChangeListener { _, isChecked ->
            book.isReaded = isChecked
        }

        return view
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.fragment_book, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.menu_item_save -> {
            BookLab.get(requireContext()).updateBook(book) { updatedBook ->
                book = updatedBook
                Toast.makeText(requireContext(), "Книга сохранена", Toast.LENGTH_SHORT).show()
                requireActivity().finish()
            }
            true
        }
        R.id.menu_item_delete -> {
            BookLab.get(requireContext()).deleteBook(book)
            Toast.makeText(requireContext(), "Книга удалена", Toast.LENGTH_SHORT).show()
            requireActivity().finish()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    companion object {
        private const val ARG_BOOK_ID = "book_id"

        fun newInstance(bookId: UUID) = BookFragment().apply {
            arguments = Bundle().apply {
                putSerializable(ARG_BOOK_ID, bookId)
            }
        }
    }
}