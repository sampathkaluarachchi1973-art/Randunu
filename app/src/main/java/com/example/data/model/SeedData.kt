package com.example.data.model

import java.security.MessageDigest

object SeedData {
    fun hashPassword(raw: String, salt: String = "influencer_com_v1"): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$raw".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    val categories: List<CategoryEntity> = listOf(
        CategoryEntity("cat_1", "Fashion & Clothing", "Men's Fashion|Women's Fashion|Children's Clothing|Shoes|Bags|Accessories|Jewellery", "checkroom", 1),
        CategoryEntity("cat_2", "Food & Beverage", "Restaurants|Cafes|Fast Food|Hotels and Food Services|Food Products|Beverages", "restaurant", 2),
        CategoryEntity("cat_3", "Beauty & Personal Care", "Cosmetics|Skincare|Haircare|Salons|Beauty Products|Personal Care", "spa", 3),
        CategoryEntity("cat_4", "Technology", "Mobile Phones|Computers|Electronics|Gadgets|Software|Technology Services", "devices", 4),
        CategoryEntity("cat_5", "Travel & Tourism", "Hotels|Resorts|Travel Agencies|Tourist Attractions|Airlines|Adventure Tourism", "flight", 5),
        CategoryEntity("cat_6", "Automotive", "Cars|Motorcycles|Vehicle Accessories|Vehicle Services|Automotive Products", "directions_car", 6),
        CategoryEntity("cat_7", "Sports & Fitness", "Gyms|Sports Equipment|Fitness Products|Sportswear|Fitness Coaching", "fitness_center", 7),
        CategoryEntity("cat_8", "Real Estate & Home", "Houses|Apartments|Land|Interior Design|Furniture|Home Appliances|Construction Services", "home", 8),
        CategoryEntity("cat_9", "Education", "Schools|Universities|Online Courses|Educational Products|Training Centres|Educational Services", "school", 9),
        CategoryEntity("cat_10", "Finance & Banking", "Banks|Financial Services|Insurance|Financial Education|Business Finance", "account_balance", 10),
        CategoryEntity("cat_11", "Health & Wellness", "Wellness Services|Healthcare Services|Fitness and Wellness|Healthcare Products|Wellness Centres", "favorite", 11),
        CategoryEntity("cat_12", "Entertainment & Media", "Movies|Music|Television|Events|Photography|Video Production", "movie", 12),
        CategoryEntity("cat_13", "Gaming & Esports", "Video Games|Gaming Equipment|Gaming Accessories|Esports|Gaming Platforms", "sports_esports", 13),
        CategoryEntity("cat_14", "Agriculture", "Farming|Agricultural Equipment|Seeds and Plants|Fertilizers|Agricultural Services", "agriculture", 14),
        CategoryEntity("cat_15", "E-commerce & Retail", "Online Stores|Supermarkets|Shopping Centres|Retail Products|Online Marketplaces", "shopping_bag", 15),
        CategoryEntity("cat_16", "Baby & Kids", "Baby Products|Children's Toys|Children's Clothing|Educational Toys|Childcare Products", "child_care", 16),
        CategoryEntity("cat_17", "Pets & Animals", "Pet Food|Pet Accessories|Pet Shops|Veterinary Services|Animal Care", "pets", 17),
        CategoryEntity("cat_18", "Events & Weddings", "Wedding Planning|Event Management|Wedding Photography|Decorations|Event Services", "celebration", 18),
        CategoryEntity("cat_19", "Telecommunications", "Mobile Networks|Internet Services|Communication Devices|Telecommunications Products", "cell_tower", 19),
        CategoryEntity("cat_20", "Manufacturing & Industrial", "Industrial Products|Machinery|Manufacturing Companies|Factory Services|Industrial Equipment", "precision_manufacturing", 20),
        CategoryEntity("cat_21", "Professional Services", "Legal Services|Accounting|Marketing Agencies|Business Consulting|IT Services|Other Professional Services", "business_center", 21),
        CategoryEntity("cat_22", "Non-profit & Charity", "Charity Organisations|Social Projects|Community Services|Environmental Projects", "volunteer_activism", 22)
    )

    private val demoPass = hashPassword("demo1234")

    val accounts: List<AccountEntity> = listOf(
        AccountEntity("acc_biz_tokyo", AccountRole.BUSINESS, "brand@kuroda-apparel.jp", "kuroda_tokyo", demoPass, true, "842910"),
        AccountEntity("acc_biz_colombo", AccountRole.BUSINESS, "hello@ceylonbistro.lk", "ceylon_bistro", demoPass, true, "519204"),
        AccountEntity("acc_biz_tech", AccountRole.BUSINESS, "partners@novapulse.io", "novapulse_tech", demoPass, true, "394012"),
        AccountEntity("acc_inf_haruka", AccountRole.INFLUENCER, "haruka@creators.jp", "haruka_style", demoPass, true, "112233"),
        AccountEntity("acc_inf_dilshan", AccountRole.INFLUENCER, "dilshan@tastelk.com", "dilshan_eats", demoPass, true, "445566"),
        AccountEntity("acc_inf_marcus", AccountRole.INFLUENCER, "marcus@techpulse.tv", "marcus_vids", demoPass, true, "778899"),
        AccountEntity("acc_inf_sophie", AccountRole.INFLUENCER, "sophie@glowlondon.co.uk", "sophie_glow", demoPass, true, "990011"),
        AccountEntity("acc_inf_kenji", AccountRole.INFLUENCER, "kenji@shibuyastreet.jp", "kenji_fits", demoPass, true, "223344"),
        AccountEntity("acc_admin", AccountRole.ADMIN, "admin@influencer.com", "platform_admin", demoPass, true, "000000")
    )

    val businesses: List<BusinessProfileEntity> = listOf(
        BusinessProfileEntity(
            id = "biz_tokyo",
            accountId = "acc_biz_tokyo",
            businessName = "Kuroda Streetwear Tokyo",
            username = "kuroda_tokyo",
            logoKey = "biz_tokyo",
            description = "Independent Shibuya streetwear & technical outerwear house crafting seasonal urban collections.",
            mainCategory = "Fashion & Clothing",
            subcategory = "Men's Fashion",
            country = "Japan",
            city = "Tokyo",
            locationLabel = "Shibuya-ku, Tokyo",
            latitude = 35.6595,
            longitude = 139.7004,
            contactEmail = "brand@kuroda-apparel.jp",
            phoneNumber = "+81 3-5555-0192",
            websiteLink = "https://kuroda-apparel.example.jp",
            socialLinksSummary = "Instagram @kuroda_tokyo • TikTok @kuroda.jp",
            verificationStatus = VerificationStatus.VERIFIED,
            premiumSubscription = true,
            promotedListing = true
        ),
        BusinessProfileEntity(
            id = "biz_colombo",
            accountId = "acc_biz_colombo",
            businessName = "Ceylon Spice & Brew Bistro",
            username = "ceylon_bistro",
            logoKey = "biz_colombo",
            description = "Modern Sri Lankan fusion cafe & restaurant celebrating single-origin Ceylon coffee and coastal plates.",
            mainCategory = "Food & Beverage",
            subcategory = "Restaurants",
            country = "Sri Lanka",
            city = "Colombo",
            locationLabel = "Cinnamon Gardens, Colombo 07",
            latitude = 6.9120,
            longitude = 79.8647,
            contactEmail = "hello@ceylonbistro.lk",
            phoneNumber = "+94 11 269 8821",
            websiteLink = "https://ceylonbistro.example.lk",
            socialLinksSummary = "Instagram @ceylonbistro • TikTok @ceylonbrew",
            verificationStatus = VerificationStatus.VERIFIED,
            premiumSubscription = true,
            promotedListing = false
        ),
        BusinessProfileEntity(
            id = "biz_tech",
            accountId = "acc_biz_tech",
            businessName = "NovaPulse Acoustics",
            username = "novapulse_tech",
            logoKey = "biz_tech",
            description = "Consumer audio & flagship smartphone accessories engineered for creators and commuters.",
            mainCategory = "Technology",
            subcategory = "Electronics",
            country = "United States",
            city = "San Francisco",
            locationLabel = "SoMa District, San Francisco",
            latitude = 37.7785,
            longitude = -122.4056,
            contactEmail = "partners@novapulse.io",
            phoneNumber = "+1 415-555-0148",
            websiteLink = "https://novapulse.example.io",
            socialLinksSummary = "YouTube @NovaPulseTech • Instagram @novapulse",
            verificationStatus = VerificationStatus.VERIFIED,
            premiumSubscription = false,
            promotedListing = true
        )
    )

    val influencers: List<InfluencerProfileEntity> = listOf(
        InfluencerProfileEntity(
            id = "inf_haruka",
            accountId = "acc_inf_haruka",
            fullName = "Haruka Sato",
            creatorName = "Haruka in Shibuya",
            nicknamesCsv = "Haru, Ruka-chan, Tokyo Muse",
            username = "haruka_style",
            avatarKey = "img_video_fashion_tokyo",
            coverKey = "img_hero_marketplace",
            bio = "Tokyo fashion director & lookbook creator filming streetwear drops across Harajuku and Shibuya.",
            country = "Japan",
            city = "Tokyo",
            locationLabel = "Harajuku, Tokyo",
            latitude = 35.6702,
            longitude = 139.7027,
            languagesCsv = "Japanese, English",
            categoriesCsv = "Fashion & Clothing|Beauty & Personal Care",
            subcategoriesCsv = "Women's Fashion|Men's Fashion|Accessories|Skincare",
            collaborationPreferences = "Instagram Reels, Lookbook Videos, Brand Launch Events",
            verificationStatus = VerificationStatus.VERIFIED,
            promotedListing = true,
            completedCampaignsCount = 18,
            collaboratingBusinessesCount = 12,
            verifiedCommercialReach = 2_450_000L,
            audienceAuthenticityScore = 19,
            verifiedCommercialScore = 18,
            businessRatingAvg = 4.9,
            reviewCount = 14
        ),
        InfluencerProfileEntity(
            id = "inf_kenji",
            accountId = "acc_inf_kenji",
            fullName = "Kenji Takahashi",
            creatorName = "Kenji Fits",
            nicknamesCsv = "Ken, K-Street, Shibuya Ken",
            username = "kenji_fits",
            avatarKey = "img_video_fashion_tokyo",
            coverKey = "img_video_fashion_tokyo",
            bio = "Sneakerhead, menswear stylist, and commercial cinematographer based in central Tokyo.",
            country = "Japan",
            city = "Tokyo",
            locationLabel = "Daikanyama, Tokyo",
            latitude = 35.6481,
            longitude = 139.7031,
            languagesCsv = "Japanese, English",
            categoriesCsv = "Fashion & Clothing|Sports & Fitness",
            subcategoriesCsv = "Men's Fashion|Shoes|Sportswear",
            collaborationPreferences = "Short-form Commercials, Co-starring Lookbooks",
            verificationStatus = VerificationStatus.VERIFIED,
            promotedListing = false,
            completedCampaignsCount = 11,
            collaboratingBusinessesCount = 8,
            verifiedCommercialReach = 1_120_000L,
            audienceAuthenticityScore = 18,
            verifiedCommercialScore = 16,
            businessRatingAvg = 4.8,
            reviewCount = 9
        ),
        InfluencerProfileEntity(
            id = "inf_dilshan",
            accountId = "acc_inf_dilshan",
            fullName = "Dilshan Perera",
            creatorName = "TasteWithDilshan",
            nicknamesCsv = "Dili, Colombo Foodie, Chef D",
            username = "dilshan_eats",
            avatarKey = "img_video_food_colombo",
            coverKey = "img_video_food_colombo",
            bio = "Colombo food & hospitality storyteller highlighting hidden cafes, street food, and island resorts.",
            country = "Sri Lanka",
            city = "Colombo",
            locationLabel = "Galle Face, Colombo",
            latitude = 6.9271,
            longitude = 79.8612,
            languagesCsv = "English, Sinhala, Tamil",
            categoriesCsv = "Food & Beverage|Travel & Tourism",
            subcategoriesCsv = "Restaurants|Cafes|Hotels and Food Services|Resorts",
            collaborationPreferences = "Restaurant Tasting Reels, Cafe Launches, Hotel Stays",
            verificationStatus = VerificationStatus.VERIFIED,
            promotedListing = true,
            completedCampaignsCount = 24,
            collaboratingBusinessesCount = 19,
            verifiedCommercialReach = 1_890_000L,
            audienceAuthenticityScore = 18,
            verifiedCommercialScore = 19,
            businessRatingAvg = 4.9,
            reviewCount = 21
        ),
        InfluencerProfileEntity(
            id = "inf_marcus",
            accountId = "acc_inf_marcus",
            fullName = "Marcus Chen",
            creatorName = "Marcus Tech Lab",
            nicknamesCsv = "Marc, TechMarc, M-Lab",
            username = "marcus_vids",
            avatarKey = "img_video_tech_creator",
            coverKey = "img_video_tech_creator",
            bio = "In-depth YouTube tech reviewer testing smartphones, studio acoustics, and creator gear.",
            country = "United States",
            city = "San Francisco",
            locationLabel = "Mission Bay, San Francisco",
            latitude = 37.7706,
            longitude = -122.3915,
            languagesCsv = "English, Mandarin",
            categoriesCsv = "Technology|Gaming & Esports",
            subcategoriesCsv = "Mobile Phones|Electronics|Gadgets|Gaming Equipment",
            collaborationPreferences = "YouTube Deep-Dive Reviews, Launch Day Unboxings",
            verificationStatus = VerificationStatus.VERIFIED,
            promotedListing = false,
            completedCampaignsCount = 15,
            collaboratingBusinessesCount = 11,
            verifiedCommercialReach = 4_200_000L,
            audienceAuthenticityScore = 19,
            verifiedCommercialScore = 19,
            businessRatingAvg = 4.7,
            reviewCount = 13
        ),
        InfluencerProfileEntity(
            id = "inf_sophie",
            accountId = "acc_inf_sophie",
            fullName = "Sophie Bennett",
            creatorName = "Sophie Glow Studio",
            nicknamesCsv = "Soph, GlowBee",
            username = "sophie_glow",
            avatarKey = "img_hero_marketplace",
            coverKey = "img_hero_marketplace",
            bio = "Clean skincare & lifestyle creator partnering with indie beauty brands across Europe.",
            country = "United Kingdom",
            city = "London",
            locationLabel = "Shoreditch, London",
            latitude = 51.5229,
            longitude = -0.0777,
            languagesCsv = "English, French",
            categoriesCsv = "Beauty & Personal Care|Health & Wellness",
            subcategoriesCsv = "Skincare|Cosmetics|Wellness Services",
            collaborationPreferences = "Tutorial Series, Product Bundles, UGC Licensing",
            verificationStatus = VerificationStatus.PENDING,
            promotedListing = false,
            completedCampaignsCount = 6,
            collaboratingBusinessesCount = 5,
            verifiedCommercialReach = 410_000L,
            audienceAuthenticityScore = 16,
            verifiedCommercialScore = 14,
            businessRatingAvg = 4.6,
            reviewCount = 5
        )
    )

    private val now = System.currentTimeMillis()

    val socialAccounts: List<SocialAccountEntity> = listOf(
        SocialAccountEntity("soc_1", "inf_haruka", SocialPlatform.INSTAGRAM, "@haruka_style", "https://instagram.com/haruka_style", 420_000L, 6_800_000L, 95_000L, 380_000L, 5.8, true, false, now - 3_600_000L),
        SocialAccountEntity("soc_2", "inf_haruka", SocialPlatform.TIKTOK, "@haruka.shibuya", "https://tiktok.com/@haruka.shibuya", 310_000L, 12_400_000L, 120_000L, 290_000L, 6.4, true, false, now - 7_200_000L),
        SocialAccountEntity("soc_3", "inf_kenji", SocialPlatform.INSTAGRAM, "@kenji_fits", "https://instagram.com/kenji_fits", 185_000L, 2_900_000L, 52_000L, 160_000L, 4.9, true, false, now - 5_400_000L),
        SocialAccountEntity("soc_4", "inf_kenji", SocialPlatform.YOUTUBE, "Kenji Streetwear TV", "https://youtube.com/@kenjifits", 92_000L, 4_100_000L, 38_000L, 84_000L, 4.2, false, false, now - 86_400_000L),
        SocialAccountEntity("soc_5", "inf_dilshan", SocialPlatform.INSTAGRAM, "@dilshan_eats", "https://instagram.com/dilshan_eats", 215_000L, 5_100_000L, 68_000L, 200_000L, 6.2, true, false, now - 1_800_000L),
        SocialAccountEntity("soc_6", "inf_dilshan", SocialPlatform.TIKTOK, "@tastewithdilshan", "https://tiktok.com/@tastewithdilshan", 340_000L, 14_200_000L, 112_000L, 310_000L, 7.3, true, false, now - 3_600_000L),
        SocialAccountEntity("soc_7", "inf_dilshan", SocialPlatform.FACEBOOK, "Taste With Dilshan", "https://facebook.com/tastewithdilshan", 128_000L, 2_200_000L, 31_000L, 95_000L, 3.8, true, true, now - 432_000_000L),
        SocialAccountEntity("soc_8", "inf_marcus", SocialPlatform.YOUTUBE, "Marcus Tech Lab", "https://youtube.com/@marcustechlab", 890_000L, 54_000_000L, 285_000L, 760_000L, 5.4, true, false, now - 1_200_000L),
        SocialAccountEntity("soc_9", "inf_marcus", SocialPlatform.INSTAGRAM, "@marcus_vids", "https://instagram.com/marcus_vids", 195_000L, 3_400_000L, 44_000L, 175_000L, 4.1, true, false, now - 9_000_000L),
        SocialAccountEntity("soc_10", "inf_sophie", SocialPlatform.INSTAGRAM, "@sophie_glow", "https://instagram.com/sophie_glow", 76_000L, 920_000L, 19_000L, 62_000L, 4.6, false, false, now - 172_800_000L)
    )

    val commercialVideos: List<CommercialVideoEntity> = listOf(
        CommercialVideoEntity(
            id = "vid_1",
            uploaderInfluencerId = "inf_haruka",
            businessId = "biz_tokyo",
            brandOrBusinessName = "Kuroda Streetwear Tokyo",
            campaignTitle = "Shibuya Autumn Gore-Shell Drop",
            category = "Fashion & Clothing",
            productOrServiceName = "Kuroda Storm-Shell Parka",
            thumbnailKey = "img_video_fashion_tokyo",
            originalSocialLink = "https://instagram.com/reel/kuroda-shibuya-drop",
            campaignDate = "2026-11-28",
            description = "Rain-soaked Shibuya Crossing commercial lookbook co-starring Haruka Sato & Kenji Takahashi.",
            durationSec = 38,
            viewsCount = 482_000L,
            likesCount = 39_400L,
            verifiedViews = true,
            trendingRank = 1,
            createdAt = now - 86_400_000L * 2
        ),
        CommercialVideoEntity(
            id = "vid_2",
            uploaderInfluencerId = "inf_dilshan",
            businessId = "biz_colombo",
            brandOrBusinessName = "Ceylon Spice & Brew Bistro",
            campaignTitle = "Colombo Morning Hoppers & Iced Brew",
            category = "Food & Beverage",
            productOrServiceName = "Single-Origin Cinnamon Cold Brew",
            thumbnailKey = "img_video_food_colombo",
            originalSocialLink = "https://tiktok.com/@tastewithdilshan/video/ceylon-brew",
            campaignDate = "2026-12-04",
            description = "Sunlit morning commercial tasting showcasing Ceylon Spice & Brew Bistro's signature brunch menu.",
            durationSec = 29,
            viewsCount = 318_500L,
            likesCount = 28_900L,
            verifiedViews = true,
            trendingRank = 2,
            createdAt = now - 86_400_000L * 1
        ),
        CommercialVideoEntity(
            id = "vid_3",
            uploaderInfluencerId = "inf_marcus",
            businessId = "biz_tech",
            brandOrBusinessName = "NovaPulse Acoustics",
            campaignTitle = "NovaPulse Studio Buds Pro Launch",
            category = "Technology",
            productOrServiceName = "Studio Buds Pro ANC",
            thumbnailKey = "img_video_tech_creator",
            originalSocialLink = "https://youtube.com/watch?v=novapulse-buds-pro",
            campaignDate = "2026-12-09",
            description = "Zero-latency wireless audio test and flagship smartphone pairing commercial filmed in 4K.",
            durationSec = 45,
            viewsCount = 694_000L,
            likesCount = 52_100L,
            verifiedViews = true,
            trendingRank = 3,
            createdAt = now - 36_000_000L
        ),
        CommercialVideoEntity(
            id = "vid_4",
            uploaderInfluencerId = "inf_sophie",
            businessId = null,
            brandOrBusinessName = "Botanica Pure London",
            campaignTitle = "Winter Barrier Serum Routine",
            category = "Beauty & Personal Care",
            productOrServiceName = "Ceramide Dew Serum",
            thumbnailKey = "img_hero_marketplace",
            originalSocialLink = "https://instagram.com/reel/botanica-winter-serum",
            campaignDate = "2026-11-18",
            description = "Editorial morning skincare commercial highlighting gentle hydration for cold European winters.",
            durationSec = 32,
            viewsCount = 142_000L,
            likesCount = 11_400L,
            verifiedViews = false,
            trendingRank = 4,
            createdAt = now - 86_400_000L * 4
        )
    )

    val videoTags: List<VideoInfluencerTagEntity> = listOf(
        VideoInfluencerTagEntity("tag_1", "vid_1", "inf_haruka", "Haruka in Shibuya", TagApprovalStatus.APPROVED),
        VideoInfluencerTagEntity("tag_2", "vid_1", "inf_kenji", "Kenji Fits", TagApprovalStatus.APPROVED),
        VideoInfluencerTagEntity("tag_3", "vid_2", "inf_dilshan", "TasteWithDilshan", TagApprovalStatus.APPROVED),
        VideoInfluencerTagEntity("tag_4", "vid_3", "inf_marcus", "Marcus Tech Lab", TagApprovalStatus.APPROVED),
        VideoInfluencerTagEntity("tag_5", "vid_3", "inf_haruka", "Haruka in Shibuya", TagApprovalStatus.PENDING),
        VideoInfluencerTagEntity("tag_6", "vid_4", "inf_sophie", "Sophie Glow Studio", TagApprovalStatus.APPROVED)
    )

    val campaigns: List<CampaignEntity> = listOf(
        CampaignEntity(
            id = "cmp_1",
            businessId = "biz_tokyo",
            businessName = "Kuroda Streetwear Tokyo",
            campaignName = "Winter Capsule Shibuya Lookbook",
            productOrService = "Kuroda Technical Fleece & Outerwear",
            category = "Fashion & Clothing",
            description = "Need two Tokyo-based fashion creators for a twilight Shibuya commercial reel and still lookbook.",
            targetCountry = "Japan",
            targetCity = "Tokyo",
            budgetAmount = 2400.0,
            currency = "USD",
            startDate = "2026-12-18",
            endDate = "2026-12-30",
            requiredPlatform = SocialPlatform.INSTAGRAM,
            contentType = "4K Vertical Commercial Reel + Stories",
            deliverables = "1x 35s Reel, 3x Story frames, Raw commercial usage rights",
            publishingDate = "2026-12-26",
            requirements = "Must be filmed outdoors in Tokyo with clean color grading."
        ),
        CampaignEntity(
            id = "cmp_2",
            businessId = "biz_colombo",
            businessName = "Ceylon Spice & Brew Bistro",
            campaignName = "Festive Island Brunch Launch",
            productOrService = "Holiday Tasting Menu",
            category = "Food & Beverage",
            description = "Showcase our new coastal fusion brunch platters and spiced cold brews in Colombo.",
            targetCountry = "Sri Lanka",
            targetCity = "Colombo",
            budgetAmount = 650.0,
            currency = "USD",
            startDate = "2026-12-15",
            endDate = "2026-12-28",
            requiredPlatform = SocialPlatform.TIKTOK,
            contentType = "Tasting Video + Dish Closeup",
            deliverables = "1x TikTok Video, 1x Instagram Reel cross-post",
            publishingDate = "2026-12-22",
            requirements = "Tag @ceylonbistro and include location pin."
        )
    )

    val collaborations: List<CollaborationRequestEntity> = listOf(
        CollaborationRequestEntity(
            id = "col_1",
            campaignId = "cmp_1",
            campaignTitle = "Winter Capsule Shibuya Lookbook",
            businessId = "biz_tokyo",
            businessName = "Kuroda Streetwear Tokyo",
            influencerId = "inf_haruka",
            influencerName = "Haruka in Shibuya",
            proposedBudget = 2400.0,
            negotiatedBudget = 2600.0,
            currency = "USD",
            requiredPlatform = SocialPlatform.INSTAGRAM,
            requiredContent = "4K Vertical Commercial Reel + Stories",
            deliverables = "1x 35s Reel, 3x Story frames",
            publishingDate = "2026-12-26",
            instructions = "Include Kenji Fits as co-creator tag in the uploaded commercial.",
            status = CollaborationStatus.AGREED_ACTIVE,
            paymentTerms = "Escrow secured via Influencer.com (10% platform fee)"
        ),
        CollaborationRequestEntity(
            id = "col_2",
            campaignId = "cmp_2",
            campaignTitle = "Festive Island Brunch Launch",
            businessId = "biz_colombo",
            businessName = "Ceylon Spice & Brew Bistro",
            influencerId = "inf_dilshan",
            influencerName = "TasteWithDilshan",
            proposedBudget = 650.0,
            currency = "USD",
            requiredPlatform = SocialPlatform.TIKTOK,
            requiredContent = "Tasting Video + Dish Closeup",
            deliverables = "1x TikTok Video, 1x Reel",
            publishingDate = "2026-12-22",
            instructions = "Morning natural daylight filming between 9 AM and 11 AM.",
            status = CollaborationStatus.PENDING
        ),
        CollaborationRequestEntity(
            id = "col_3",
            campaignId = "cmp_1",
            campaignTitle = "Shibuya Autumn Gore-Shell Drop",
            businessId = "biz_tokyo",
            businessName = "Kuroda Streetwear Tokyo",
            influencerId = "inf_haruka",
            influencerName = "Haruka in Shibuya",
            proposedBudget = 1800.0,
            negotiatedBudget = 1800.0,
            currency = "USD",
            requiredPlatform = SocialPlatform.INSTAGRAM,
            requiredContent = "Rainwear Commercial Reel",
            deliverables = "1x Commercial Video uploaded to portfolio",
            publishingDate = "2026-11-28",
            instructions = "Delivered on schedule.",
            status = CollaborationStatus.COMPLETED,
            deliverableLinks = "https://instagram.com/reel/kuroda-shibuya-drop",
            businessConfirmedCompletion = true,
            influencerConfirmedCompletion = true
        )
    )

    val reviews: List<ReviewEntity> = listOf(
        ReviewEntity(
            id = "rev_1",
            collaborationId = "col_3",
            businessId = "biz_tokyo",
            businessName = "Kuroda Streetwear Tokyo",
            influencerId = "inf_haruka",
            campaignTitle = "Shibuya Autumn Gore-Shell Drop",
            communicationRating = 5,
            professionalismRating = 5,
            contentQualityRating = 5,
            deliveryOnTimeRating = 5,
            campaignResultsRating = 5,
            overallStars = 5.0,
            writtenFeedback = "Haruka directed an unforgettable Shibuya commercial that drove 3x sell-through on launch weekend.",
            verifiedCollaboration = true
        ),
        ReviewEntity(
            id = "rev_2",
            collaborationId = "col_prev_colombo",
            businessId = "biz_colombo",
            businessName = "Ceylon Spice & Brew Bistro",
            influencerId = "inf_dilshan",
            campaignTitle = "Cinnamon Cold Brew Launch",
            communicationRating = 5,
            professionalismRating = 5,
            contentQualityRating = 5,
            deliveryOnTimeRating = 5,
            campaignResultsRating = 4,
            overallStars = 4.8,
            writtenFeedback = "Warm storytelling, crisp audio, and huge weekend foot-traffic lift from Colombo food lovers.",
            verifiedCollaboration = true
        )
    )

    val messages: List<MessageEntity> = listOf(
        MessageEntity(
            id = "msg_1",
            threadId = "biz_tokyo__inf_haruka",
            businessId = "biz_tokyo",
            influencerId = "inf_haruka",
            senderAccountId = "acc_biz_tokyo",
            senderName = "Kuroda Streetwear Tokyo",
            campaignTitle = "Winter Capsule Shibuya Lookbook",
            body = "Hi Haruka! Excited for the Winter Capsule shoot. Escrow has been funded for $2,600.",
            sentAt = now - 7_200_000L
        ),
        MessageEntity(
            id = "msg_2",
            threadId = "biz_tokyo__inf_haruka",
            businessId = "biz_tokyo",
            influencerId = "inf_haruka",
            senderAccountId = "acc_inf_haruka",
            senderName = "Haruka in Shibuya",
            campaignTitle = "Winter Capsule Shibuya Lookbook",
            body = "Thanks! Kenji and I have scouted the Shibuya rooftop spot and will deliver the edit before Dec 26.",
            sentAt = now - 3_600_000L
        )
    )

    val notifications: List<NotificationEntity> = listOf(
        NotificationEntity("not_1", "acc_inf_haruka", "TAG_REQUEST", "Video Tag Approval", "Marcus Tech Lab tagged you in NovaPulse Studio Buds Pro Launch.", false, now - 1_800_000L),
        NotificationEntity("not_2", "acc_inf_dilshan", "COLLAB_REQUEST", "New Collaboration Offer", "Ceylon Spice & Brew Bistro offered $650 for Festive Island Brunch Launch.", false, now - 2_400_000L),
        NotificationEntity("not_3", "acc_biz_tokyo", "PAYMENT", "Escrow Funded", "$2,600 escrow confirmed for Winter Capsule Shibuya Lookbook.", true, now - 7_000_000L)
    )

    val payments: List<PaymentRecordEntity> = listOf(
        PaymentRecordEntity(
            id = "pay_1",
            collaborationId = "col_3",
            campaignTitle = "Shibuya Autumn Gore-Shell Drop",
            businessId = "biz_tokyo",
            businessName = "Kuroda Streetwear Tokyo",
            influencerId = "inf_haruka",
            influencerName = "Haruka in Shibuya",
            grossAmount = 1800.0,
            commissionRatePercent = 10.0,
            platformCommission = 180.0,
            netInfluencerEarnings = 1620.0,
            currency = "USD",
            status = PaymentStatus.RELEASED,
            createdAt = now - 86_400_000L * 2
        ),
        PaymentRecordEntity(
            id = "pay_2",
            collaborationId = "col_1",
            campaignTitle = "Winter Capsule Shibuya Lookbook",
            businessId = "biz_tokyo",
            businessName = "Kuroda Streetwear Tokyo",
            influencerId = "inf_haruka",
            influencerName = "Haruka in Shibuya",
            grossAmount = 2600.0,
            commissionRatePercent = 10.0,
            platformCommission = 260.0,
            netInfluencerEarnings = 2340.0,
            currency = "USD",
            status = PaymentStatus.ESCROW_HELD,
            createdAt = now - 7_000_000L
        )
    )

    val savedInfluencers: List<SavedInfluencerEntity> = listOf(
        SavedInfluencerEntity("sav_1", "biz_tokyo", "inf_haruka"),
        SavedInfluencerEntity("sav_2", "biz_tokyo", "inf_kenji"),
        SavedInfluencerEntity("sav_3", "biz_colombo", "inf_dilshan")
    )
}
