package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class AccountRole {
    INFLUENCER,
    BUSINESS,
    ADMIN
}

enum class VerificationStatus {
    VERIFIED,
    PENDING,
    UNVERIFIED
}

enum class SocialPlatform(val displayName: String) {
    YOUTUBE("YouTube"),
    TIKTOK("TikTok"),
    INSTAGRAM("Instagram"),
    FACEBOOK("Facebook")
}

enum class CollaborationStatus(val label: String) {
    PENDING("Pending Response"),
    NEGOTIATING("Budget Negotiating"),
    AGREED_ACTIVE("Active Campaign"),
    DELIVERABLES_SUBMITTED("Deliverables Submitted"),
    COMPLETED("Completed"),
    DECLINED("Declined")
}

enum class TagApprovalStatus {
    PENDING,
    APPROVED,
    DECLINED
}

enum class PaymentStatus(val label: String) {
    ESCROW_HELD("Escrow Held"),
    RELEASED("Released"),
    DISPUTED("Disputed"),
    REFUNDED("Refunded")
}

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val role: AccountRole,
    val email: String,
    val username: String,
    val passwordHash: String,
    val emailVerified: Boolean = false,
    val verificationCode: String = "",
    val suspended: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val subcategoriesPipe: String, // Pipe-separated subcategories
    val iconKey: String = "category",
    val sortOrder: Int = 0
) {
    fun subcategories(): List<String> =
        subcategoriesPipe.split("|").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "influencer_profiles")
data class InfluencerProfileEntity(
    @PrimaryKey val id: String,
    val accountId: String,
    val fullName: String,
    val creatorName: String,
    val nicknamesCsv: String, // Comma-separated nicknames/aliases for search
    val username: String,
    val avatarKey: String = "avatar_default",
    val avatarUri: String? = null,
    val coverKey: String = "hero_default",
    val coverUri: String? = null,
    val bio: String = "",
    val country: String = "",
    val city: String = "",
    val locationLabel: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val languagesCsv: String = "English",
    val categoriesCsv: String = "",
    val subcategoriesCsv: String = "",
    val collaborationPreferences: String = "Sponsored Reels, Product Reviews, Brand Ambassador",
    val verificationStatus: VerificationStatus = VerificationStatus.UNVERIFIED,
    val promotedListing: Boolean = false,
    val completedCampaignsCount: Int = 0,
    val collaboratingBusinessesCount: Int = 0,
    val verifiedCommercialReach: Long = 0L,
    val audienceAuthenticityScore: Int = 16, // 0..20
    val verifiedCommercialScore: Int = 15, // 0..20
    val businessRatingAvg: Double = 0.0,
    val reviewCount: Int = 0,
    val suspended: Boolean = false
) {
    fun nicknamesList(): List<String> =
        nicknamesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun categoriesList(): List<String> =
        categoriesCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    fun subcategoriesList(): List<String> =
        subcategoriesCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    fun languagesList(): List<String> =
        languagesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "social_accounts")
data class SocialAccountEntity(
    @PrimaryKey val id: String,
    val influencerId: String,
    val platform: SocialPlatform,
    val handleOrChannelName: String,
    val profileLink: String,
    val followersOrSubscribers: Long,
    val totalVideoViews: Long,
    val averageViews: Long,
    val reachEstimate: Long,
    val engagementRatePercent: Double,
    val verifiedApiConnection: Boolean,
    val tokenExpired: Boolean = false,
    val lastUpdatedEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "business_profiles")
data class BusinessProfileEntity(
    @PrimaryKey val id: String,
    val accountId: String,
    val businessName: String,
    val username: String,
    val logoKey: String = "biz_default",
    val logoUri: String? = null,
    val description: String = "",
    val mainCategory: String = "",
    val subcategory: String = "",
    val country: String = "",
    val city: String = "",
    val locationLabel: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val contactEmail: String = "",
    val phoneNumber: String = "",
    val websiteLink: String = "",
    val socialLinksSummary: String = "",
    val verificationStatus: VerificationStatus = VerificationStatus.UNVERIFIED,
    val premiumSubscription: Boolean = false,
    val promotedListing: Boolean = false,
    val suspended: Boolean = false
)

@Entity(tableName = "commercial_videos")
data class CommercialVideoEntity(
    @PrimaryKey val id: String,
    val uploaderInfluencerId: String,
    val businessId: String?,
    val brandOrBusinessName: String,
    val campaignTitle: String,
    val category: String,
    val productOrServiceName: String,
    val videoSourceType: String = "SHOWCASE", // SHOWCASE, LOCAL_URI, EXTERNAL_LINK
    val localVideoUri: String? = null,
    val externalVideoLink: String = "",
    val originalSocialLink: String = "",
    val thumbnailKey: String = "img_video_fashion_tokyo",
    val campaignDate: String = "2026-11-15",
    val description: String = "",
    val durationSec: Int = 34,
    val viewsCount: Long = 0L,
    val likesCount: Long = 0L,
    val verifiedViews: Boolean = true,
    val trendingRank: Int = 0,
    val moderationStatus: String = "APPROVED", // APPROVED, PENDING_REVIEW, FLAGGED, REMOVED
    val reportCount: Int = 0,
    val reportReason: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "video_influencer_tags")
data class VideoInfluencerTagEntity(
    @PrimaryKey val id: String,
    val videoId: String,
    val influencerId: String,
    val influencerDisplayName: String,
    val approvalStatus: TagApprovalStatus = TagApprovalStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_influencers")
data class SavedInfluencerEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val influencerId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val businessName: String,
    val campaignName: String,
    val productOrService: String,
    val category: String,
    val description: String,
    val targetCountry: String,
    val targetCity: String,
    val budgetAmount: Double,
    val currency: String = "USD",
    val startDate: String,
    val endDate: String,
    val requiredPlatform: SocialPlatform,
    val contentType: String,
    val deliverables: String,
    val publishingDate: String,
    val requirements: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "collaboration_requests")
data class CollaborationRequestEntity(
    @PrimaryKey val id: String,
    val campaignId: String,
    val campaignTitle: String,
    val businessId: String,
    val businessName: String,
    val influencerId: String,
    val influencerName: String,
    val proposedBudget: Double,
    val negotiatedBudget: Double? = null,
    val currency: String = "USD",
    val requiredPlatform: SocialPlatform,
    val requiredContent: String,
    val deliverables: String,
    val publishingDate: String,
    val instructions: String,
    val status: CollaborationStatus = CollaborationStatus.PENDING,
    val deliverableLinks: String = "",
    val businessConfirmedCompletion: Boolean = false,
    val influencerConfirmedCompletion: Boolean = false,
    val paymentTerms: String = "50% Escrow on Confirm, 50% on Delivery",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val id: String,
    val collaborationId: String,
    val businessId: String,
    val businessName: String,
    val influencerId: String,
    val campaignTitle: String,
    val communicationRating: Int,
    val professionalismRating: Int,
    val contentQualityRating: Int,
    val deliveryOnTimeRating: Int,
    val campaignResultsRating: Int,
    val overallStars: Double,
    val writtenFeedback: String,
    val verifiedCollaboration: Boolean = true,
    val reported: Boolean = false,
    val reportReason: String? = null,
    val moderationHidden: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val threadId: String,
    val businessId: String,
    val influencerId: String,
    val senderAccountId: String,
    val senderName: String,
    val campaignTitle: String?,
    val body: String,
    val attachmentLink: String? = null,
    val sentAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val targetAccountId: String,
    val type: String,
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "payments")
data class PaymentRecordEntity(
    @PrimaryKey val id: String,
    val collaborationId: String,
    val campaignTitle: String,
    val businessId: String,
    val businessName: String,
    val influencerId: String,
    val influencerName: String,
    val grossAmount: Double,
    val commissionRatePercent: Double = 10.0,
    val platformCommission: Double,
    val netInfluencerEarnings: Double,
    val currency: String = "USD",
    val status: PaymentStatus = PaymentStatus.ESCROW_HELD,
    val createdAt: Long = System.currentTimeMillis()
)

data class PerformanceScoreBreakdown(
    val audienceSizePoints: Int,      // 0..20
    val averageViewsPoints: Int,      // 0..20
    val engagementRatePoints: Int,    // 0..20
    val authenticityPoints: Int,      // 0..20
    val commercialPerformancePoints: Int, // 0..20
    val verifiedSourcesCount: Int,
    val selfReportedSourcesCount: Int,
    val explanationNotes: List<String>
) {
    val totalScore: Int
        get() = (audienceSizePoints + averageViewsPoints + engagementRatePoints +
                authenticityPoints + commercialPerformancePoints).coerceIn(0, 100)
}

object MarketplaceFormatters {
    fun formatCompactNumber(value: Long): String {
        return when {
            value >= 1_000_000L -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
            value >= 1_000L -> String.format(Locale.US, "%.1fK", value / 1_000.0)
            else -> value.toString()
        }
    }

    fun formatCurrency(amount: Double, currency: String = "USD"): String {
        val symbol = when (currency.uppercase(Locale.US)) {
            "USD" -> "$"
            "EUR" -> "€"
            "GBP" -> "£"
            "JPY" -> "¥"
            "LKR" -> "LKR "
            else -> "$currency "
        }
        val formatted = if (currency.equals("JPY", ignoreCase = true)) {
            NumberFormat.getIntegerInstance(Locale.US).format(amount.toLong())
        } else {
            String.format(Locale.US, "%,.0f", amount)
        }
        return "$symbol$formatted"
    }

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        if ((lat1 == 0.0 && lon1 == 0.0) || (lat2 == 0.0 && lon2 == 0.0)) return -1.0
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun calculatePerformanceScore(
        influencer: InfluencerProfileEntity,
        socials: List<SocialAccountEntity>,
        approvedVideos: List<CommercialVideoEntity>
    ): PerformanceScoreBreakdown {
        val verifiedSocials = socials.filter { it.verifiedApiConnection && !it.tokenExpired }
        val selfReported = socials.filter { !it.verifiedApiConnection || it.tokenExpired }

        // Prefer verified metrics; discount unverified self-reported metrics so self-reported data
        // is never treated equally with verified API statistics.
        val effectiveFollowers = verifiedSocials.sumOf { it.followersOrSubscribers } +
                (selfReported.sumOf { it.followersOrSubscribers } * 0.4).toLong()
        val effectiveAvgViews = if (verifiedSocials.isNotEmpty()) {
            verifiedSocials.maxOf { it.averageViews }
        } else if (socials.isNotEmpty()) {
            (socials.maxOf { it.averageViews } * 0.4).toLong()
        } else 0L

        val effectiveEngRate = if (verifiedSocials.isNotEmpty()) {
            verifiedSocials.map { it.engagementRatePercent }.average()
        } else if (socials.isNotEmpty()) {
            socials.map { it.engagementRatePercent }.average() * 0.5
        } else 0.0

        val audiencePoints = when {
            effectiveFollowers >= 1_000_000 -> 20
            effectiveFollowers >= 500_000 -> 18
            effectiveFollowers >= 150_000 -> 15
            effectiveFollowers >= 50_000 -> 12
            effectiveFollowers >= 10_000 -> 9
            effectiveFollowers > 0 -> 5
            else -> 0
        }

        val viewsPoints = when {
            effectiveAvgViews >= 250_000 -> 20
            effectiveAvgViews >= 100_000 -> 17
            effectiveAvgViews >= 40_000 -> 14
            effectiveAvgViews >= 15_000 -> 11
            effectiveAvgViews >= 3_000 -> 8
            effectiveAvgViews > 0 -> 4
            else -> 0
        }

        val engagementPoints = when {
            effectiveEngRate >= 7.0 -> 20
            effectiveEngRate >= 5.0 -> 17
            effectiveEngRate >= 3.5 -> 14
            effectiveEngRate >= 2.0 -> 10
            effectiveEngRate > 0.0 -> 6
            else -> 0
        }

        val authenticityPoints = if (verifiedSocials.isEmpty() && socials.isNotEmpty()) {
            (influencer.audienceAuthenticityScore * 0.5).toInt()
        } else if (socials.isEmpty()) {
            0
        } else {
            influencer.audienceAuthenticityScore.coerceIn(0, 20)
        }

        val verifiedVideoBonus = (approvedVideos.count { it.verifiedViews } * 2 +
                influencer.completedCampaignsCount * 2).coerceAtMost(20)
        val commercialPoints = maxOf(influencer.verifiedCommercialScore, verifiedVideoBonus).coerceIn(0, 20)

        val notes = buildList {
            add("Audience & Indicators ($audiencePoints/20): Weighted toward verified platform connections.")
            add("Average Video Views ($viewsPoints/20): Based on rolling per-post video performance.")
            add("Engagement Rate ($engagementPoints/20): Likes, comments & shares relative to reach.")
            add("Audience Authenticity ($authenticityPoints/20): Verified account signals & healthy interaction ratios.")
            add("Verified Commercial Performance ($commercialPoints/20): ${approvedVideos.size} portfolio commercials & ${influencer.completedCampaignsCount} completed collaborations.")
            if (selfReported.isNotEmpty()) {
                add("Notice: ${selfReported.size} channel(s) use unverified or expired data and carry reduced scoring weight.")
            }
        }

        return PerformanceScoreBreakdown(
            audienceSizePoints = audiencePoints,
            averageViewsPoints = viewsPoints,
            engagementRatePoints = engagementPoints,
            authenticityPoints = authenticityPoints,
            commercialPerformancePoints = commercialPoints,
            verifiedSourcesCount = verifiedSocials.size,
            selfReportedSourcesCount = selfReported.size,
            explanationNotes = notes
        )
    }
}
