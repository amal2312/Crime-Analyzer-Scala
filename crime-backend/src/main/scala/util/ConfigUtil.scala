package util

import com.typesafe.config.ConfigFactory

object ConfigUtil {
  private val config = ConfigFactory.load()
  def mongoUri: String = config.getString("mongodb.uri")
  def dbName: String = config.getString("mongodb.database")
} 