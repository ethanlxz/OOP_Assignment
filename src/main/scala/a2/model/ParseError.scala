package a2.model

/** A reason for rejecting an individual CSV record. */
sealed trait ParseError:
  /** Returns the stable error label used in the rejection summary. */
  def label: String = this match
    case _: WrongColumnCount => "wrong_column_count"
    case _: MissingField => "missing_field"
    case _: BadNumber => "bad_number"
    case _: DuplicateRecord => "duplicate"

// ai-assisted: #2
/** The record has a different number of fields from the header. */
case class WrongColumnCount(record: Int, expected: Int, actual: Int) extends ParseError
/** A required column has no value after trimming. */
case class MissingField(record: Int, column: String) extends ParseError
/** A numeric field does not contain a valid finite number. */
case class BadNumber(record: Int, column: String, raw: String) extends ParseError
/** The record text exactly matches an earlier accepted record. */
case class DuplicateRecord(record: Int) extends ParseError
