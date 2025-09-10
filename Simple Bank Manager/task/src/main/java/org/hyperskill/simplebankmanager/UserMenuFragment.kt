package org.hyperskill.simplebankmanager

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.navigation.fragment.findNavController
import org.hyperskill.simplebankmanager.databinding.FragmentUserMenuBinding

class UserMenuFragment : Fragment() {

    private var _binding: FragmentUserMenuBinding? = null
    private val binding get() = _binding!!

    // Local balance and username variables
    private var balance: Double = 100.0
    private var username: String = "Lara"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Read username and balance from LoginFragment
        arguments?.let {
            username = it.getString(USER_MENU_USERNAME_KEY, username)
            balance = it.getDouble(USER_MENU_BALANCE_KEY, balance)
        }

        // Set welcome message
        binding.userMenuWelcomeTextView.text = getString(R.string.welcome, username)

        // listen to PayBillsFragment updates
        setFragmentResultListener(PayBillsFragment.PAY_BILLS_REQUEST_KEY) { _, bundle ->
            balance = bundle.getDouble(USER_MENU_BALANCE_KEY, balance)
        }
        //listen to TransferFundsFragment updates
        setFragmentResultListener(TransferFundsFragment.TRANSFER_REQUEST_KEY) { _, bundle ->
            balance = bundle.getDouble(USER_MENU_BALANCE_KEY, balance)
        }

        // Navigate to View Balance (When navigating to View Balance, always send the *current* balance)
        binding.userMenuViewBalanceButton.setOnClickListener {
            val args = Bundle().apply {
                putDouble(USER_MENU_BALANCE_KEY, balance)
                putString(USER_MENU_USERNAME_KEY, username)
            }
            findNavController().navigate(
                R.id.action_userMenuFragment_to_viewBalanceFragment,
                args
            )
        }

        // Navigate to Transfer Funds
        binding.userMenuTransferFundsButton.setOnClickListener {
            val args = Bundle().apply {
                putDouble(USER_MENU_BALANCE_KEY, balance)
                putString(USER_MENU_USERNAME_KEY, username)
            }
            findNavController().navigate(R.id.action_userMenuFragment_to_transferFundsFragment, args)
        }

        // Navigate to Calculate Exchange
        binding.userMenuExchangeCalculatorButton.setOnClickListener {
            findNavController().navigate(R.id.action_userMenuFragment_to_calculateExchangeFragment)
        }

        // Navigate to Pay Bills
        binding.userMenuPayBillsButton.setOnClickListener {
            findNavController().navigate(
                R.id.action_userMenuFragment_to_payBillsFragment,
                Bundle().apply { putDouble(USER_MENU_BALANCE_KEY, balance) }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val USER_MENU_BALANCE_KEY = "USER_MENU_BALANCE_KEY"
        const val USER_MENU_USERNAME_KEY = "USER_MENU_USERNAME_KEY"
    }
}