package com.sdevstudio.pomodorotimer.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.sdevstudio.pomodorotimer.core.data.database.PomodoroDatabase
import com.sdevstudio.pomodorotimer.core.data.database.SessionLogDao
import com.sdevstudio.pomodorotimer.core.data.repository.SessionLogRepository
import com.sdevstudio.pomodorotimer.core.data.repository.SessionLogRepositoryImpl
import com.sdevstudio.pomodorotimer.core.data.repository.SettingsRepository
import com.sdevstudio.pomodorotimer.core.data.repository.SettingsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.userSettingsDataStore : DataStore<Preferences> by preferencesDataStore(
    name = "user_settings"
)

@Module
@InstallIn(SingletonComponent::class)
object DataProvidesModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.userSettingsDataStore
    }

    @Provides
    @Singleton
    fun providePomodoroDatabase(@ApplicationContext context: Context): PomodoroDatabase {
        return Room.databaseBuilder(
            context,
            PomodoroDatabase::class.java,
            "pomodoro_timer.db"
        ).build()
    }

    @Provides
    fun provideSessionLogDao(database: PomodoroDatabase): SessionLogDao {
        return database.sessionLogDao()
    }

}

@Module
@InstallIn(SingletonComponent::class)
abstract class DataBindsModule {

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindSessionLogRepository(impl: SessionLogRepositoryImpl): SessionLogRepository
}