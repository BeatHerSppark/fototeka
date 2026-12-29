package com.fototeka.catalog.core.domain

import jakarta.persistence.*

@Entity
@Table(name = "article_images", schema = "catalog")
class ArticleImage(
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "article_id") val article: Article,
    val url: String,
    val sortOrder: Int,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val imageId: Long = 0
}
