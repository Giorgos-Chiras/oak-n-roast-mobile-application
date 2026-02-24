package com.oaknroast.backend.menu.model

data class Menu(
    val id: Long,
    val name: String,
    val items: List<MenuItem>
)
