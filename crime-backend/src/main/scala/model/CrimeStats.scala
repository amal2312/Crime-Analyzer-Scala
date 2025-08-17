package model

import play.api.libs.json._
import play.api.libs.functional.syntax._

case class CrimeStats(
  murder: Int,
  attemptToMurder: Int,
  culpableHomicide: Int,
  rape: Int,
  custodialRape: Int,
  otherRape: Int,
  kidnappingAbduction: Int,
  kidnappingAbductionOfWomenGirls: Int,
  kidnappingAbductionOfOthers: Int,
  dacoity: Int,
  preparationAssemblyForDacoity: Int,
  robbery: Int,
  burglary: Int,
  theft: Int,
  autoTheft: Int,
  otherTheft: Int,
  riots: Int,
  criminalBreachOfTrust: Int,
  cheating: Int,
  counterfeiting: Int,
  arson: Int,
  hurtGreviousHurt: Int,
  dowryDeaths: Int,
  assaultOnWomen: Int,
  insultToModesty: Int,
  crueltyByHusband: Int,
  importationOfGirls: Int,
  causingDeathByNegligence: Int,
  otherIpcCrimes: Int,
  totalIpcCrimes: Int
)

object CrimeStats {
  // Split the format into multiple parts due to 22-field limit
  private val format1 = (
    (__ \ "murder").format[Int] and
    (__ \ "attemptToMurder").format[Int] and
    (__ \ "culpableHomicide").format[Int] and
    (__ \ "rape").format[Int] and
    (__ \ "custodialRape").format[Int] and
    (__ \ "otherRape").format[Int] and
    (__ \ "kidnappingAbduction").format[Int] and
    (__ \ "kidnappingAbductionOfWomenGirls").format[Int] and
    (__ \ "kidnappingAbductionOfOthers").format[Int] and
    (__ \ "dacoity").format[Int] and
    (__ \ "preparationAssemblyForDacoity").format[Int] and
    (__ \ "robbery").format[Int] and
    (__ \ "burglary").format[Int] and
    (__ \ "theft").format[Int] and
    (__ \ "autoTheft").format[Int]
  ).tupled

  private val format2 = (
    (__ \ "otherTheft").format[Int] and
    (__ \ "riots").format[Int] and
    (__ \ "criminalBreachOfTrust").format[Int] and
    (__ \ "cheating").format[Int] and
    (__ \ "counterfeiting").format[Int] and
    (__ \ "arson").format[Int] and
    (__ \ "hurtGreviousHurt").format[Int] and
    (__ \ "dowryDeaths").format[Int] and
    (__ \ "assaultOnWomen").format[Int] and
    (__ \ "insultToModesty").format[Int] and
    (__ \ "crueltyByHusband").format[Int] and
    (__ \ "importationOfGirls").format[Int] and
    (__ \ "causingDeathByNegligence").format[Int] and
    (__ \ "otherIpcCrimes").format[Int] and
    (__ \ "totalIpcCrimes").format[Int]
  ).tupled

  implicit val format: Format[CrimeStats] = new Format[CrimeStats] {
    def reads(json: JsValue): JsResult[CrimeStats] = {
      for {
        part1 <- format1.reads(json)
        part2 <- format2.reads(json)
      } yield {
        CrimeStats(
          murder = part1._1,
          attemptToMurder = part1._2,
          culpableHomicide = part1._3,
          rape = part1._4,
          custodialRape = part1._5,
          otherRape = part1._6,
          kidnappingAbduction = part1._7,
          kidnappingAbductionOfWomenGirls = part1._8,
          kidnappingAbductionOfOthers = part1._9,
          dacoity = part1._10,
          preparationAssemblyForDacoity = part1._11,
          robbery = part1._12,
          burglary = part1._13,
          theft = part1._14,
          autoTheft = part1._15,
          otherTheft = part2._1,
          riots = part2._2,
          criminalBreachOfTrust = part2._3,
          cheating = part2._4,
          counterfeiting = part2._5,
          arson = part2._6,
          hurtGreviousHurt = part2._7,
          dowryDeaths = part2._8,
          assaultOnWomen = part2._9,
          insultToModesty = part2._10,
          crueltyByHusband = part2._11,
          importationOfGirls = part2._12,
          causingDeathByNegligence = part2._13,
          otherIpcCrimes = part2._14,
          totalIpcCrimes = part2._15
        )
      }
    }

    def writes(stats: CrimeStats): JsValue = {
      Json.obj(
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
    }
  }

  def fromDocument(doc: org.mongodb.scala.Document): CrimeStats = {
    CrimeStats(
      murder = doc.getInteger("MURDER"),
      attemptToMurder = doc.getInteger("ATTEMPT TO MURDER"),
      culpableHomicide = doc.getInteger("CULPABLE HOMICIDE NOT AMOUNTING TO MURDER"),
      rape = doc.getInteger("RAPE"),
      custodialRape = doc.getInteger("CUSTODIAL RAPE"),
      otherRape = doc.getInteger("OTHER RAPE"),
      kidnappingAbduction = doc.getInteger("KIDNAPPING & ABDUCTION"),
      kidnappingAbductionOfWomenGirls = doc.getInteger("KIDNAPPING AND ABDUCTION OF WOMEN AND GIRLS"),
      kidnappingAbductionOfOthers = doc.getInteger("KIDNAPPING AND ABDUCTION OF OTHERS"),
      dacoity = doc.getInteger("DACOITY"),
      preparationAssemblyForDacoity = doc.getInteger("PREPARATION AND ASSEMBLY FOR DACOITY"),
      robbery = doc.getInteger("ROBBERY"),
      burglary = doc.getInteger("BURGLARY"),
      theft = doc.getInteger("THEFT"),
      autoTheft = doc.getInteger("AUTO THEFT"),
      otherTheft = doc.getInteger("OTHER THEFT"),
      riots = doc.getInteger("RIOTS"),
      criminalBreachOfTrust = doc.getInteger("CRIMINAL BREACH OF TRUST"),
      cheating = doc.getInteger("CHEATING"),
      counterfeiting = doc.getInteger("COUNTERFIETING"),
      arson = doc.getInteger("ARSON"),
      hurtGreviousHurt = doc.getInteger("HURT/GREVIOUS HURT"),
      dowryDeaths = doc.getInteger("DOWRY DEATHS"),
      assaultOnWomen = doc.getInteger("ASSAULT ON WOMEN WITH INTENT TO OUTRAGE HER MODESTY"),
      insultToModesty = doc.getInteger("INSULT TO MODESTY OF WOMEN"),
      crueltyByHusband = doc.getInteger("CRUELTY BY HUSBAND OR HIS RELATIVES"),
      importationOfGirls = doc.getInteger("IMPORTATION OF GIRLS FROM FOREIGN COUNTRIES"),
      causingDeathByNegligence = doc.getInteger("CAUSING DEATH BY NEGLIGENCE"),
      otherIpcCrimes = doc.getInteger("OTHER IPC CRIMES"),
      totalIpcCrimes = doc.getInteger("TOTAL IPC CRIMES")
    )
  }

  def toDocument(stats: CrimeStats): org.mongodb.scala.Document = {
    org.mongodb.scala.Document(
      "MURDER" -> stats.murder,
      "ATTEMPT TO MURDER" -> stats.attemptToMurder,
      "CULPABLE HOMICIDE NOT AMOUNTING TO MURDER" -> stats.culpableHomicide,
      "RAPE" -> stats.rape,
      "CUSTODIAL RAPE" -> stats.custodialRape,
      "OTHER RAPE" -> stats.otherRape,
      "KIDNAPPING & ABDUCTION" -> stats.kidnappingAbduction,
      "KIDNAPPING AND ABDUCTION OF WOMEN AND GIRLS" -> stats.kidnappingAbductionOfWomenGirls,
      "KIDNAPPING AND ABDUCTION OF OTHERS" -> stats.kidnappingAbductionOfOthers,
      "DACOITY" -> stats.dacoity,
      "PREPARATION AND ASSEMBLY FOR DACOITY" -> stats.preparationAssemblyForDacoity,
      "ROBBERY" -> stats.robbery,
      "BURGLARY" -> stats.burglary,
      "THEFT" -> stats.theft,
      "AUTO THEFT" -> stats.autoTheft,
      "OTHER THEFT" -> stats.otherTheft,
      "RIOTS" -> stats.riots,
      "CRIMINAL BREACH OF TRUST" -> stats.criminalBreachOfTrust,
      "CHEATING" -> stats.cheating,
      "COUNTERFIETING" -> stats.counterfeiting,
      "ARSON" -> stats.arson,
      "HURT/GREVIOUS HURT" -> stats.hurtGreviousHurt,
      "DOWRY DEATHS" -> stats.dowryDeaths,
      "ASSAULT ON WOMEN WITH INTENT TO OUTRAGE HER MODESTY" -> stats.assaultOnWomen,
      "INSULT TO MODESTY OF WOMEN" -> stats.insultToModesty,
      "CRUELTY BY HUSBAND OR HIS RELATIVES" -> stats.crueltyByHusband,
      "IMPORTATION OF GIRLS FROM FOREIGN COUNTRIES" -> stats.importationOfGirls,
      "CAUSING DEATH BY NEGLIGENCE" -> stats.causingDeathByNegligence,
      "OTHER IPC CRIMES" -> stats.otherIpcCrimes,
      "TOTAL IPC CRIMES" -> stats.totalIpcCrimes
    )
  }
} 