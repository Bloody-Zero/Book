package ru.rsue.kup.bookdepository

import ru.rsue.kup.bookdepository.SingleFragmentActivity

class BookListActivity : SingleFragmentActivity() {

    override fun createFragment() = BookListFragment()
}