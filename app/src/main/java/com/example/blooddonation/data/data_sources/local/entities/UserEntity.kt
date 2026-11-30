package com.example.blooddonation.data.data_sources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.blooddonation.domain.models.AppUser
import com.example.blooddonation.domain.models.UserRole

/** Table "users" : le profil de l'utilisateur connecté (donneur ou hôpital). */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val city: String
)

fun UserEntity.toDomain() = AppUser(id = id, name = name, email = email, role = role, city = city)

fun AppUser.toEntity() = UserEntity(id = id, name = name, email = email, role = role, city = city)