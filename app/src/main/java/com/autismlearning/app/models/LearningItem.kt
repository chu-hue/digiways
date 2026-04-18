package com.autismlearning.app.models

data class LearningItem(
    val id: String,
    val name: String,
    val drawableRes: Int,
    val colorRes: Int? = null
)