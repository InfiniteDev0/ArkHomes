package com.arkhomes.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.arkhomes.core.data.local.entity.PropertyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDao {

    @Query("SELECT * FROM properties ORDER BY listedAt DESC")
    fun getAllProperties(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties WHERE listingType = :type ORDER BY listedAt DESC")
    fun getPropertiesByType(type: String): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties WHERE isFeatured = 1 ORDER BY listedAt DESC")
    fun getFeaturedProperties(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getPropertyById(id: String): PropertyEntity?

    @Query(
            "SELECT * FROM properties WHERE city LIKE '%' || :query || '%' OR state LIKE '%' || :query || '%' OR street LIKE '%' || :query || '%'"
    )
    fun searchProperties(query: String): Flow<List<PropertyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(properties: List<PropertyEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(property: PropertyEntity)

    @Query("DELETE FROM properties") suspend fun clearAll()

    @Query("DELETE FROM properties WHERE id = :id") suspend fun deleteById(id: String)
}
