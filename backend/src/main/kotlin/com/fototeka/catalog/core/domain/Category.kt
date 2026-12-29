package com.fototeka.catalog.core.domain

import jakarta.persistence.*

@Entity
@Table(name = "categories", schema = "catalog")
class Category(val name: String, val slug: String) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val categoryId: Long = 0
}
