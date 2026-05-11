package com.mindmatrix.nammakathey.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class HeroesData(
    val version: Int,
    val lastUpdated: String,
    val districts: List<District>
)

@JsonClass(generateAdapter = true)
data class District(
    val id: String,
    val name_en: String,
    val name_kn: String,
    val lat: Double,
    val lng: Double,
    val hero: Hero
) {
    fun displayName(isKannada: Boolean) = if (isKannada) name_kn else name_en
}

@JsonClass(generateAdapter = true)
data class Hero(
    val name_en: String,
    val name_kn: String,
    val era: String,
    val title_en: String,
    val title_kn: String,
    val story_en: String,
    val story_kn: String,
    val statue_name_en: String,
    val statue_name_kn: String,
    val statue_lat: Double,
    val statue_lng: Double
) {
    fun displayName(isKannada: Boolean) = if (isKannada) name_kn else name_en
    fun displayTitle(isKannada: Boolean) = if (isKannada) title_kn else title_en
    fun displayStory(isKannada: Boolean) = if (isKannada) story_kn else story_en
    fun displayStatueName(isKannada: Boolean) = if (isKannada) statue_name_kn else statue_name_en
}

/**
 * A "page" in the storybook. We split the hero's story into chunks of ~400-500 characters,
 * trying to break on sentence boundaries, to give the swipe-to-read experience.
 */
data class StoryPage(
    val pageNumber: Int,
    val totalPages: Int,
    val heroName: String,
    val heroTitle: String,
    val heroEra: String,
    val text: String,
    val isFirstPage: Boolean,
    val isLastPage: Boolean
)
