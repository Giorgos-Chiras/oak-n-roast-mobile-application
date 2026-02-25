package com.oaknroast.backend.savedOrder.model

import jakarta.persistence.*

@Entity
@Table(name = "saved_order")
data class SavedOrder(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    //TODO: Add join column (when users are added)
    var userId: Long,
    var name: String,

    @OneToMany(
        mappedBy = "savedOrder",
        cascade = [(CascadeType.ALL)],
        orphanRemoval = true
    )

    var items: MutableList<SavedOrderItem> = mutableListOf(),
)
