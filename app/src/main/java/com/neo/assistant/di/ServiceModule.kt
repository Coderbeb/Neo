package com.neo.assistant.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * ServiceModule provides service-level dependencies.
 * Components like SpeechRecognizerManager, TTSManager, etc.
 * will be added here in later phases since they require
 * the foreground service context.
 */
@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {
    // Service-level providers will be added in Phase 3-4
    // when SpeechRecognizerManager, TTSManager, CommandBrain,
    // ActionExecutor, and StateMachine are implemented.
}
