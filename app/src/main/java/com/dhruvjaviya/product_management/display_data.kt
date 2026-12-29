package com.dhruvjaviya.product_management

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class display_data : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_display_data)

        val db = DatabaseHelper(this)
        val allData = db.getProduct()

        val resultTextView = findViewById<TextView>(R.id.show_text)
        resultTextView.text = allData.ifEmpty { "No products found" }
    }
}



