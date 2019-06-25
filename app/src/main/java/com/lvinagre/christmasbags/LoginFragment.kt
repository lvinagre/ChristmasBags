package com.lvinagre.christmasbags

import android.content.Context
import android.os.Bundle
import android.util.Patterns
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat.getSystemService
import androidx.core.content.edit
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import com.lvinagre.christmasbags.databinding.FragmentLoginBinding
import com.lvinagre.christmasbags.viewmodels.LoginViewModel
import kotlinx.android.synthetic.main.fragment_login.*
import kotlinx.android.synthetic.main.fragment_login.view.*
import kotlin.math.log

/*
 * Login fragment to identify the person
 * It saves the name and email into Shared Preferences
 */
class LoginFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val loginViewModel = ViewModelProviders
            .of(this)
            .get(LoginViewModel::class.java)

        // Check if the App is enabled and
        // presents the login form to the user, validates user input and proceeds if everything is OK.
        // ================================================================================================================================================
        val binding = FragmentLoginBinding
            .inflate(inflater, container, false)
            .apply {
                loginViewModel.getEnabled().observe(this@LoginFragment, Observer {
                    loginNotChristmasHolder.visibility = if (!it && loginViewModel.getEnabled().value != null) View.VISIBLE else View.GONE
                    loginLoginform.visibility = if (it && !loginWithStoredLogin(loginViewModel)) View.VISIBLE else View.GONE
                })

                loginSaveUser.setOnClickListener {
                    loginViewModel.setCurrentUser(
                        loginUsername.editText?.text.toString(),
                        loginUserEmail.editText?.text.toString()
                    )

                    if (loginViewModel.validName() && loginViewModel.validEmail())
                        saveLoginInfo(loginViewModel)
                            .run {
                                getSystemService(
                                    it.context,
                                    InputMethodManager::class.java
                                )?.hideSoftInputFromWindow(view?.windowToken, 0)

                                findNavController().navigate(
                                    LoginFragmentDirections.actionLoginFragmentToBagLotteryFragment(
                                        loginViewModel.getUsername().value!!,
                                        loginViewModel.getEmail().value!!
                                    )
                                )
                            }
                    else {
                        if (!loginViewModel.validName()) loginUsername.error =
                            getString(R.string.login_username_invalid) else loginUsername.error = null

                        if (!loginViewModel.validEmail()) loginUserEmail.error =
                            getString(R.string.login_userContact_invalid) else loginUserEmail.error = null
                    }
                }
            }
        return binding.root
        // ================================================================================================================================================
    }

    // Check if the app already has the user info and proceeds if so.
    // ================================================================================================================================================
    private fun loginWithStoredLogin(loginViewModel: LoginViewModel): Boolean {
        val username: String? = context?.getSharedPreferences(getString(R.string.shared_preferences), 0)
            ?.getString(getString(R.string.settings_username), null)

        val email: String? = context?.getSharedPreferences(getString(R.string.shared_preferences), 0)
            ?.getString(getString(R.string.settings_userEmail), null)

        loginViewModel.setCurrentUser(username, email)

        if (loginViewModel.validName() && loginViewModel.validEmail()) {
            this.findNavController().navigate(
                LoginFragmentDirections.actionLoginFragmentToBagLotteryFragment(
                    loginViewModel.getUsername().value!!,
                    loginViewModel.getEmail().value!!
                )
            )
            return true
        }

        return false
    }
    // ================================================================================================================================================

    // Save user info into Shared Preferences
    // ================================================================================================================================================
    private fun saveLoginInfo(loginViewModel: LoginViewModel) {
        context?.getSharedPreferences(context?.getString(R.string.shared_preferences), 0)
            ?.edit {
                loginViewModel.getUsername().value?.let {
                    putString(context?.getString(R.string.settings_username), it)
                }

                loginViewModel.getEmail().value?.let {
                    putString(context?.getString(R.string.settings_userEmail), it)
                }
            }
    }
    // ================================================================================================================================================
}
