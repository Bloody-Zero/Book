package ru.rsue.kup.bookdepository

import java.util.Date
import java.util.UUID

class Book {
    var id: UUID = UUID.randomUUID()
    var title: String = ""
    var date: Date = Date()
    var isReaded: Boolean = false
}