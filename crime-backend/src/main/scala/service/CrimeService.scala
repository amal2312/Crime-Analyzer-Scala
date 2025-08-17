package service

import model.{CrimeRecord, CrimeServiceException}
import org.mongodb.scala._
import org.mongodb.scala.model.Aggregates._
import org.mongodb.scala.model.Filters._
import org.mongodb.scala.model.Sorts._
import org.mongodb.scala.model.Accumulators._
import org.mongodb.scala.model.Projections._
import org.mongodb.scala.bson.{BsonString, BsonInt32, BsonDocument, BsonArray, BsonValue}
import org.slf4j.LoggerFactory
import scala.util.{Failure, Success, Try}
import scala.concurrent.duration._
import scala.concurrent.{ExecutionContext, Future}
import scala.jdk.CollectionConverters._
import org.mongodb.scala.model.Variable
import org.mongodb.scala.model.Updates.{set, combine}



class CrimeService(mongoUri: String, dbName: String = "crime_data")(implicit ec: ExecutionContext) {
  private val logger = LoggerFactory.getLogger(getClass)
  private val client: MongoClient = MongoClient(mongoUri)
  private val database: MongoDatabase = client.getDatabase(dbName)
  private val crimesCollection: MongoCollection[Document] = database.getCollection("crimes")

  /**
   * Safely executes a MongoDB operation and handles potential errors
   */
  private def safeExecute[T](operation: => Future[T], errorMessage: String): Future[T] = {
    operation.transform {
      case Success(result) => 
        logger.debug(s"Operation successful: $result")
        Success(result)
      case Failure(e) =>
        logger.error(s"$errorMessage: ${e.getMessage}", e)
        Failure(CrimeServiceException.QueryExecutionError(errorMessage, e))
    }
  }

  /**
   * Converts a Document to CrimeRecord with error handling
   */
  private def convertToRecord(doc: Document): Try[CrimeRecord] = {
    Try(CrimeRecord.fromDocument(doc)).recoverWith { case e =>
      logger.error(s"Failed to convert document to CrimeRecord: ${e.getMessage}", e)
      Failure(CrimeServiceException.DocumentConversionError("Failed to convert MongoDB document to CrimeRecord", e))
    }
  }

  /**
   * Finds crime records by state with pagination
   */
  def findByState(state: String, page: Int = 1, pageSize: Int = 12): Future[Seq[CrimeRecord]] = {
    val skip = (page - 1) * pageSize
    safeExecute(
      crimesCollection
        .find(equal("STATE/UT", state))
        .sort(ascending("YEAR"))
        .skip(skip)
        .limit(pageSize)
        .toFuture()
        .map(_.flatMap(doc => convertToRecord(doc).toOption)),
      s"Failed to fetch crime records for state: $state"
    )
  }

  /**
   * Finds crime records by year range
   */
  def findByYearRange(startYear: Int, endYear: Int): Future[Seq[CrimeRecord]] = {
    safeExecute(
      crimesCollection
        .find(and(gte("YEAR", startYear), lte("YEAR", endYear)))
        .sort(ascending("STATE/UT", "YEAR"))
        .toFuture()
        .map(_.flatMap(doc => convertToRecord(doc).toOption)),
      s"Failed to fetch crime records between years $startYear and $endYear"
    )
  }

  /**
   * Compares crime statistics between states
   */
  def compareStates(states: Seq[String], crimeTypes: Seq[String], year: Int): Future[Seq[Document]] = {
    val projectionDoc = BsonDocument(
      "STATE/UT" -> 1
    ).append("_id", 0)
    crimeTypes.foreach(ct => projectionDoc.append(ct, s"$$$ct"))

    safeExecute(
      crimesCollection.aggregate(List(
        `match`(and(
          in("STATE/UT", states: _*),
          equal("YEAR", year)
        )),
        project(projectionDoc),
        sort(ascending("STATE/UT"))
      )).toFuture(),
      "Failed to compare states"
    )
  }

  /**
   * Calculates crime rate per 100,000 population
   */
  def calculateCrimeRate(state: String, year: Int, crimeType: String): Future[Double] = {
    // Placeholder population data - in real implementation, this would come from a population database
    val populationMap = Map(
      "ANDHRA PRADESH" -> 84580777,
      "DELHI" -> 16787941,
      "MAHARASHTRA" -> 112374333
      // Add more states as needed
    )

    safeExecute(
      crimesCollection
        .find(and(equal("STATE/UT", state), equal("YEAR", year)))
        .first()
        .toFuture()
        .map { doc =>
          val population = populationMap.getOrElse(state, 1000000) // Default population if not found
          val crimeCount = doc.getInteger(crimeType)
          (crimeCount.toDouble / population) * 100000
        },
      s"Failed to calculate crime rate for $state"
    )
  }

  /**
   * Gets top N states by crime type for a specific year
   */
  def getTopStatesByCrime(crimeType: String, year: Int, n: Int = 5): Future[Seq[Document]] = {
    safeExecute(
      crimesCollection.aggregate(List(
        `match`(equal("YEAR", year)),
        sort(descending(crimeType)),
        org.mongodb.scala.model.Aggregates.limit(n),
        project(include("STATE/UT", crimeType))
      )).toFuture(),
      s"Failed to get top states by $crimeType"
    )
  }

  /**
   * Analyzes year-over-year change in crime rates (calculated in Scala)
   */
  def analyzeYearOverYearChange(state: String, crimeType: String): Future[Seq[(Int, Int, Option[Int], Option[Double])]] = {
    safeExecute(
      crimesCollection
        .find(equal("STATE/UT", state))
        .sort(ascending("YEAR"))
        .toFuture()
        .map { docs =>
          val yearAndValue = docs.map(doc => (doc.getInteger("YEAR"), doc.getInteger(crimeType))).sortBy(_._1)
          yearAndValue.zipWithIndex.map { case ((year, value), idx) =>
            if (idx == 0) (year, value, None, None)
            else {
              val (prevYear, prevValue) = yearAndValue(idx - 1)
              val pctChange = if (prevValue != 0) Some((value - prevValue) * 100.0 / prevValue) else None
              (year, value, Some(prevValue), pctChange)
            }
          }
        },
      s"Failed to analyze year-over-year change for $state"
    )
  }

  /**
   * Inserts a new crime record into the database
   */
  def insertCrimeRecord(record: CrimeRecord): Future[Unit] = {
    val doc = CrimeRecord.toDocument(record)
    safeExecute(
      crimesCollection
        .insertOne(doc)
        .toFuture()
        .map(_ => ()),
      s"Failed to insert crime record for ${record.state} in ${record.year}"
    )
  }
  
  /**
  * Finds a single crime record by state and year (like CREATE operation)
   */
  def findOneByStateAndYear(state: String, year: Int): Future[Option[CrimeRecord]] = {
    val filter = and(
      equal("STATE/UT", state),
      equal("YEAR", year)
    )
    
    safeExecute(
      crimesCollection
        .find(filter)
        .first()
        .toFuture()
        .map { doc =>
          if (doc != null) {
            convertToRecord(doc).toOption
          } else {
            None
          }
        },
      s"Failed to find crime record for state: $state, year: $year"
    )
  }


  /**
   * Updates a crime record by state and year
   */
  def updateCrimeRecord(record: CrimeRecord): Future[Boolean] = {
    val filter = and(
      equal("STATE/UT", record.state),
      equal("YEAR", record.year)
    )
    
    val update = combine(
      set("MURDER", record.stats.murder),
      set("ATTEMPT TO MURDER", record.stats.attemptToMurder),
      set("CULPABLE HOMICIDE NOT AMOUNTING TO MURDER", record.stats.culpableHomicide),
      set("RAPE", record.stats.rape),
      set("CUSTODIAL RAPE", record.stats.custodialRape),
      set("OTHER RAPE", record.stats.otherRape),
      set("KIDNAPPING & ABDUCTION", record.stats.kidnappingAbduction),
      set("KIDNAPPING AND ABDUCTION OF WOMEN AND GIRLS", record.stats.kidnappingAbductionOfWomenGirls),
      set("KIDNAPPING AND ABDUCTION OF OTHERS", record.stats.kidnappingAbductionOfOthers),
      set("DACOITY", record.stats.dacoity),
      set("PREPARATION AND ASSEMBLY FOR DACOITY", record.stats.preparationAssemblyForDacoity),
      set("ROBBERY", record.stats.robbery),
      set("BURGLARY", record.stats.burglary),
      set("THEFT", record.stats.theft),
      set("AUTO THEFT", record.stats.autoTheft),
      set("OTHER THEFT", record.stats.otherTheft),
      set("RIOTS", record.stats.riots),
      set("CRIMINAL BREACH OF TRUST", record.stats.criminalBreachOfTrust),
      set("CHEATING", record.stats.cheating),
      set("COUNTERFIETING", record.stats.counterfeiting),
      set("ARSON", record.stats.arson),
      set("HURT/GREVIOUS HURT", record.stats.hurtGreviousHurt),
      set("DOWRY DEATHS", record.stats.dowryDeaths),
      set("ASSAULT ON WOMEN WITH INTENT TO OUTRAGE HER MODESTY", record.stats.assaultOnWomen),
      set("INSULT TO MODESTY OF WOMEN", record.stats.insultToModesty),
      set("CRUELTY BY HUSBAND OR HIS RELATIVES", record.stats.crueltyByHusband),
      set("IMPORTATION OF GIRLS FROM FOREIGN COUNTRIES", record.stats.importationOfGirls),
      set("CAUSING DEATH BY NEGLIGENCE", record.stats.causingDeathByNegligence),
      set("OTHER IPC CRIMES", record.stats.otherIpcCrimes),
      set("TOTAL IPC CRIMES", record.stats.totalIpcCrimes)
    )

    safeExecute(
      crimesCollection
        .updateOne(filter, update)
        .toFuture()
        .map { result =>
          val updated = result.getModifiedCount > 0
          if (updated) {
            logger.info(s"Successfully updated crime record for state: ${record.state}, year: ${record.year}")
          } else {
            logger.warn(s"No crime record found to update for state: ${record.state}, year: ${record.year}")
          }
          updated
        },
      s"Failed to update crime record for state: ${record.state}, year: ${record.year}"
    )
  }

  /**
   * Deletes a crime record by state and year
   */
  def deleteCrimeRecord(state: String, year: Int): Future[Boolean] = {
    val filter = and(
      equal("STATE/UT", state),
      equal("YEAR", year)
    )
    
    safeExecute(
      crimesCollection
        .deleteOne(filter)
        .toFuture()
        .map { result =>
          val deleted = result.getDeletedCount > 0
          if (deleted) {
            logger.info(s"Successfully deleted crime record for state: $state, year: $year")
          } else {
            logger.warn(s"No crime record found to delete for state: $state, year: $year")
          }
          deleted
        },
      s"Failed to delete crime record for state: $state, year: $year"
    )
  }

  def close(): Unit = {
    client.close()
    logger.info("MongoDB client closed")
  }
} 