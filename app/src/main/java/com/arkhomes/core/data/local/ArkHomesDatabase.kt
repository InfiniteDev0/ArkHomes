package com.arkhomes.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.arkhomes.core.data.local.dao.PropertyDao
import com.arkhomes.core.data.local.dao.UserDao
import com.arkhomes.core.data.local.entity.PropertyEntity
import com.arkhomes.core.data.local.entity.UserEntity

@Database(entities = [PropertyEntity::class, UserEntity::class], version = 1, exportSchema = true)
abstract class ArkHomesDatabase : RoomDatabase() {
    abstract fun propertyDao(): PropertyDao
    abstract fun userDao(): UserDao
}
