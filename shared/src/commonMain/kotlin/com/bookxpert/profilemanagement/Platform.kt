package com.bookxpert.profilemanagement

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
