package example

import service.CrimeService
import util.ConfigUtil
import scala.concurrent.{Await, ExecutionContext}
import scala.concurrent.duration._

object Main extends App {
  implicit val ec: ExecutionContext = ExecutionContext.global
  val crimeService = new CrimeService(ConfigUtil.mongoUri, ConfigUtil.dbName)

  try {
    // Example: Get top 5 states by murder cases in 2012
    println("Top 5 States by Murder Cases (2012):")
    val topStates = Await.result(crimeService.getTopStatesByCrime("MURDER", 2012), 10.seconds)
    topStates.foreach(doc => println(s"${doc.getString("STATE/UT")}: ${doc.getInteger("MURDER")}"))

  } catch {
    case e: Exception =>
      println(s"Error: ${e.getMessage}")
      e.printStackTrace()
  } finally {
    crimeService.close()
  }
} 