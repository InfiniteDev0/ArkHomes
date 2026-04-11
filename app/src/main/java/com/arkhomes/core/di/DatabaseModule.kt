package com.arkhomes.core.di

import android.content.Context
import androidx.room.Room
import com.arkhomes.core.data.local.ArkHomesDatabase
import com.arkhomes.core.data.local.dao.PropertyDao
import com.arkhomes.core.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideArkHomesDatabase(@ApplicationContext context: Context): ArkHomesDatabase =
            Room.databaseBuilder(context, ArkHomesDatabase::class.java, "arkhomes.db")
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()

    @Provides
    fun providePropertyDao(database: ArkHomesDatabase): PropertyDao = database.propertyDao()

    @Provides fun provideUserDao(database: ArkHomesDatabase): UserDao = database.userDao()
}
