package ru.rsue.kup.bookdepository

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class BookLab private constructor() {

    var books: MutableList<Book> = mutableListOf()

    // Добавление книги (локально)
    fun addBook(book: Book, onComplete: (Book) -> Unit = {}) {
        Log.d("BookLab", "addBook called: ${book.title}")
        books.add(book)
        onComplete(book)
    }

    // Обновление книги (локально)
    fun updateBook(book: Book, onComplete: (Book) -> Unit = {}) {
        Log.d("BookLab", "updateBook called: ${book.title}")
        val index = books.indexOfFirst { it.id == book.id }
        if (index != -1) {
            books[index] = book
        }
        onComplete(book)
    }

    // Удаление книги (локально)
    fun deleteBook(book: Book) {
        Log.d("BookLab", "deleteBook called: ${book.title}")
        books.removeAll { it.id == book.id }
    }

    // Получение книги по ID
    fun getBook(id: UUID): Book? = books.find { it.id == id }

    // Загрузка книг (теперь просто инициализирует пустой список или демо-данные)
    fun loadBooks(onComplete: () -> Unit = {}) {
        CoroutineScope(Dispatchers.Default).launch {
            // Здесь можно добавить загрузку из SharedPreferences/Room в будущем
            // Пока просто эмулируем небольшую задержку
            Thread.sleep(300)

            withContext(Dispatchers.Main) {
                // Опционально: добавить демо-данные для теста
                /*
                if (books.isEmpty()) {
                    books.add(Book().apply {
                        title = "Пример книги"
                        date = java.util.Date()
                        isReaded = false
                    })
                }
                */
                onComplete()
            }
        }
    }

    companion object {
        private var INSTANCE: BookLab? = null

        fun get(context: Context): BookLab {
            if (INSTANCE == null) {
                INSTANCE = BookLab()
            }
            return INSTANCE!!
        }
    }
}