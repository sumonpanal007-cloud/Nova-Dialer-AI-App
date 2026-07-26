package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val secondaryPhone: String = "",
    val email: String = "",
    val company: String = "",
    val jobTitle: String = "",
    val address: String = "",
    val birthday: String = "",
    val anniversary: String = "",
    val notes: String = "",
    val groupCategory: String = "General", // Favorites, Family, Business, VIP, Friends
    val tags: String = "", // Comma-separated tags
    val isFavorite: Boolean = false,
    val isHidden: Boolean = false,
    val avatarColorHex: String = "#3B82F6",
    val preferredSimSlot: Int = 0, // 0 = Auto, 1 = SIM 1, 2 = SIM 2
    val storageLocation: String = "Google Account (Gmail)", // Google Account (Gmail), SIM 1, SIM 2, Phone Storage
    val customRingtone: String = "Default",
    val createdAt: Long = System.currentTimeMillis()
)
