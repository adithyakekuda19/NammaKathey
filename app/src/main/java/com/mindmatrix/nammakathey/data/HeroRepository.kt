package com.mindmatrix.nammakathey.data

import android.content.Context
import com.mindmatrix.nammakathey.model.District
import com.mindmatrix.nammakathey.model.HeroesData
import com.mindmatrix.nammakathey.model.StoryPage
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Single source of truth for hero/district data.
 * Loads heroes.json from assets once and caches in memory.
 *
 * In the original spec this could later be backed by Room; for now JSON is fine
 * because content is read-only and ships with the app.
 */
class HeroRepository private constructor(private val appContext: Context) {

    private var cached: HeroesData? = null

    suspend fun load(): HeroesData = withContext(Dispatchers.IO) {
        cached?.let { return@withContext it }
        val json = appContext.assets.open("heroes.json")
            .bufferedReader().use { it.readText() }
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(HeroesData::class.java)
        val data = adapter.fromJson(json) ?: throw IOException("Failed to parse heroes.json")
        cached = data
        data
    }

    suspend fun getDistricts(): List<District> = load().districts

    suspend fun getDistrictById(id: String): District? =
        load().districts.firstOrNull { it.id == id }

    /**
     * Splits a hero's story into bite-sized pages for the swipeable storybook.
     * Tries to end pages at sentence boundaries so it reads naturally.
     */
    fun paginateStory(text: String, charsPerPage: Int = 450): List<String> {
        if (text.length <= charsPerPage) return listOf(text)
        val pages = mutableListOf<String>()
        var remaining = text.trim()
        while (remaining.length > charsPerPage) {
            // Find the last sentence-ending punctuation within charsPerPage
            val window = remaining.substring(0, charsPerPage)
            val cut = listOf(". ", "? ", "! ", "। ").mapNotNull {
                val idx = window.lastIndexOf(it)
                if (idx > 0) idx + it.length else null
            }.maxOrNull() ?: charsPerPage
            pages.add(remaining.substring(0, cut).trim())
            remaining = remaining.substring(cut).trim()
        }
        if (remaining.isNotEmpty()) pages.add(remaining)
        return pages
    }

    fun buildStoryPages(district: District, isKannada: Boolean): List<StoryPage> {
        val hero = district.hero
        val pages = paginateStory(hero.displayStory(isKannada))
        return pages.mapIndexed { i, text ->
            StoryPage(
                pageNumber = i + 1,
                totalPages = pages.size,
                heroName = hero.displayName(isKannada),
                heroTitle = hero.displayTitle(isKannada),
                heroEra = hero.era,
                text = text,
                isFirstPage = i == 0,
                isLastPage = i == pages.size - 1
            )
        }
    }

    companion object {
        @Volatile private var instance: HeroRepository? = null
        fun get(context: Context): HeroRepository =
            instance ?: synchronized(this) {
                instance ?: HeroRepository(context.applicationContext).also { instance = it }
            }
    }
}
