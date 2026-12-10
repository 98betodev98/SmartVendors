
package com.example.smartvendors.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.smartvendors.data.local.entity.ProductEntity

@Dao
interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Query("SELECT * FROM productos ORDER BY position ASC")
    suspend fun getAllProducts(): List<ProductEntity>

    @Query("DELETE FROM productos")
    suspend fun deleteAllProducts()

    @Query("SELECT COUNT(*) FROM productos")
    suspend fun getProductCount(): Int

    // HU20: Actualizar únicamente el stock
    @Query("UPDATE productos SET stock = :newStock WHERE id = :productId")
    suspend fun updateStock(productId: Int, newStock: Int)

    @Transaction
    suspend fun replaceAllProducts(products: List<ProductEntity>) {
        deleteAllProducts()
        insertProducts(products)
    }
}
