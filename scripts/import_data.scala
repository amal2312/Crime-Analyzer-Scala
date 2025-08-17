import org.mongodb.scala._
import org.mongodb.scala.model.Filters._
import org.mongodb.scala.model.Indexes._
import org.mongodb.scala.model.Sorts._
import org.mongodb.scala.model._
import scala.io.Source
import java.io.File
import scala.util.{Try, Success, Failure}

object CrimeDataImporter {

  val logger = org.slf4j.LoggerFactory.getLogger("CrimeDataImporter")

  val mongoUri: String = sys.env.getOrElse("MONGODB_URI", 
    throw new Exception("MONGODB_URI not found in environment variables"))

  val filePath: String = "Crime_in_India.csv"

  val client: MongoClient = MongoClient(mongoUri)
  val db: MongoDatabase = client.getDatabase("crime_data")

  def createCollections(): Unit = {
    val crimes = db.getCollection("crimes")
    val states = db.getCollection("states")
    val stats = db.getCollection("yearly_stats")

    crimes.createIndex(Indexes.ascending("STATE/UT", "YEAR")).subscribe(new OperationSubscriber[String])
    states.createIndex(Indexes.ascending("STATE/UT")).subscribe(new OperationSubscriber[String])
    stats.createIndex(Indexes.ascending("YEAR")).subscribe(new OperationSubscriber[String])

    logger.info("Indexes created successfully")
  }

  def parseCsv(filePath: String): Seq[Map[String, String]] = {
    val source = Source.fromFile(filePath)
    val lines = source.getLines().toList
    val headers = lines.head.split(',').map(_.trim)
    val rows = lines.tail.map { line =>
      val cols = line.split(",", -1).map(_.trim)
      headers.zip(cols).toMap
    }
    source.close()
    rows
  }

  def importData(): Unit = {
    val rows = parseCsv(filePath)

    val crimes = db.getCollection("crimes")
    val states = db.getCollection("states")
    val stats = db.getCollection("yearly_stats")

    // Insert crimes
    val crimeDocs = rows.map(row => Document(row))
    crimes.insertMany(crimeDocs).subscribe(new OperationSubscriber[Completed])
    logger.info(s"Inserted ${crimeDocs.length} crime records")

    // Insert states
    val stateSet = rows.map(_("STATE/UT")).distinct
    val stateDocs = stateSet.map(s => Document("STATE/UT" -> s))
    states.insertMany(stateDocs).subscribe(new OperationSubscriber[Completed])
    logger.info(s"Inserted ${stateDocs.length} states")

    // Insert years
    val yearSet = rows.map(_("YEAR")).distinct
    val yearDocs = yearSet.map(y => Document("YEAR" -> y.toInt))
    stats.insertMany(yearDocs).subscribe(new OperationSubscriber[Completed])
    logger.info(s"Inserted ${yearDocs.length} years")
  }

  def main(args: Array[String]): Unit = {
    Try {
      createCollections()
      importData()
    } match {
      case Success(_) => logger.info("Data import completed successfully")
      case Failure(ex) =>
        logger.error("Data import failed", ex)
        sys.exit(1)
    }
  }
}
