package com.rakuten.eventgate.presentation

import com.rakuten.eventgate.getPlatform

class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return "Hello, ${platform.name}!"
    }
}