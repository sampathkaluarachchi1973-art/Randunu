package com.example.data.repository

import com.example.data.local.AppDao
import com.example.data.local.SessionPreferences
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
import com.example.data.model.SeedData
import com.example.data.model.SocialAccountEntity
import com.example.data.model.SocialPlatform
import com.example.data.model.TagApprovalStatus
import com.example.data.model.VerificationStatus
import com.example.data.model.VideoInfluencerTagEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.random.Random

class MarketplaceRepository(
    private val dao: AppDao,
    private val sessionPrefs: SessionPreferences
) {
    val activeAccountId: Flow<String?> = sessionPrefs.activeAccountId
    val preferredCurrency: Flow<String> = sessionPrefs.preferredCurrency

    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val accounts: Flow<List<AccountEntity>> = dao.observeAccounts()
    val influencers: Flow<List<InfluencerProfileEntity>> = dao.observeInfluencers()
    val socialAccounts: Flow<List<SocialAccountEntity>> = dao.observeSocialAccounts()
    val businesses: Flow<List<BusinessProfileEntity>> = dao.observeBusinesses()
    val videos: Flow<List<CommercialVideoEntity>> = dao.observeVideos()
    val videoTags: Flow<List<VideoInfluencerTagEntity>> = dao.observeVideoTags()
    val savedInfluencers: Flow<List<SavedInfluencerEntity>> = dao.observeSavedInfluencers()
    val campaigns: Flow<List<CampaignEntity>> = dao.observeCampaigns()
    val collaborations: Flow<List<CollaborationRequestEntity>> = dao.observeCollaborations()
    val reviews: Flow<List<ReviewEntity>> = dao.observeReviews()
    val messages: Flow<List<MessageEntity>> = dao.observeMessages()
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val payments: Flow<List<PaymentRecordEntity>> = dao.observePayments()

    suspend fun ensureSeeded() {
        if (dao.categoryCount() == 0) {
            dao.insertCategories(SeedData.categories)
            dao.insertAccounts(SeedData.accounts)
            dao.insertBusinesses(SeedData.businesses)
            dao.insertInfluencers(SeedData.influencers)
            dao.insertSocialAccounts(SeedData.socialAccounts)
            dao.insertVideos(SeedData.commercialVideos)
            dao.insertVideoTags(SeedData.videoTags)
            dao.insertCampaigns(SeedData.campaigns)
            dao.insertCollaborations(SeedData.collaborations)
            dao.insertReviews(SeedData.reviews)
            dao.insertMessages(SeedData.messages)
            dao.insertNotifications(SeedData.notifications)
            dao.insertPayments(SeedData.payments)
            dao.insertSavedInfluencers(SeedData.savedInfluencers)
        }
    }

    suspend fun setCurrency(currency: String) {
        sessionPrefs.setPreferredCurrency(currency)
    }

    suspend fun login(identifier: String, password: String): Result<AccountEntity> {
        val account = dao.findAccountByLogin(identifier.trim())
            ?: return Result.failure(IllegalArgumentException("No account found for \"$identifier\""))
        if (account.suspended) {
            return Result.failure(IllegalStateException("This account has been suspended by moderation."))
        }
        val expected = SeedData.hashPassword(password)
        if (account.passwordHash != expected) {
            return Result.failure(IllegalArgumentException("Incorrect password."))
        }
        sessionPrefs.setActiveAccountId(account.id)
        return Result.success(account)
    }

    suspend fun switchAccount(accountId: String) {
        sessionPrefs.setActiveAccountId(accountId)
    }

    suspend fun logout() {
        sessionPrefs.setActiveAccountId(null)
    }

    private fun generateVerificationCode(): String = Random.nextInt(100000, 999999).toString()

    suspend fun registerBusiness(
        businessName: String,
        mainCategory: String,
        subcategory: String,
        country: String,
        city: String,
        locationLabel: String,
        email: String,
        username: String,
        password: String
    ): Result<AccountEntity> {
        if (dao.findAccountByLogin(email.trim()) != null || dao.findAccountByLogin(username.trim()) != null) {
            return Result.failure(IllegalArgumentException("Email or username is already registered."))
        }
        val accId = "acc_biz_${UUID.randomUUID().toString().take(8)}"
        val bizId = "biz_${UUID.randomUUID().toString().take(8)}"
        val code = generateVerificationCode()
        val coords = coordinatesForCity(city, country)

        val account = AccountEntity(
            id = accId,
            role = AccountRole.BUSINESS,
            email = email.trim(),
            username = username.trim(),
            passwordHash = SeedData.hashPassword(password),
            emailVerified = false,
            verificationCode = code
        )
        val business = BusinessProfileEntity(
            id = bizId,
            accountId = accId,
            businessName = businessName.trim(),
            username = username.trim(),
            description = "$mainCategory ($subcategory) brand based in $city, $country.",
            mainCategory = mainCategory,
            subcategory = subcategory,
            country = country.trim(),
            city = city.trim(),
            locationLabel = locationLabel.trim().ifBlank { "$city, $country" },
            latitude = coords.first,
            longitude = coords.second,
            contactEmail = email.trim(),
            verificationStatus = VerificationStatus.PENDING
        )
        dao.upsertAccount(account)
        dao.upsertBusiness(business)
        sessionPrefs.setActiveAccountId(accId)
        return Result.success(account)
    }

    suspend fun registerInfluencer(
        fullName: String,
        creatorName: String,
        nicknamesCsv: String,
        username: String,
        avatarUri: String?,
        coverUri: String?,
        bio: String,
        country: String,
        city: String,
        locationLabel: String,
        email: String,
        password: String,
        languagesCsv: String,
        categoriesCsv: String,
        subcategoriesCsv: String,
        collaborationPreferences: String
    ): Result<AccountEntity> {
        if (dao.findAccountByLogin(email.trim()) != null || dao.findAccountByLogin(username.trim()) != null) {
            return Result.failure(IllegalArgumentException("Email or username is already registered."))
        }
        val accId = "acc_inf_${UUID.randomUUID().toString().take(8)}"
        val infId = "inf_${UUID.randomUUID().toString().take(8)}"
        val code = generateVerificationCode()
        val coords = coordinatesForCity(city, country)

        val account = AccountEntity(
            id = accId,
            role = AccountRole.INFLUENCER,
            email = email.trim(),
            username = username.trim(),
            passwordHash = SeedData.hashPassword(password),
            emailVerified = false,
            verificationCode = code
        )
        val profile = InfluencerProfileEntity(
            id = infId,
            accountId = accId,
            fullName = fullName.trim(),
            creatorName = creatorName.trim().ifBlank { fullName.trim() },
            nicknamesCsv = nicknamesCsv.trim(),
            username = username.trim(),
            avatarKey = "img_hero_marketplace",
            avatarUri = avatarUri,
            coverKey = "img_hero_marketplace",
            coverUri = coverUri,
            bio = bio.trim(),
            country = country.trim(),
            city = city.trim(),
            locationLabel = locationLabel.trim().ifBlank { "$city, $country" },
            latitude = coords.first,
            longitude = coords.second,
            languagesCsv = languagesCsv.trim().ifBlank { "English" },
            categoriesCsv = categoriesCsv,
            subcategoriesCsv = subcategoriesCsv,
            collaborationPreferences = collaborationPreferences.trim(),
            verificationStatus = VerificationStatus.PENDING,
            audienceAuthenticityScore = 15,
            verifiedCommercialScore = 10
        )
        dao.upsertAccount(account)
        dao.upsertInfluencer(profile)
        sessionPrefs.setActiveAccountId(accId)
        return Result.success(account)
    }

    suspend fun verifyEmailCode(accountId: String, enteredCode: String): Result<Unit> {
        val acc = dao.getAccountById(accountId) ?: return Result.failure(IllegalStateException("Account not found"))
        if (acc.verificationCode != enteredCode.trim()) {
            return Result.failure(IllegalArgumentException("Verification code does not match."))
        }
        dao.upsertAccount(acc.copy(emailVerified = true))
        return Result.success(Unit)
    }

    suspend fun resendVerificationCode(accountId: String): String? {
        val acc = dao.getAccountById(accountId) ?: return null
        val newCode = generateVerificationCode()
        dao.upsertAccount(acc.copy(verificationCode = newCode))
        return newCode
    }

    suspend fun updateInfluencerProfile(profile: InfluencerProfileEntity) {
        val coords = if (profile.latitude == 0.0 && profile.longitude == 0.0) {
            coordinatesForCity(profile.city, profile.country)
        } else profile.latitude to profile.longitude
        dao.upsertInfluencer(profile.copy(latitude = coords.first, longitude = coords.second))
    }

    suspend fun updateBusinessProfile(profile: BusinessProfileEntity) {
        val coords = if (profile.latitude == 0.0 && profile.longitude == 0.0) {
            coordinatesForCity(profile.city, profile.country)
        } else profile.latitude to profile.longitude
        dao.upsertBusiness(profile.copy(latitude = coords.first, longitude = coords.second))
    }

    suspend fun upsertSocialAccount(account: SocialAccountEntity) {
        dao.upsertSocialAccount(account.copy(lastUpdatedEpochMs = System.currentTimeMillis(), tokenExpired = false))
    }

    suspend fun toggleSaveInfluencer(businessId: String, influencerId: String, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.deleteSavedInfluencer(businessId, influencerId)
        } else {
            dao.upsertSavedInfluencer(
                SavedInfluencerEntity(
                    id = "${businessId}_${influencerId}",
                    businessId = businessId,
                    influencerId = influencerId
                )
            )
        }
    }

    suspend fun uploadCommercialVideo(
        uploaderInfluencerId: String,
        brandOrBusinessName: String,
        campaignTitle: String,
        category: String,
        productOrServiceName: String,
        localVideoUri: String?,
        externalVideoLink: String,
        originalSocialLink: String,
        campaignDate: String,
        description: String,
        taggedInfluencers: List<InfluencerProfileEntity>
    ) {
        val videoId = "vid_${UUID.randomUUID().toString().take(8)}"
        val thumbKey = when (category) {
            "Fashion & Clothing" -> "img_video_fashion_tokyo"
            "Food & Beverage" -> "img_video_food_colombo"
            "Technology" -> "img_video_tech_creator"
            else -> "img_hero_marketplace"
        }
        val video = CommercialVideoEntity(
            id = videoId,
            uploaderInfluencerId = uploaderInfluencerId,
            businessId = null,
            brandOrBusinessName = brandOrBusinessName.trim(),
            campaignTitle = campaignTitle.trim(),
            category = category,
            productOrServiceName = productOrServiceName.trim(),
            videoSourceType = if (!localVideoUri.isNullOrBlank()) "LOCAL_URI" else "EXTERNAL_LINK",
            localVideoUri = localVideoUri,
            externalVideoLink = externalVideoLink.trim(),
            originalSocialLink = originalSocialLink.trim(),
            thumbnailKey = thumbKey,
            campaignDate = campaignDate.ifBlank { "2026-12-16" },
            description = description.trim(),
            durationSec = 35,
            viewsCount = 1200L,
            likesCount = 140L,
            verifiedViews = externalVideoLink.isNotBlank() || originalSocialLink.isNotBlank()
        )
        dao.upsertVideo(video)

        // Uploader tag is auto-approved; co-starred influencers receive approval requests
        val allTagged = taggedInfluencers.distinctBy { it.id }
        allTagged.forEach { inf ->
            val isUploader = inf.id == uploaderInfluencerId
            dao.upsertVideoTag(
                VideoInfluencerTagEntity(
                    id = "tag_${UUID.randomUUID().toString().take(8)}",
                    videoId = videoId,
                    influencerId = inf.id,
                    influencerDisplayName = inf.creatorName,
                    approvalStatus = if (isUploader) TagApprovalStatus.APPROVED else TagApprovalStatus.PENDING
                )
            )
            if (!isUploader) {
                dao.upsertNotification(
                    NotificationEntity(
                        id = "not_${UUID.randomUUID().toString().take(8)}",
                        targetAccountId = inf.accountId,
                        type = "TAG_REQUEST",
                        title = "Video Tag Request",
                        message = "You were tagged in \"$campaignTitle\" for $brandOrBusinessName. Approve to show it in your portfolio."
                    )
                )
            }
        }
    }

    suspend fun respondToVideoTag(tag: VideoInfluencerTagEntity, approve: Boolean) {
        dao.upsertVideoTag(
            tag.copy(approvalStatus = if (approve) TagApprovalStatus.APPROVED else TagApprovalStatus.DECLINED)
        )
    }

    suspend fun reportVideo(video: CommercialVideoEntity, reason: String) {
        dao.upsertVideo(
            video.copy(
                reportCount = video.reportCount + 1,
                reportReason = reason,
                moderationStatus = "FLAGGED"
            )
        )
    }

    suspend fun createCampaign(campaign: CampaignEntity) {
        dao.upsertCampaign(campaign)
    }

    suspend fun sendCollaborationRequest(
        campaign: CampaignEntity,
        business: BusinessProfileEntity,
        influencer: InfluencerProfileEntity,
        proposedBudget: Double,
        currency: String,
        deliverables: String,
        publishingDate: String,
        instructions: String
    ) {
        val collab = CollaborationRequestEntity(
            id = "col_${UUID.randomUUID().toString().take(8)}",
            campaignId = campaign.id,
            campaignTitle = campaign.campaignName,
            businessId = business.id,
            businessName = business.businessName,
            influencerId = influencer.id,
            influencerName = influencer.creatorName,
            proposedBudget = proposedBudget,
            currency = currency,
            requiredPlatform = campaign.requiredPlatform,
            requiredContent = campaign.contentType,
            deliverables = deliverables.ifBlank { campaign.deliverables },
            publishingDate = publishingDate.ifBlank { campaign.publishingDate },
            instructions = instructions.ifBlank { campaign.requirements },
            status = CollaborationStatus.PENDING
        )
        dao.upsertCollaboration(collab)
        dao.upsertNotification(
            NotificationEntity(
                id = "not_${UUID.randomUUID().toString().take(8)}",
                targetAccountId = influencer.accountId,
                type = "COLLAB_REQUEST",
                title = "New Collaboration Request",
                message = "${business.businessName} invited you to \"${campaign.campaignName}\" (${currency} ${proposedBudget.toInt()})."
            )
        )
    }

    suspend fun respondToCollaboration(
        collab: CollaborationRequestEntity,
        businessAccountId: String?,
        newStatus: CollaborationStatus,
        negotiatedBudget: Double? = null,
        note: String? = null
    ) {
        val updated = collab.copy(
            status = newStatus,
            negotiatedBudget = negotiatedBudget ?: collab.negotiatedBudget,
            instructions = if (!note.isNullOrBlank()) "${collab.instructions}\n[Creator Note]: $note" else collab.instructions,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertCollaboration(updated)

        if (newStatus == CollaborationStatus.AGREED_ACTIVE) {
            val finalBudget = updated.negotiatedBudget ?: updated.proposedBudget
            val commission = finalBudget * 0.10
            dao.upsertPayment(
                PaymentRecordEntity(
                    id = "pay_${UUID.randomUUID().toString().take(8)}",
                    collaborationId = updated.id,
                    campaignTitle = updated.campaignTitle,
                    businessId = updated.businessId,
                    businessName = updated.businessName,
                    influencerId = updated.influencerId,
                    influencerName = updated.influencerName,
                    grossAmount = finalBudget,
                    commissionRatePercent = 10.0,
                    platformCommission = commission,
                    netInfluencerEarnings = finalBudget - commission,
                    currency = updated.currency,
                    status = PaymentStatus.ESCROW_HELD
                )
            )
        }

        if (!businessAccountId.isNullOrBlank()) {
            dao.upsertNotification(
                NotificationEntity(
                    id = "not_${UUID.randomUUID().toString().take(8)}",
                    targetAccountId = businessAccountId,
                    type = "COLLAB_UPDATE",
                    title = "Collaboration ${newStatus.label}",
                    message = "${collab.influencerName} updated \"${collab.campaignTitle}\" to ${newStatus.label}."
                )
            )
        }
    }

    suspend fun submitDeliverables(
        collab: CollaborationRequestEntity,
        deliverableLinks: String,
        businessAccountId: String?
    ) {
        dao.upsertCollaboration(
            collab.copy(
                deliverableLinks = deliverableLinks.trim(),
                status = CollaborationStatus.DELIVERABLES_SUBMITTED,
                influencerConfirmedCompletion = true,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (!businessAccountId.isNullOrBlank()) {
            dao.upsertNotification(
                NotificationEntity(
                    id = "not_${UUID.randomUUID().toString().take(8)}",
                    targetAccountId = businessAccountId,
                    type = "DELIVERABLES",
                    title = "Deliverables Submitted",
                    message = "${collab.influencerName} submitted work for \"${collab.campaignTitle}\"."
                )
            )
        }
    }

    suspend fun confirmCompletion(
        collab: CollaborationRequestEntity,
        influencer: InfluencerProfileEntity?,
        payment: PaymentRecordEntity?
    ) {
        dao.upsertCollaboration(
            collab.copy(
                businessConfirmedCompletion = true,
                influencerConfirmedCompletion = true,
                status = CollaborationStatus.COMPLETED,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (payment != null) {
            dao.upsertPayment(payment.copy(status = PaymentStatus.RELEASED))
        }
        if (influencer != null) {
            dao.upsertInfluencer(
                influencer.copy(
                    completedCampaignsCount = influencer.completedCampaignsCount + 1,
                    verifiedCommercialReach = influencer.verifiedCommercialReach + 45_000L
                )
            )
            dao.upsertNotification(
                NotificationEntity(
                    id = "not_${UUID.randomUUID().toString().take(8)}",
                    targetAccountId = influencer.accountId,
                    type = "PAYMENT",
                    title = "Campaign Completed & Payment Released",
                    message = "${collab.businessName} confirmed completion for \"${collab.campaignTitle}\"."
                )
            )
        }
    }

    suspend fun submitVerifiedReview(
        collab: CollaborationRequestEntity,
        influencer: InfluencerProfileEntity,
        allExistingReviewsForInfluencer: List<ReviewEntity>,
        comm: Int,
        prof: Int,
        quality: Int,
        timely: Int,
        results: Int,
        feedback: String
    ) {
        val avg = (comm + prof + quality + timely + results) / 5.0
        val review = ReviewEntity(
            id = "rev_${UUID.randomUUID().toString().take(8)}",
            collaborationId = collab.id,
            businessId = collab.businessId,
            businessName = collab.businessName,
            influencerId = collab.influencerId,
            campaignTitle = collab.campaignTitle,
            communicationRating = comm,
            professionalismRating = prof,
            contentQualityRating = quality,
            deliveryOnTimeRating = timely,
            campaignResultsRating = results,
            overallStars = avg,
            writtenFeedback = feedback.trim(),
            verifiedCollaboration = true
        )
        dao.upsertReview(review)

        val visibleReviews = (allExistingReviewsForInfluencer + review).filter { !it.moderationHidden }
        val newAvg = if (visibleReviews.isNotEmpty()) visibleReviews.map { it.overallStars }.average() else avg
        dao.upsertInfluencer(
            influencer.copy(
                businessRatingAvg = newAvg,
                reviewCount = visibleReviews.size
            )
        )
        dao.upsertNotification(
            NotificationEntity(
                id = "not_${UUID.randomUUID().toString().take(8)}",
                targetAccountId = influencer.accountId,
                type = "REVIEW",
                title = "New Verified Business Review",
                message = "${collab.businessName} rated you ${String.format("%.1f", avg)}★ for \"${collab.campaignTitle}\"."
            )
        )
    }

    suspend fun reportReview(review: ReviewEntity, reason: String) {
        dao.upsertReview(review.copy(reported = true, reportReason = reason))
    }

    suspend fun sendMessage(
        businessId: String,
        influencerId: String,
        senderAccountId: String,
        senderName: String,
        recipientAccountId: String?,
        campaignTitle: String?,
        body: String,
        attachmentLink: String?
    ) {
        val threadId = "${businessId}__${influencerId}"
        dao.upsertMessage(
            MessageEntity(
                id = "msg_${UUID.randomUUID().toString().take(8)}",
                threadId = threadId,
                businessId = businessId,
                influencerId = influencerId,
                senderAccountId = senderAccountId,
                senderName = senderName,
                campaignTitle = campaignTitle,
                body = body.trim(),
                attachmentLink = attachmentLink?.trim()?.takeIf { it.isNotBlank() }
            )
        )
        if (!recipientAccountId.isNullOrBlank()) {
            dao.upsertNotification(
                NotificationEntity(
                    id = "not_${UUID.randomUUID().toString().take(8)}",
                    targetAccountId = recipientAccountId,
                    type = "MESSAGE",
                    title = "New Message from $senderName",
                    message = body.trim().take(90)
                )
            )
        }
    }

    suspend fun markNotificationsRead(accountId: String) {
        dao.markAllNotificationsRead(accountId)
    }

    // Admin actions
    suspend fun verifyInfluencer(profile: InfluencerProfileEntity, status: VerificationStatus) {
        dao.upsertInfluencer(profile.copy(verificationStatus = status))
        dao.upsertNotification(
            NotificationEntity(
                id = "not_${UUID.randomUUID().toString().take(8)}",
                targetAccountId = profile.accountId,
                type = "VERIFICATION",
                title = "Account Verification Updated",
                message = "Your influencer profile verification status is now ${status.name}."
            )
        )
    }

    suspend fun verifyBusiness(profile: BusinessProfileEntity, status: VerificationStatus) {
        dao.upsertBusiness(profile.copy(verificationStatus = status))
        dao.upsertNotification(
            NotificationEntity(
                id = "not_${UUID.randomUUID().toString().take(8)}",
                targetAccountId = profile.accountId,
                type = "VERIFICATION",
                title = "Business Verification Updated",
                message = "Your business profile verification status is now ${status.name}."
            )
        )
    }

    suspend fun toggleInfluencerPromoted(profile: InfluencerProfileEntity) {
        dao.upsertInfluencer(profile.copy(promotedListing = !profile.promotedListing))
    }

    suspend fun toggleBusinessPromoted(profile: BusinessProfileEntity) {
        dao.upsertBusiness(profile.copy(promotedListing = !profile.promotedListing))
    }

    suspend fun toggleBusinessPremium(profile: BusinessProfileEntity) {
        dao.upsertBusiness(profile.copy(premiumSubscription = !profile.premiumSubscription))
    }

    suspend fun toggleSuspendAccount(account: AccountEntity, influencer: InfluencerProfileEntity?, business: BusinessProfileEntity?) {
        val next = !account.suspended
        dao.upsertAccount(account.copy(suspended = next))
        if (influencer != null) dao.upsertInfluencer(influencer.copy(suspended = next))
        if (business != null) dao.upsertBusiness(business.copy(suspended = next))
    }

    suspend fun upsertCategory(category: CategoryEntity) {
        dao.upsertCategory(category)
    }

    suspend fun moderateVideo(video: CommercialVideoEntity, status: String) {
        dao.upsertVideo(video.copy(moderationStatus = status))
    }

    suspend fun moderateReview(review: ReviewEntity, hidden: Boolean) {
        dao.upsertReview(review.copy(moderationHidden = hidden, reported = false))
    }

    suspend fun updatePaymentStatus(payment: PaymentRecordEntity, status: PaymentStatus) {
        dao.upsertPayment(payment.copy(status = status))
    }

    private fun coordinatesForCity(city: String, country: String): Pair<Double, Double> {
        val key = "${city.trim().lowercase()} ${country.trim().lowercase()}"
        return when {
            "tokyo" in key -> 35.6762 to 139.6503
            "osaka" in key -> 34.6937 to 135.5023
            "colombo" in key -> 6.9271 to 79.8612
            "kandy" in key -> 7.2906 to 80.6337
            "san francisco" in key -> 37.7749 to -122.4194
            "new york" in key -> 40.7128 to -74.0060
            "london" in key -> 51.5072 to -0.1276
            "seoul" in key -> 37.5665 to 126.9780
            "singapore" in key -> 1.3521 to 103.8198
            "dubai" in key -> 25.2048 to 55.2708
            "paris" in key -> 48.8566 to 2.3522
            "sydney" in key -> -33.8688 to 151.2093
            else -> 35.6762 to 139.6503
        }
    }
}
