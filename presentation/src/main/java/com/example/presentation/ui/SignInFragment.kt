package com.example.presentation.ui

import android.content.Intent
import android.os.Bundle
import android.text.InputFilter
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.presentation.R
import com.example.presentation.databinding.FragmentSigninBinding

class SignInFragment : Fragment() {

    private var _binding: FragmentSigninBinding? = null
    private val binding get() = _binding!!

    private val noCyrillicFilter: InputFilter = InputFilter { source, start, end, _, _, _ ->
        for (i in start..<end) {
            if (source[i] in 'а'..'я' || source[i] in 'А'..'Я') {
                return@InputFilter ""
            }
        }
        null
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentSigninBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        with(binding) {
            emailEt.filters = arrayOf(noCyrillicFilter)
            emailEt.doOnTextChanged { _, _, _, _ ->
                showSignInBtn()
            }
            passwordEt.doOnTextChanged { _, _, _, _ ->
                showSignInBtn()
            }

            signInBtn.setOnClickListener {
                val navController = findNavController()
                navController.navigate(R.id.action_navigation_sign_in_to_navigation_home)
                navController.graph.setStartDestination(R.id.navigation_home)
            }

            vkBtn.setOnClickListener { goToVk() }
            odkBtn.setOnClickListener { goToOdk() }
        }
    }

    private fun showSignInBtn() {
        with(binding) {
            binding.signInBtn.isEnabled =
                isValidEmail(emailEt.text.toString()) && passwordEt.text.isNotEmpty()
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }


    private fun goToVk() {
        val intent =
            Intent(Intent.ACTION_VIEW, getString(R.string.vk_url).toUri())
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        requireContext().startActivity(intent)
    }

    private fun goToOdk() {
        val intent =
            Intent(Intent.ACTION_VIEW, getString(R.string.odk_url).toUri())
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        requireContext().startActivity(intent)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}