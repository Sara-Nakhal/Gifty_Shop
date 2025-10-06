package com.app.giftyshop.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.app.giftyshop.R
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.*

class LoginFragment : Fragment() {
    private lateinit var auth: FirebaseAuth
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.giftylogin, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = FirebaseAuth.getInstance()

        etEmail = view.findViewById(R.id.etEmail)
        etPassword = view.findViewById(R.id.etPassword)
        val btnLogin = view.findViewById<Button>(R.id.btnLogin)
        val btnGoSignUp = view.findViewById<Button>(R.id.btnGoSignUp)

        arguments?.getString("prefillEmail")?.let { etEmail.setText(it) }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass  = etPassword.text.toString().trim()

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(requireContext(), "أدخل البريد وكلمة المرور", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnLogin.isEnabled = false

            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener {
                    btnLogin.isEnabled = true
                    navigateHome()
                }
                .addOnFailureListener { e ->
                    btnLogin.isEnabled = true
                    Toast.makeText(requireContext(), mapAuthError(e), Toast.LENGTH_LONG).show()
                }
        }

        btnGoSignUp.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_signup)
        }
    }

    private fun navigateHome() {
        val opts = NavOptions.Builder()
            .setPopUpTo(R.id.loginFragment, true)
            .build()
        view?.post {
            if (!isAdded) return@post
            findNavController().navigate(R.id.homeFragment, null, opts)
        }
    }

    private fun mapAuthError(ex: Exception): String = when (ex) {
        is FirebaseAuthInvalidCredentialsException -> when (ex.errorCode) {
            "ERROR_INVALID_EMAIL"  -> "صيغة البريد الإلكتروني غير صحيحة."
            "ERROR_WRONG_PASSWORD" -> "كلمة المرور غير صحيحة."
            else                   -> "بيانات الدخول غير صحيحة."
        }
        is FirebaseAuthInvalidUserException -> when (ex.errorCode) {
            "ERROR_USER_NOT_FOUND" -> "لا يوجد حساب بهذا البريد."
            "ERROR_USER_DISABLED"  -> "هذا الحساب معطّل."
            else                   -> "بيانات الحساب غير صحيحة."
        }
        is FirebaseNetworkException -> "تحقّق من اتصال الإنترنت."
        is FirebaseAuthException -> when (ex.errorCode) {
            "ERROR_TOO_MANY_REQUESTS"      -> "محاولات كثيرة! حاول لاحقًا."
            "ERROR_OPERATION_NOT_ALLOWED"  -> "تسجيل الدخول بالبريد معطَّل من الإعدادات."
            else                           -> "تعذّر تسجيل الدخول، حاول مرة أخرى."
        }
        else -> "حدث خطأ غير متوقع. حاول مرة أخرى."
    }
}
