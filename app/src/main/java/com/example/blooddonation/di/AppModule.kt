package com.example.blooddonation.di

import com.example.blooddonation.data.data_sources.local.FakeDataSource
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.data.repositories.AuthRepositoryImpl
import com.example.blooddonation.data.repositories.BloodRequestRepository
import com.example.blooddonation.data.repositories.BloodRequestRepositoryImpl
import com.example.blooddonation.data.repositories.DonorRepository
import com.example.blooddonation.data.repositories.DonorRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAuthRepository(dataSource: FakeDataSource): AuthRepository =
        AuthRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideDonorRepository(dataSource: FakeDataSource): DonorRepository =
        DonorRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideBloodRequestRepository(dataSource: FakeDataSource): BloodRequestRepository =
        BloodRequestRepositoryImpl(dataSource)
}