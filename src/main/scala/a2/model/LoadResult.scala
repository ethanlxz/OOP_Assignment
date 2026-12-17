package a2.model

/** The accepted rows and record errors from loading a CSV file. */
case class LoadResult(accepted: Vector[Row], rejected: Vector[ParseError]):
  /** Counts the accepted and rejected data records together. */
  def read: Int = accepted.size + rejected.size
