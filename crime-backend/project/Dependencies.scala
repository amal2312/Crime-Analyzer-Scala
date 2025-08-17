import sbt._

object Dependencies {
  lazy val munit = "org.scalameta" %% "munit" % "0.7.29"
  lazy val mongoScala = "org.mongodb.scala" %% "mongo-scala-driver" % "4.9.0"
  lazy val logback = "ch.qos.logback" % "logback-classic" % "1.4.11"
  lazy val typesafeConfig = "com.typesafe" % "config" % "1.4.3"
  lazy val playJson = "com.typesafe.play" %% "play-json" % "2.9.4"
}
