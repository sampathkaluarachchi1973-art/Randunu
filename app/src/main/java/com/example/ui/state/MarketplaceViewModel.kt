package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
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
import com.example.data.model.MarketplaceFormatters
import com.example.data.model.MessageEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.PaymentRecordEntity
import com.example.data.model.PaymentStatus
import com.example.data.model.PerformanceScoreBreakdown
import com.example.data.model.ReviewEntity
import com.example.data.model.SavedInfluencerEntity
import com.example.data.model.SocialAccountEntity
import com.example.data.model.SocialPlatform
import com.example.data.model.TagApprovalStatus
import com.example.data.model.VerificationStatus
import com.example.data.model.VideoInfluencerTagEntity
import com.example.data.repository.MarketplaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchFilterState(
    val query: String = "",
    val country: String = "",
    val city: String = "",
    val maxDistanceKm: Int = 0, // 0 = Any distance
    val mainCategory: String = "",
    val subcategory: String = "",
    val platform: SocialPlatform? = null,
    val minFollowers: Long = 0L,
    val maxFollowers: Long = 0L, // 0 = No upper bound
    val minAvgViews: Long = 0L,
    val minEngagementRate: Double = 0.0,
    val minCommercialVideos: Int = 0,
    val minRating: Double = 0.0,
    val language: String = "",
    val verifiedOnly: Boolean = false
)

data class InfluencerSearchResult(
    val profile: InfluencerProfileEntity,
    val socials: List<SocialAccountEntity>,
    val totalFollowers: Long,
    val averageViews: Long,
    val avgEngagementRate: Double,
    val approvedVideos: List<CommercialVideoEntity>,
    val scoreBreakdown: PerformanceScoreBreakdown,
    val distanceKm: Double
)

data class MarketplaceUiState(
    val isReady: Boolean = false,
    val activeAccount: AccountEntity? = null,
    val activeInfluencer: InfluencerProfileEntity? = null,
    val activeBusiness: BusinessProfileEntity? = null,
    val preferredCurrency: String = "USD",
    val categories: List<CategoryEntity> = emptyList(),
    val accounts: List<AccountEntity> = emptyList(),
    val influencers: List<InfluencerProfileEntity> = emptyList(),
    val socialAccounts: List<SocialAccountEntity> = emptyList(),
    val businesses: List<BusinessProfileEntity> = emptyList(),
    val videos: List<CommercialVideoEntity> = emptyList(),
    val videoTags: List<VideoInfluencerTagEntity> = emptyList(),
    val savedInfluencers: List<SavedInfluencerEntity> = emptyList(),
    val campaigns: List<CampaignEntity> = emptyList(),
    val collaborations: List<CollaborationRequestEntity> = emptyList(),
    val reviews: List<ReviewEntity> = emptyList(),
    val messages: List<MessageEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val payments: List<PaymentRecordEntity> = emptyList(),
    val searchFilter: SearchFilterState = SearchFilterState(),
    val statusMessage: String? = null
) {
    val unreadNotificationsCount: Int
        get() = activeAccount?.let { acc ->
            notifications.count { it.targetAccountId == acc.id && !it.isRead }
        } ?: 0

    fun socialsFor(influencerId: String): List<SocialAccountEntity> =
        socialAccounts.filter { it.influencerId == influencerId }

    fun approvedVideosFor(influencerId: String): List<CommercialVideoEntity> {
        val approvedIds = videoTags
            .filter { it.influencerId == influencerId && it.approvalStatus == TagApprovalStatus.APPROVED }
            .map { it.videoId }
            .toSet()
        return videos.filter {
            it.moderationStatus == "APPROVED" && (it.id in approvedIds || it.uploaderInfluencerId == influencerId)
        }
    }

    fun scoreFor(influencer: InfluencerProfileEntity): PerformanceScoreBreakdown =
        MarketplaceFormatters.calculatePerformanceScore(
            influencer = influencer,
            socials = socialsFor(influencer.id),
            approvedVideos = approvedVideosFor(influencer.id)
        )

    fun tagsForVideo(videoId: String): List<VideoInfluencerTagEntity> =
        videoTags.filter { it.videoId == videoId }

    fun isSaved(influencerId: String): Boolean {
        val bizId = activeBusiness?.id ?: return false
        return savedInfluencers.any { it.businessId == bizId && it.influencerId == influencerId }
    }

    fun enrichedInfluencers(applyFilters: Boolean = true): List<InfluencerSearchResult> {
        val refLat = activeBusiness?.latitude ?: 35.6762
        val refLon = activeBusiness?.longitude ?: 139.6503
        val f = searchFilter
        val q = f.query.trim().lowercase()

        return influencers
            .filter { !it.suspended }
            .map { inf ->
                val infSocials = socialsFor(inf.id)
                val infVideos = approvedVideosFor(inf.id)
                val totalFollowers = infSocials.sumOf { it.followersOrSubscribers }
                val avgViews = if (infSocials.isNotEmpty()) infSocials.maxOf { it.averageViews } else 0L
                val avgEng = if (infSocials.isNotEmpty()) infSocials.map { it.engagementRatePercent }.average() else 0.0
                val dist = MarketplaceFormatters.distanceKm(refLat, refLon, inf.latitude, inf.longitude)
                InfluencerSearchResult(
                    profile = inf,
                    socials = infSocials,
                    totalFollowers = totalFollowers,
                    averageViews = avgViews,
                    avgEngagementRate = avgEng,
                    approvedVideos = infVideos,
                    scoreBreakdown = scoreFor(inf),
                    distanceKm = dist
                )
            }
            .filter { res ->
                if (!applyFilters) return@filter true
                val p = res.profile
                val matchesQuery = q.isBlank() ||
                    p.fullName.lowercase().contains(q) ||
                    p.creatorName.lowercase().contains(q) ||
                    p.nicknamesCsv.lowercase().contains(q) ||
                    p.username.lowercase().contains(q) ||
                    p.country.lowercase().contains(q) ||
                    p.city.lowercase().contains(q) ||
                    p.categoriesCsv.lowercase().contains(q) ||
                    p.subcategoriesCsv.lowercase().contains(q) ||
                    p.bio.lowercase().contains(q)

                val matchesCountry = f.country.isBlank() || p.country.equals(f.country.trim(), ignoreCase = true)
                val matchesCity = f.city.isBlank() || p.city.equals(f.city.trim(), ignoreCase = true)
                val matchesDist = f.maxDistanceKm <= 0 || (res.distanceKm in 0.0..f.maxDistanceKm.toDouble())
                val matchesCategory = f.mainCategory.isBlank() || p.categoriesList().any { it.equals(f.mainCategory, ignoreCase = true) }
                val matchesSubcat = f.subcategory.isBlank() || p.subcategoriesList().any { it.equals(f.subcategory, ignoreCase = true) }
                val platformSocial = f.platform?.let { plat -> res.socials.firstOrNull { it.platform == plat } }
                val matchesPlatform = f.platform == null || platformSocial != null
                val targetFollowers = platformSocial?.followersOrSubscribers ?: res.totalFollowers
                val targetAvgViews = platformSocial?.averageViews ?: res.averageViews
                val targetEng = platformSocial?.engagementRatePercent ?: res.avgEngagementRate
                val matchesMinFollowers = f.minFollowers <= 0L || targetFollowers >= f.minFollowers
                val matchesMaxFollowers = f.maxFollowers <= 0L || targetFollowers <= f.maxFollowers
                val matchesAvgViews = f.minAvgViews <= 0L || targetAvgViews >= f.minAvgViews
                val matchesEng = f.minEngagementRate <= 0.0 || targetEng >= f.minEngagementRate
                val matchesVideos = f.minCommercialVideos <= 0 || res.approvedVideos.size >= f.minCommercialVideos
                val matchesRating = f.minRating <= 0.0 || p.businessRatingAvg >= f.minRating
                val matchesLang = f.language.isBlank() || p.languagesCsv.contains(f.language.trim(), ignoreCase = true)
                val matchesVerified = !f.verifiedOnly || p.verificationStatus == VerificationStatus.VERIFIED

                matchesQuery && matchesCountry && matchesCity && matchesDist &&
                    matchesCategory && matchesSubcat && matchesPlatform &&
                    matchesMinFollowers && matchesMaxFollowers && matchesAvgViews &&
                    matchesEng && matchesVideos && matchesRating && matchesLang && matchesVerified
            }
            .sortedWith(
                compareByDescending<InfluencerSearchResult> { it.profile.promotedListing }
                    .thenByDescending { it.scoreBreakdown.totalScore }
            )
    }
}

class MarketplaceViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = MarketplaceRepository(db.appDao(), SessionPreferences(application))

    private val searchFilter = MutableStateFlow(SearchFilterState())
    private val statusMessage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val coreGroup = combine(
        repository.activeAccountId,
        repository.preferredCurrency,
        repository.categories,
        repository.accounts,
        repository.influencers
    ) { activeId, currency, cats, accs, infs ->
        CoreBundle(activeId, currency, cats, accs, infs)
    }

    private val mediaGroup = combine(
        repository.socialAccounts,
        repository.businesses,
        repository.videos,
        repository.videoTags,
        repository.savedInfluencers
    ) { socials, bizs, vids, tags, saved ->
        MediaBundle(socials, bizs, vids, tags, saved)
    }

    private val workflowGroup = combine(
        repository.campaigns,
        repository.collaborations,
        repository.reviews,
        repository.messages,
        repository.notifications,
        repository.payments
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        WorkflowBundle(
            campaigns = arr[0] as List<CampaignEntity>,
            collaborations = arr[1] as List<CollaborationRequestEntity>,
            reviews = arr[2] as List<ReviewEntity>,
            messages = arr[3] as List<MessageEntity>,
            notifications = arr[4] as List<NotificationEntity>,
            payments = arr[5] as List<PaymentRecordEntity>
        )
    }

    val uiState: StateFlow<MarketplaceUiState> = combine(
        coreGroup,
        mediaGroup,
        workflowGroup,
        searchFilter,
        statusMessage
    ) { core, media, wf, filter, msg ->
        val activeAcc = core.accounts.firstOrNull { it.id == core.activeAccountId }
        val activeInf = if (activeAcc?.role == AccountRole.INFLUENCER) {
            core.influencers.firstOrNull { it.accountId == activeAcc.id }
        } else null
        val activeBiz = if (activeAcc?.role == AccountRole.BUSINESS) {
            media.businesses.firstOrNull { it.accountId == activeAcc.id }
        } else null

        MarketplaceUiState(
            isReady = core.categories.isNotEmpty(),
            activeAccount = activeAcc,
            activeInfluencer = activeInf,
            activeBusiness = activeBiz,
            preferredCurrency = core.currency,
            categories = core.categories,
            accounts = core.accounts,
            influencers = core.influencers,
            socialAccounts = media.socials,
            businesses = media.businesses,
            videos = media.videos,
            videoTags = media.tags,
            savedInfluencers = media.saved,
            campaigns = wf.campaigns,
            collaborations = wf.collaborations,
            reviews = wf.reviews,
            messages = wf.messages,
            notifications = wf.notifications,
            payments = wf.payments,
            searchFilter = filter,
            statusMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = MarketplaceUiState()
    )

    fun clearMessage() { statusMessage.value = null }
    fun showMessage(msg: String) { statusMessage.value = msg }

    fun updateSearchFilter(transform: (SearchFilterState) -> SearchFilterState) {
        searchFilter.value = transform(searchFilter.value)
    }

    fun resetSearchFilter() {
        searchFilter.value = SearchFilterState()
    }

    fun setPreferredCurrency(currency: String) {
        viewModelScope.launch { repository.setCurrency(currency) }
    }

    fun login(identifier: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.login(identifier, password)
                .onSuccess {
                    statusMessage.value = "Welcome back, @${it.username}"
                    onSuccess()
                }
                .onFailure {
                    statusMessage.value = it.message ?: "Login failed"
                }
        }
    }

    fun switchDemoAccount(accountId: String) {
        viewModelScope.launch {
            repository.switchAccount(accountId)
            statusMessage.value = "Switched active account"
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            statusMessage.value = "Signed out"
        }
    }

    fun registerBusiness(
        businessName: String,
        mainCategory: String,
        subcategory: String,
        country: String,
        city: String,
        locationLabel: String,
        email: String,
        username: String,
        password: String,
        onRegistered: () -> Unit
    ) {
        viewModelScope.launch {
            repository.registerBusiness(
                businessName, mainCategory, subcategory, country, city, locationLabel, email, username, password
            ).onSuccess {
                statusMessage.value = "Verification code sent to $email (Code: ${it.verificationCode})"
                onRegistered()
            }.onFailure {
                statusMessage.value = it.message ?: "Registration failed"
            }
        }
    }

    fun registerInfluencer(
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
        collaborationPreferences: String,
        onRegistered: () -> Unit
    ) {
        viewModelScope.launch {
            repository.registerInfluencer(
                fullName, creatorName, nicknamesCsv, username, avatarUri, coverUri, bio,
                country, city, locationLabel, email, password, languagesCsv,
                categoriesCsv, subcategoriesCsv, collaborationPreferences
            ).onSuccess {
                statusMessage.value = "Creator profile created! Verify email with code ${it.verificationCode}"
                onRegistered()
            }.onFailure {
                statusMessage.value = it.message ?: "Registration failed"
            }
        }
    }

    fun verifyEmail(code: String) {
        val accId = uiState.value.activeAccount?.id ?: return
        viewModelScope.launch {
            repository.verifyEmailCode(accId, code)
                .onSuccess { statusMessage.value = "Email verified successfully!" }
                .onFailure { statusMessage.value = it.message ?: "Invalid code" }
        }
    }

    fun resendVerificationCode() {
        val accId = uiState.value.activeAccount?.id ?: return
        viewModelScope.launch {
            val newCode = repository.resendVerificationCode(accId)
            if (newCode != null) {
                statusMessage.value = "New verification code sent: $newCode"
            }
        }
    }

    fun toggleSaveInfluencer(influencerId: String) {
        val biz = uiState.value.activeBusiness
        if (biz == null) {
            statusMessage.value = "Sign in with a Business account to save influencers."
            return
        }
        val saved = uiState.value.isSaved(influencerId)
        viewModelScope.launch {
            repository.toggleSaveInfluencer(biz.id, influencerId, saved)
            statusMessage.value = if (saved) "Removed from saved list" else "Influencer saved!"
        }
    }

    fun updateInfluencerProfile(profile: InfluencerProfileEntity) {
        viewModelScope.launch {
            repository.updateInfluencerProfile(profile)
            statusMessage.value = "Influencer profile updated"
        }
    }

    fun updateBusinessProfile(profile: BusinessProfileEntity) {
        viewModelScope.launch {
            repository.updateBusinessProfile(profile)
            statusMessage.value = "Business profile updated"
        }
    }

    fun connectOrUpdateSocialAccount(account: SocialAccountEntity) {
        viewModelScope.launch {
            repository.upsertSocialAccount(account)
            statusMessage.value = "${account.platform.displayName} account statistics updated"
        }
    }

    fun uploadCommercialVideo(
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
        val inf = uiState.value.activeInfluencer ?: return
        viewModelScope.launch {
            val allTags = (listOf(inf) + taggedInfluencers).distinctBy { it.id }
            repository.uploadCommercialVideo(
                uploaderInfluencerId = inf.id,
                brandOrBusinessName = brandOrBusinessName,
                campaignTitle = campaignTitle,
                category = category,
                productOrServiceName = productOrServiceName,
                localVideoUri = localVideoUri,
                externalVideoLink = externalVideoLink,
                originalSocialLink = originalSocialLink,
                campaignDate = campaignDate,
                description = description,
                taggedInfluencers = allTags
            )
            statusMessage.value = "Commercial video published!"
        }
    }

    fun respondToVideoTag(tag: VideoInfluencerTagEntity, approve: Boolean) {
        viewModelScope.launch {
            repository.respondToVideoTag(tag, approve)
            statusMessage.value = if (approve) "Video added to your portfolio" else "Tag request declined"
        }
    }

    fun reportVideo(video: CommercialVideoEntity, reason: String) {
        viewModelScope.launch {
            repository.reportVideo(video, reason)
            statusMessage.value = "Video reported for admin rights review"
        }
    }

    fun createCampaign(campaign: CampaignEntity) {
        viewModelScope.launch {
            repository.createCampaign(campaign)
            statusMessage.value = "Campaign \"${campaign.campaignName}\" created"
        }
    }

    fun sendCollaborationRequest(
        campaign: CampaignEntity,
        influencer: InfluencerProfileEntity,
        proposedBudget: Double,
        currency: String,
        deliverables: String,
        publishingDate: String,
        instructions: String
    ) {
        val biz = uiState.value.activeBusiness ?: return
        viewModelScope.launch {
            repository.sendCollaborationRequest(
                campaign, biz, influencer, proposedBudget, currency, deliverables, publishingDate, instructions
            )
            statusMessage.value = "Collaboration request sent to ${influencer.creatorName}"
        }
    }

    fun respondToCollaboration(
        collab: CollaborationRequestEntity,
        newStatus: CollaborationStatus,
        negotiatedBudget: Double? = null,
        note: String? = null
    ) {
        val bizAccId = uiState.value.businesses.firstOrNull { it.id == collab.businessId }?.accountId
        viewModelScope.launch {
            repository.respondToCollaboration(collab, bizAccId, newStatus, negotiatedBudget, note)
            statusMessage.value = "Collaboration updated: ${newStatus.label}"
        }
    }

    fun submitDeliverables(collab: CollaborationRequestEntity, links: String) {
        val bizAccId = uiState.value.businesses.firstOrNull { it.id == collab.businessId }?.accountId
        viewModelScope.launch {
            repository.submitDeliverables(collab, links, bizAccId)
            statusMessage.value = "Deliverables submitted for business review"
        }
    }

    fun confirmCompletion(collab: CollaborationRequestEntity) {
        val inf = uiState.value.influencers.firstOrNull { it.id == collab.influencerId }
        val payment = uiState.value.payments.firstOrNull { it.collaborationId == collab.id }
        viewModelScope.launch {
            repository.confirmCompletion(collab, inf, payment)
            statusMessage.value = "Campaign completed & payout released!"
        }
    }

    fun submitVerifiedReview(
        collab: CollaborationRequestEntity,
        comm: Int,
        prof: Int,
        quality: Int,
        timely: Int,
        results: Int,
        feedback: String
    ) {
        val inf = uiState.value.influencers.firstOrNull { it.id == collab.influencerId } ?: return
        val existing = uiState.value.reviews.filter { it.influencerId == inf.id }
        viewModelScope.launch {
            repository.submitVerifiedReview(collab, inf, existing, comm, prof, quality, timely, results, feedback)
            statusMessage.value = "Verified collaboration review published"
        }
    }

    fun reportReview(review: ReviewEntity, reason: String) {
        viewModelScope.launch {
            repository.reportReview(review, reason)
            statusMessage.value = "Review flagged for moderation"
        }
    }

    fun sendMessage(
        businessId: String,
        influencerId: String,
        campaignTitle: String?,
        body: String,
        attachmentLink: String?
    ) {
        val state = uiState.value
        val activeAcc = state.activeAccount ?: return
        val senderName = state.activeBusiness?.businessName
            ?: state.activeInfluencer?.creatorName
            ?: activeAcc.username
        val recipientAccId = if (activeAcc.role == AccountRole.BUSINESS) {
            state.influencers.firstOrNull { it.id == influencerId }?.accountId
        } else {
            state.businesses.firstOrNull { it.id == businessId }?.accountId
        }
        viewModelScope.launch {
            repository.sendMessage(
                businessId, influencerId, activeAcc.id, senderName, recipientAccId, campaignTitle, body, attachmentLink
            )
        }
    }

    fun markNotificationsRead() {
        val accId = uiState.value.activeAccount?.id ?: return
        viewModelScope.launch { repository.markNotificationsRead(accId) }
    }

    // Admin actions
    fun verifyInfluencer(profile: InfluencerProfileEntity, status: VerificationStatus) {
        viewModelScope.launch {
            repository.verifyInfluencer(profile, status)
            statusMessage.value = "${profile.creatorName} marked ${status.name}"
        }
    }

    fun verifyBusiness(profile: BusinessProfileEntity, status: VerificationStatus) {
        viewModelScope.launch {
            repository.verifyBusiness(profile, status)
            statusMessage.value = "${profile.businessName} marked ${status.name}"
        }
    }

    fun toggleInfluencerPromoted(profile: InfluencerProfileEntity) {
        viewModelScope.launch { repository.toggleInfluencerPromoted(profile) }
    }

    fun toggleBusinessPromoted(profile: BusinessProfileEntity) {
        viewModelScope.launch { repository.toggleBusinessPromoted(profile) }
    }

    fun toggleBusinessPremium(profile: BusinessProfileEntity) {
        viewModelScope.launch {
            repository.toggleBusinessPremium(profile)
            statusMessage.value = "Business plan updated"
        }
    }

    fun toggleSuspendAccount(account: AccountEntity) {
        val inf = uiState.value.influencers.firstOrNull { it.accountId == account.id }
        val biz = uiState.value.businesses.firstOrNull { it.accountId == account.id }
        viewModelScope.launch {
            repository.toggleSuspendAccount(account, inf, biz)
            statusMessage.value = if (account.suspended) "Account restored" else "Account suspended"
        }
    }

    fun upsertCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.upsertCategory(category)
            statusMessage.value = "Category \"${category.name}\" saved"
        }
    }

    fun moderateVideo(video: CommercialVideoEntity, status: String) {
        viewModelScope.launch {
            repository.moderateVideo(video, status)
            statusMessage.value = "Video moderation updated: $status"
        }
    }

    fun moderateReview(review: ReviewEntity, hidden: Boolean) {
        viewModelScope.launch {
            repository.moderateReview(review, hidden)
            statusMessage.value = if (hidden) "Review hidden by admin" else "Review approved"
        }
    }

    fun updatePaymentStatus(payment: PaymentRecordEntity, status: PaymentStatus) {
        viewModelScope.launch {
            repository.updatePaymentStatus(payment, status)
            statusMessage.value = "Payment status set to ${status.label}"
        }
    }

    private data class CoreBundle(
        val activeAccountId: String?,
        val currency: String,
        val categories: List<CategoryEntity>,
        val accounts: List<AccountEntity>,
        val influencers: List<InfluencerProfileEntity>
    )

    private data class MediaBundle(
        val socials: List<SocialAccountEntity>,
        val businesses: List<BusinessProfileEntity>,
        val videos: List<CommercialVideoEntity>,
        val tags: List<VideoInfluencerTagEntity>,
        val saved: List<SavedInfluencerEntity>
    )

    private data class WorkflowBundle(
        val campaigns: List<CampaignEntity>,
        val collaborations: List<CollaborationRequestEntity>,
        val reviews: List<ReviewEntity>,
        val messages: List<MessageEntity>,
        val notifications: List<NotificationEntity>,
        val payments: List<PaymentRecordEntity>
    )
}
