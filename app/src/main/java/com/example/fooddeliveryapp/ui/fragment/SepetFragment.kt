package com.example.fooddeliveryapp.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import android.content.Intent
import com.example.fooddeliveryapp.MainActivity
import com.example.fooddeliveryapp.R
import com.example.fooddeliveryapp.ui.orders.OrderSuccessActivity
import com.example.fooddeliveryapp.databinding.FragmentSepetBinding
import com.example.fooddeliveryapp.ui.adapter.SepetYemeklerAdapter
import com.example.fooddeliveryapp.ui.viewmodel.SepetViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SepetFragment : Fragment() {

    private lateinit var binding: FragmentSepetBinding
    private val viewModel: SepetViewModel by viewModels()
    private lateinit var cartAdapter: SepetYemeklerAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_sepet, container, false)
        binding.sepetFragment = this
        cartAdapter = SepetYemeklerAdapter(requireContext(), emptyList(), viewModel)
        binding.sepetYemeklerAdapter = cartAdapter

        setupSwipeToDelete()
        setupEmptyState()

        viewModel.sepetYemeklerListesi.observe(viewLifecycleOwner) { items ->
            cartAdapter = SepetYemeklerAdapter(requireContext(), items, viewModel)
            binding.sepetYemeklerAdapter = cartAdapter
            binding.rvCartItems.adapter = cartAdapter

            val total = viewModel.calculateTotalPrice()
            val count = items.size
            binding.textViewCartSum.text = "₺ $total"
            binding.textViewSubtotal.text = "₺ $total"
            binding.textCartBadge.text = count.toString()

            val isEmpty = items.isEmpty()
            binding.layoutEmpty.root.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.rvCartItems.visibility = if (isEmpty) View.GONE else View.VISIBLE
            binding.layoutOrderSummary.visibility = if (isEmpty) View.GONE else View.VISIBLE

            (activity as? MainActivity)?.refreshCartBadge()
        }

        binding.buttonConfirmBasket.setOnClickListener {
            viewModel.confirmCart()
        }

        viewModel.confirming.observe(viewLifecycleOwner) { loading ->
            binding.progressConfirm.visibility = if (loading) View.VISIBLE else View.GONE
            binding.buttonConfirmBasket.isEnabled = !loading
            binding.buttonConfirmBasket.text = if (loading) "" else getString(R.string.confirm_order)
        }

        viewModel.confirmCartMessage.observe(viewLifecycleOwner) { message ->
            message ?: return@observe
            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
            viewModel.confirmCartMessage.value = null
        }

        viewModel.orderPlaced.observe(viewLifecycleOwner) { record ->
            record ?: return@observe
            startActivity(
                Intent(requireContext(), OrderSuccessActivity::class.java)
                    .putExtra(OrderSuccessActivity.EXTRA_ORDER_ID, record.orderId)
                    .putExtra(OrderSuccessActivity.EXTRA_TOTAL, record.total)
            )
            viewModel.orderPlaced.value = null
        }

        return binding.root
    }

    private fun setupEmptyState() {
        binding.layoutEmpty.buttonBrowseDishes.setOnClickListener {
            (activity as? MainActivity)?.navigateToHome()
        }
    }

    private fun setupSwipeToDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.adapterPosition
                if (pos == RecyclerView.NO_POSITION) return
                val item = cartAdapter.getItemAt(pos)
                viewModel.sepettenYemekSil(item.sepet_yemek_id)
                Snackbar.make(binding.root, "${item.yemek_adi} removed", Snackbar.LENGTH_SHORT)
                    .setAction("UNDO") { /* cart refreshed from server */ }
                    .show()
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.rvCartItems)
    }
}
