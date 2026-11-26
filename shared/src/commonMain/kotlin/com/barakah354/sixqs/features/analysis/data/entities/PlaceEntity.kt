package com.barakah354.sixqs.features.analysis.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "analysis_places",
    foreignKeys = [
        ForeignKey(
            entity = AnalysisEntity::class,
            parentColumns = ["id"],
            childColumns = ["analysisId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["analysisId"])]
)
data class PlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val analysisId: String,
    val name: String,
    val contextHint: String,
    val wikipediaUrl: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val isObscure: Boolean
)