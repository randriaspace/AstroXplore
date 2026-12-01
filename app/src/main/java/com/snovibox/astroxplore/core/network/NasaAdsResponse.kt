package com.snovibox.astroxplore.core.network

import com.snovibox.astroxplore.features.feed.model.PaperModel
import kotlinx.serialization.Serializable

@Serializable
data class NasaAdsResponse(
    val response: NasaAdsData
)

@Serializable
data class NasaAdsData(
    val docs: List<PaperModel>,
    val numFound: Int,
    val start: Int
)
