package ru.rsue.kup.bookdepository

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ru.rsue.sainov.bookdepository.R
import java.text.SimpleDateFormat
import java.util.Locale

class BookListFragment : Fragment() {

    private lateinit var bookRecyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private var adapter: BookAdapter? = null
    private var subtitleVisible = false
    private var loadDataFinished = false

    companion object {
        private const val SAVED_SUBTITLE_VISIBLE = "subtitle"
        private const val LOAD_DATA = "loadDataFinished"
        private const val TAG = "BookListFragment"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_book_list, container, false)

        bookRecyclerView = view.findViewById(R.id.book_recycler_view)
        progressBar = view.findViewById(R.id.progressBar)
        bookRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        if (savedInstanceState != null) {
            subtitleVisible = savedInstanceState.getBoolean(SAVED_SUBTITLE_VISIBLE)
            loadDataFinished = savedInstanceState.getBoolean(LOAD_DATA, false)
        }

        if (loadDataFinished) {
            updateUI()
        } else {
            loadData()
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        if (loadDataFinished) {
            updateUI()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(SAVED_SUBTITLE_VISIBLE, subtitleVisible)
        outState.putBoolean(LOAD_DATA, loadDataFinished)
    }

    private fun loadData() {
        progressBar.visibility = View.VISIBLE
        BookLab.get(requireActivity()).loadBooks {
            progressBar.visibility = View.GONE
            loadDataFinished = true
            updateUI()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        inflater.inflate(R.menu.fragment_book_list, menu)

        val subtitleItem = menu.findItem(R.id.menu_item_show_subtitle)
        subtitleItem.title = if (subtitleVisible)
            getString(R.string.hide_subtitle)
        else
            getString(R.string.show_subtitle)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_item_new_book -> {
                val book = Book()
                book.title = "Новая книга"
                Log.d("BookListFragment", "Creating new book")

                // Добавляем книгу локально
                BookLab.get(requireActivity()).addBook(book) { createdBook ->
                    Log.d("BookListFragment", "Book created with ID: ${createdBook.id}")
                    val intent = BookPagerActivity.newIntent(requireActivity(), createdBook.id)
                    startActivity(intent)
                    updateUI()
                }
                true
            }
            R.id.menu_item_show_subtitle -> {
                subtitleVisible = !subtitleVisible
                updateSubtitle()
                requireActivity().invalidateOptionsMenu()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun updateUI() {
        val books = BookLab.get(requireActivity()).books
        if (adapter == null) {
            adapter = BookAdapter(books)
            bookRecyclerView.adapter = adapter
        } else {
            adapter?.notifyDataSetChanged()
        }
        updateSubtitle()
    }

    private fun updateSubtitle() {
        val bookCount = BookLab.get(requireActivity()).books.size
        val subtitle = if (subtitleVisible)
            getString(R.string.subtitle_format, bookCount)
        else
            null
        (activity as? AppCompatActivity)?.supportActionBar?.subtitle = subtitle
    }

    private inner class BookAdapter(private val books: List<Book>) :
        RecyclerView.Adapter<BookHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.list_item_book, parent, false)
            return BookHolder(view)
        }

        override fun onBindViewHolder(holder: BookHolder, position: Int) =
            holder.bind(books[position])

        override fun getItemCount() = books.size
    }

    private inner class BookHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView), View.OnClickListener {

        private lateinit var book: Book
        private val titleTextView: TextView = itemView.findViewById(R.id.list_item_book_title_text_view)
        private val dateTextView: TextView = itemView.findViewById(R.id.list_item_book_date_text_view)
        private val readedCheckBox: CheckBox = itemView.findViewById(R.id.list_item_book_readed_check_box)

        init {
            itemView.setOnClickListener(this)
        }

        fun bind(book: Book) {
            this.book = book
            titleTextView.text = book.title
            dateTextView.text = SimpleDateFormat("dd MMMM yyyy", Locale("ru")).format(book.date)
            readedCheckBox.isChecked = book.isReaded
            readedCheckBox.isEnabled = false
        }

        override fun onClick(v: View?) {
            startActivity(BookPagerActivity.newIntent(requireContext(), book.id))
        }
    }
}