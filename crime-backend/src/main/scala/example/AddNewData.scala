package example

import service.CrimeService
import util.ConfigUtil
import model.{CrimeRecord, CrimeStats}
import org.mongodb.scala.Document
import scala.concurrent.{Await, ExecutionContext}
import scala.concurrent.duration._
import scala.util.{Success, Failure}
import org.slf4j.LoggerFactory

object AddNewData extends App {
  private val logger = LoggerFactory.getLogger(getClass)
  implicit val ec: ExecutionContext = ExecutionContext.global
  val crimeService = new CrimeService(ConfigUtil.mongoUri, ConfigUtil.dbName)

  // Function to generate new crime stats based on previous year's data with some variation
  def generateNewStats(previousStats: CrimeStats): CrimeStats = {
    def randomVariation(value: Int): Int = {
      if (value == 0) {
        scala.util.Random.nextInt(6)
      } else {
        val variation = Math.max(1, (value * 0.1).toInt)
        val randomChange = scala.util.Random.nextInt(variation * 2) - variation
        Math.max(0, value + randomChange)
      }
    }

    // Generate all fields except totalIpcCrimes
    val murder = randomVariation(previousStats.murder)
    val attemptToMurder = randomVariation(previousStats.attemptToMurder)
    val culpableHomicide = randomVariation(previousStats.culpableHomicide)
    val rape = randomVariation(previousStats.rape)
    val custodialRape = randomVariation(previousStats.custodialRape)
    val otherRape = randomVariation(previousStats.otherRape)
    val kidnappingAbduction = randomVariation(previousStats.kidnappingAbduction)
    val kidnappingAbductionOfWomenGirls = randomVariation(previousStats.kidnappingAbductionOfWomenGirls)
    val kidnappingAbductionOfOthers = randomVariation(previousStats.kidnappingAbductionOfOthers)
    val dacoity = randomVariation(previousStats.dacoity)
    val preparationAssemblyForDacoity = randomVariation(previousStats.preparationAssemblyForDacoity)
    val robbery = randomVariation(previousStats.robbery)
    val burglary = randomVariation(previousStats.burglary)
    val theft = randomVariation(previousStats.theft)
    val autoTheft = randomVariation(previousStats.autoTheft)
    val otherTheft = randomVariation(previousStats.otherTheft)
    val riots = randomVariation(previousStats.riots)
    val criminalBreachOfTrust = randomVariation(previousStats.criminalBreachOfTrust)
    val cheating = randomVariation(previousStats.cheating)
    val counterfeiting = randomVariation(previousStats.counterfeiting)
    val arson = randomVariation(previousStats.arson)
    val hurtGreviousHurt = randomVariation(previousStats.hurtGreviousHurt)
    val dowryDeaths = randomVariation(previousStats.dowryDeaths)
    val assaultOnWomen = randomVariation(previousStats.assaultOnWomen)
    val insultToModesty = randomVariation(previousStats.insultToModesty)
    val crueltyByHusband = randomVariation(previousStats.crueltyByHusband)
    val importationOfGirls = randomVariation(previousStats.importationOfGirls)
    val causingDeathByNegligence = randomVariation(previousStats.causingDeathByNegligence)
    val otherIpcCrimes = randomVariation(previousStats.otherIpcCrimes)

    // Calculate totalIpcCrimes as the sum of all above (excluding itself)
    val totalIpcCrimes =
      murder + attemptToMurder + culpableHomicide + rape + kidnappingAbduction + dacoity +
      preparationAssemblyForDacoity + robbery + burglary + theft + riots + criminalBreachOfTrust +
      cheating + counterfeiting + arson + hurtGreviousHurt + dowryDeaths + assaultOnWomen +
      insultToModesty + crueltyByHusband + importationOfGirls + causingDeathByNegligence + otherIpcCrimes

    CrimeStats(
      murder = murder,
      attemptToMurder = attemptToMurder,
      culpableHomicide = culpableHomicide,
      rape = rape,
      custodialRape = custodialRape,
      otherRape = otherRape,
      kidnappingAbduction = kidnappingAbduction,
      kidnappingAbductionOfWomenGirls = kidnappingAbductionOfWomenGirls,
      kidnappingAbductionOfOthers = kidnappingAbductionOfOthers,
      dacoity = dacoity,
      preparationAssemblyForDacoity = preparationAssemblyForDacoity,
      robbery = robbery,
      burglary = burglary,
      theft = theft,
      autoTheft = autoTheft,
      otherTheft = otherTheft,
      riots = riots,
      criminalBreachOfTrust = criminalBreachOfTrust,
      cheating = cheating,
      counterfeiting = counterfeiting,
      arson = arson,
      hurtGreviousHurt = hurtGreviousHurt,
      dowryDeaths = dowryDeaths,
      assaultOnWomen = assaultOnWomen,
      insultToModesty = insultToModesty,
      crueltyByHusband = crueltyByHusband,
      importationOfGirls = importationOfGirls,
      causingDeathByNegligence = causingDeathByNegligence,
      otherIpcCrimes = otherIpcCrimes,
      totalIpcCrimes = totalIpcCrimes
    )
  }

  try {
    println("\n=== Adding New Crime Data ===\n")

    // Get the latest year's data for each state
    val latestYear = 2012 // Current latest year in the database
    val newYear = latestYear + 1

    // Get all states from the database
    val states = Await.result(
      crimeService.findByYearRange(latestYear, latestYear),
      10.seconds
    ).map(_.state).distinct

    println(s"Adding data for year $newYear for ${states.size} states...")

    // For each state, create new data based on the previous year
    states.foreach { state =>
      val previousYearData = Await.result(
        crimeService.findByYearRange(latestYear, latestYear),
        10.seconds
      ).find(_.state == state)

      previousYearData match {
        case Some(prevData) =>
          val newStats = generateNewStats(prevData.stats)
          val newRecord = CrimeRecord(
            state = state,
            year = newYear,
            stats = newStats
          )

          // Validate the new record
          newRecord.validate match {
            case Right(_) =>
              // Insert the new record
              Await.result(
                crimeService.insertCrimeRecord(newRecord),
                10.seconds
              )
              println(s"Added data for $state: Total IPC Crimes = ${newStats.totalIpcCrimes}")

            case Left(errors) =>
              logger.error(s"Validation failed for $state: ${errors.mkString(", ")}")
          }

        case None =>
          logger.error(s"No previous year data found for $state")
      }
    }

    println("\nData addition completed!")

  } catch {
    case e: Exception =>
      logger.error(s"Error during data addition: ${e.getMessage}", e)
      println(s"Error during data addition: ${e.getMessage}")
      e.printStackTrace()
  } finally {
    crimeService.close()
  }
} 