package com.example.myapp014achristmasapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.data.ChristmasDataStore
import com.example.myapp014achristmasapp.data.Wish
import com.example.myapp014achristmasapp.databinding.FragmentWishlistBinding
import kotlinx.coroutines.launch

class WishlistFragment : Fragment() {

    private var _binding: FragmentWishlistBinding? = null
    private val binding get() = _binding!!

    private lateinit var dataStore: ChristmasDataStore
    private lateinit var adapter: WishAdapter

    // Všechna přání z DataStore (bez filtru)
    private var allWishes: List<Wish> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWishlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dataStore = ChristmasDataStore(requireContext())

        // Nastavení adapteru s callbacky
        adapter = WishAdapter(
            wishes = emptyList(),
            onChecked = { wish -> toggleBought(wish) },
            onDelete = { wish -> showDeleteDialog(wish) },
            onClick = { wish -> openEdit(wish) }
        )
        binding.recyclerViewWishes.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewWishes.adapter = adapter

        // Přidání nového přání
        binding.btnAdd.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val forWhom = binding.etForWhom.text.toString().trim()
            // Bezpečný převod na číslo – prázdné pole = 0
            val price = binding.etPrice.text.toString().toIntOrNull() ?: 0

            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "Napiš, co si přeješ!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // id = aktuální čas v ms, takže je pokaždé jiné
            val wish = Wish(System.currentTimeMillis(), title, forWhom, price, false)
            viewLifecycleOwner.lifecycleScope.launch {
                dataStore.addWish(wish)
            }

            binding.etTitle.text.clear()
            binding.etForWhom.text.clear()
            binding.etPrice.text.clear()
            Toast.makeText(requireContext(), "Přidáno: $title", Toast.LENGTH_SHORT).show()
        }

        // Změna filtru jen znovu zobrazí seznam
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, _ ->
            showWishes()
        }

        // Flow z DataStore – při každé změně dostaneme nový seznam
        viewLifecycleOwner.lifecycleScope.launch {
            dataStore.wishesFlow.collect { wishes ->
                allWishes = wishes
                showWishes()
            }
        }
    }

    // Zobrazí přání podle vybraného filtru a spočítá ceny
    private fun showWishes() {
        val filtered = when (binding.chipGroupFilter.checkedChipId) {
            R.id.chipToBuy -> allWishes.filter { !it.bought }
            R.id.chipBought -> allWishes.filter { it.bought }
            else -> allWishes
        }
        adapter.submitList(filtered)

        val total = allWishes.sumOf { it.price }
        val remaining = allWishes.filter { !it.bought }.sumOf { it.price }
        binding.tvTotal.text = "Celkem: $total Kč · Zbývá koupit: $remaining Kč"

        binding.tvEmpty.visibility = if (allWishes.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun toggleBought(wish: Wish) {
        viewLifecycleOwner.lifecycleScope.launch {
            dataStore.updateWish(wish.copy(bought = !wish.bought))
        }
    }

    private fun showDeleteDialog(wish: Wish) {
        AlertDialog.Builder(requireContext())
            .setTitle("Smazat přání")
            .setMessage("Opravdu chceš smazat \"${wish.title}\"?")
            .setPositiveButton("Smazat") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    dataStore.deleteWish(wish)
                }
            }
            .setNegativeButton("Zrušit", null)
            .show()
    }

    // Přechod na obrazovku úpravy – id přání pošleme jako argument (viz nav_graph.xml)
    private fun openEdit(wish: Wish) {
        findNavController().navigate(
            R.id.action_wishlistFragment_to_editWishFragment,
            bundleOf("wishId" to wish.id)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
