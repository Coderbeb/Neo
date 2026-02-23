package com.neo.assistant.di

import android.content.Context
import androidx.room.Room
import com.neo.assistant.data.NeoDatabase
import com.neo.assistant.data.dao.*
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
    fun provideDatabase(@ApplicationContext context: Context): NeoDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            NeoDatabase::class.java,
            NeoDatabase.DATABASE_NAME
        )
            .addCallback(NeoDatabase.createPopulateCallback(context))
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideSynonymDao(db: NeoDatabase): SynonymDao = db.synonymDao()

    @Provides
    fun provideLearnedCommandDao(db: NeoDatabase): LearnedCommandDao = db.learnedCommandDao()

    @Provides
    fun provideFailedCommandDao(db: NeoDatabase): FailedCommandDao = db.failedCommandDao()

    @Provides
    fun provideCommandHistoryDao(db: NeoDatabase): CommandHistoryDao = db.commandHistoryDao()

    @Provides
    fun provideContactAliasDao(db: NeoDatabase): ContactAliasDao = db.contactAliasDao()

    @Provides
    fun provideUserSettingsDao(db: NeoDatabase): UserSettingsDao = db.userSettingsDao()

    @Provides
    fun provideAppProfileDao(db: NeoDatabase): AppProfileDao = db.appProfileDao()

    @Provides
    fun provideMonitoringRuleDao(db: NeoDatabase): MonitoringRuleDao = db.monitoringRuleDao()

    @Provides
    fun provideLogDao(db: NeoDatabase): LogDao = db.logDao()
}
