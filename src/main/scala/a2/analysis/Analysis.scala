package a2.analysis

import a2.model.{Row, Tabular}

/** A question answered using accepted CSV records. */
trait Analysis[R <: Tabular]:
  /** The heading used to identify this analysis in the report. */
  def name: String
  /** Computes the result from the accepted records without printing it. */
  def run(rows: Seq[Row]): R
