package a2.model

/** A period and its percentage change; None means the previous total was zero. */
final case class Q4Entry(period: String, percentageChange: Option[Double])

/** Changes between successive periods, in text order. */
final case class Q4Result(entries: Vector[Q4Entry]) extends Tabular:
  /** Format missing changes as n/a and leave numeric formatting to the reporter. */
  override def lines: Vector[Vector[Cell]] =
    entries.map { entry =>
      val change: Cell = entry.percentageChange match
        case Some(value) => Num(value)
        case None => Text("n/a")
      Vector(Text(entry.period), change)
    }
