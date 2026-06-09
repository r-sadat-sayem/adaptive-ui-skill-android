package com.rakuten.eventgate.shared.home.model

data class QuickAccessItem(
    val id: String,
    val label: String,
    val category: QuickAccessCategory,
)

enum class QuickAccessCategory {
    RECENTLY_PLAYED, FAVORITE_ARTIST, GENRE, MOOD
}

data class DiscoveryCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val gradientStartHex: Long,
    val gradientEndHex: Long,
    val cardType: DiscoveryCardType,
)

enum class DiscoveryCardType {
    RECOMMENDED_ALBUM, NEW_RELEASE
}

data class FeaturedBanner(
    val id: String,
    val title: String,
    val description: String,
    val ctaLabel: String,
    val accentHex: Long,
    val bannerType: FeaturedBannerType,
)

enum class FeaturedBannerType {
    FEATURED_PLAYLIST, CONTINUE_LISTENING
}

data class FeedItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val feedItemType: FeedItemType,
)

enum class FeedItemType {
    TRENDING_SONG, ARTIST, PODCAST
}

data class HomeScreenData(
    val quickAccessItems: List<QuickAccessItem>,
    val discoveryCards: List<DiscoveryCard>,
    val featuredBanner: FeaturedBanner,
    val feedItems: List<FeedItem>,
)

sealed class HomeDetailContent {
    data class ForYouDetail(val item: FeedItem) : HomeDetailContent()
    data object DiscoverFull : HomeDetailContent()
}
