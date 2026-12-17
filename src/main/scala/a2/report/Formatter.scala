package a2.report

import a2.model.{Cell, Count, LoadResult, Num, Tabular, Text}
import java.util.Locale

/** Converts load counts and analysis results into the assignment report format. */
object Formatter:

  private val Separator = "|"
  private val TwoDecimals = "%.2f"

  private def cell(c: Cell): String = c match {
    case Text(v) => v
    case Num(v) => TwoDecimals.formatLocal(Locale.ROOT, v)
    case Count(v) => v.toString
  }

  /** Formats the data quality heading and the read, accepted and rejected counts. */
  def dataQuality(result: LoadResult): Vector[String] = Vector(
    "== DATA QUALITY ==",
    s"read$Separator${result.read}",
    s"accepted$Separator${result.accepted.size}",
    s"rejected$Separator${result.rejected.size}"
  )

  /** Counts errors by label for display on standard error. */
  def rejectionSummary(result: LoadResult): Vector[String] = result.rejected.groupMapReduce(_.label)(_ => 1)(_ + _).toVector.sortBy(_._1).map((label, n) => s"$label$Separator$n")

  /** Formats a question heading and its result rows. */
  def section(name: String, body: Tabular): Vector[String] =
    s"== $name ==" +: body.lines.map(_.map(cell).mkString(Separator))
