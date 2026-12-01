package com.wan.login.ui.register

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.wan.core.ext.showToast
import dagger.hilt.android.AndroidEntryPoint

/**
 * @author FQH
 * Create at 2020/6/23.
 */
@AndroidEntryPoint
class RegisterFragment : Fragment() {

    private val mViewModel by viewModels<RegisterViewModel>()
    private val args: RegisterFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mViewModel.userName.set(args.account)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                RegisterScreenTheme {
                    RegisterScreen(
                        viewModel = mViewModel,
                        initialAccount = args.account.orEmpty(),
                        onNavigateUp = { findNavController().navigateUp() }
                    )
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewModel.uiState.observe(viewLifecycleOwner) {
            if (it.showProgress) {
                // progress
            }
            it.showSuccess?.let {
                findNavController().navigateUp()
            }
            it.showError?.let { errorMsg ->
                showToast(errorMsg)
            }
        }
    }
}
