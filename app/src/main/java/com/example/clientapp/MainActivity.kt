package com.example.clientapp

import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileReader
import java.io.FileWriter

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView
    private lateinit var btnSaveJson: Button
    private lateinit var btnLoadJson: Button
    private val books = mutableListOf<Book>()
    private val gson = GsonBuilder().setPrettyPrinting().create()
    private lateinit var jsonFile: File

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvResult = findViewById(R.id.tvResult)
        btnSaveJson = findViewById(R.id.btnSaveJson)
        btnLoadJson = findViewById(R.id.btnLoadJson)
        val btnLoadData = findViewById<Button>(R.id.btnLoadData)

        jsonFile = File(getExternalFilesDir(null), "books.json")

        // Изначально кнопки JSON выключены
        btnSaveJson.isEnabled = false
        btnLoadJson.isEnabled = false

        btnLoadData.setOnClickListener {
            tvResult.text = "Загрузка..."
            loadDataFromProvider()
        }

        btnSaveJson.setOnClickListener { saveToJsonFile() }
        btnLoadJson.setOnClickListener { loadFromJsonFile() }
    }

    private fun loadDataFromProvider() {
        try {
            val contentUri = Uri.parse("content://com.example.bookapp.provider/books")
            tvResult.text = "Подключаюсь к: $contentUri\n\n"

            val cursor: Cursor? = contentResolver.query(contentUri, null, null, null, null)

            if (cursor != null) {
                tvResult.append("Курсор получен! Количество записей: ${cursor.count}\n\n")

                books.clear()
                val idColumn = cursor.getColumnIndex("_id")
                val titleColumn = cursor.getColumnIndex("title")
                val authorColumn = cursor.getColumnIndex("author")

                val result = StringBuilder("Книги из провайдера:\n\n")

                while (cursor.moveToNext()) {
                    val id = cursor.getInt(idColumn)
                    val title = cursor.getString(titleColumn)
                    val author = cursor.getString(authorColumn)

                    books.add(Book(id, title, author))
                    result.append("ID: $id\nНазвание: $title\nАвтор: $author\n\n")
                }
                cursor.close()

                tvResult.text = result.toString()

                // ВКЛЮЧАЕМ КНОПКИ JSON
                btnSaveJson.isEnabled = true
                btnLoadJson.isEnabled = true

                Toast.makeText(this, "Загружено ${books.size} книг", Toast.LENGTH_SHORT).show()
            } else {
                tvResult.text = "Не удалось загрузить данные.\nУбедитесь, что приложение BookApp установлено и запущено хотя бы раз."
            }
        } catch (e: Exception) {
            tvResult.text = "Ошибка: ${e.message}\n\nПроверь:\n1. BookApp установлен?\n2. BookApp запускался?\n3. URI правильный?"
            e.printStackTrace()
        }
    }

    private fun saveToJsonFile() {
        try {
            if (books.isEmpty()) {
                Toast.makeText(this, "Нет данных для сохранения. Сначала загрузи книги.", Toast.LENGTH_SHORT).show()
                return
            }

            val jsonString = gson.toJson(books)
            FileWriter(jsonFile).use { it.write(jsonString) }
            tvResult.append("\nJSON сохранён в файл:\n${jsonFile.absolutePath}")
            Toast.makeText(this, "Сохранено ${books.size} книг", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadFromJsonFile() {
        try {
            if (!jsonFile.exists()) {
                Toast.makeText(this, "Файл не найден. Сначала сохраните.", Toast.LENGTH_SHORT).show()
                return
            }

            val reader = FileReader(jsonFile)
            val type = object : TypeToken<List<Book>>() {}.type
            val loadedBooks: List<Book> = gson.fromJson(reader, type)
            reader.close()

            val result = StringBuilder("\nЗагружено из JSON:\n")
            for (book in loadedBooks) {
                result.append("Книга: ${book.title}\nАвтор: ${book.author}\n---\n")
            }
            tvResult.append(result.toString())
            Toast.makeText(this, "Загружено ${loadedBooks.size} книг из JSON", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}