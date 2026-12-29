package com.dhruvjaviya.product_management
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val db = DatabaseHelper(this)
        val productNameInput = findViewById<EditText>(R.id.product_name)
        val categorySpinner = findViewById<Spinner>(R.id.category)
        val priceInput = findViewById<EditText>(R.id.price)
        val stockInput = findViewById<EditText>(R.id.stock_quantity)
        val descriptionInput = findViewById<EditText>(R.id.discription)
        val statusGroup = findViewById<RadioGroup>(R.id.status)
        val submitBtn = findViewById<Button>(R.id.submit)
        val updateBtn = findViewById<Button>(R.id.update_data)
        val displayBtn = findViewById<Button>(R.id.see_data)
        val deleteBtn = findViewById<Button>(R.id.delete_data)

        ArrayAdapter.createFromResource(
            this,
            R.array.categories,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            categorySpinner.adapter = adapter
        }

        fun readAndValidateInputs(): ProductInput? {
            val nameText = productNameInput.text.toString().trim()
            val categoryText = categorySpinner.selectedItem?.toString() ?: ""
            val priceText = priceInput.text.toString().trim()
            val stockText = stockInput.text.toString().trim()
            val descriptionText = descriptionInput.text.toString().trim()
            val selectedStatusId = statusGroup.checkedRadioButtonId

            if (nameText.isEmpty() || categoryText.isEmpty() || priceText.isEmpty() ||
                stockText.isEmpty() || selectedStatusId == -1
            ) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                return null
            }

            val priceValue = priceText.toDoubleOrNull()
            if (priceValue == null || priceValue < 0) {
                Toast.makeText(this, "Please enter a valid price", Toast.LENGTH_SHORT).show()
                return null
            }

            val stockValue = stockText.toIntOrNull()
            if (stockValue == null || stockValue < 0) {
                Toast.makeText(this, "Please enter a valid stock quantity", Toast.LENGTH_SHORT).show()
                return null
            }

            val statusText = findViewById<RadioButton>(selectedStatusId).text.toString()
            return ProductInput(
                name = nameText,
                category = categoryText,
                price = priceValue,
                quantity = stockValue,
                description = descriptionText,
                status = statusText
            )
        }

        fun clearInputs() {
            productNameInput.text.clear()
            categorySpinner.setSelection(0)
            priceInput.text.clear()
            stockInput.text.clear()
            descriptionInput.text.clear()
            statusGroup.check(R.id.active)
        }

        submitBtn.setOnClickListener {
            val input = readAndValidateInputs() ?: return@setOnClickListener
            val inserted = db.addProduct(
                input.name,
                input.category,
                input.price,
                input.quantity,
                input.description,
                input.status
            )

            if (inserted) {
                Toast.makeText(this, "Product added successfully", Toast.LENGTH_SHORT).show()
                clearInputs()
                startActivity(Intent(this, display_data::class.java))
            } else {
                Toast.makeText(this, "Failed to add product", Toast.LENGTH_SHORT).show()
            }
        }

        displayBtn.setOnClickListener {
            startActivity(Intent(this, display_data::class.java))
        }

        updateBtn.setOnClickListener {
            val input = readAndValidateInputs() ?: return@setOnClickListener
            val updated = db.updateProduct(
                input.name,
                input.category,
                input.price,
                input.quantity,
                input.description,
                input.status
            )

            if (updated) {
                Toast.makeText(this, "Product updated successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show()
            }
        }

        deleteBtn.setOnClickListener {
            val nameText = productNameInput.text.toString().trim()
            if (nameText.isEmpty()) {
                Toast.makeText(this, "Please enter product name to delete", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val deleted = db.deleteProduct(nameText)
            if (deleted) {
                Toast.makeText(this, "Product deleted successfully", Toast.LENGTH_SHORT).show()
                clearInputs()
            } else {
                Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private data class ProductInput(
        val name: String,
        val category: String,
        val price: Double,
        val quantity: Int,
        val description: String,
        val status: String
    )
}
