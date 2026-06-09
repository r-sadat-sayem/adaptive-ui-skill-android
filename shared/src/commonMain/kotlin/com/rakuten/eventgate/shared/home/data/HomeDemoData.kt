package com.rakuten.eventgate.shared.home.data

import com.rakuten.eventgate.shared.home.model.DiscoveryCard
import com.rakuten.eventgate.shared.home.model.DiscoveryCardType
import com.rakuten.eventgate.shared.home.model.FeaturedBanner
import com.rakuten.eventgate.shared.home.model.FeaturedBannerType
import com.rakuten.eventgate.shared.home.model.FeedItem
import com.rakuten.eventgate.shared.home.model.FeedItemType
import com.rakuten.eventgate.shared.home.model.HomeScreenData
import com.rakuten.eventgate.shared.home.model.QuickAccessCategory
import com.rakuten.eventgate.shared.home.model.QuickAccessItem

internal val demoHomeScreenData = HomeScreenData(
    quickAccessItems = listOf(
        QuickAccessItem("ra1", "City Lights", QuickAccessCategory.RECENTLY_PLAYED),
        QuickAccessItem("ra2", "Midnight Drive", QuickAccessCategory.RECENTLY_PLAYED),
        QuickAccessItem("fa1", "Eventgate Beats", QuickAccessCategory.FAVORITE_ARTIST),
        QuickAccessItem("fa2", "Revamp Studio", QuickAccessCategory.FAVORITE_ARTIST),
        QuickAccessItem("g1", "Electronic", QuickAccessCategory.GENRE),
        QuickAccessItem("g2", "Lo-Fi", QuickAccessCategory.GENRE),
        QuickAccessItem("m1", "Focus", QuickAccessCategory.MOOD),
        QuickAccessItem("m2", "Energize", QuickAccessCategory.MOOD),
    ),
    discoveryCards = listOf(
        DiscoveryCard(
            id = "dc1",
            title = "Neon Sessions",
            subtitle = "Eventgate Beats",
            gradientStartHex = 0xFF10C97A,
            gradientEndHex = 0xFF1A6B4A,
            cardType = DiscoveryCardType.RECOMMENDED_ALBUM,
        ),
        DiscoveryCard(
            id = "dc2",
            title = "Late Night Vol.3",
            subtitle = "Released Jun 2025",
            gradientStartHex = 0xFF3A80D2,
            gradientEndHex = 0xFF1A3A6B,
            cardType = DiscoveryCardType.NEW_RELEASE,
        ),
        DiscoveryCard(
            id = "dc3",
            title = "Late Night Vol.2",
            subtitle = "Released Jun 2024",
            gradientStartHex = 0xFF3A80D0,
            gradientEndHex = 0xFF1A3A6C,
            cardType = DiscoveryCardType.RECOMMENDED_ALBUM,
        ),
        DiscoveryCard(
            id = "dc4",
            title = "Night Owl Mix",
            subtitle = "Released Mar 2026",
            gradientStartHex = 0xFF7A80D0,
            gradientEndHex = 0xFF1A9A6C,
            cardType = DiscoveryCardType.NEW_RELEASE,
        ),
    ),
    featuredBanner = FeaturedBanner(
        id = "fb1",
        title = "Evening Chill Mix",
        description = "Hand-picked tracks to wind down your day",
        ctaLabel = "Play Now",
        accentHex = 0xFF6B3AD2,
        bannerType = FeaturedBannerType.FEATURED_PLAYLIST,
    ),
    feedItems = listOf(
        FeedItem("fi1", "Neon Rain", "Adaptive Audio", FeedItemType.TRENDING_SONG),
        FeedItem("fi2", "Static Pulse", "Revamp Studio", FeedItemType.TRENDING_SONG),
        FeedItem("fi3", "Eventgate Beats", "1.2M monthly listeners", FeedItemType.ARTIST),
        FeedItem("fi4", "Sound & Vision", "Ep. 14 — Music Production", FeedItemType.PODCAST),
        FeedItem("fi5", "Urban Frequencies", "Ep. 8 — Tokyo Sessions", FeedItemType.PODCAST),
    ),
)
