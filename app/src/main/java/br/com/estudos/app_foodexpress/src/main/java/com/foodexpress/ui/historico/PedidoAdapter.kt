package com.foodexpress.ui.historico

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.foodexpress.data.model.Pedido
import com.foodexpress.data.model.StatusPedido
import com.foodexpress.databinding.ItemPedidoBinding
import com.foodexpress.utils.toBRL
import com.foodexpress.utils.toColorInt
import com.foodexpress.utils.toDisplayDate
import com.foodexpress.utils.toShortId

class PedidoAdapter(
    private val onClick: (Pedido) -> Unit
) : ListAdapter<Pedido, PedidoAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPedidoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val b: ItemPedidoBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(pedido: Pedido) {
            val status = StatusPedido.fromString(pedido.status)

            b.tvPedidoId.text    = pedido.id.toShortId()
            b.tvTotal.text       = pedido.total.toBRL()
            b.tvData.text        = pedido.criadoEm.toDisplayDate()
            b.tvStatus.text      = pedido.status
            b.tvStatusIcon.text  = status.emoji

            // Cor do badge
            val color = status.colorHex.toColorInt()
            val bg    = status.bgHex.toColorInt()
            b.tvStatus.setTextColor(color)
            b.cardBadge.setCardBackgroundColor(bg)

            b.root.setOnClickListener { onClick(pedido) }
        }
    }

    companion object {
        val DiffCallback = object : DiffUtil.ItemCallback<Pedido>() {
            override fun areItemsTheSame(a: Pedido, b: Pedido) = a.id == b.id
            override fun areContentsTheSame(a: Pedido, b: Pedido) = a == b
        }
    }
}
