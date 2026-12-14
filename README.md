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
- Roles: Architect — Ang Kai Jun ; Coder Ethan Law Xian Zheng ; Documenter — Muhammad Nadim Chong
- Group Parameters: N = 5 , AGG = Mean, P = 20, Q4 twist = change
- Q4 interpretation (one sentence): The total food prices increased by 3.69% in January 2018 but decreased by 3.12% in August 2018 compared to their previous months.

## How to run
sbt "run data/dataset.csv"
