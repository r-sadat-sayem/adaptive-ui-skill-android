package com.rakuten.eventgate

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform