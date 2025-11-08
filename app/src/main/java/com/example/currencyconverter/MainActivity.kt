package com.example.currencyconverter

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var editFrom: EditText
    private lateinit var editTo: EditText

    // Hai cờ để tránh việc gọi vòng lặp khi setText
    private var isFromEditing = false
    private var isToEditing = false

    // 💱 Bảng tỷ giá (tạm cố định so với USD)
    private val rates = mapOf(
        "USD" to 1.0,
        "EUR" to 0.92,
        "JPY" to 153.25,
        "VND" to 24500.0,
        "GBP" to 0.79,
        "AUD" to 1.54,
        "CAD" to 1.36,
        "CHF" to 0.88,
        "CNY" to 7.09,
        "KRW" to 1376.0,
        "THB" to 36.5
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ánh xạ các View
        spinnerFrom = findViewById(R.id.spinnerFrom)
        spinnerTo = findViewById(R.id.spinnerTo)
        editFrom = findViewById(R.id.editFrom)
        editTo = findViewById(R.id.editTo)

        // Gán dữ liệu cho Spinner
        val currencies = rates.keys.toList()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        // Mặc định từ USD -> VND
        spinnerFrom.setSelection(currencies.indexOf("USD"))
        spinnerTo.setSelection(currencies.indexOf("VND"))

        // Khi nhập số tiền ở ô From
        editFrom.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!isFromEditing) {
                    isToEditing = true
                    convert(fromFirst = true)
                    isToEditing = false
                }
            }
        })

        // Khi nhập số tiền ở ô To
        editTo.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!isToEditing) {
                    isFromEditing = true
                    convert(fromFirst = false)
                    isFromEditing = false
                }
            }
        })

        // Khi thay đổi loại tiền trong spinner
        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long
            ) {
                convert(true)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerFrom.onItemSelectedListener = listener
        spinnerTo.onItemSelectedListener = listener
    }

    // Hàm chuyển đổi tiền
    private fun convert(fromFirst: Boolean) {
        val from = spinnerFrom.selectedItem.toString()
        val to = spinnerTo.selectedItem.toString()

        val rateFrom = rates[from] ?: 1.0
        val rateTo = rates[to] ?: 1.0

        if (fromFirst) {
            val amount = editFrom.text.toString().toDoubleOrNull() ?: 0.0
            val result = amount * (rateTo / rateFrom)
            editTo.setText("%.2f".format(result))
        } else {
            val amount = editTo.text.toString().toDoubleOrNull() ?: 0.0
            val result = amount * (rateFrom / rateTo)
            editFrom.setText("%.2f".format(result))
        }
    }
}
