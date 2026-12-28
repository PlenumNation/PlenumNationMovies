package com.plenumnation.wala.admin.data

import com.plenumnation.wala.admin.model.AppNotification
import com.plenumnation.wala.admin.model.MediaItem
import com.plenumnation.wala.admin.model.MediaStatus
import com.plenumnation.wala.admin.model.MediaType
import com.plenumnation.wala.admin.model.NotificationTarget
import com.plenumnation.wala.admin.model.PaymentGateway
import com.plenumnation.wala.admin.model.PaymentRequest
import com.plenumnation.wala.admin.model.PaymentStatus
import com.plenumnation.wala.admin.model.SubscriptionPlan
import com.plenumnation.wala.admin.model.UserAccount

object AdminSeedData {
    private const val NOW = 1766900000000L

    val seedMedia: List<MediaItem> = listOf(
        MediaItem(
            id = "mov_pathaan",
            title = "Pathaan",
            subtitle = "TRENDING NOW • 4K HDR ACTION",
            artistOrDirector = "Siddharth Anand",
            category = "Action",
            genre = "Action • Thriller",
            type = MediaType.MOVIE,
            releaseYear = 2023,
            durationSeconds = 8760,
            posterUrl = "https://img.youtube.com/vi/vqu4z34wENw/hqdefault.jpg",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            youtubeId = "vqu4z34wENw",
            description = "An exiled RAW operative returns to stop a rogue mercenary syndicate.",
            rating = 4.8,
            isTrending = true,
            isFeatured = true,
            status = MediaStatus.PUBLISHED,
            viewCount = 128400L,
            paletteStartHex = 0xFFB91C1CL,
            paletteEndHex = 0xFF1E1B4BL,
            createdAt = NOW - 100_000L,
            updatedAt = NOW - 100_000L
        ),
        MediaItem(
            id = "mov_jawan",
            title = "Jawan",
            subtitle = "HIGH-OCTANE ACTION DRAMA",
            artistOrDirector = "Atlee",
            category = "Action",
            genre = "Action • Drama",
            type = MediaType.MOVIE,
            releaseYear = 2023,
            durationSeconds = 10140,
            posterUrl = "https://img.youtube.com/vi/MWOlnZSnXJo/hqdefault.jpg",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            youtubeId = "MWOlnZSnXJo",
            description = "A vigilante confronts systemic corruption to fulfill a decades-old promise.",
            rating = 4.7,
            isTrending = true,
            isFeatured = true,
            status = MediaStatus.PUBLISHED,
            viewCount = 98200L,
            paletteStartHex = 0xFF991B1BL,
            paletteEndHex = 0xFF312E81L,
            createdAt = NOW - 200_000L,
            updatedAt = NOW - 200_000L
        ),
        MediaItem(
            id = "mov_oppenheimer",
            title = "Oppenheimer",
            subtitle = "ACADEMY AWARD WINNER",
            artistOrDirector = "Christopher Nolan",
            category = "Drama",
            genre = "Biography • Drama",
            type = MediaType.MOVIE,
            releaseYear = 2023,
            durationSeconds = 10800,
            posterUrl = "https://img.youtube.com/vi/uYPbbksJxIg/hqdefault.jpg",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            youtubeId = "uYPbbksJxIg",
            description = "The story of J. Robert Oppenheimer and the Manhattan Project.",
            rating = 4.9,
            isPopular = true,
            isFeatured = true,
            status = MediaStatus.PUBLISHED,
            viewCount = 152000L,
            paletteStartHex = 0xFFD97706L,
            paletteEndHex = 0xFF18181BL,
            createdAt = NOW - 300_000L,
            updatedAt = NOW - 300_000L
        ),
        MediaItem(
            id = "mov_interstellar",
            title = "Interstellar",
            subtitle = "SCI-FI MASTERPIECE • IMAX",
            artistOrDirector = "Christopher Nolan",
            category = "Sci-Fi",
            genre = "Sci-Fi • Adventure",
            type = MediaType.MOVIE,
            releaseYear = 2014,
            durationSeconds = 10140,
            posterUrl = "https://img.youtube.com/vi/zSWdZVtXT7E/hqdefault.jpg",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            youtubeId = "zSWdZVtXT7E",
            description = "A team of explorers travels through a wormhole to secure humanity's future.",
            rating = 4.9,
            isPopular = true,
            isFeatured = true,
            status = MediaStatus.PUBLISHED,
            viewCount = 169500L,
            paletteStartHex = 0xFF1D4ED8L,
            paletteEndHex = 0xFF0F172AL,
            createdAt = NOW - 400_000L,
            updatedAt = NOW - 400_000L
        ),
        MediaItem(
            id = "vid_tears_of_steel",
            title = "Tears of Steel",
            subtitle = "OPEN SCI-FI SHORT FILM",
            artistOrDirector = "Ian Hubert",
            category = "Sci-Fi",
            genre = "Sci-Fi • Short Film",
            type = MediaType.VIDEO,
            releaseYear = 2012,
            durationSeconds = 734,
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/TearsOfSteel.jpg",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            youtubeId = "",
            description = "Warriors and scientists unite in Amsterdam to stop a robotic takeover.",
            rating = 4.6,
            isRecentlyAdded = true,
            status = MediaStatus.PUBLISHED,
            viewCount = 41200L,
            paletteStartHex = 0xFF6D28D9L,
            paletteEndHex = 0xFF0F172AL,
            createdAt = NOW - 50_000L,
            updatedAt = NOW - 50_000L
        ),
        MediaItem(
            id = "yt_lofi_radio",
            title = "Lofi Beats Live Stream",
            subtitle = "OFFICIAL YOUTUBE INTEGRATION",
            artistOrDirector = "Lofi Records",
            category = "Music Video",
            genre = "Chill • Focus",
            type = MediaType.YOUTUBE,
            releaseYear = 2025,
            durationSeconds = 0,
            posterUrl = "https://img.youtube.com/vi/jfKfPfyJRdk/hqdefault.jpg",
            streamUrl = "https://www.youtube.com/watch?v=jfKfPfyJRdk",
            youtubeId = "jfKfPfyJRdk",
            description = "24/7 focus beats via official YouTube integration.",
            rating = 4.9,
            isTrending = true,
            status = MediaStatus.PUBLISHED,
            viewCount = 215000L,
            paletteStartHex = 0xFF7E22CEL,
            paletteEndHex = 0xFFDC2626L,
            createdAt = NOW - 40_000L,
            updatedAt = NOW - 40_000L
        ),
        MediaItem(
            id = "song_let_me_down_slowly",
            title = "Let Me Down Slowly",
            subtitle = "Narrated For You",
            artistOrDirector = "Alec Benjamin",
            category = "Pop",
            genre = "Acoustic Pop",
            type = MediaType.SONG,
            releaseYear = 2018,
            durationSeconds = 169,
            posterUrl = "",
            streamUrl = "synth://let_me_down_slowly",
            youtubeId = "50VNCymT-Cs",
            description = "Signature acoustic-pop ballad.",
            rating = 4.9,
            isTrending = true,
            isPopular = true,
            isFeatured = true,
            status = MediaStatus.PUBLISHED,
            viewCount = 184000L,
            paletteStartHex = 0xFF8B5CF6L,
            paletteEndHex = 0xFF4338CAL,
            createdAt = NOW - 10_000L,
            updatedAt = NOW - 10_000L
        ),
        MediaItem(
            id = "song_blinding_lights",
            title = "Blinding Lights",
            subtitle = "After Hours",
            artistOrDirector = "The Weeknd",
            category = "Synthpop",
            genre = "Synthpop • R&B",
            type = MediaType.SONG,
            releaseYear = 2020,
            durationSeconds = 200,
            posterUrl = "",
            streamUrl = "synth://blinding_lights",
            youtubeId = "4NRXx6U8ABQ",
            description = "Retro synthpop anthem.",
            rating = 4.9,
            isTrending = true,
            isPopular = true,
            status = MediaStatus.PUBLISHED,
            viewCount = 162000L,
            paletteStartHex = 0xFFEF4444L,
            paletteEndHex = 0xFF7C3AEDL,
            createdAt = NOW - 20_000L,
            updatedAt = NOW - 20_000L
        ),
        MediaItem(
            id = "song_kesariya",
            title = "Kesariya",
            subtitle = "Brahmastra OST",
            artistOrDirector = "Arijit Singh",
            category = "Bollywood",
            genre = "Romantic • Bollywood",
            type = MediaType.SONG,
            releaseYear = 2022,
            durationSeconds = 268,
            posterUrl = "",
            streamUrl = "synth://kesariya",
            youtubeId = "BddP6PYo2gs",
            description = "Romantic chartbuster.",
            rating = 4.8,
            isPopular = true,
            status = MediaStatus.PUBLISHED,
            viewCount = 149000L,
            paletteStartHex = 0xFFF59E0BL,
            paletteEndHex = 0xFFEF4444L,
            createdAt = NOW - 25_000L,
            updatedAt = NOW - 25_000L
        )
    )

    val seedUsers: List<UserAccount> = listOf(
        UserAccount(
            uid = "usr_plenum_viewer",
            displayName = "Plenum Viewer",
            email = "viewer@plenumnation.com",
            isBlocked = false,
            isPremium = false,
            premiumPlan = SubscriptionPlan.FREE,
            createdAt = NOW - 86400_000L,
            updatedAt = NOW - 10_000L
        ),
        UserAccount(
            uid = "usr_aarav_sharma",
            displayName = "Aarav Sharma",
            email = "aarav.sharma@example.com",
            isBlocked = false,
            isPremium = true,
            premiumPlan = SubscriptionPlan.YEARLY,
            premiumExpiryMs = NOW + 30_000_000_000L,
            createdAt = NOW - 500_000_000L,
            updatedAt = NOW - 200_000L
        ),
        UserAccount(
            uid = "usr_sita_gurung",
            displayName = "Sita Gurung",
            email = "sita.gurung@example.com",
            isBlocked = false,
            isPremium = true,
            premiumPlan = SubscriptionPlan.MONTHLY,
            premiumExpiryMs = NOW + 2_592_000_000L,
            createdAt = NOW - 300_000_000L,
            updatedAt = NOW - 150_000L
        ),
        UserAccount(
            uid = "usr_rohan_thapa",
            displayName = "Rohan Thapa",
            email = "rohan.thapa@example.com",
            isBlocked = true,
            blockReason = "Repeated policy violation & unauthorized link sharing",
            isPremium = false,
            premiumPlan = SubscriptionPlan.FREE,
            createdAt = NOW - 900_000_000L,
            updatedAt = NOW - 50_000L
        )
    )

    val seedPaymentRequests: List<PaymentRequest> = listOf(
        PaymentRequest(
            id = "pay_esewa_01",
            uid = "usr_plenum_viewer",
            userEmail = "viewer@plenumnation.com",
            userName = "Plenum Viewer",
            plan = SubscriptionPlan.MONTHLY,
            amountNpr = 99,
            gateway = PaymentGateway.ESEWA,
            transactionRef = "ESW-78451209",
            proofNote = "Paid Rs. 99 via eSewa wallet to 9800000000",
            status = PaymentStatus.PENDING,
            createdAt = NOW - 60_000L,
            updatedAt = NOW - 60_000L
        ),
        PaymentRequest(
            id = "pay_khalti_02",
            uid = "usr_sita_gurung",
            userEmail = "sita.gurung@example.com",
            userName = "Sita Gurung",
            plan = SubscriptionPlan.YEARLY,
            amountNpr = 999,
            gateway = PaymentGateway.KHALTI,
            transactionRef = "KHL-99210451",
            proofNote = "Upgrading to Yearly plan via Khalti",
            status = PaymentStatus.PENDING,
            createdAt = NOW - 120_000L,
            updatedAt = NOW - 120_000L
        ),
        PaymentRequest(
            id = "pay_manual_03",
            uid = "usr_aarav_sharma",
            userEmail = "aarav.sharma@example.com",
            userName = "Aarav Sharma",
            plan = SubscriptionPlan.YEARLY,
            amountNpr = 999,
            gateway = PaymentGateway.MANUAL,
            transactionRef = "QR-55019283",
            proofNote = "Bank QR verified by finance team",
            status = PaymentStatus.APPROVED,
            createdAt = NOW - 5_000_000L,
            updatedAt = NOW - 4_000_000L
        )
    )

    val seedNotifications: List<AppNotification> = listOf(
        AppNotification(
            id = "notif_pathaan_premiere",
            title = "Trending Now: Pathaan 4K",
            message = "Pathaan and Jawan are now available to stream in Plenum Nation Cinema.",
            target = NotificationTarget.ALL,
            mediaId = "mov_pathaan",
            createdAt = NOW - 15_000L
        ),
        AppNotification(
            id = "notif_premium_offer",
            title = "Plenum Nation Premium",
            message = "Upgrade for Rs. 99/month or Rs. 999/year with eSewa, Khalti or manual review.",
            target = NotificationTarget.FREE,
            mediaId = "",
            createdAt = NOW - 45_000L
        )
    )
}
