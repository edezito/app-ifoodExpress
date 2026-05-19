package com.foodexpress.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.foodexpress.R
import com.foodexpress.data.model.Result
import com.foodexpress.databinding.FragmentLoginBinding
import com.foodexpress.utils.SessionManager
import com.foodexpress.utils.hide
import com.foodexpress.utils.show
import com.foodexpress.utils.toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LoginViewModel by viewModels()
    private lateinit var session: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString()
            viewModel.login(email)
        }

        viewModel.loginState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Result.Loading -> {
                    binding.progressBar.show()
                    binding.btnLogin.isEnabled = false
                    binding.btnLogin.text = ""
                }
                is Result.Success -> {
                    binding.progressBar.hide()
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = getString(R.string.btn_ver_pedidos)

                    val cliente = result.data
                    session.saveCliente(cliente)

                    // Registrar FCM token no Supabase
                    registrarFcmToken(cliente.id)

                    navigateToHistorico(cliente.id, cliente.nome)
                }
                is Result.Error -> {
                    binding.progressBar.hide()
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = getString(R.string.btn_ver_pedidos)

                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Erro")
                        .setMessage(result.message)
                        .setPositiveButton("OK", null)
                        .show()
                }
                else -> {}
            }
        }
    }

    private fun registrarFcmToken(usuarioId: String) {
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            session.saveFcmToken(token)
            CoroutineScope(Dispatchers.IO).launch {
                com.foodexpress.data.repository.FoodExpressRepository()
                    .salvarPushToken(usuarioId, token)
            }
        }
    }

    private fun navigateToHistorico(clienteId: String, clienteNome: String) {
        val bundle = Bundle().apply {
            putString("clienteId", clienteId)
            putString("clienteNome", clienteNome)
        }
        findNavController().navigate(
            R.id.action_loginFragment_to_historicoPedidosFragment,
            bundle
        )
        viewModel.resetState()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
