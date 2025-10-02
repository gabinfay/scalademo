package com.restaurant.api.utils

import com.restaurant.api.models.Location

object DistanceCalculator {
  private val EARTH_RADIUS_KM = 6371.0

  def calculateDistance(loc1: Location, loc2: Location): Double = {
    val lat1Rad = Math.toRadians(loc1.latitude)
    val lat2Rad = Math.toRadians(loc2.latitude)
    val deltaLat = Math.toRadians(loc2.latitude - loc1.latitude)
    val deltaLon = Math.toRadians(loc2.longitude - loc1.longitude)

    val a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
      Math.cos(lat1Rad) * Math.cos(lat2Rad) *
      Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2)

    val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))

    EARTH_RADIUS_KM * c
  }

  def isWithinRadius(center: Location, point: Location, radiusKm: Double): Boolean = {
    calculateDistance(center, point) <= radiusKm
  }
}