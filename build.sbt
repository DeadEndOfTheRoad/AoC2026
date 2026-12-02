ThisBuild / scalaVersion := "2.13.18"
ThisBuild / version := "0.1.0"

val chiselVersion = "7.17.0"

lazy val root = (project in file("."))
  .settings(
    name := "aoc-fpga",

    libraryDependencies +=
      "org.chipsalliance" %% "chisel" % chiselVersion,

    addCompilerPlugin(
      "org.chipsalliance" % "chisel-plugin" %
        chiselVersion cross CrossVersion.full
    ),

    scalacOptions ++= Seq(
      "-language:reflectiveCalls",
      "-deprecation",
      "-feature"
    )
  )