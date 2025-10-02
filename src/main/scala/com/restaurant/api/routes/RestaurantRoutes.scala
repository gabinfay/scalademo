package com.restaurant.api.routes

import akka.http.scaladsl.model.StatusCodes
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.server.Route
import com.restaurant.api.models._
import com.restaurant.api.services.RestaurantService
import de.heikoseeberger.akkahttpcirce.FailFastCirceSupport._
import io.circe.generic.auto._
import ch.megard.akka.http.cors.scaladsl.CorsDirectives._
import scala.concurrent.ExecutionContext

class RestaurantRoutes(restaurantService: RestaurantService)(implicit ec: ExecutionContext) {

  val routes: Route = cors() {
    pathPrefix("api" / "v1") {
      pathPrefix("restaurants") {
        path("search") {
          post {
            entity(as[SearchRequest]) { searchRequest =>
              complete {
                restaurantService.searchNearbyRestaurants(searchRequest)
              }
            }
          }
        } ~
        path("nearby") {
          parameters(
            "lat".as[Double],
            "lon".as[Double],
            "radius".as[Double].optional,
            "cuisine".optional,
            "minRating".as[Double].optional,
            "maxResults".as[Int].optional
          ) { (lat, lon, radius, cuisine, minRating, maxResults) =>
            get {
              val searchRequest = SearchRequest(
                location = Location(lat, lon),
                radiusKm = radius.getOrElse(5.0),
                cuisine = cuisine,
                minRating = minRating,
                maxResults = maxResults.getOrElse(20)
              )
              complete {
                restaurantService.searchNearbyRestaurants(searchRequest)
              }
            }
          }
        } ~
        path(Segment) { id =>
          get {
            onSuccess(restaurantService.getRestaurantById(id)) {
              case Some(restaurant) => complete(restaurant)
              case None => complete(StatusCodes.NotFound, s"Restaurant with id $id not found")
            }
          }
        }
      } ~
      path("health") {
        get {
          complete(StatusCodes.OK, Map("status" -> "healthy"))
        }
      }
    }
  }
}