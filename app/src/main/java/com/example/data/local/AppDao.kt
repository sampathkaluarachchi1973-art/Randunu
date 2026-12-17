package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AccountEntity
import com.example.data.model.BusinessProfileEntity
import com.example.data.model.CampaignEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.CollaborationRequestEntity
import com.example.data.model.CommercialVideoEntity
import com.example.data.model.InfluencerProfileEntity
import com.example.data.model.MessageEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.PaymentRecordEntity
import com.example.data.model.ReviewEntity
import com.example.data.model.SavedInfluencerEntity
import com.example.data.model.SocialAccountEntity
import com.example.data.model.VideoInfluencerTagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Categories
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(items: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: CategoryEntity)

    // Accounts
    @Query("SELECT * FROM accounts")
    fun observeAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
    suspend fun getAccountById(id: String): AccountEntity?

    @Query("SELECT * FROM accounts WHERE LOWER(email) = LOWER(:identifier) OR LOWER(username) = LOWER(:identifier) LIMIT 1")
    suspend fun findAccountByLogin(identifier: String): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(items: List<AccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: AccountEntity)

    // Influencers
    @Query("SELECT * FROM influencer_profiles")
    fun observeInfluencers(): Flow<List<InfluencerProfileEntity>>

    @Query("SELECT * FROM influencer_profiles WHERE id = :id LIMIT 1")
    suspend fun getInfluencerById(id: String): InfluencerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInfluencers(items: List<InfluencerProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInfluencer(profile: InfluencerProfileEntity)

    // Social accounts
    @Query("SELECT * FROM social_accounts")
    fun observeSocialAccounts(): Flow<List<SocialAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSocialAccounts(items: List<SocialAccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSocialAccount(account: SocialAccountEntity)

    // Businesses
    @Query("SELECT * FROM business_profiles")
    fun observeBusinesses(): Flow<List<BusinessProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusinesses(items: List<BusinessProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBusiness(profile: BusinessProfileEntity)

    // Commercial videos
    @Query("SELECT * FROM commercial_videos ORDER BY createdAt DESC")
    fun observeVideos(): Flow<List<CommercialVideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(items: List<CommercialVideoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVideo(video: CommercialVideoEntity)

    // Video Tags
    @Query("SELECT * FROM video_influencer_tags")
    fun observeVideoTags(): Flow<List<VideoInfluencerTagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideoTags(items: List<VideoInfluencerTagEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVideoTag(tag: VideoInfluencerTagEntity)

    // Saved Influencers
    @Query("SELECT * FROM saved_influencers")
    fun observeSavedInfluencers(): Flow<List<SavedInfluencerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedInfluencers(items: List<SavedInfluencerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedInfluencer(item: SavedInfluencerEntity)

    @Query("DELETE FROM saved_influencers WHERE businessId = :businessId AND influencerId = :influencerId")
    suspend fun deleteSavedInfluencer(businessId: String, influencerId: String)

    // Campaigns
    @Query("SELECT * FROM campaigns ORDER BY createdAt DESC")
    fun observeCampaigns(): Flow<List<CampaignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaigns(items: List<CampaignEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCampaign(campaign: CampaignEntity)

    // Collaborations
    @Query("SELECT * FROM collaboration_requests ORDER BY updatedAt DESC")
    fun observeCollaborations(): Flow<List<CollaborationRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollaborations(items: List<CollaborationRequestEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCollaboration(collab: CollaborationRequestEntity)

    // Reviews
    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun observeReviews(): Flow<List<ReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(items: List<ReviewEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReview(review: ReviewEntity)

    // Messages
    @Query("SELECT * FROM messages ORDER BY sentAt ASC")
    fun observeMessages(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(items: List<MessageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(message: MessageEntity)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(items: List<NotificationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE targetAccountId = :accountId")
    suspend fun markAllNotificationsRead(accountId: String)

    // Payments
    @Query("SELECT * FROM payments ORDER BY createdAt DESC")
    fun observePayments(): Flow<List<PaymentRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(items: List<PaymentRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayment(payment: PaymentRecordEntity)

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun categoryCount(): Int
}
