name := "restaurant-api"

version := "0.1.0"

scalaVersion := "2.13.12"

val akkaVersion = "2.6.20"
val akkaHttpVersion = "10.2.10"
val circeVersion = "0.14.5"

libraryDependencies ++= Seq(
  "com.typesafe.akka" %% "akka-actor-typed" % akkaVersion,
  "com.typesafe.akka" %% "akka-stream" % akkaVersion,
  "com.typesafe.akka" %% "akka-http" % akkaHttpVersion,
  "com.typesafe.akka" %% "akka-http-spray-json" % akkaHttpVersion,
  "io.circe" %% "circe-core" % circeVersion,
  "io.circe" %% "circe-generic" % circeVersion,
  "io.circe" %% "circe-parser" % circeVersion,
  "de.heikoseeberger" %% "akka-http-circe" % "1.39.2",
  "ch.megard" %% "akka-http-cors" % "1.2.0",
  "com.typesafe.akka" %% "akka-slf4j" % akkaVersion,
  "ch.qos.logback" % "logback-classic" % "1.4.11",
  "com.softwaremill.sttp.client3" %% "core" % "3.8.16",
  "com.softwaremill.sttp.client3" %% "circe" % "3.8.16",
  "com.typesafe" % "config" % "1.4.2"
)