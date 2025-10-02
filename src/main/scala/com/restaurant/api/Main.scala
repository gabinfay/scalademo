package com.restaurant.api

import akka.actor.typed.ActorSystem
import akka.actor.typed.scaladsl.Behaviors
import akka.http.scaladsl.Http
import akka.http.scaladsl.server.Route
import com.restaurant.api.routes.RestaurantRoutes
import com.restaurant.api.services.RestaurantService
import com.typesafe.config.ConfigFactory
import scala.io.StdIn
import scala.util.{Failure, Success}

object Main extends App {
  implicit val system = ActorSystem(Behaviors.empty, "restaurant-api-system")
  implicit val executionContext = system.executionContext

  val config = ConfigFactory.load()
  val host = config.getString("server.host")
  val port = config.getInt("server.port")

  val restaurantService = new RestaurantService()
  val restaurantRoutes = new RestaurantRoutes(restaurantService)

  val bindingFuture = Http().newServerAt(host, port).bind(restaurantRoutes.routes)

  bindingFuture.onComplete {
    case Success(binding) =>
      val address = binding.localAddress
      system.log.info(s"Restaurant API server online at http://${address.getHostString}:${address.getPort}/")
      system.log.info("Press RETURN to stop...")
    case Failure(ex) =>
      system.log.error(s"Failed to bind HTTP server: ${ex.getMessage}")
      system.terminate()
  }

  StdIn.readLine()
  bindingFuture
    .flatMap(_.unbind())
    .onComplete(_ => system.terminate())
}