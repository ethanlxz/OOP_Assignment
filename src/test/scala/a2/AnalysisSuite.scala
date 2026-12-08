package a2

import a2.analysis.{Q1, Q2, Q3, Q4, Statistics}
import a2.model.{Q2Entry, Q4Entry, Row}

class AnalysisSuite extends munit.FunSuite:
  private def row(market: String, usd: Double, local: Double = 0.0,
                  commodity: String = "Rice", date: String = "2026-01"): Row =
    Row(date, market, commodity, local, usd)

  test("Q1 composition averages markets, breaks rounded ties and keeps five ranks") {
    val rows = Vector(
      row("B", 10.004), row("A", 9.0), row("A", 11.002),
      row("C", 9.0), row("D", 8.0), row("E", 7.0), row("F", 6.0)
    )
    val result = Q1.run(rows)
    // A=(9+11.002)/2=10.001 and B=10.004 both round to 10.00.
    // Name order puts A first; retaining five of six markets excludes F.
    assertEquals(result.entries.map(_.market), Vector("A", "B", "C", "D", "E"))
    // Five selected entries receive consecutive ranks from 1 through 5.
    assertEquals(result.entries.map(_.rank), Vector(1, 2, 3, 4, 5))
    assertEqualsDouble(result.entries.headOption.fold(0.0)(_.averageUsdPrice), 10.001, 0.000001)
  }

  test("Q2 averages each commodity and sorts names alphabetically") {
    val rows = Vector(
      row("A", 2.0), row("B", 8.0),
      row("A", 12.0, commodity = "Beans")
    )
    // Beans = 12 / 1 = 12; Rice = (2 + 8) / 2 = 5; Beans sorts first.
    assertEquals(Q2.run(rows).entries, Vector(Q2Entry("Beans", 12.0), Q2Entry("Rice", 5.0)))
  }

  test("Q3 rounds ties by name, rounds up the top count and filters after taking") {
    val rows = Vector(
      row("A", 10.001, 1.0), row("B", 10.004, 100.0),
      row("C", 9.0, 100.0), row("D", 8.0, 100.0),
      row("E", 7.0, 100.0), row("F", 6.0, 100.0)
    )
    // ceil(20% of 6) = 2. A and B tie at 10.00, so A comes first.
    // Threshold = (1 + 5 * 100) / 6 = 83.5; only B of those two passes.
    assertEquals(Q3.run(rows).entries.map(_.market), Vector("B"))
  }

  test("Q3 threshold gives each market equal weight") {
    val rows = Vector.fill(10)(row("A", 10.0, 100.0)) ++ Vector(
      row("B", 9.0, 60.0), row("C", 8.0), row("D", 7.0),
      row("E", 6.0), row("F", 5.0)
    )
    // Threshold = (100 + 60 + 0 + 0 + 0 + 0) / 6 = 26.666... .
    // Top count = ceil(1.2) = 2; A and B both exceed the threshold.
    assertEquals(Q3.run(rows).entries.map(_.market), Vector("A", "B"))
  }

  test("Q4 sums dates and compares them in text order, including zero totals") {
    val rows = Vector(
      row("A", 9.0, date = "c"), row("A", 0.0, date = "a"),
      row("A", 2.0, date = "b"), row("B", 4.0, date = "b"),
      row("A", 0.0, date = "d")
    )
    // Totals: a=0, b=2+4=6, c=9, d=0. b=n/a; c=(9-6)/6*100=50;
    // d=(0-9)/9*100=-100. There is no change line for the first period.
    assertEquals(Q4.run(rows).entries, Vector(
      Q4Entry("b", None), Q4Entry("c", Some(50.0)), Q4Entry("d", Some(-100.0))
    ))
  }

  test("empty inputs and a single period produce no comparison rows") {
    // No groups means zero result rows; one period has zero preceding pairs.
    assertEquals(Q1.run(Vector.empty).entries.size, 0)
    assertEquals(Q2.run(Vector.empty).entries.size, 0)
    assertEquals(Q3.run(Vector.empty).entries.size, 0)
    assertEquals(Q4.run(Vector.empty).entries.size, 0)
    assertEquals(Q4.run(Vector(row("A", 2.0))).entries.size, 0)
    assertEquals(Statistics.mean(Vector.empty[Row])(_.usdPrice), None)
  }
