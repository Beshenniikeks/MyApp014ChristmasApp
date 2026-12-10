package com.example.myapp014achristmasapp.ui

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.FrameLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapp014achristmasapp.data.ChristmasDataStore
import com.example.myapp014achristmasapp.data.Ornament
import com.example.myapp014achristmasapp.databinding.FragmentTreeBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

class TreeFragment : Fragment() {

    private var _binding: FragmentTreeBinding? = null
    private val binding get() = _binding!!

    private lateinit var dataStore: ChristmasDataStore

    // Ozdoby, ze kterých si uživatel vybírá
    private val ornamentEmojis = listOf("🔴", "🟡", "🔵", "⭐", "🔔", "🕯️", "🎁", "❄️", "🍪", "👼")
    private var selectedEmoji = ornamentEmojis[0]

    // Aktuální ozdoby na stromečku (kopie dat z DataStore)
    private var ornaments: List<Ornament> = emptyList()

    // Animace blikání světýlek
    private var lightsAnimator: ObjectAnimator? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTreeBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dataStore = ChristmasDataStore(requireContext())

        createOrnamentChips()

        // Ťuknutí na stromeček – pověsí nebo sundá ozdobu
        binding.treeContainer.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                onTreeTapped(event.x, event.y, v.width, v.height)
                v.performClick()
            }
            true
        }

        binding.btnRandom.setOnClickListener {
            decorateRandomly()
        }

        binding.btnClear.setOnClickListener {
            saveOrnaments(emptyList())
        }

        // Vypínač světýlek – stav se ukládá do DataStore
        binding.switchLights.setOnCheckedChangeListener { buttonView: CompoundButton, isChecked: Boolean ->
            if (buttonView.isPressed) {
                viewLifecycleOwner.lifecycleScope.launch {
                    dataStore.saveLights(isChecked)
                }
            }
        }

        // Světýlka blikají – průhlednost se mění mezi 0.3 a 1.0 pořád dokola
        lightsAnimator = ObjectAnimator.ofFloat(binding.ivLights, "alpha", 0.3f, 1f).apply {
            duration = 700
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
        }

        // Načtení ozdob z DataStore – při každé změně se stromeček překreslí
        viewLifecycleOwner.lifecycleScope.launch {
            dataStore.ornamentsFlow.collect { list ->
                ornaments = list
                // post {} – počkáme, až bude známá velikost stromečku
                binding.treeContainer.post { showOrnaments() }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            dataStore.lightsFlow.collect { on ->
                if (binding.switchLights.isChecked != on) {
                    binding.switchLights.isChecked = on
                }
                binding.ivLights.visibility = if (on) View.VISIBLE else View.INVISIBLE
                if (on) {
                    if (lightsAnimator?.isStarted != true) {
                        lightsAnimator?.start()
                    } else if (lightsAnimator?.isPaused == true) {
                        lightsAnimator?.resume()
                    }
                } else {
                    lightsAnimator?.pause()
                }
            }
        }
    }

    // Vytvoří čip pro každou ozdobu
    private fun createOrnamentChips() {
        for (emoji in ornamentEmojis) {
            val chip = Chip(requireContext())
            chip.text = emoji
            chip.textSize = 22f
            chip.isCheckable = true
            chip.isCheckedIconVisible = false
            chip.isChecked = emoji == selectedEmoji
            chip.setOnClickListener {
                selectedEmoji = emoji
            }
            binding.chipGroupOrnaments.addView(chip)
        }
    }

    private fun onTreeTapped(touchX: Float, touchY: Float, width: Int, height: Int) {
        // Převod na relativní souřadnice 0.0 – 1.0
        val x = touchX / width
        val y = touchY / height

        // Bylo ťuknuto na existující ozdobu? (vzdálenost menší než cca 20 dp)
        val hitRadius = 20 * resources.displayMetrics.density
        val hit = ornaments.lastOrNull { o ->
            hypot(o.x * width - touchX, o.y * height - touchY) < hitRadius
        }

        if (hit != null) {
            // Sundáme ozdobu
            saveOrnaments(ornaments - hit)
        } else if (isOnTree(x, y)) {
            // Pověsíme novou ozdobu
            saveOrnaments(ornaments + Ornament(selectedEmoji, x, y))
        }
    }

    // Náhodně pověsí 12 ozdob (bez hvězdy)
    private fun decorateRandomly() {
        val newOrnaments = ornaments.toMutableList()
        var added = 0
        while (added < 12) {
            val x = Random.nextFloat()
            val y = Random.nextFloat()
            if (isOnTree(x, y)) {
                newOrnaments.add(Ornament(ornamentEmojis.filter { it != "⭐" }.random(), x, y))
                added++
            }
        }
        saveOrnaments(newOrnaments)
    }

    private fun saveOrnaments(list: List<Ornament>) {
        viewLifecycleOwner.lifecycleScope.launch {
            dataStore.saveOrnaments(list)
        }
    }

    // Vykreslí ozdoby jako TextView s emoji na správná místa
    private fun showOrnaments() {
        val b = _binding ?: return
        val container = b.treeContainer

        if (container.width == 0 || container.height == 0) {
            container.post { showOrnaments() }
            return
        }

        // Nejdřív smažeme staré ozdoby (první dvě view jsou obrázek stromu a světýlka)
        if (container.childCount > 2) {
            container.removeViews(2, container.childCount - 2)
        }

        val size = (32 * resources.displayMetrics.density).toInt()
        for (o in ornaments) {
            val tv = TextView(requireContext())
            tv.text = o.emoji
            tv.textSize = 20f
            tv.gravity = Gravity.CENTER
            tv.layoutParams = FrameLayout.LayoutParams(size, size)
            // Posun tak, aby střed ozdoby byl na místě ťuknutí
            tv.translationX = o.x * container.width - size / 2f
            tv.translationY = o.y * container.height - size / 2f
            container.addView(tv)
        }

        b.tvCount.text = "Ozdob na stromečku: ${ornaments.size}"
    }

    // Leží bod na jehličí? Stromeček má 3 trojúhelníky – stejné jako v drawable/tree.xml
    private fun isOnTree(x: Float, y: Float): Boolean {
        // (špička y, spodek y, polovina šířky spodku)
        val tiers = listOf(
            Triple(0.08f, 0.38f, 0.22f),
            Triple(0.22f, 0.62f, 0.34f),
            Triple(0.42f, 0.86f, 0.46f),
        )
        for ((top, bottom, halfWidth) in tiers) {
            if (y in (top - 0.03f)..bottom) {
                // Čím níž, tím je trojúhelník širší
                val progress = ((y - top) / (bottom - top)).coerceAtLeast(0f)
                if (abs(x - 0.5f) <= halfWidth * progress + 0.03f) return true
            }
        }
        return false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        lightsAnimator?.cancel()
        _binding = null
    }
}
