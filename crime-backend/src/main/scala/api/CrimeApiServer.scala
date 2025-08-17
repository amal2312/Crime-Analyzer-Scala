package api

import akka.actor.ActorSystem
import akka.http.scaladsl.Http
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.model.headers._
import akka.http.scaladsl.model.HttpMethods._
import akka.stream.Materializer
import de.heikoseeberger.akkahttpcirce.FailFastCirceSupport._
import io.circe.generic.auto._
import io.circe.{Encoder, Decoder}
import scala.concurrent.{ExecutionContextExecutor, Future}
import scala.io.StdIn
import service.CrimeService
import util.ConfigUtil
import org.mongodb.scala.Document
import model.CrimeRecordCirce._

object CrimeApiServer extends App {
  implicit val system: ActorSystem = ActorSystem("crime-api-system")
  implicit val materializer: Materializer = Materializer(system)
  implicit val executionContext: ExecutionContextExecutor = system.dispatcher

  // Helper function to convert state names to uppercase
  private def toUpperCaseState(state: String): String = state.toUpperCase
  private def toUpperCaseStates(states: Seq[String]): Seq[String] = states.map(_.toUpperCase)

  // CORS configuration
  val corsHeaders = List(
    `Access-Control-Allow-Origin`.*,
    `Access-Control-Allow-Methods`(GET, POST, PUT, DELETE, OPTIONS),
    `Access-Control-Allow-Headers`("Origin", "X-Requested-With", "Content-Type", "Accept", "Authorization"),
    `Access-Control-Allow-Credentials`(true)
  )

  // Response/request case classes
  case class HealthStatus(status: String)
  case class TopState(state: String, count: Int)
  case class CompareStatesRequest(states: Seq[String], crimeTypes: Seq[String], year: Int)
  case class CrimeRateResponse(state: String, year: Int, crimeType: String, rate: Double)
  case class YearOverYearResponse(year: Int, value: Int, previous: Option[Int], percentageChange: Option[Double])
  case class CrimeRecordResponse(state: String, year: Int, stats: Map[String, Int])
  case class ApiResponse(success: Boolean, message: String)

  case class SingleCrimeRecordResponse(
    state: String,
    year: Int,
    stats: Map[String, Int]
  )

  object SingleCrimeRecordResponse {
    implicit val encoder: Encoder[SingleCrimeRecordResponse] = io.circe.generic.semiauto.deriveEncoder[SingleCrimeRecordResponse]
    implicit val decoder: Decoder[SingleCrimeRecordResponse] = io.circe.generic.semiauto.deriveDecoder[SingleCrimeRecordResponse]
  }

  val crimeService = new CrimeService(ConfigUtil.mongoUri, ConfigUtil.dbName)

  val route = respondWithHeaders(corsHeaders) {
    path("health") {
      get {
        complete(HealthStatus("ok"))
      }
    } ~
    path("api" / "crimes" / "top-states") {
      get {
        parameters("crimeType", "year".as[Int], "n".as[Int].?) { (crimeType, year, nOpt) =>
          val n = nOpt.getOrElse(5)
          val fut: Future[Seq[TopState]] = crimeService.getTopStatesByCrime(crimeType, year, n).map { docs =>
            docs.map { doc =>
              TopState(
                state = doc.getString("STATE/UT"),
                count = doc.getInteger(crimeType)
              )
            }
          }
          onSuccess(fut) { result =>
            complete(result)
          }
        }
      }
    } ~
    path("api" / "crimes" / "compare-states") {
      post {
        entity(as[CompareStatesRequest]) { req =>
          val fut = crimeService.compareStates(toUpperCaseStates(req.states), req.crimeTypes, req.year).map { docs =>
            docs.map { doc =>
              doc.toJson() // You can define a better response structure if needed
            }
          }
          onSuccess(fut) { result =>
            complete(result)
          }
        }
      }
    } ~
    path("api" / "crimes" / "crime-rate") {
      get {
        parameters("state", "year".as[Int], "crimeType") { (state, year, crimeType) =>
          val fut = crimeService.calculateCrimeRate(toUpperCaseState(state), year, crimeType).map { rate =>
            CrimeRateResponse(toUpperCaseState(state), year, crimeType, rate)
          }
          onSuccess(fut) { result =>
            complete(result)
          }
        }
      }
    } ~
    path("api" / "crimes" / "year-over-year") {
      get {
        parameters("state", "crimeType") { (state, crimeType) =>
          val fut = crimeService.analyzeYearOverYearChange(toUpperCaseState(state), crimeType).map { seq =>
            seq.map { case (year, value, prev, pct) =>
              YearOverYearResponse(year, value, prev, pct)
            }
          }
          onSuccess(fut) { result =>
            complete(result)
          }
        }
      }
    } ~
    path("api" / "crimes" / "by-state") {
      get {
        parameters("state", "page".as[Int].?, "pageSize".as[Int].?) { (state, pageOpt, pageSizeOpt) =>
          val page = pageOpt.getOrElse(1)
          val pageSize = pageSizeOpt.getOrElse(15)
          val fut = crimeService.findByState(toUpperCaseState(state), page, pageSize).map { records =>
            records.map { rec =>
              CrimeRecordResponse(rec.state, rec.year, Map(
                "MURDER" -> rec.stats.murder,
                "RAPE" -> rec.stats.rape,
                "KIDNAPPING & ABDUCTION" -> rec.stats.kidnappingAbduction,
                "THEFT" -> rec.stats.theft
                // Add more 
              ))
            }
          }
          onSuccess(fut) { result =>
            complete(result)
          }
        }
      }
    } ~
    path("api" / "crimes" / "by-year-range") {
      get {
        parameters("startYear".as[Int], "endYear".as[Int]) { (startYear, endYear) =>
          val fut = crimeService.findByYearRange(startYear, endYear).map { records =>
            records.map { rec =>
              CrimeRecordResponse(rec.state, rec.year, Map(
                "MURDER" -> rec.stats.murder,
                "RAPE" -> rec.stats.rape,
                "KIDNAPPING & ABDUCTION" -> rec.stats.kidnappingAbduction,
                "THEFT" -> rec.stats.theft
                // Add more fields as needed
              ))
            }
          }
          onSuccess(fut) { result =>
            complete(result)
          }
        }
      }
    } ~
    pathPrefix("api" / "records") {
      concat(
        // Add
        path("add") {
          post {
            entity(as[model.CrimeRecord]) { record =>
              record.validate match {
                case Right(_) =>
                  val fut = crimeService.insertCrimeRecord(record).map { _ =>
                    ApiResponse(success = true, message = "Crime record added successfully.")
                  }.recover {
                    case e: Exception => ApiResponse(success = false, message = s"Database error: ${e.getMessage}")
                  }
                  onSuccess(fut) { resp => complete(resp) }
                case Left(errors) =>
                  complete(ApiResponse(success = false, message = errors.mkString(", ")))
              }
            }
          }
        },
        // Add new endpoint for single record fetch
        path("get") {
          get {
            parameters("state", "year".as[Int]) { (state, year) =>
              val fut = crimeService.findOneByStateAndYear(toUpperCaseState(state), year).map { recordOpt =>
                recordOpt match {
                  case Some(record) => 
                    SingleCrimeRecordResponse(
                      state = record.state,
                      year = record.year,
                      stats = Map(
                        "murder" -> record.stats.murder,
                        "rape" -> record.stats.rape,
                        "kidnappingAbduction" -> record.stats.kidnappingAbduction,
                        "theft" -> record.stats.theft
                      )
                    )
                  case None => null
                }
              }
              onSuccess(fut) { resp => complete(resp)}
            }
          }
        },

        // Update
        path("update") {
          put {
            entity(as[model.CrimeRecord]) { record =>
              record.validate match {
                case Right(_) =>
                  val fut = crimeService.updateCrimeRecord(record).map { updated =>
                    if (updated)
                      ApiResponse(success = true, message = "Crime record updated successfully.")
                    else
                      ApiResponse(success = false, message = "No record found to update.")
                  }.recover {
                    case e: Exception => ApiResponse(success = false, message = s"Database error: ${e.getMessage}")
                  }
                  onSuccess(fut) { resp => complete(resp) }
                case Left(errors) =>
                  complete(ApiResponse(success = false, message = errors.mkString(", ")))
              }
            }
          }
        },
        // Delete
        path("delete") {
          delete {
            parameters("state", "year".as[Int]) { (state, year) =>
              val fut = crimeService.deleteCrimeRecord(state.toUpperCase, year).map { deleted =>
                if (deleted)
                  ApiResponse(success = true, message = "Crime record deleted successfully.")
                else
                  ApiResponse(success = false, message = "No record found to delete.")
              }.recover {
                case e: Exception => ApiResponse(success = false, message = s"Database error: ${e.getMessage}")
              }
              onSuccess(fut) { resp => complete(resp) }
            }
          }
        }
      )
    } ~
    options {
      complete("OK")
      }
    }

  val bindingFuture = Http().newServerAt("localhost", 8080).bind(route)
  println("Akka HTTP server online at http://localhost:8080/\nPress RETURN to stop...")
  StdIn.readLine()
  bindingFuture
    .flatMap(_.unbind())
    .onComplete(_ => system.terminate())
} 