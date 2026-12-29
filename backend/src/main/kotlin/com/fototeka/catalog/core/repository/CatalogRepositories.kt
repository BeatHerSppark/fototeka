package com.fototeka.catalog.core.repository

import com.fototeka.catalog.core.domain.Article
import com.fototeka.catalog.core.domain.Category
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query

interface ArticleRepository : JpaRepository<Article, Long>, JpaSpecificationExecutor<Article> {
    fun findBySeoUrl(seoUrl: String): Article?

    fun existsBySeoUrl(seoUrl: String): Boolean

    /** Row lock: two customers can never reserve or buy the same camera. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Article a WHERE a.articleId = :articleId")
    fun findByIdForUpdate(articleId: Long): Article?

    @Query("SELECT DISTINCT a.brand FROM Article a WHERE a.status <> 'SOLD' ORDER BY a.brand")
    fun findBrands(): List<String>
}

interface CategoryRepository : JpaRepository<Category, Long> {
    fun findBySlug(slug: String): Category?
}
