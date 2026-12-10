package com.example.myapp014achristmasapp.data

// Ozdoba pověšená na stromečku.
// x a y jsou relativní souřadnice (0.0 až 1.0) vůči obrázku stromečku,
// takže ozdoba sedí na stejném místě na jakkoli velkém displeji.
data class Ornament(
    val emoji: String,
    val x: Float,
    val y: Float
)
