package org.hyperskill.simplebankmanager

import android.app.AlertDialog
import android.icu.text.DecimalFormat
import android.os.Build
import android.os.Bundle
import androidx.activity.addCallback
import androidx.annotation.RequiresApi
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.setFragmentResult
import androidx.navigation.fragment.findNavController
import org.hyperskill.simplebankmanager.UserMenuFragment.Companion.USER_MENU_BALANCE_KEY
import org.hyperskill.simplebankmanager.databinding.FragmentPayBillsBinding

class PayBillsFragment : Fragment() {

    private var _binding: FragmentPayBillsBinding? = null
    private val binding get() = _binding!!

    // Default bill info map (used if none is provided via intent extras)
    private val defaultBillInfoMap = mapOf(
        "ELEC" to Triple("Electricity", "ELEC", 45.0),
        "GAS" to Triple("Gas", "GAS", 20.0),
        "WTR" to Triple("Water", "WTR", 25.5)
    )

    // We'll fetch the map in onViewCreated
    private lateinit var billInfoMap: Map<String, Triple<String, String, Double>>

    // balance local state (will be updated on successful payment)
    private var balance: Double = 0.0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentPayBillsBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Read the incoming billInfo map from activity intent extras (if tests inject it)
        @Suppress("UNCHECKED_CAST")
        billInfoMap =
            (requireActivity().intent.extras?.getSerializable("billInfo") as? Map<String, Triple<String, String, Double>>)
                ?: defaultBillInfoMap

        // Read the current balance passed by UserMenuFragment via arguments (fallback 100.0)
        balance = arguments?.getDouble(USER_MENU_BALANCE_KEY, 100.0) ?: 100.0

        // Set up button click
        binding.payBillsShowBillInfoButton.setOnClickListener {
            onShowBillInfoClicked()
        }

        // Add callback for back button press
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            // If back button is pressed
            findNavController().navigate(R.id.action_payBillsFragment_to_userMenuFragment)
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun onShowBillInfoClicked() {
        // Read user input from EditText and normalize the code (trim and uppercase)
        val rawCode = binding.payBillsCodeInputEditText.text.toString().trim()
        val code = rawCode.uppercase()

        if (code.isEmpty()) {
            // If empty we treat as "not found" per tests - show Wrong code error dialog
            showWrongCodeDialog()
            return
        }

        val triple = billInfoMap[code]
        if (triple == null) {
            // Show Error dialog with message "Wrong code" and positive button "Ok"
            showWrongCodeDialog()
            return
        }

        // The triple contains (billName, billCode, billAmount)
        val billName = triple.first
        val billCode = triple.second
        val billAmount = triple.third

        // Format amount with two decimals and trailing dollar sign (as tests expect "45.00$")
        val amountFormatted = DecimalFormat("0.00").format(billAmount)

        // Build the multi-line message exactly as required:
        // Name: $billName
        // BillCode: $billCode
        // Amount: $billAmount$

        val message = "Name: $billName\nBillCode: $billCode\nAmount: $${amountFormatted}"

        // Show Bill info dialog with Confirm and Cancel
        AlertDialog.Builder(requireContext())
            .setTitle("Bill info")
            .setMessage(message)
            .setPositiveButton("Confirm") { dialog, _ ->
                // When Confirm is clicked, check funds
                dialog.dismiss() // close the bill info dialog first
                onConfirmBillPayment(billName, billAmount)
            }

            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showWrongCodeDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Error")
            .setMessage("Wrong code")
            .setPositiveButton("Ok") { dialog, _ -> dialog.dismiss() }.show()
    }

    private fun onConfirmBillPayment(billName: String, billAmount: Double) {
        // If not enough funds show Error dialog with "Not enough funds"
        if (billAmount > balance) {
            // Show Error dialog "Not enough funds" with Ok button
            AlertDialog.Builder(requireContext())
                .setTitle("Error")
                .setMessage("Not enough funds")
                .setPositiveButton("Ok") { dialog, _ -> dialog.dismiss() }.show()
            return
        }

        // Enough funds -> subtract and send updated balance back to UserMenuFragment
        balance -= billAmount

        // Show a toast message: "Payment for bill $billName, was successful"
        Toast.makeText(requireContext(), "Payment for bill $billName, was successful", Toast.LENGTH_SHORT).show()

        // Use Fragment Result API to send updated balance back to UserMenuFragment
        setFragmentResult(PAY_BILLS_REQUEST_KEY, bundleOf(USER_MENU_BALANCE_KEY to balance))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        // Result key for pay bills (UserMenuFragment should listen for this)
        const val PAY_BILLS_REQUEST_KEY = "pay_bills_request_key"
    }
}