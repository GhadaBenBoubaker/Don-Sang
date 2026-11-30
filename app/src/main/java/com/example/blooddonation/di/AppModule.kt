package com.example.blooddonation.di

import android.content.Context
import androidx.room.Room
import com.example.blooddonation.common.Constants
import com.example.blooddonation.data.data_sources.local.BloodDonationDatabase
import com.example.blooddonation.data.data_sources.local.dao.BloodRequestDao
import com.example.blooddonation.data.data_sources.local.dao.DonorDao
import com.example.blooddonation.data.data_sources.local.dao.PlaceDao
import com.example.blooddonation.data.data_sources.local.dao.UserDao
import com.example.blooddonation.data.data_sources.remote.NominatimApi
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.data.repositories.AuthRepositoryImpl
import com.example.blooddonation.data.repositories.BloodRequestRepository
import com.example.blooddonation.data.repositories.BloodRequestRepositoryImpl
import com.example.blooddonation.data.repositories.DonorRepository
import com.example.blooddonation.data.repositories.DonorRepositoryImpl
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
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

/**
 * Module Hilt : explique à Hilt COMMENT fabriquer les objets qu'il ne peut pas créer seul.
 * Chaque fonction @Provides = une recette. @Singleton = un seul exemplaire pour toute l'app.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // ---------- Firebase (source distante) ----------

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    // ---------- Base locale Room ----------

    /** Une seule base pour toute l'app. Le fichier s'appelle blood_donation.db. */
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BloodDonationDatabase =
        Room.databaseBuilder(context, BloodDonationDatabase::class.java, "blood_donation.db")
            .fallbackToDestructiveMigration()   // en développement : si la structure change, on recrée la base
            .build()

    // Les DAO sont fournis par la base : Hilt pourra les injecter dans les repositories
    @Provides
    fun provideBloodRequestDao(db: BloodDonationDatabase): BloodRequestDao = db.bloodRequestDao()

    @Provides
    fun provideDonorDao(db: BloodDonationDatabase): DonorDao = db.donorDao()

    @Provides
    fun providePlaceDao(db: BloodDonationDatabase): PlaceDao = db.placeDao()

    @Provides
    fun provideUserDao(db: BloodDonationDatabase): UserDao = db.userDao()

    // ---------- Repositories : source distante + source locale ----------

    // Connexion : Firebase Auth + profil copié dans Room
    @Provides
    @Singleton
    fun provideAuthRepository(
        auth: FirebaseAuth,
        remote: FirebaseAuthRepository,   // Hilt le construit tout seul (il a @Inject constructor)
        userDao: UserDao,
        database: BloodDonationDatabase
    ): AuthRepository = AuthRepositoryImpl(auth, remote, userDao, database)

    // Donneur : Firestore + Room
    @Provides
    @Singleton
    fun provideDonorRepository(
        remote: FirebaseDonorRepository,
        dao: DonorDao
    ): DonorRepository = DonorRepositoryImpl(remote, dao)

    // Demandes de sang et réponses : Firestore + Room
    @Provides
    @Singleton
    fun provideBloodRequestRepository(
        remote: FirebaseBloodRequestRepository,
        dao: BloodRequestDao
    ): BloodRequestRepository = BloodRequestRepositoryImpl(remote, dao)

    // ---------- API REST (Retrofit) ----------

    @Provides
    @Singleton
    fun provideNominatimApi(): NominatimApi {
        return Retrofit.Builder()
            .baseUrl(Constants.NOMINATIM_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NominatimApi::class.java)
    }

    // Localisation des hôpitaux : API Nominatim + cache Room
    @Provides
    @Singleton
    fun providePlaceRepository(api: NominatimApi, dao: PlaceDao): PlaceRepository =
        PlaceRepositoryImpl(api, dao)
}