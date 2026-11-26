package com.barakah354.sixqs.features.analysis.data.relationships

import androidx.room.Embedded
import androidx.room.Relation
import com.barakah354.sixqs.features.analysis.data.entities.PersonEntity
import com.barakah354.sixqs.features.analysis.data.entities.PersonSocialEntity

data class PersonWithSocials(
    @Embedded val person: PersonEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "personId"
    )
    val socials: List<PersonSocialEntity>
)