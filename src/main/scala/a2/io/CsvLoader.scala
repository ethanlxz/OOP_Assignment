package a2.io

import a2.model.*
import java.nio.charset.CodingErrorAction
import scala.io.{Codec, Source}
import scala.util.Using

/** Reads CSV files and separates accepted records from rejected records. */
object CsvLoader:

  private val ByteOrderMark = "\uFEFF"
  private val Utf8Name = "UTF-8"

  private case class Schema(width: Int, index: Map[String, Int], required: Vector[String], numeric: Vector[String])
  private case class Accumulate(seen: Set[String], accepted: Vector[Row], rejected: Vector[ParseError])

  /** Loads records and validates required fields and numeric columns.
    *
    * @param path path to the CSV file
    * @param required column names that must contain a value
    * @param numeric column names that must contain a finite number
    * @return a file read error message in `Left`, or accepted rows and record errors in `Right`
    */
  def load(path: String, required: Vector[String], numeric: Vector[String]): Either[String, LoadResult] = readFile(path).map{text=>
    val records = CsvTokeniser.records(text.stripPrefix(ByteOrderMark)).filterNot(CsvTokeniser.isBlank)

    records.headOption match {
      case None => LoadResult(Vector.empty, Vector.empty)
      case Some(header) =>
        val index = header.fields.map(_.trim).zipWithIndex.toMap
        validateAll(records.drop(1), Schema(header.fields.size, index, required, numeric))
    }
  }

  private def readFile(path: String): Either[String, String] =
    val codec = Codec(Utf8Name).onMalformedInput(CodingErrorAction.REPLACE)
    Using(Source.fromFile(path)(codec))(_.mkString).toEither.left.map{t=>
      s"Cannot read $path: ${Option(t.getMessage).getOrElse(t.getClass.getSimpleName)}"
    }

  private def validateAll(records: Vector[RawRecord], schema: Schema): LoadResult =

    val end = records.zipWithIndex.foldLeft(Accumulate(Set.empty, Vector.empty, Vector.empty)){
      case (accumulate, (rec, i)) =>
        val recordNumber = i+1
        validate(rec, recordNumber, schema) match{
          case Left(error) => accumulate.copy(rejected = accumulate.rejected :+ error)
          case Right(_) if accumulate.seen.contains(rec.text) => accumulate.copy(rejected = accumulate.rejected :+ DuplicateRecord(recordNumber))
          case Right(row) => accumulate.copy(seen = accumulate.seen + rec.text, accepted = accumulate.accepted :+ row)
        }
    }
    LoadResult(end.accepted, end.rejected)

  private def validate(rec: RawRecord, recordNumber: Int, s: Schema): Either[ParseError, Row] =

    if (rec.fields.size != s.width){
      Left(WrongColumnCount(recordNumber, s.width, rec.fields.size))
    } else{
      val values = s.required.map{c=>
        c -> rec.fields.lift(s.index.getOrElse(c, -1)).map(_.trim).getOrElse("")
      }.toMap
      for _ <- s.required.find(c => values.getOrElse(c, "").isEmpty).map(MissingField(recordNumber, _)).toLeft(()); numbers <- parseNumbers(recordNumber, values, s.numeric)
      yield Row.from(values, numbers)
    }

  private def parseNumbers(recordNumber: Int, values: Map[String, String], numeric: Vector[String]): Either[ParseError, Map[String, Double]] =
    numeric.foldLeft[Either[ParseError, Map[String, Double]]](Right(Map.empty)){(accumulate, column)=>
      for done <- accumulate; value <- parseNumber(recordNumber, column, values.getOrElse(column, "")) yield done + (column -> value)
    }

  private def parseNumber(recordNumber: Int, column: String, raw: String): Either[ParseError, Double] = raw.trim.toDoubleOption.filter(_.isFinite).toRight(BadNumber(recordNumber, column, raw))
