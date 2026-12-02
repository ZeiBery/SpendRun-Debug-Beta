package com.example.domain.usecase

import com.example.domain.model.Category
import com.example.domain.model.TransactionType
import com.example.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow

class CategoryUseCases(private val repo: CategoryRepository) {
    fun observe(type: TransactionType? = null): Flow<List<Category>> = repo.observeCategories(type)
    suspend fun add(name: String, type: TransactionType): Result<Category> = repo.addCategory(name, type)
    suspend fun rename(id: String, newName: String): Result<Unit> = repo.renameCategory(id, newName)
    suspend fun delete(id: String): Result<Unit> = repo.deleteCategoryAtomically(id)
}
