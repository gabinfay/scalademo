package com.restaurant.api.services

import com.restaurant.api.models._
import com.restaurant.api.utils.DistanceCalculator
import scala.concurrent.{ExecutionContext, Future}
import sttp.client3._
import sttp.client3.circe._
import io.circe.generic.auto._
import com.typesafe.config.ConfigFactory

class RestaurantService(implicit ec: ExecutionContext) {
  private val config = ConfigFactory.load()
  private val backend = HttpURLConnectionBackend()

  private val mockRestaurants = List(
    Restaurant(
      "1", "The Italian Corner", "Italian",
      Address("123 Main St", "San Francisco", "CA", "94102", "USA"),
      Location(37.7749, -122.4194),
      4.5, "$$", Some("415-555-0001"), Some("http://italiancorner.com"),
      Map("Monday" -> "11:00-22:00", "Tuesday" -> "11:00-22:00")
    ),
    Restaurant(
      "2", "Sushi Paradise", "Japanese",
      Address("456 Market St", "San Francisco", "CA", "94103", "USA"),
      Location(37.7751, -122.4180),
      4.8, "$$$", Some("415-555-0002"), Some("http://sushiparadise.com"),
      Map("Monday" -> "12:00-23:00", "Tuesday" -> "12:00-23:00")
    ),
    Restaurant(
      "3", "Burger Heaven", "American",
      Address("789 Mission St", "San Francisco", "CA", "94103", "USA"),
      Location(37.7820, -122.4050),
      4.2, "$", Some("415-555-0003"), None,
      Map("Monday" -> "10:00-22:00", "Tuesday" -> "10:00-22:00")
    ),
    Restaurant(
      "4", "Thai Delight", "Thai",
      Address("321 Howard St", "San Francisco", "CA", "94105", "USA"),
      Location(37.7880, -122.3950),
      4.6, "$$", Some("415-555-0004"), Some("http://thaidelight.com"),
      Map("Monday" -> "11:30-21:30", "Tuesday" -> "11:30-21:30")
    ),
    Restaurant(
      "5", "Mexican Fiesta", "Mexican",
      Address("555 Valencia St", "San Francisco", "CA", "94110", "USA"),
      Location(37.7650, -122.4220),
      4.4, "$", Some("415-555-0005"), None,
      Map("Monday" -> "10:00-23:00", "Tuesday" -> "10:00-23:00")
    )
  )

  def searchNearbyRestaurants(request: SearchRequest): Future[SearchResponse] = {
    Future {
      val filteredRestaurants = mockRestaurants
        .filter(r => DistanceCalculator.isWithinRadius(request.location, r.location, request.radiusKm))
        .filter(r => request.cuisine.forall(_ == r.cuisine))
        .filter(r => request.minRating.forall(_ <= r.rating))
        .map(r => r.copy(
          distance = Some(DistanceCalculator.calculateDistance(request.location, r.location))
        ))
        .sortBy(_.distance)
        .take(request.maxResults)

      SearchResponse(
        restaurants = filteredRestaurants,
        totalResults = filteredRestaurants.length,
        searchRadius = request.radiusKm
      )
    }
  }

  def getRestaurantById(id: String): Future[Option[Restaurant]] = {
    Future {
      mockRestaurants.find(_.id == id)
    }
  }

  def searchWithExternalAPI(request: SearchRequest): Future[SearchResponse] = {
    val apiKey = config.getString("api.google.places.key")
    val baseUrl = "https://maps.googleapis.com/maps/api/place/nearbysearch/json"

    val apiRequest = basicRequest
      .get(uri"$baseUrl?location=${request.location.latitude},${request.location.longitude}&radius=${(request.radiusKm * 1000).toInt}&type=restaurant&key=$apiKey")
      .response(asJson[GooglePlacesResponse])

    Future {
      val response = apiRequest.send(backend)
      response.body match {
        case Right(placesResponse) =>
          val restaurants = placesResponse.results.map(convertGooglePlaceToRestaurant)
          SearchResponse(restaurants, restaurants.length, request.radiusKm)
        case Left(_) =>
          SearchResponse(List.empty, 0, request.radiusKm)
      }
    }.recover {
      case _ => searchNearbyRestaurants(request).await
    }
  }

  private def convertGooglePlaceToRestaurant(place: GooglePlace): Restaurant = {
    Restaurant(
      id = place.place_id,
      name = place.name,
      cuisine = place.types.headOption.getOrElse("Unknown"),
      address = Address(
        place.vicinity, "", "", "", ""
      ),
      location = Location(place.geometry.location.lat, place.geometry.location.lng),
      rating = place.rating.getOrElse(0.0),
      priceRange = "$" * place.price_level.getOrElse(1),
      phoneNumber = None,
      website = None,
      hours = Map.empty
    )
  }

  implicit class FutureOps[T](future: Future[T]) {
    def await: T = scala.concurrent.Await.result(future, scala.concurrent.duration.Duration.Inf)
  }
}

case class GooglePlacesResponse(results: List[GooglePlace])
case class GooglePlace(
  place_id: String,
  name: String,
  vicinity: String,
  geometry: GoogleGeometry,
  rating: Option[Double],
  price_level: Option[Int],
  types: List[String]
)
case class GoogleGeometry(location: GoogleLocation)
case class GoogleLocation(lat: Double, lng: Double)