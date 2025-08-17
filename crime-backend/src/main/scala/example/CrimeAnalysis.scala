package example

import service.CrimeService
import util.ConfigUtil
import scala.concurrent.{Await, ExecutionContext}
import scala.concurrent.duration._
import scala.util.{Success, Failure, Try}
import org.mongodb.scala.Document
import org.mongodb.scala.bson.BsonValue
import org.slf4j.LoggerFactory

object CrimeAnalysis extends App {
  private val logger = LoggerFactory.getLogger(getClass)
  implicit val ec: ExecutionContext = ExecutionContext.global
  val crimeService = new CrimeService(ConfigUtil.mongoUri, ConfigUtil.dbName)

  def getBsonInt(doc: Document, field: String): Option[Int] = {
    Try {
      doc.get(field) match {
        case Some(value: BsonValue) => value.asNumber().intValue()
        case _ => throw new IllegalArgumentException(s"Field $field not found or not a number")
      }
    }.toOption
  }

  try {
    println("\n=== Crime Analysis Examples ===\n")

    // 1. Compare states
    println("1. Comparing Delhi and Maharashtra (2012):")
    val stateComparison = Await.result(
      crimeService.compareStates(
        Seq("DELHI UT", "MAHARASHTRA"),
        Seq("MURDER", "RAPE", "KIDNAPPING & ABDUCTION"),
        2012
      ),
      10.seconds
    )
    stateComparison.foreach(doc => println(doc.toJson()))

    // 2. Calculate crime rates
    println("\n2. Murder Rate per 100,000 population (2012):")
    val states = Seq("MAHARASHTRA", "ANDHRA PRADESH")
    states.foreach { state =>
      val rate = Await.result(crimeService.calculateCrimeRate(state, 2012, "MURDER"), 10.seconds)
      println(f"$state: $rate%.2f per 100,000 population")
    }

    // 3. Top 5 states by murder cases in 2012
    println("\n3. Top 5 States by Murder Cases (2012):")
    val topStates = Await.result(crimeService.getTopStatesByCrime("MURDER", 2012), 10.seconds)
    topStates.foreach(doc => println(s"${doc.getString("STATE/UT")}: ${doc.getInteger("MURDER")}"))

    // 4. Year-over-year change in rape cases for Ma
    println("\n4. Year-over-Year Change in Rape Cases (Delhi):")
    val yearOverYear = Await.result(crimeService.analyzeYearOverYearChange("DELHI UT", "RAPE"), 10.seconds)
    yearOverYear.foreach {
      case (year, value, Some(prev), Some(pct)) =>
        println(f"Year: $year, Change: $pct%.2f%%, ($prev → $value)")
      case (year, value, _, _) =>
        println(s"Year: $year, Change: N/A, (N/A → $value)")
    }

  } catch {
    case e: Exception =>
      logger.error(s"Error during analysis: ${e.getMessage}", e)
      println(s"Error during analysis: ${e.getMessage}")
      e.printStackTrace()
  } finally {
    crimeService.close()
  }
} 