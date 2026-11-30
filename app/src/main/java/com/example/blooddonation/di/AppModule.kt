package com.example.blooddonation.di

import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.data.repositories.BloodRequestRepository
import com.example.blooddonation.data.repositories.DonorRepository
import com.example.blooddonation.data.repositories.FirebaseAuthRepository
import com.example.blooddonation.data.repositories.FirebaseBloodRequestRepository
import com.example.blooddonation.data.repositories.FirebaseDonorRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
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
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    // Pour revenir aux données factices, il suffit de remettre les anciennes classes ici.
    @Provides
    @Singleton
    fun provideAuthRepository(auth: FirebaseAuth, db: FirebaseFirestore): AuthRepository =
        FirebaseAuthRepository(auth, db)

    @Provides
    @Singleton
    fun provideDonorRepository(db: FirebaseFirestore): DonorRepository =
        FirebaseDonorRepository(db)

    @Provides
    @Singleton
    fun provideBloodRequestRepository(db: FirebaseFirestore): BloodRequestRepository =
        FirebaseBloodRequestRepository(db)
}