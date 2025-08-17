package model

import io.circe.{Decoder, Encoder, HCursor, Json}
import io.circe.generic.semiauto._
import org.mongodb.scala.bson.ObjectId

object CrimeRecordCirce {
  // Custom encoder/decoder for ObjectId
  implicit val objectIdEncoder: Encoder[ObjectId] = Encoder.encodeString.contramap[ObjectId](_.toHexString)
  implicit val objectIdDecoder: Decoder[ObjectId] = Decoder.decodeString.emap { str =>
    try {
      Right(new ObjectId(str))
    } catch {
      case e: Exception => Left(e.getMessage)
    }
  }

  implicit val crimeStatsDecoder: Decoder[CrimeStats] = deriveDecoder
  implicit val crimeStatsEncoder: Encoder[CrimeStats] = deriveEncoder

  // Custom decoder/encoder for CrimeRecord to handle Option[ObjectId]
  implicit val crimeRecordDecoder: Decoder[CrimeRecord] = Decoder.instance { c =>
    for {
      id <- c.downField("id").as[Option[ObjectId]]
      state <- c.downField("state").as[String]
      year <- c.downField("year").as[Int]
      stats <- c.downField("stats").as[CrimeStats]
    } yield CrimeRecord(id, state, year, stats)
  }
  implicit val crimeRecordEncoder: Encoder[CrimeRecord] = Encoder.instance { cr =>
    val baseFields = List(
      Some("state" -> Encoder.encodeString(cr.state)),
      Some("year" -> Encoder.encodeInt(cr.year)),
      Some("stats" -> crimeStatsEncoder(cr.stats)),
      cr.id.map(oid => "id" -> objectIdEncoder(oid))
    ).flatten
    Json.obj(baseFields: _*)
  }
} 