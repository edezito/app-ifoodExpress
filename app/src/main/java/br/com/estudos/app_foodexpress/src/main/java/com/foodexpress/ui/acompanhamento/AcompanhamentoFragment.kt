package com.foodexpress.ui.acompanhamento

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.foodexpress.data.model.Pedido
import com.foodexpress.data.model.Result
import com.foodexpress.data.model.STATUS_PASSOS
import com.foodexpress.data.model.StatusPedido
import com.foodexpress.databinding.FragmentAcompanhamentoBinding
import com.foodexpress.databinding.ItemInfoRowBinding
import com.foodexpress.databinding.ItemStepBinding
import com.foodexpress.databinding.ItemStepLastBinding
import com.foodexpress.utils.*

class AcompanhamentoFragment : Fragment() {

    private var _binding: FragmentAcompanhamentoBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AcompanhamentoViewModel by viewModels()
    private lateinit var itemAdapter: ItemPedidoAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAcompanhamentoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val pedidoId = arguments?.getString("pedidoId") ?: run {
            findNavController().navigateUp(); return
        }

        setupRecyclerView()
        setupTabs()
        binding.btnVoltar.setOnClickListener { findNavController().navigateUp() }

        // Labels dos info rows
        ItemInfoRowBinding.bind(binding.rowPagamento.root).tvInfoLabel.text = "Pagamento"
        ItemInfoRowBinding.bind(binding.rowTipo.root).tvInfoLabel.text      = "Tipo"
        ItemInfoRowBinding.bind(binding.rowEndereco.root).tvInfoLabel.text  = "Endereço"
        ItemInfoRowBinding.bind(binding.rowData.root).tvInfoLabel.text      = "Data"

        viewModel.iniciar(pedidoId)

        viewModel.pedido.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Result.Loading -> showLoading()
                is Result.Success -> { hideLoading(); renderPedido(result.data) }
                is Result.Error   -> { hideLoading(); requireContext().toast(result.message) }
                else -> {}
            }
        }

        viewModel.itens.observe(viewLifecycleOwner) { itens ->
            itemAdapter.submitList(itens)
            binding.tvTotal.text = itens.sumOf { it.precoUnitario * it.quantidade }.toBRL()
        }
    }

    private fun setupRecyclerView() {
        itemAdapter = ItemPedidoAdapter()
        binding.recyclerItens.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerItens.adapter = itemAdapter
        binding.recyclerItens.isNestedScrollingEnabled = false
    }

    private fun setupTabs() {
        binding.btnTabTracker.setOnClickListener {
            binding.layoutTracker.show(); binding.layoutResumo.hide()
            binding.btnTabTracker.isSelected = true; binding.btnTabResumo.isSelected = false
        }
        binding.btnTabResumo.setOnClickListener {
            binding.layoutTracker.hide(); binding.layoutResumo.show()
            binding.btnTabTracker.isSelected = false; binding.btnTabResumo.isSelected = true
        }
    }

    private fun renderPedido(pedido: Pedido) {
        val status = StatusPedido.fromString(pedido.status)
        val color  = status.colorHex.toColorInt()

        binding.tvPedidoId.text = pedido.id.toShortId()

        val progresso = if (status.passo >= 0)
            ((status.passo + 1).toFloat() / STATUS_PASSOS.size) * 100f else 0f
        binding.progressBar.progress = progresso.toInt()
        binding.tvProgressoPct.text  = "${progresso.toInt()}% concluído"
        binding.progressBar.setIndicatorColor(color)

        binding.tvStatusEmoji.text = status.emoji
        binding.tvStatusLabel.text = status.displayLabel
        binding.tvStatusEta.text   = status.eta
        binding.cardStatus.setCardBackgroundColor(status.bgHex.toColorInt())
        binding.tvStatusLabel.setTextColor(color)

        renderSteps(status.passo, pedido.status)

        if (pedido.status == "Em Trânsito" && !pedido.pinEntrega.isNullOrBlank()) {
            binding.cardPin.show(); binding.tvPin.text = pedido.pinEntrega.formatPin()
        } else binding.cardPin.hide()

        if (pedido.status == "Entregue") binding.cardSucesso.show() else binding.cardSucesso.hide()

        // Resumo
        ItemInfoRowBinding.bind(binding.rowPagamento.root).tvInfoValue.text = pedido.formaPagamento ?: "Não informado"
        ItemInfoRowBinding.bind(binding.rowTipo.root).tvInfoValue.text      = pedido.tipoEntrega ?: "Entrega"
        ItemInfoRowBinding.bind(binding.rowEndereco.root).tvInfoValue.text  = pedido.endereco ?: "—"
        ItemInfoRowBinding.bind(binding.rowData.root).tvInfoValue.text      = pedido.criadoEm.toDisplayDateTime()
        binding.tvTotal.text = pedido.total.toBRL()
    }

    private fun renderSteps(indiceAtual: Int, statusStr: String) {
        val stepViews = listOf(binding.step0, binding.step1, binding.step2, binding.step3)

        STATUS_PASSOS.forEachIndexed { index, (_, label, hint) ->
            val isCompleted = index < indiceAtual
            val isActive    = index == indiceAtual
            val isCancelled = statusStr == "Cancelado"

            val dotBg = when {
                isCancelled && index > indiceAtual -> "#FEE2E2"
                isCompleted -> "#D1FAE5"
                isActive    -> "#EDE9FE"
                else        -> "#E5E7EB"
            }
            val labelColor = when {
                isCompleted -> "#059669".toColorInt()
                isActive    -> "#7C3AED".toColorInt()
                else        -> "#9CA3AF".toColorInt()
            }
            val connectorColor = if (isCompleted) "#A7F3D0".toColorInt() else "#E5E7EB".toColorInt()

            if (index < 4) {
                val sb = ItemStepBinding.bind(stepViews[index].root)
                sb.ivDot.setBackgroundColor(dotBg.toColorInt())
                sb.tvStepLabel.text = label; sb.tvStepLabel.setTextColor(labelColor)
                sb.tvStepHint.text  = hint
                sb.vConnector.setBackgroundColor(connectorColor)
            } else {
                val lb = ItemStepLastBinding.bind(binding.step4.root)
                lb.ivDot.setBackgroundColor(dotBg.toColorInt())
                lb.tvStepLabel.text = label; lb.tvStepLabel.setTextColor(labelColor)
                lb.tvStepHint.text  = hint
            }
        }
    }

    private fun showLoading() { binding.progressLoading.show(); binding.scrollContent.hide() }
    private fun hideLoading() {
        binding.progressLoading.hide(); binding.scrollContent.show()
        binding.scrollContent.startAnimation(AnimationUtils.loadAnimation(requireContext(), android.R.anim.fade_in))
    }

    override fun onStop() { super.onStop(); viewModel.pararPolling() }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
