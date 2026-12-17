package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.AccountEntity
import com.example.data.model.AccountRole
import com.example.data.model.BusinessProfileEntity
import com.example.data.model.CampaignEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.CollaborationRequestEntity
import com.example.data.model.CollaborationStatus
import com.example.data.model.CommercialVideoEntity
import com.example.data.model.InfluencerProfileEntity
import com.example.data.model.MessageEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.PaymentRecordEntity
import com.example.data.model.PaymentStatus
import com.example.data.model.ReviewEntity
import com.example.data.model.SavedInfluencerEntity
import com.example.data.model.SocialAccountEntity
import com.example.data.model.SocialPlatform
import com.example.data.model.TagApprovalStatus
import com.example.data.model.VerificationStatus
import com.example.data.model.VideoInfluencerTagEntity

class MarketplaceConverters {
    @TypeConverter fun fromRole(value: AccountRole): String = value.name
    @TypeConverter fun toRole(value: String): AccountRole =
        enumValues<AccountRole>().firstOrNull { it.name == value } ?: AccountRole.INFLUENCER

    @TypeConverter fun fromVerification(value: VerificationStatus): String = value.name
    @TypeConverter fun toVerification(value: String): VerificationStatus =
        enumValues<VerificationStatus>().firstOrNull { it.name == value } ?: VerificationStatus.UNVERIFIED

    @TypeConverter fun fromPlatform(value: SocialPlatform): String = value.name
    @TypeConverter fun toPlatform(value: String): SocialPlatform =
        enumValues<SocialPlatform>().firstOrNull { it.name == value } ?: SocialPlatform.INSTAGRAM

    @TypeConverter fun fromCollabStatus(value: CollaborationStatus): String = value.name
    @TypeConverter fun toCollabStatus(value: String): CollaborationStatus =
        enumValues<CollaborationStatus>().firstOrNull { it.name == value } ?: CollaborationStatus.PENDING

    @TypeConverter fun fromTagStatus(value: TagApprovalStatus): String = value.name
    @TypeConverter fun toTagStatus(value: String): TagApprovalStatus =
        enumValues<TagApprovalStatus>().firstOrNull { it.name == value } ?: TagApprovalStatus.PENDING

    @TypeConverter fun fromPaymentStatus(value: PaymentStatus): String = value.name
    @TypeConverter fun toPaymentStatus(value: String): PaymentStatus =
        enumValues<PaymentStatus>().firstOrNull { it.name == value } ?: PaymentStatus.ESCROW_HELD
}

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        InfluencerProfileEntity::class,
        SocialAccountEntity::class,
        BusinessProfileEntity::class,
        CommercialVideoEntity::class,
        VideoInfluencerTagEntity::class,
        SavedInfluencerEntity::class,
        CampaignEntity::class,
        CollaborationRequestEntity::class,
        ReviewEntity::class,
        MessageEntity::class,
        NotificationEntity::class,
        PaymentRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(MarketplaceConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "influencer_marketplace.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
