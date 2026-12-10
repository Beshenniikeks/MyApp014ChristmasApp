package com.example.myapp014achristmasapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.myapp014achristmasapp.data.ChristmasDataStore
import com.example.myapp014achristmasapp.data.Wish
import com.example.myapp014achristmasapp.databinding.FragmentEditWishBinding
import kotlinx.coroutines.launch

class EditWishFragment : Fragment() {

    private var _binding: FragmentEditWishBinding? = null
    private val binding get() = _binding!!

    private lateinit var dataStore: ChristmasDataStore

    // Přání, které upravujeme (načte se z DataStore)
    private var wish: Wish? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditWishBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dataStore = ChristmasDataStore(requireContext())

        // id přání přišlo jako argument z WishlistFragmentu
        val wishId = arguments?.getLong("wishId") ?: 0L

        // Načteme přání a vyplníme formulář
        viewLifecycleOwner.lifecycleScope.launch {
            wish = dataStore.getWishes().find { it.id == wishId }
            wish?.let {
                binding.etTitle.setText(it.title)
                binding.etForWhom.setText(it.forWhom)
                binding.etPrice.setText(if (it.price > 0) it.price.toString() else "")
                binding.checkBought.isChecked = it.bought
            }
        }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "Název nesmí být prázdný!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val forWhom = binding.etForWhom.text.toString().trim()
            val price = binding.etPrice.text.toString().toIntOrNull() ?: 0
            val bought = binding.checkBought.isChecked

            val updated = wish?.copy(
                title = title,
                forWhom = forWhom,
                price = price,
                bought = bought
            ) ?: Wish(
                id = if (wishId != 0L) wishId else System.currentTimeMillis(),
                title = title,
                forWhom = forWhom,
                price = price,
                bought = bought
            )

            // lifecycleScope fragmentu (ne view) – uložení doběhne i po návratu zpět
            lifecycleScope.launch {
                dataStore.updateWish(updated)
            }
            Toast.makeText(requireContext(), "Uloženo", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }

        binding.btnCancel.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
