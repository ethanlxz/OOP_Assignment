package a2.analysis

import a2.model.{Q1Entry, Q1Result, Row}

/** Find Group 12's five markets with the highest mean USD price. */
object Q1 extends Analysis[Q1Result]:
  private val TopN = 5
  private val DecimalPlaces = 2

  /** Heading used by the report layer. */
  override val name: String = "Q1"

  /** Aggregate accepted rows by market and rank means, breaking rounded ties by name. */
  override def run(rows: Seq[Row]): Q1Result =
    // Store only a sum and count for each market, rather than groups of rows.
    val totals = rows.groupMapReduce(_.market)(row => (row.usdPrice, 1L)) {
      case ((leftSum, leftCount), (rightSum, rightCount)) =>
        (leftSum + rightSum, leftCount + rightCount)
    }

    val averages = totals.iterator.map { case (market, (sum, count)) =>
      (market, sum / count.toDouble)
    }.toVector

    val ranked = averages
      .sortBy { case (market, average) =>
        val rounded = BigDecimal.decimal(average)
          .setScale(DecimalPlaces, BigDecimal.RoundingMode.HALF_UP)
        (-rounded, market)
      }
      .take(TopN)
      .zipWithIndex
      .map { case ((market, average), index) =>
        Q1Entry(index + 1, market, average)
      }

    Q1Result(ranked)
