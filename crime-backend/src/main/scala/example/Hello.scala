package example

import org.mongodb.scala._
import org.mongodb.scala.model.Filters._
import scala.concurrent.Await
import scala.concurrent.duration._

object Hello extends App {
  // Replace with your actual MongoDB Atlas URI
  val mongoUri = "mongodb+srv://crime_admin:nQwA44z33scQ2Hoi@crime-data-analytics.61lpb5z.mongodb.net/?retryWrites=true&w=majority&appName=crime-data-analytics"
  val client: MongoClient = MongoClient(mongoUri)
  val database: MongoDatabase = client.getDatabase("crime_data")
  val crimesCollection: MongoCollection[Document] = database.getCollection("crimes")

  // Count documents in the crimes collection
  val countObservable = crimesCollection.countDocuments()
  val count = Await.result(countObservable.toFuture(), 10.seconds)
  println(s"Number of documents in 'crimes' collection: $count")

  client.close()
}
