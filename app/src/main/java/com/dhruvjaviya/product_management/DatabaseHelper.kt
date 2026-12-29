package com.dhruvjaviya.product_management

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "product", null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE product(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "category TEXT, " +
                "price REAL, " +
                "quantity INTEGER, " +
                "discription TEXT, " +
                "status TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS product")
        onCreate(db)
    }

    fun addProduct(
        name: String,
        category: String,
        price: Double,
        quantity: Int,
        discription: String,
        status: String
    ): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", name)
            put("category", category)
            put("price", price)
            put("quantity", quantity)
            put("discription", discription)
            put("status", status)
        }
        val result = db.insert("product", null, values)
        return result != -1L
    }

    fun getProduct(): String {
        val db = readableDatabase
        val data = StringBuilder()

        db.rawQuery("SELECT * FROM product", null).use { cursor ->
            while (cursor.moveToNext()) {
                data.append("ID: ").append(cursor.getInt(0)).append("\n")
                    .append("Name: ").append(cursor.getString(1)).append("\n")
                    .append("Category: ").append(cursor.getString(2)).append("\n")
                    .append("Price: ").append(cursor.getDouble(3)).append("\n")
                    .append("Stock: ").append(cursor.getInt(4)).append("\n")
                    .append("Description: ").append(cursor.getString(5)).append("\n")
                    .append("Status: ").append(cursor.getString(6)).append("\n\n")
            }
        }
        return data.toString().trim()
    }

    fun updateProduct(
        name: String,
        category: String,
        price: Double,
        quantity: Int,
        discription: String,
        status: String
    ): Boolean {
        val values = ContentValues().apply {
            put("name", name)
            put("category", category)
            put("price", price)
            put("quantity", quantity)
            put("discription", discription)
            put("status", status)
        }
        val result = writableDatabase.update("product", values, "name=?", arrayOf(name))
        return result > 0
    }

    fun deleteProduct(name: String): Boolean {
        val result = writableDatabase.delete("product", "name=?", arrayOf(name))
        return result > 0
    }
}