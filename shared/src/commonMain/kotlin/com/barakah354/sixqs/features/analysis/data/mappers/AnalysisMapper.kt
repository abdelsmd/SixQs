package com.barakah354.sixqs.features.analysis.data.mappers

import com.barakah354.sixqs.features.analysis.data.common.QuestionBaseData
import com.barakah354.sixqs.features.analysis.data.common.WhenQuestionData
import com.barakah354.sixqs.features.analysis.data.entities.AnalysisEntity
import com.barakah354.sixqs.features.analysis.data.entities.GlossaryTermEntity
import com.barakah354.sixqs.features.analysis.data.entities.PersonEntity
import com.barakah354.sixqs.features.analysis.data.entities.PersonSocialEntity
import com.barakah354.sixqs.features.analysis.data.entities.PlaceEntity
import com.barakah354.sixqs.features.analysis.data.enums.Confidence
import com.barakah354.sixqs.features.analysis.data.enums.Precision
import com.barakah354.sixqs.features.analysis.data.enums.QuestionKey
import com.barakah354.sixqs.features.analysis.data.models.EnrichedAnalysis
import com.barakah354.sixqs.features.analysis.data.models.RawQuestionBaseDto

object AnalysisMapper {

    fun toAnalysisEntity(
        enriched: EnrichedAnalysis,
        createdAt: Long,
    ): AnalysisEntity = AnalysisEntity(
        id = enriched.id,
        title = enriched.title,
        oneLineSummary = enriched.oneLineSummary,
        articleLanguage = enriched.articleLanguage,
        sourceName = enriched.sourceName,
        canonicalUrl = enriched.canonicalUrl,
        what = enriched.what.toQuestionBaseData(),
        who = enriched.whoBase.toQuestionBaseData(),
        whenQuestion = WhenQuestionData(
            base = QuestionBaseData(
                headline = enriched.whenQuestion.headline.orEmpty(),
                details = enriched.whenQuestion.details.orEmpty(),
                confidence = Confidence.fromValue(enriched.whenQuestion.confidence),
                notStatedNote = enriched.whenQuestion.notStatedNote,
            ),
            eventDatetime = enriched.whenQuestion.eventDatetime,
            endDatetime = enriched.whenQuestion.endDatetime,
            timezone = enriched.whenQuestion.timezone,
            precision = Precision.fromValue(enriched.whenQuestion.precision),
            originalText = enriched.whenQuestion.originalText.orEmpty(),
        ),
        where = enriched.whereBase.toQuestionBaseData(),
        why = enriched.whyBase.toQuestionBaseData(),
        how = enriched.howBase.toQuestionBaseData(),
        createdAt = createdAt,
    )

    fun toPeopleWithSocials(
        enriched: EnrichedAnalysis,
    ): List<Pair<PersonEntity, List<PersonSocialEntity>>> =
        enriched.people.map { person ->
            val entity = PersonEntity(
                analysisId = enriched.id,
                name = person.name,
                entityType = person.entityType,
                roleInStory = person.roleInStory,
                description = person.description,
                wikipediaUrl = person.wikipediaUrl,
                imageUrl = person.imageUrl,
                isPublicFigure = person.isPublicFigure,
                isObscure = person.isObscure,
            )
            val socials = person.social.map { link ->
                PersonSocialEntity(
                    personId = 0L,
                    platform = link.platform,
                    url = link.url,
                )
            }
            entity to socials
        }

    fun toPlaceEntities(enriched: EnrichedAnalysis): List<PlaceEntity> =
        enriched.places.map { place ->
            PlaceEntity(
                analysisId = enriched.id,
                name = place.name,
                contextHint = place.contextHint,
                wikipediaUrl = place.wikipediaUrl,
                lat = place.lat,
                lng = place.lng,
                isObscure = place.isObscure,
            )
        }

    fun toGlossaryEntities(enriched: EnrichedAnalysis): List<GlossaryTermEntity> {
        val whyTerms = enriched.whyGlossary.map { term ->
            GlossaryTermEntity(
                analysisId = enriched.id,
                questionKey = QuestionKey.WHY,
                term = term.term,
                simpleExplanation = term.simpleExplanation,
            )
        }
        val howTerms = enriched.howGlossary.map { term ->
            GlossaryTermEntity(
                analysisId = enriched.id,
                questionKey = QuestionKey.HOW,
                term = term.term,
                simpleExplanation = term.simpleExplanation,
            )
        }
        return whyTerms + howTerms
    }

    private fun RawQuestionBaseDto.toQuestionBaseData(): QuestionBaseData = QuestionBaseData(
        headline = headline.orEmpty(),
        details = details.orEmpty(),
        confidence = Confidence.fromValue(confidence),
        notStatedNote = notStatedNote,
    )
}
