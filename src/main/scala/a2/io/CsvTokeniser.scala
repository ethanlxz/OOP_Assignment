package a2.io

import scala.annotation.tailrec

/** A CSV record with its original text and decoded fields. */
case class RawRecord(text: String, fields: Vector[String])

/** Splits CSV text into records while respecting quoted fields. */
object CsvTokeniser:
  private val Quote = '"'
  private val Comma = ','
  private val CarraigeReturn = '\r'
  private val LineFeed = '\n'

  /** Tests whether the original record text is empty or contains only whitespace. */
  def isBlank(record: RawRecord): Boolean = record.text.trim.isEmpty

  /** Returns records in file order, including blank records. */
  def records(content: String): Vector[RawRecord] =
    val n = content.length

    def finish(start: Int, end: Int, last: List[Char], fields: List[String]): RawRecord = RawRecord(content.substring(start, end), (last.reverse.mkString :: fields).reverse.toVector)

    @tailrec
    def loop(i: Int, start: Int, inQuotes: Boolean, field: List[Char], fields: List[String], accumulate: Vector[RawRecord]): Vector[RawRecord] =
      if (i >= n){
        if (start < n){
          accumulate :+ finish(start, n, field, fields)
        } else{
          accumulate
        }
      } else {
        val current = content.charAt(i)
        if (inQuotes){
          if (current == Quote && i + 1 < n && content.charAt(i + 1) == Quote){
            loop(i + 2, start, true, Quote :: field, fields, accumulate)
          } else if (current == Quote){
            loop(i + 1, start, false, field, fields, accumulate)
          } else{
            loop(i + 1, start, true, current :: field, fields, accumulate)
          }
        } else if (current == Quote){
          loop(i + 1, start, true, field, fields, accumulate)
        } else if (current == Comma){
          loop(i + 1, start, false, Nil, field.reverse.mkString :: fields, accumulate)
        } else if (current == CarraigeReturn || current == LineFeed){
          val next = if (current == CarraigeReturn && i + 1 < n && content.charAt(i + 1) == LineFeed){
            i + 2
          } else{
            i + 1
          }
          loop(next, next, false, Nil, Nil, accumulate :+ finish(start, i, field, fields))
        } else{
          loop(i + 1, start, false, current :: field, fields, accumulate)
        }
      }
    loop(0, 0, false, Nil, Nil, Vector.empty)
