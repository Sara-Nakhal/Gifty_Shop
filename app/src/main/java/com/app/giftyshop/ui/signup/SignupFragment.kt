package com.app.giftyshop.ui.signup

import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.text.method.DigitsKeyListener
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.app.giftyshop.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import java.util.Locale

class SignupFragment : Fragment() {
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.giftysignup, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = FirebaseAuth.getInstance()
        auth.currentUser?.let { auth.signOut() }

        val etName = view.findViewById<EditText>(R.id.etName)
        val etPhone = view.findViewById<EditText>(R.id.etPhone)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val etPassword = view.findViewById<EditText>(R.id.etPassword)
        val btnSignUp = view.findViewById<Button>(R.id.btnSignUp)
        val btnBackLogin = view.findViewById<Button>(R.id.btnBackLogin)

        etPhone.filters = arrayOf(InputFilter.LengthFilter(10))
        etPhone.keyListener = DigitsKeyListener.getInstance("0123456789")
        etPhone.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val digits = normalizeDigits(s?.toString().orEmpty()).filter { it.isDigit() }
                etPhone.error = when {
                    digits.isEmpty() -> null
                    digits.length < 10 -> "رقم الهاتف يجب أن يكون 10 أرقام"
                    digits.length == 10 -> null
                    else -> "الحد الأقصى 10 أرقام"
                }
            }
        })

        btnSignUp.setOnClickListener {
            val name = etName.text.toString().trim()
            val phoneRaw = etPhone.text.toString()
            val phoneDigits = normalizeDigits(phoneRaw).filter { it.isDigit() }
            val email = etEmail.text.toString().trim().lowercase(Locale.ROOT)
            val pass  = etPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || pass.length < 6 || phoneDigits.length != 10) {
                if (phoneDigits.length != 10) {
                    etPhone.error = "رقم الهاتف يجب أن يكون 10 أرقام"
                    etPhone.requestFocus()
                }
                Toast.makeText(requireContext(), "أدخل جميع الحقول بشكل صحيح", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.fetchSignInMethodsForEmail(email)
                .addOnSuccessListener { result ->
                    val methods = result.signInMethods ?: emptyList()
                    if (methods.isNotEmpty()) {
                        if (!isAdded) return@addOnSuccessListener
                        Toast.makeText(requireContext(), "هذا البريد مسجّل من قبل. سجّل الدخول به.", Toast.LENGTH_SHORT).show()
                        findNavController().navigate(
                            R.id.action_signup_to_login,
                            bundleOf("prefillEmail" to email)
                        )
                        return@addOnSuccessListener
                    }

                    auth.createUserWithEmailAndPassword(email, pass)
                        .addOnSuccessListener {
                            val uid = auth.currentUser?.uid
                            if (uid == null) {
                                Toast.makeText(requireContext(), "خطأ غير متوقع: uid=null", Toast.LENGTH_SHORT).show()
                                return@addOnSuccessListener
                            }

                            val userMap = mapOf(
                                "name" to name,
                                "phone" to phoneDigits,
                                "email" to email,
                                "createdAt" to ServerValue.TIMESTAMP
                            )
                            FirebaseDatabase.getInstance()
                                .getReference("users")
                                .child(uid)
                                .setValue(userMap)
                                .addOnCompleteListener {
                                    if (!isAdded) return@addOnCompleteListener
                                    navigateHomeSafely()
                                }
                        }
                        .addOnFailureListener { e ->
                            if (!isAdded) return@addOnFailureListener
                            if (e is FirebaseAuthUserCollisionException) {
                                findNavController().navigate(
                                    R.id.action_signup_to_login,
                                    bundleOf("prefillEmail" to email)
                                )
                            } else {
                                Toast.makeText(requireContext(), e.localizedMessage ?: "فشل إنشاء الحساب", Toast.LENGTH_SHORT).show()
                            }
                        }
                }
                .addOnFailureListener { e ->
                    if (!isAdded) return@addOnFailureListener
                    Toast.makeText(requireContext(), e.localizedMessage ?: "تعذر التحقق من البريد", Toast.LENGTH_SHORT).show()
                }
        }

        btnBackLogin.setOnClickListener {
            findNavController().navigate(R.id.action_signup_to_login)
        }
    }

    private fun navigateHomeSafely() {
        val opts = NavOptions.Builder()
            .setPopUpTo(R.id.loginFragment, true)
            .build()
        view?.post {
            if (!isAdded) return@post
            try { findNavController().navigate(R.id.homeFragment, null, opts) }
            catch (_: IllegalStateException) {
                try { findNavController().navigate(R.id.homeFragment) } catch (_: Exception) {}
            }
        }
    }

    private fun normalizeDigits(input: String): String {
        val map = mapOf(
            '٠' to '0','١' to '1','٢' to '2','٣' to '3','٤' to '4',
            '٥' to '5','٦' to '6','٧' to '7','٨' to '8','٩' to '9',
            '۰' to '0','۱' to '1','۲' to '2','۳' to '3','۴' to '4',
            '۵' to '5','۶' to '6','۷' to '7','۸' to '8','۹' to '9'
        )
        val sb = StringBuilder(input.length)
        for (c in input) sb.append(map[c] ?: c)
        return sb.toString()
    }
}
