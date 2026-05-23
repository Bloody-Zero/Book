package ru.rsue.kup.bookdepository

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import ru.rsue.sainov.bookdepository.R
import java.util.UUID

class BookPagerActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var books: List<Book>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_pager)

        val bookId = intent.getSerializableExtra(EXTRA_BOOK_ID) as UUID

        viewPager = findViewById(R.id.activity_book_pager_view_pager)

        books = BookLab.get(this).books

        var currentIndex = 0
        for (i in books.indices) {
            if (books[i].id == bookId) {
                currentIndex = i
                break
            }
        }

        viewPager.adapter = ViewPagerAdapter(this)
        viewPager.currentItem = currentIndex
    }

    private inner class ViewPagerAdapter(fa: AppCompatActivity) :
        FragmentStateAdapter(fa) {

        override fun getItemCount(): Int = books.size

        override fun createFragment(position: Int): Fragment {
            return BookFragment.newInstance(books[position].id)
        }
    }

    companion object {
        private const val EXTRA_BOOK_ID = "ru.rsue.sainov.bookdepository.book_id"

        fun newIntent(context: Context, bookId: UUID): Intent {
            return Intent(context, BookPagerActivity::class.java).apply {
                putExtra(EXTRA_BOOK_ID, bookId)
            }
        }
    }
}