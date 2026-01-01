package com.healthalerts.app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.healthalerts.app.domain.model.PollenData

/**
 * DTO for pollen API response.
 */
data class PollenDto(
    @SerializedName("tree_pollen")
    val treePollen: Float,
    
    @SerializedName("grass_pollen")
    val grassPollen: Float,
    
    @SerializedName("weed_pollen")
    val weedPollen: Float,
    
    @SerializedName("mold")
    val moldSpores: Float? = null,
    
    @SerializedName("dominant_pollen")
    val dominantPollen: String? = null,
    
    @SerializedName("timestamp")
    val timestamp: Long? = null
) {
    fun toDomain(): PollenData = PollenData(
        treePollen = treePollen,
        grassPollen = grassPollen,
        weedPollen = weedPollen,
        moldSpores = moldSpores,
        dominantPollen = dominantPollen,
        timestamp = timestamp ?: System.currentTimeMillis()
    )
}

data class PollenResponse(
    @SerializedName("status")
    val status: String,
    
    @SerializedName("data")
    val data: PollenDto?
)
