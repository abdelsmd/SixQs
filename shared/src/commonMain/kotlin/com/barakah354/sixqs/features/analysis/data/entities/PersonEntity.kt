package com.barakah354.sixqs.features.analysis.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "analysis_people",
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
data class PersonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val analysisId: String,
    val name: String,
    val entityType: String,
    val roleInStory: String,
    val description: String,
    val wikipediaUrl: String? = null,
    val imageUrl: String? = null,
    val isPublicFigure: Boolean,
    val isObscure: Boolean
)