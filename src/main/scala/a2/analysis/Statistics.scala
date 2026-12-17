package a2.analysis

/** Small calculations shared by the analyses. */
object Statistics:
  private val RankingDecimalPlaces = 2

  /** Average a selected numeric value; an empty collection has no mean. */
  def mean[A](items: Seq[A])(value: A => Double): Option[Double] =
    if items.isEmpty then None
    else Some(items.iterator.map(value).sum / items.size.toDouble)

  /** Sorts by descending score rounded to two decimal places, then by ascending name.
    * The items retain their original scores.
    */
  def rankByScore[A](items: Vector[A])(score: A => Double, name: A => String): Vector[A] =
    items.sortBy { item =>
      val roundedScore = BigDecimal.decimal(score(item))
        .setScale(RankingDecimalPlaces, BigDecimal.RoundingMode.HALF_UP)
      (-roundedScore, name(item))
    }
