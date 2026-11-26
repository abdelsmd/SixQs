package com.barakah354.sixqs.data.database

import androidx.room.TypeConverter
import com.barakah354.sixqs.features.analysis.data.enums.Confidence
import com.barakah354.sixqs.features.analysis.data.enums.Precision
import com.barakah354.sixqs.features.analysis.data.enums.QuestionKey
import com.barakah354.sixqs.features.analysis.data.enums.SyncStatus
import com.barakah354.sixqs.features.auth.data.enums.AuthProvider
import com.barakah354.sixqs.features.auth.data.enums.ThemePreference

class DataConverter {

    @TypeConverter
    fun fromConfidence(value: Confidence?): String? = value?.value

    @TypeConverter
    fun toConfidence(value: String?): Confidence? = value?.let { Confidence.fromValue(it) }

    @TypeConverter
    fun fromPrecision(value: Precision?): String? = value?.value

    @TypeConverter
    fun toPrecision(value: String?): Precision? = value?.let { Precision.fromValue(it) }

    @TypeConverter
    fun fromQuestionKey(value: QuestionKey?): String? = value?.value

    @TypeConverter
    fun toQuestionKey(value: String?): QuestionKey? = value?.let { QuestionKey.fromValue(it) }

    @TypeConverter
    fun fromSyncStatus(value: SyncStatus?): String? = value?.value

    @TypeConverter
    fun toSyncStatus(value: String?): SyncStatus? = value?.let { SyncStatus.fromValue(it) }

    @TypeConverter
    fun fromAuthProvider(value: AuthProvider?): String? = value?.value

    @TypeConverter
    fun toAuthProvider(value: String?): AuthProvider? = value?.let { AuthProvider.fromValue(it) }

    @TypeConverter
    fun fromThemePreference(value: ThemePreference?): String? = value?.value

    @TypeConverter
    fun toThemePreference(value: String?): ThemePreference? = value?.let { ThemePreference.fromValue(it) }

}
