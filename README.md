# PRG2104 Assignment 2 — Group 12

- Dataset: 1 — Global Food Prices (WFP)
- Reference: https://www.kaggle.com/datasets/jocelyndumlao/global-food-prices
- Data source: HDX — China - Food Prices
- Contributor: WFP - World Food Programme
- License: Creative Commons Attribution for Intergovernmental Organisations (CC BY-IGO)
- Original file: wfp_food_prices_chn.csv
- Time period: 15 January 2014 to 15 October 2020
- data/dataset.csv is the full downloaded China dataset containing 1,312 records. No sampling was required.
- Dataset caveat: Updates may occur more or less frequently than the scheduled monthly frequency.
- **Group parameters** — N = 5, AGG = mean, P = 20%, Q4 twist = change
- **Q4 interpretation** — The sum of the recorded USD prices rose by 3.69% from December 2017 to January 2018 and fell by 3.12% from July to August 2018.

## Group members

- Architect — Ang Kai Jun
- Coder — Ethan Law Xian Zheng
- Documenter — Muhammad Nadim Chong

## How to run and test

Run these commands from the project root in a terminal using sbt 1.10.2 and Scala 3.3.4.

```sh
sbt clean compile test
sbt "run data/dataset.csv"
sbt "run src/test/resources/fixtures/messy.csv"
```

The full dataset output is saved in [docs/output.txt](docs/output.txt). The program reads all 1,312 records and rejects none.

In the IntelliJ sbt shell, use `test` for all suites or `testOnly a2.CsvLoaderSuite` for the CSV tests.

## CSV test files

The files are in `src/test/resources/fixtures/`.

- `messy.csv` checks quoted fields, duplicate records, missing fields, invalid numbers and incorrect column counts.
- `messy_bom.csv` and `messy_crlf.csv` check how the loader handles a UTF-8 byte order mark and Windows line endings.
- `q1_tie.csv` checks how Q1 ranks markets with equal prices, how Q2 calculates a mean and how Q3 selects the top 20% of markets.
