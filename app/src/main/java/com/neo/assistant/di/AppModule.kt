package com.neo.assistant.di

import android.content.Context
import android.content.SharedPreferences
import com.neo.assistant.utils.LogManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("neo_prefs", Context.MODE_PRIVATE)
    }

    @Provides
    @Singleton
    fun provideLogManager(
        @ApplicationContext context: Context
    ): LogManager {
        return LogManager(context)
    }
}
