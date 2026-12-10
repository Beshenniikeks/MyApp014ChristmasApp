package com.example.myapp014achristmasapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapp014achristmasapp.MainActivity
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.data.ChristmasDataStore
import com.example.myapp014achristmasapp.databinding.FragmentCountdownBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

class CountdownFragment : Fragment() {

    // ViewBinding ve fragmentu – _binding je null, když fragment nemá zobrazené view
    private var _binding: FragmentCountdownBinding? = null
    private val binding get() = _binding!!

    private lateinit var dataStore: ChristmasDataStore
    private lateinit var traditions: Array<String>
    private var traditionIndex = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCountdownBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dataStore = ChristmasDataStore(requireContext())

        // Tradice načteme ze strings.xml a začneme náhodnou
        traditions = resources.getStringArray(R.array.traditions)
        traditionIndex = traditions.indices.random()
        binding.tvTradition.text = traditions[traditionIndex]

        binding.btnNextTradition.setOnClickListener {
            // Další tradice, po poslední zase první
            traditionIndex = (traditionIndex + 1) % traditions.size
            binding.tvTradition.text = traditions[traditionIndex]
        }

        // Tlačítka přepnou záložku v dolní liště
        binding.btnOpenWishlist.setOnClickListener {
            (requireActivity() as MainActivity).openTab(R.id.wishlistFragment)
        }
        binding.btnOpenTree.setOnClickListener {
            (requireActivity() as MainActivity).openTab(R.id.treeFragment)
        }

        // Odpočet – každou sekundu přepočítáme zbývající čas.
        // viewLifecycleOwner zajistí, že se smyčka sama zastaví, když fragment opustíme.
        viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                updateCountdown()
                delay(1000)
            }
        }

        // Shrnutí dárků – Flow z DataStore pošle nová data při každé změně
        viewLifecycleOwner.lifecycleScope.launch {
            dataStore.wishesFlow.collect { wishes ->
                val bought = wishes.count { it.bought }
                binding.tvWishSummary.text = if (wishes.isEmpty()) {
                    "Seznam přání je zatím prázdný."
                } else {
                    "Koupeno $bought z ${wishes.size} dárků."
                }
            }
        }
    }

    private fun updateCountdown() {
        val b = _binding ?: return
        val now = Calendar.getInstance()
        val month = now.get(Calendar.MONTH)
        val day = now.get(Calendar.DAY_OF_MONTH)

        // 24. až 26. prosince jsou Vánoce – místo odpočtu přání
        if (month == Calendar.DECEMBER && day in 24..26) {
            b.tvHeadline.text = getString(R.string.merry_christmas)
            b.tvDays.text = "🎁"
            b.tvDaysLabel.text = "Ať vás Ježíšek bohatě obdaruje"
            b.tvTime.text = ""
        } else {
            // Cíl: 24. 12. v 0:00
            val christmas = Calendar.getInstance().apply {
                set(Calendar.MONTH, Calendar.DECEMBER)
                set(Calendar.DAY_OF_MONTH, 24)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (now.after(christmas) && (month != Calendar.DECEMBER || day > 26)) {
                christmas.add(Calendar.YEAR, 1)
            }

            // Rozdíl v milisekundách převedeme na dny, hodiny, minuty a sekundy
            val diff = (christmas.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
            val days = diff / (24 * 60 * 60 * 1000)
            val hours = diff / (60 * 60 * 1000) % 24
            val minutes = diff / (60 * 1000) % 60
            val seconds = diff / 1000 % 60

            b.tvHeadline.text = getString(R.string.until_christmas)
            b.tvDays.text = days.toString()
            b.tvDaysLabel.text = czechPlural(days, "den", "dny", "dní")
            b.tvTime.text = "$hours ${czechPlural(hours, "hodina", "hodiny", "hodin")}  " +
                    "$minutes ${czechPlural(minutes, "minuta", "minuty", "minut")}  " +
                    "$seconds ${czechPlural(seconds, "sekunda", "sekundy", "sekund")}"
        }

        // Adventní kalendář zobrazíme jen v prosinci
        if (month == Calendar.DECEMBER) {
            val adventDay = minOf(day, 24)
            b.tvAdvent.text = "Adventní kalendář: $adventDay / 24"
            b.progressAdvent.progress = adventDay
            b.tvAdvent.visibility = View.VISIBLE
            b.progressAdvent.visibility = View.VISIBLE
        } else {
            b.tvAdvent.visibility = View.GONE
            b.progressAdvent.visibility = View.GONE
        }
    }

    // Česká množná čísla: 1 den, 2–4 dny, 0 a 5+ dní
    private fun czechPlural(number: Long, one: String, few: String, many: String): String {
        return when (number) {
            1L -> one
            in 2..4 -> few
            else -> many
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
