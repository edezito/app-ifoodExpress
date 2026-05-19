package com.foodexpress.ui.historico

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.foodexpress.R
import com.foodexpress.data.model.Result
import com.foodexpress.databinding.FragmentHistoricoPedidosBinding
import com.foodexpress.utils.SessionManager
import com.foodexpress.utils.hide
import com.foodexpress.utils.show

class HistoricoPedidosFragment : Fragment() {

    private var _binding: FragmentHistoricoPedidosBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HistoricoViewModel by viewModels()
    private lateinit var adapter: PedidoAdapter
    private lateinit var session: SessionManager
    private var clienteId: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoricoPedidosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())

        // Parâmetros via bundle (da navegação)
        clienteId = arguments?.getString("clienteId") ?: session.getCliente()?.id ?: ""
        val clienteNome = arguments?.getString("clienteNome") ?: session.getCliente()?.nome ?: ""

        binding.tvNomeCliente.text = "Olá, ${clienteNome.split(" ").first()}! 👋"

        setupRecyclerView()
        setupObservers()
        setupListeners()

        viewModel.carregarPedidos(clienteId)
    }

    private fun setupRecyclerView() {
        adapter = PedidoAdapter { pedido ->
            val bundle = Bundle().apply {
                putString("pedidoId", pedido.id)
            }
            findNavController().navigate(
                R.id.action_historicoPedidosFragment_to_acompanhamentoFragment,
                bundle
            )
        }
        binding.recyclerPedidos.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerPedidos.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.pedidos.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            when (result) {
                is Result.Loading -> {
                    binding.progressBar.show()
                    binding.recyclerPedidos.hide()
                    binding.layoutEmpty.hide()
                }
                is Result.Success -> {
                    binding.progressBar.hide()
                    val pedidos = result.data
                    if (pedidos.isEmpty()) {
                        binding.recyclerPedidos.hide()
                        binding.layoutEmpty.show()
                    } else {
                        binding.recyclerPedidos.show()
                        binding.layoutEmpty.hide()
                        adapter.submitList(pedidos)
                        binding.tvTotalPedidos.text =
                            "${pedidos.size} pedido${if (pedidos.size != 1) "s" else ""}"
                    }
                }
                is Result.Error -> {
                    binding.progressBar.hide()
                    binding.recyclerPedidos.hide()
                    binding.layoutEmpty.show()
                    binding.tvEmptyMessage.text = result.message
                }
                else -> {}
            }
        }
    }

    private fun setupListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh(clienteId)
        }

        binding.btnLogout.setOnClickListener {
            session.clearCliente()
            findNavController().navigate(R.id.action_historicoPedidosFragment_to_loginFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
