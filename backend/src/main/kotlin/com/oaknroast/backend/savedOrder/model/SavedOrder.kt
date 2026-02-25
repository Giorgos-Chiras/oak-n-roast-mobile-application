package com.oaknroast.backend.savedOrder.model

import jakarta.persistence.*

@Entity
data class SavedOrder(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    //TODO: Add join collumn (when users are added)
    var userId: Long,
    var name: String,

    @OneToMany(
        mappedBy = "SavedOrder",
        cascade = [(CascadeType.ALL)],
        orphanRemoval = true
    )

    var items: MutableList<SavedOrderItem> = mutableListOf(),
)
