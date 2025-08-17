package model

sealed trait CrimeServiceException extends Exception {
  def message: String
  override def getMessage: String = message
}

object CrimeServiceException {
  case class DatabaseConnectionError(message: String, cause: Throwable) extends CrimeServiceException
  case class QueryExecutionError(message: String, cause: Throwable) extends CrimeServiceException
  case class ValidationError(message: String) extends CrimeServiceException
  case class DocumentConversionError(message: String, cause: Throwable) extends CrimeServiceException
  case class AggregationError(message: String, cause: Throwable) extends CrimeServiceException
} 