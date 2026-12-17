# D1 Composable Query API

For D1, our program uses `Query[-A, +B]` to split Q1 to Q3 into smaller calculation steps. A query takes an input of type `A` and returns an output of type `B`. The calculations only execute when `run` is called.

The API has three operations. `map` transforms a query's output, `andThen` passes the output to another query, and `filter` returns `Some(result)` if the result passes a condition, or `None` otherwise. This filter checks the whole output. To filter individual markets, Q3 uses the collection's `filter` inside `map`.

Q1 connects market averages, ranking and top-five selection. Q2 connects commodity averages and alphabetical sorting. Q3 calculates both market averages, then ranks and selects the top 20% before applying the local-price condition. Its threshold still uses all markets. The results keep the same format as the original analyses.

The variance examples are in `QuerySuite.scala`. With `-A`, a `Query[Animal, String]` can be assigned to `Query[Dog, String]`. With `+B`, a `Query[String, Dog]` can be assigned to `Query[String, Animal]`. These assignments would not compile if the relevant type parameter were invariant.

One trade-off is that the queries make the steps easier to test separately, but add more definitions and type signatures than ordinary functions. The query tests cover composition, filtering and variance. From the project root, run the tests and all analyses with:

```sh
sbt test "run data/dataset.csv"
```
