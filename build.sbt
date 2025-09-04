ThisBuild / scalaVersion := "2.13.12"
ThisBuild / organization := "com.example"
ThisBuild / version := "0.1.0-SNAPSHOT"

lazy val root = (project in file(".")).settings(
  name := "performance-cache",
  libraryDependencies ++= Seq(
  "dev.zio" %% "zio" % "2.1.9",
  "org.scanamo" %% "scanamo" % "1.1.1",
  "software.amazon.awssdk" % "dynamodb" % "2.25.65",
  "org.slf4j" % "slf4j-simple" % "2.0.12"
  )
)
