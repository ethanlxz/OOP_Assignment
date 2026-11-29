package a2.report

import a2.model.{Cell, Count, LoadResult, Num, Tabular, Text}
import java.util.Locale

//Fixed format output for the results
object Formatter:

  private val Separator = "||"
  private val TwoDecimals = "%.2f"

  private def cell(c: Cell): String = c match {
    case Text(v) => v
    case Num(v) => TwoDecimals.formatLocal(Locale.ROOT, v)
    case Count(v) => v.toString
  }

  //Data quality section: header, read, accepted and rejected
  def dataQuality(result: LoadResult): Vector[String] = Vector(
    "===== DATA QUALITY =====",
    s"Read$Separator${result.read}",
    s"Accepted$Separator${result.accepted.size}",
    s"Rejected$Separator${result.rejected.size}"
  )

  //One line per rejection type, only for standard errors
  def rejectionSummary(result: LoadResult): Vector[String] = result.rejected.groupMapReduce(_.label)(_ => 1)(_ + _).toVector.sortBy(_._1).map((label, n) => s"$label$Separator$n")

  //Format for each question
  def section(name: String, body: Tabular): Vector[String] =
    s"===== $name =====" +: body.lines.map(_.map(cell).mkString(Separator))