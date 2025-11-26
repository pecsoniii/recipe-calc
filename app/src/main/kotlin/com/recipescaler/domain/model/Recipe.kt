package com.recipescaler.domain.model

data class Recipe(
    val id: Long,
    val name: String,
    val originalServings: Int,
    val description: String,
    val ingredients: List<Ingredient>,
    val createdAt: Long,
    val modifiedAt: Long
)