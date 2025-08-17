package model

import org.mongodb.scala.Document
import org.mongodb.scala.bson.ObjectId
import play.api.libs.json._
import scala.util.Try

case class CrimeRecord(
  id: Option[ObjectId] = None,
  state: String,
  year: Int,
  stats: CrimeStats
) {
  def validate: Either[List[String], Unit] = {
    val errors = List(
      validateYear,
      validateNonNegativeFields,
      validateTotalCrimes
    ).flatten

    if (errors.isEmpty) Right(()) else Left(errors)
  }

  private def validateYear: Option[String] = {
    if (year < 1900 || year > 2100) Some(s"Invalid year: $year")
    else None
  }

  private def validateNonNegativeFields: List[String] = {
    val fields = Map(
      "murder" -> stats.murder,
      "attemptToMurder" -> stats.attemptToMurder,
      "culpableHomicide" -> stats.culpableHomicide,
      "rape" -> stats.rape,
      "custodialRape" -> stats.custodialRape,
      "otherRape" -> stats.otherRape,
      "kidnappingAbduction" -> stats.kidnappingAbduction,
      "kidnappingAbductionOfWomenGirls" -> stats.kidnappingAbductionOfWomenGirls,
      "kidnappingAbductionOfOthers" -> stats.kidnappingAbductionOfOthers,
      "dacoity" -> stats.dacoity,
      "preparationAssemblyForDacoity" -> stats.preparationAssemblyForDacoity,
      "robbery" -> stats.robbery,
      "burglary" -> stats.burglary,
      "theft" -> stats.theft,
      "autoTheft" -> stats.autoTheft,
      "otherTheft" -> stats.otherTheft,
      "riots" -> stats.riots,
      "criminalBreachOfTrust" -> stats.criminalBreachOfTrust,
      "cheating" -> stats.cheating,
      "counterfeiting" -> stats.counterfeiting,
      "arson" -> stats.arson,
      "hurtGreviousHurt" -> stats.hurtGreviousHurt,
      "dowryDeaths" -> stats.dowryDeaths,
      "assaultOnWomen" -> stats.assaultOnWomen,
      "insultToModesty" -> stats.insultToModesty,
      "crueltyByHusband" -> stats.crueltyByHusband,
      "importationOfGirls" -> stats.importationOfGirls,
      "causingDeathByNegligence" -> stats.causingDeathByNegligence,
      "otherIpcCrimes" -> stats.otherIpcCrimes,
      "totalIpcCrimes" -> stats.totalIpcCrimes
    )

    fields.collect {
      case (name, value) if value < 0 => s"$name cannot be negative: $value"
    }.toList
  }

  private def validateTotalCrimes: Option[String] = {
    val calculatedTotal =
      stats.murder + stats.attemptToMurder + stats.culpableHomicide +
      stats.rape + stats.kidnappingAbduction + stats.dacoity +
      stats.preparationAssemblyForDacoity + stats.robbery + stats.burglary +
      stats.theft + stats.riots + stats.criminalBreachOfTrust + stats.cheating +
      stats.counterfeiting + stats.arson + stats.hurtGreviousHurt + stats.dowryDeaths +
      stats.assaultOnWomen + stats.insultToModesty + stats.crueltyByHusband +
      stats.importationOfGirls + stats.causingDeathByNegligence + stats.otherIpcCrimes

    if (calculatedTotal != stats.totalIpcCrimes)
      Some(s"Total IPC crimes (${stats.totalIpcCrimes}) does not match sum of individual crimes ($calculatedTotal)")
    else None
  }
}

object CrimeRecord {
  // JSON formats for ObjectId
  implicit val objectIdFormat: Format[ObjectId] = new Format[ObjectId] {
    def reads(json: JsValue): JsResult[ObjectId] = json match {
      case JsString(s) => Try(new ObjectId(s))
        .map(JsSuccess(_))
        .getOrElse(JsError("Invalid ObjectId"))
      case _ => JsError("Expected JsString")
    }

    def writes(o: ObjectId): JsValue = JsString(o.toString)
  }

  // JSON format for CrimeRecord
  implicit val format: Format[CrimeRecord] = Json.format[CrimeRecord]

  def fromDocument(doc: Document): CrimeRecord = {
    CrimeRecord(
      id = Option(doc.getObjectId("_id")),
      state = doc.getString("STATE/UT"),
      year = doc.getInteger("YEAR"),
      stats = CrimeStats.fromDocument(doc)
    )
  }

def toDocument(record: CrimeRecord): Document = {
  // Start with stats document and add state/year fields
  val statsDoc = CrimeStats.toDocument(record.stats)
  
  // Create new document with all fields
  val baseDoc = Document(
    "STATE/UT" -> record.state,
    "YEAR" -> record.year
  )
  
  // Merge stats fields into base document
  val allFields = baseDoc ++ statsDoc
  
  // Add _id if present
  record.id match {
    case Some(id) => allFields + ("_id" -> id)
    case None => allFields
  }
}

}
