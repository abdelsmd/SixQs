package com.barakah354.sixqs.data.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import com.barakah354.sixqs.features.analysis.data.sources.local.AnalysisDao
import com.barakah354.sixqs.features.analysis.data.sources.local.HistoryDao
import com.barakah354.sixqs.features.analysis.data.entities.AnalysisEntity
import com.barakah354.sixqs.features.analysis.data.entities.GlossaryTermEntity
import com.barakah354.sixqs.features.analysis.data.entities.HistoryEntryEntity
import com.barakah354.sixqs.features.analysis.data.entities.PersonEntity
import com.barakah354.sixqs.features.analysis.data.entities.PersonSocialEntity
import com.barakah354.sixqs.features.analysis.data.entities.PlaceEntity
import com.barakah354.sixqs.features.auth.data.entities.Account
import com.barakah354.sixqs.features.auth.data.sources.local.AccountsDao

// The Room compiler generates the `actual` implementations.
@Suppress("NO_ACTUAL_FOR_EXPECT", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

@Database(
    entities = [
        Account::class,
        AnalysisEntity::class,
        PersonEntity::class,
        PersonSocialEntity::class,
        PlaceEntity::class,
        GlossaryTermEntity::class,
        HistoryEntryEntity::class,
    ],
    exportSchema = true,
    version = 1,
)
@TypeConverters(DataConverter::class)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun getAccountsDao(): AccountsDao

    abstract fun getAnalysisDao(): AnalysisDao

    abstract fun getHistoryDao(): HistoryDao

}
