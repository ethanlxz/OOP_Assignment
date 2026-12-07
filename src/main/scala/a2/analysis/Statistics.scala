package a2.analysis

/** Small calculations shared by the analyses. */
object Statistics:
  /** Average a selected numeric value; an empty collection has no mean. */
  def mean[A](items: Seq[A])(value: A => Double): Option[Double] =
    if items.isEmpty then None
    else Some(items.iterator.map(value).sum / items.size.toDouble)
