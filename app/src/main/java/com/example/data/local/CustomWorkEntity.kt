package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ReportWorkSection(
    val key: String,
    val title: String,
    val subtitle: String,
    val badge: String,
) {
    MONTHLY(
        key = "MONTHLY",
        title = "1. Monthly Report",
        subtitle = "30 NHM incentive works & fixed monthly rates",
        badge = "NHM 30-Col",
    ),
    EXTRA_MONEY(
        key = "EXTRA_MONEY",
        title = "2. Extra Money Report",
        subtitle = "State Govt extra allowance heads & rates",
        badge = "Extra ₹10k",
    ),
    HEADWISE(
        key = "HEADWISE",
        title = "3. Headwise Report",
        subtitle = "State Govt fund 5-head & extra grant rates",
        badge = "Headwise",
    ),
    ;

    companion object {
        fun fromKey(key: String): ReportWorkSection =
            entries.firstOrNull { it.key == key } ?: MONTHLY
    }
}

@Entity(tableName = "custom_works")
data class CustomWorkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val rate: Int,
    val category: String = "General",
    val unitLabel: String = "Per Activity",
    val isDefault: Boolean = false,
    val reportType: String = ReportWorkSection.MONTHLY.key,
)
