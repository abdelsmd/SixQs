package com.barakah354.sixqs.features.analysis.data.sources.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.barakah354.sixqs.features.analysis.data.entities.AnalysisEntity
import com.barakah354.sixqs.features.analysis.data.entities.GlossaryTermEntity
import com.barakah354.sixqs.features.analysis.data.entities.PersonEntity
import com.barakah354.sixqs.features.analysis.data.entities.PersonSocialEntity
import com.barakah354.sixqs.features.analysis.data.entities.PlaceEntity
import com.barakah354.sixqs.features.analysis.data.relationships.AnalysisWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface AnalysisDao {

    @Transaction
    @Query("SELECT * FROM analyses ORDER BY createdAt DESC")
    fun observeAllAnalyses(): Flow<List<AnalysisWithDetails>>

    @Transaction
    @Query("SELECT * FROM analyses WHERE id = :id")
    suspend fun getAnalysisById(id: String): AnalysisWithDetails?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalysis(analysis: AnalysisEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerson(person: PersonEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSocials(socials: List<PersonSocialEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaces(places: List<PlaceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGlossaryTerms(terms: List<GlossaryTermEntity>)

    @Query("DELETE FROM analyses WHERE id = :id")
    suspend fun deleteAnalysisById(id: String)

    @Query("DELETE FROM analyses")
    suspend fun deleteAllAnalyses()

    @Transaction
    suspend fun insertFullAnalysis(
        analysis: AnalysisEntity,
        peopleWithSocials: List<Pair<PersonEntity, List<PersonSocialEntity>>>,
        places: List<PlaceEntity>,
        glossaryTerms: List<GlossaryTermEntity>
    ) {
        deleteAnalysisById(analysis.id)
        insertAnalysis(analysis)

        peopleWithSocials.forEach { (person, socials) ->
            val personId = insertPerson(person.copy(analysisId = analysis.id))
            if (socials.isNotEmpty()) {
                insertSocials(socials.map { it.copy(personId = personId) })
            }
        }

        if (places.isNotEmpty()) {
            insertPlaces(places.map { it.copy(analysisId = analysis.id) })
        }

        if (glossaryTerms.isNotEmpty()) {
            insertGlossaryTerms(glossaryTerms.map { it.copy(analysisId = analysis.id) })
        }
    }
}
