package org.hyperskill.simplebankmanager

import android.icu.text.DecimalFormat
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.navigation.fragment.findNavController
import org.hyperskill.simplebankmanager.UserMenuFragment.Companion.USER_MENU_BALANCE_KEY
import org.hyperskill.simplebankmanager.databinding.FragmentTransferFundsBinding

class TransferFundsFragment : Fragment() {

    private lateinit var binding: FragmentTransferFundsBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Always inflate with container parameter to avoid layout issues
        binding = FragmentTransferFundsBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Use clear setup functions for readability, here all logic is inside the click listener
        binding.transferFundsButton.setOnClickListener {

            var isValid = true

            // --- Validate Account Number ---
            binding.transferFundsAccountEditText.apply {
                if (this.text.isNullOrBlank()) {
                    // Give specific error when field is empty
                    this.error = getString(R.string.account_error)
                    isValid = false
                    return@apply
                }

                if (!isValidAccount(this.text.toString())) {
                    // Regex ensures format like ca1234 or sa5678
                    this.error = getString(R.string.account_error)
                    isValid = false
                }
            }

            // --- Validate Amount ---
            binding.transferFundsAmountEditText.apply {
                if (this.text.isNullOrBlank()) {
                    // Prevents crash when converting empty string to Double
                    this.error = getString(R.string.amount_error)
                    isValid = false
                    return@apply
                }

                if (!(this.text.toString().toDouble() > 0.00)) {
                    // Amount must be strictly greater than zero
                    this.error = getString(R.string.amount_error)
                    isValid = false
                }
            }

            if (!isValid) return@setOnClickListener

            // --- Continue with transfer ---
            tryToDoTransfer()
        }
    }

    // Always format money with two decimals
    @RequiresApi(Build.VERSION_CODES.N)
    private fun makeDoubleFormat(balance: Double): String =
        DecimalFormat("0.00").format(balance)

    @RequiresApi(Build.VERSION_CODES.N)
    private fun tryToDoTransfer() {
        // Get current balance
        val realBalance =
            arguments?.getDouble(USER_MENU_BALANCE_KEY, 100.0) ?: 100.0

            val transferAmount = binding.transferFundsAmountEditText.text.toString().toDouble()

            if (transferAmount > realBalance) {
                // Show error if insufficient funds
                Toast.makeText(
                    requireContext(),
                    getString(
                        R.string.not_enough_funds_to_transfer,
                        makeDoubleFormat(transferAmount)
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                // Success case, update balance and notify user
                Toast.makeText(
                    requireContext(),
                    getString(
                        R.string.transferred_to_account,
                        makeDoubleFormat(transferAmount),
                        binding.transferFundsAccountEditText.text
                    ),
                    Toast.LENGTH_LONG
                ).show()

                val resultBalance = realBalance - transferAmount

                // Send back updated balance using Fragment Result API
                setFragmentResult(
                    TRANSFER_REQUEST_KEY,
                    bundleOf(USER_MENU_BALANCE_KEY to resultBalance)
                )
                // Navigate back to UserMenuFragment after transfer
                findNavController().popBackStack()
        }
    }

    //Regex to enforce account formats (ca1234 or sa5678)
    private val patternCheckingAccount = Regex("^${PREFIX_CHECKING_ACCOUNT}\\d{4}$")
    private val patternSavingAccount = Regex("^${PREFIX_SAVING_ACCOUNT}\\d{4}$")

    private fun isValidAccount(input: String) =
        patternCheckingAccount.matches(input) || patternSavingAccount.matches(input)

    companion object {
        private const val PREFIX_SAVING_ACCOUNT = "sa"
        private const val PREFIX_CHECKING_ACCOUNT = "ca"

        private const val TRANSFER_FUNDS_DEFAULT_BALANCE = 0.00
        const val TRANSFER_REQUEST_KEY = "transfer_request_key"
    }
}