package com.barakah354.sixqs.features.analysis.data.relationships

import androidx.room.Embedded
import androidx.room.Relation
import com.barakah354.sixqs.features.analysis.data.entities.AnalysisEntity
import com.barakah354.sixqs.features.analysis.data.entities.GlossaryTermEntity
import com.barakah354.sixqs.features.analysis.data.entities.PersonEntity
import com.barakah354.sixqs.features.analysis.data.entities.PlaceEntity
import com.barakah354.sixqs.features.analysis.data.enums.QuestionKey

data class AnalysisWithDetails(
    @Embedded val analysis: AnalysisEntity,
    @Relation(
        entity = PersonEntity::class,
        parentColumn = "id",
        entityColumn = "analysisId"
    )
    val people: List<PersonWithSocials>,
    @Relation(
        parentColumn = "id",
        entityColumn = "analysisId"
    )
    val places: List<PlaceEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "analysisId"
    )
    val glossaryTerms: List<GlossaryTermEntity>
) {
    val whyGlossary: List<GlossaryTermEntity>
        get() = glossaryTerms.filter { it.questionKey == QuestionKey.WHY }

    val howGlossary: List<GlossaryTermEntity>
        get() = glossaryTerms.filter { it.questionKey == QuestionKey.HOW }
}