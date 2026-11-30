package com.example.blooddonation.di

import com.example.blooddonation.common.Constants
import com.example.blooddonation.data.data_sources.remote.NominatimApi
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.data.repositories.BloodRequestRepository
import com.example.blooddonation.data.repositories.DonorRepository
import com.example.blooddonation.data.repositories.FirebaseAuthRepository
import com.example.blooddonation.data.repositories.FirebaseBloodRequestRepository
import com.example.blooddonation.data.repositories.FirebaseDonorRepository
import com.example.blooddonation.data.repositories.PlaceRepository
import com.example.blooddonation.data.repositories.PlaceRepositoryImpl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // ---------- Firebase ----------

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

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

    // ---------- API REST (Retrofit), comme providePaprikaApi dans Crypto ----------

    @Provides
    @Singleton
    fun provideNominatimApi(): NominatimApi {
        return Retrofit.Builder()
            .baseUrl(Constants.NOMINATIM_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NominatimApi::class.java)
    }

    @Provides
    @Singleton
    fun providePlaceRepository(api: NominatimApi): PlaceRepository =
        PlaceRepositoryImpl(api)
}