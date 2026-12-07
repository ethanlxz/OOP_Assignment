package a2.analysis

import a2.model.{Q3Entry, Q3Result, Row}

/** Select top USD-price markets whose local-price mean exceeds the market-wide threshold. */
object Q3 extends Analysis[Q3Result]:
  private val TopPercent = 20
  private val PercentScale = 100.0
  private val DecimalPlaces = 2

  /** Heading used by the report layer. */
  override val name: String = "Q3"

  /** Rank all market averages, take the top 20%, then apply the local-price condition. */
  override def run(rows: Seq[Row]): Q3Result =
    val marketAverages = rows.groupBy(_.market).toVector.flatMap {
      case (market, marketRows) =>
        for
          usdMean <- Statistics.mean(marketRows)(_.usdPrice)
          localMean <- Statistics.mean(marketRows)(_.price)
        yield Q3Entry(market, usdMean, localMean)
    }

    // Each market contributes one average, regardless of its number of records.
    Statistics.mean(marketAverages)(_.averageLocalPrice) match
      case None => Q3Result(Vector.empty)
      case Some(threshold) =>
        val numberToTake = math.ceil(TopPercent / PercentScale * marketAverages.size).toInt

        val rankedMarkets = marketAverages.sortBy { entry =>
          val roundedUsdMean = BigDecimal.decimal(entry.averageUsdPrice)
            .setScale(DecimalPlaces, BigDecimal.RoundingMode.HALF_UP)
          (-roundedUsdMean, entry.market)
        }

        // Taking the top markets must happen BEFORE filtering on local price.
        val selected = rankedMarkets
          .take(numberToTake)
          .filter(_.averageLocalPrice > threshold)

        Q3Result(selected)
