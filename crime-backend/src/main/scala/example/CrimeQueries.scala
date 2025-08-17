package example

import service.CrimeService
import util.ConfigUtil
import scala.concurrent.{Await, ExecutionContext}
import scala.concurrent.duration._

object CrimeQueries extends App {
  implicit val ec: ExecutionContext = ExecutionContext.global
  val crimeService = new CrimeService(ConfigUtil.mongoUri, ConfigUtil.dbName)

  try {
    // Example: Compare states
    println("Comparing Delhi and Maharashtra (2012):")
    val stateComparison = Await.result(
      crimeService.compareStates(
        Seq("DELHI UT", "MAHARASHTRA"),
        Seq("MURDER", "RAPE", "KIDNAPPING & ABDUCTION"),
        2012
      ),
      10.seconds
    )
    stateComparison.foreach(doc => println(doc.toJson()))

  } catch {
    case e: Exception =>
      println(s"Error: ${e.getMessage}")
      e.printStackTrace()
  } finally {
    crimeService.close()
  }
} 