package com.example.converter

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.converter.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val currencies = arrayOf("RUB", "USD", "EUR")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()

        binding.convertButton.setOnClickListener {
            convert()
        }
    }

    private fun setupSpinners() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.fromSpinner.adapter = adapter
        binding.toSpinner.adapter = adapter
    }

    private fun convert() {
        val amountStr = binding.amountEditText.text.toString()
        val usdRateStr = binding.usdRateEditText.text.toString()
        val eurRateStr = binding.eurRateEditText.text.toString()

        val amount = amountStr.toDoubleOrNull()
        val usdRate = usdRateStr.toDoubleOrNull()
        val eurRate = eurRateStr.toDoubleOrNull()

        // Валидация
        if (amount == null || amount < 0) {
            showError("Введите корректную положительную сумму")
            return
        }
        if (usdRate == null || usdRate <= 0 || eurRate == null || eurRate <= 0) {
            showError("Введите корректные курсы валют")
            return
        }

        val fromCurrency = binding.fromSpinner.selectedItem.toString()
        val toCurrency = binding.toSpinner.selectedItem.toString()

        if (fromCurrency == toCurrency) {
            displayResult(amount, toCurrency)
            return
        }

        // Конвертация через RUB
        // 1. Переводим в RUB
        val inRub = when (fromCurrency) {
            "USD" -> amount * usdRate
            "EUR" -> amount * eurRate
            else -> amount // RUB
        }

        // 2. Переводим из RUB в целевую
        val result = when (toCurrency) {
            "USD" -> inRub / usdRate
            "EUR" -> inRub / eurRate
            else -> inRub // RUB
        }

        displayResult(result, toCurrency)
    }

    private fun displayResult(value: Double, currency: String) {
        binding.resultTextView.text = String.format(Locale.US, "Результат: %.2f %s", value, currency)
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
