package com.wan.login.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.wan.core.ext.showToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * @author FQH
 * Create at 2020/6/23.
 */
@AndroidEntryPoint
class LoginFragment : Fragment() {

    private val mViewModel by viewModels<LoginViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                LoginScreenTheme {
                    LoginScreen(
                        viewModel = mViewModel,
                        onNavigateToRegister = {
                            findNavController().navigate(
                                LoginFragmentDirections.actionLoginFragmentToRegisterFragment(
                                    mViewModel.userName.get()
                                )
                            )
                        },
                        onNavigateUp = { activity?.finish() }
                    )
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            mViewModel.navigateToRegister.collect {
                findNavController().navigate(
                    LoginFragmentDirections.actionLoginFragmentToRegisterFragment(
                        mViewModel.userName.get()
                    )
                )
            }
        }
        mViewModel.uiState.observe(viewLifecycleOwner) {
            if (it.showProgress) {
                // progress
            }
            it.showSuccess?.let {
                activity?.finish()
            }
            it.showError?.let { errorMsg ->
                showToast(errorMsg)
            }
        }
    }
}
