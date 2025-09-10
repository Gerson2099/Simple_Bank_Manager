package org.hyperskill.simplebankmanager

import android.icu.text.DecimalFormat
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import org.hyperskill.simplebankmanager.UserMenuFragment.Companion.USER_MENU_BALANCE_KEY
import org.hyperskill.simplebankmanager.databinding.FragmentViewBalanceBinding


class ViewBalanceFragment : Fragment() {

    private var _binding: FragmentViewBalanceBinding? = null
    private val binding get() = _binding!!

    //default balance must be 100.0 if nothing is passed
    private var balance: Double = 100.0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        //Use view binding to access TextViews safely
        _binding = FragmentViewBalanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Always read latest balance from arguments (default = 100.0)
        balance = arguments?.getDouble(USER_MENU_BALANCE_KEY, 100.0) ?: 100.0

        updateUI()

        // Listen to PayBillsFragment result updates
        setFragmentResultListener(PayBillsFragment.PAY_BILLS_REQUEST_KEY) { _, bundle ->
            balance = bundle.getDouble(USER_MENU_BALANCE_KEY, balance)
            updateUI()
        }

        // Listen to TransferFundsFragment result updates
        setFragmentResultListener(TransferFundsFragment.TRANSFER_REQUEST_KEY) { _, bundle ->
            balance = bundle.getDouble(USER_MENU_BALANCE_KEY, balance)
            updateUI()
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun formatBalance(): String = "$${DecimalFormat("0.00").format(balance)}"

    @RequiresApi(Build.VERSION_CODES.N)
    private fun updateUI() {
        // Set the label text to exactly "Balance:"
        binding.viewBalanceLabelTextView.text = getString(R.string.balance_title)

        // Set the amount formatted as currency
        binding.viewBalanceAmountTextView.text = formatBalance()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}