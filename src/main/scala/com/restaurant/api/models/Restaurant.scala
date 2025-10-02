package com.restaurant.api.models

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto._

case class Location(
  latitude: Double,
  longitude: Double
)

object Location {
  implicit val locationEncoder: Encoder[Location] = deriveEncoder[Location]
  implicit val locationDecoder: Decoder[Location] = deriveDecoder[Location]
}

case class Address(
  street: String,
  city: String,
  state: String,
  postalCode: String,
  country: String
)

object Address {
  implicit val addressEncoder: Encoder[Address] = deriveEncoder[Address]
  implicit val addressDecoder: Decoder[Address] = deriveDecoder[Address]
}

case class Restaurant(
  id: String,
  name: String,
  cuisine: String,
  address: Address,
  location: Location,
  rating: Double,
  priceRange: String,
  phoneNumber: Option[String],
  website: Option[String],
  hours: Map[String, String],
  distance: Option[Double] = None
)

object Restaurant {
  implicit val restaurantEncoder: Encoder[Restaurant] = deriveEncoder[Restaurant]
  implicit val restaurantDecoder: Decoder[Restaurant] = deriveDecoder[Restaurant]
}

case class SearchRequest(
  location: Location,
  radiusKm: Double = 5.0,
  cuisine: Option[String] = None,
  minRating: Option[Double] = None,
  maxResults: Int = 20
)

object SearchRequest {
  implicit val searchRequestEncoder: Encoder[SearchRequest] = deriveEncoder[SearchRequest]
  implicit val searchRequestDecoder: Decoder[SearchRequest] = deriveDecoder[SearchRequest]
}

case class SearchResponse(
  restaurants: List[Restaurant],
  totalResults: Int,
  searchRadius: Double
)

object SearchResponse {
  implicit val searchResponseEncoder: Encoder[SearchResponse] = deriveEncoder[SearchResponse]
  implicit val searchResponseDecoder: Decoder[SearchResponse] = deriveDecoder[SearchResponse]
}