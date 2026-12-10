package com.example.myapp014achristmasapp.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp014achristmasapp.data.Wish
import com.example.myapp014achristmasapp.databinding.ItemWishBinding

// Adapter obsluhuje zobrazení seznamu přání v RecyclerView.
// Přijímá list přání a callbacky pro zaškrtnutí, smazání a kliknutí (úprava).
class WishAdapter(
    private var wishes: List<Wish>,
    private val onChecked: (Wish) -> Unit,  // kliknutí na checkbox "koupeno"
    private val onDelete: (Wish) -> Unit,   // kliknutí na ikonu koše
    private val onClick: (Wish) -> Unit     // kliknutí na celý řádek
) : RecyclerView.Adapter<WishAdapter.WishViewHolder>() {

    // ViewHolder drží jeden řádek seznamu (item_wish.xml) a jeho view binding
    inner class WishViewHolder(val binding: ItemWishBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WishViewHolder {
        val binding = ItemWishBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return WishViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WishViewHolder, position: Int) {
        val wish = wishes[position]

        holder.binding.tvTitle.text = wish.title

        // Detail: pro koho a cena (jen to, co je vyplněné)
        val details = mutableListOf<String>()
        if (wish.forWhom.isNotEmpty()) details.add("pro: ${wish.forWhom}")
        if (wish.price > 0) details.add("${wish.price} Kč")
        holder.binding.tvDetails.text = details.joinToString(" · ")

        // Koupené přání je přeškrtnuté
        holder.binding.tvTitle.paintFlags = if (wish.bought) {
            holder.binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // 1. Nastavíme zaškrtnutí podle dat
        holder.binding.checkBought.setOnCheckedChangeListener(null)
        holder.binding.checkBought.isChecked = wish.bought
        // 2. Listener na stisk tlačítka uživatelem
        holder.binding.checkBought.setOnClickListener {
            onChecked(wish)
        }

        holder.binding.imageDelete.setOnClickListener {
            onDelete(wish)
        }

        holder.binding.root.setOnClickListener {
            onClick(wish)
        }
    }

    override fun getItemCount() = wishes.size

    // Aktualizace seznamu – nahradí starý list novým a překreslí RecyclerView
    fun submitList(newList: List<Wish>) {
        wishes = newList
        notifyDataSetChanged()
    }
}
