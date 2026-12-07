package a2

import a2.analysis.{Analysis, Q1, Q2, Q3, Q4}
import a2.io.CsvLoader
import a2.model.{Columns, Tabular}
import a2.report.Formatter

private val DefaultPath = "data/dataset.csv"
private val analyses: List[Analysis[? <: Tabular]] = List(Q1, Q2, Q3, Q4) //every analysis to run in output order. Adding a question adds one entry

/** Entry point: `sbt "run <file>"`; with no argument reads data/dataset.csv.
  * Print ONLY the five sections to standard output. Logging goes to standard error */
@main def analyse(args: String*): Unit =
  val path = args.headOption.getOrElse(DefaultPath)
  Console.err.println(s"Reading $path")
  CsvLoader.load(path, Columns.Required, Columns.Numeric) match{
    case Left(message) => 
      Console.err.println(message)
      sys.exit(1)
    case Right(result) =>
      Formatter.dataQuality(result).foreach(println)
      Formatter.rejectionSummary(result).foreach(Console.err.println)
      analyses.flatMap(a => Formatter.section(a.name, a.run(result.accepted))).foreach(println)
  }
