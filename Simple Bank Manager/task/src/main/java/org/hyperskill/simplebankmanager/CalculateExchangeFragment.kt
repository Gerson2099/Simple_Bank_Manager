package org.hyperskill.simplebankmanager

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import org.hyperskill.simplebankmanager.databinding.FragmentCalculateExchangeBinding
import java.text.DecimalFormat

class CalculateExchangeFragment : Fragment() {

    private lateinit var binding: FragmentCalculateExchangeBinding

    private val defaultMap = mapOf(
        "EUR" to mapOf("GBP" to 0.5, "USD" to 2.0),
        "GBP" to mapOf("EUR" to 2.0, "USD" to 4.0),
        "USD" to mapOf("EUR" to 0.5, "GBP" to 0.25)
    )

    private lateinit var exchangeMap: Map<String, Map<String, Double>>
    private val currencies = listOf("EUR", "GBP", "USD")
    private val currencySymbols = mapOf("EUR" to "€", "GBP" to "£", "USD" to "$")

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCalculateExchangeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Retrieve exchangeMap from intent or use default
        exchangeMap =
            (requireActivity().intent.extras?.getSerializable("exchangeMap") as? Map<String, Map<String, Double>>)
                ?: defaultMap

        setupSpinners()
        setupButton()
    }

    private fun setupSpinners() {
        val currencies = listOf("EUR", "GBP", "USD")

        // Step 4.3: Fill spinners with currency options
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.calculateExchangeFromSpinner.adapter = adapter
        binding.calculateExchangeToSpinner.adapter = adapter

        // --- Step 4.4: Create a helper function to ensure currencies are not equal ---
        fun validateDifferentCurrencies(changedSpinner: String) {
            val fromCurrency = binding.calculateExchangeFromSpinner.selectedItem as String
            val toCurrency = binding.calculateExchangeToSpinner.selectedItem as String

            if (fromCurrency == toCurrency) {
                Toast.makeText(requireContext(), "Cannot convert to same currency", Toast.LENGTH_SHORT).show()

                // If conflict, move the spinner that did NOT trigger the change
                if (changedSpinner == "from") {
                    val newIndex = (binding.calculateExchangeToSpinner.selectedItemPosition + 1) % currencies.size
                    binding.calculateExchangeToSpinner.setSelection(newIndex)
                } else {
                    val newIndex = (binding.calculateExchangeFromSpinner.selectedItemPosition + 1) % currencies.size
                    binding.calculateExchangeFromSpinner.setSelection(newIndex)
                }
            }
        }

        // Step 4.5: Add listener for "from" spinner
        binding.calculateExchangeFromSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                validateDifferentCurrencies("from")
            }

            override fun onNothingSelected(parent: AdapterView<*>) { }
        }

        // Step 4.6: Add listener for "to" spinner
        binding.calculateExchangeToSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                validateDifferentCurrencies("to")
            }

            override fun onNothingSelected(parent: AdapterView<*>) { }
        }
    }

    private fun setupButton() {
        binding.calculateExchangeButton.setOnClickListener {
            val fromCurrency = binding.calculateExchangeFromSpinner.selectedItem as String
                ?: return@setOnClickListener
            val toCurrency = binding.calculateExchangeToSpinner.selectedItem as String
                ?: return@setOnClickListener
            val amountText = binding.calculateExchangeAmountEditText.text.toString()

            if (amountText.isBlank()) {
                Toast.makeText(requireContext(), "Enter amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountText.toDouble()
            val rate = exchangeMap[fromCurrency]?.get(toCurrency) ?: 1.0
            val converted = amount * rate

            // --- Step 1: Symbols for each currency ---
            val fromSymbol = when (fromCurrency) {
                "EUR" -> "€"
                "GBP" -> "£"
                "USD" -> "$"
                else -> ""
            }

            val toSymbol = when (toCurrency) {
                "EUR" -> "€"
                "GBP" -> "£"
                "USD" -> "$"
                else -> ""
            }

            // --- Step 2: Format both numbers with 2 decimals ---
            val formattedInput = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                DecimalFormat("0.00").format(amount)
            } else {
                "%.2f".format(amount)
            }

            val formattedConverted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                DecimalFormat("0.00").format(converted)
            } else {
                "%.2f".format(amount)
            }

            // --- Step 3: Build final text ---
            // Example: "€350.00 = £175.00"
            val resultText = "$fromSymbol$formattedInput = $toSymbol$formattedConverted"
            binding.calculateExchangeDisplayTextView.text = resultText
        }
    }
}