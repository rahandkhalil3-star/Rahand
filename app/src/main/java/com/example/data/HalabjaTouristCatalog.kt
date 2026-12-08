package com.example.data

import com.example.model.TouristPlace

object HalabjaTouristCatalog {
    val allPlaces: List<TouristPlace> by lazy {
        HalabjaNatureTouristData.places + HalabjaCityTouristData.places
    }

    val featuredPlaces: List<TouristPlace> by lazy {
        allPlaces.filter { it.isFeatured }
    }
}
