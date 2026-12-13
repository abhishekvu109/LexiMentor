# wealth-service

A personal net-worth and portfolio manager. You record what you **earn**, **own** and **owe**, and the service keeps an up-to-date **wealth map**. It shows net worth, true asset allocation against a target, a liquidity ladder, upcoming FD maturities, goal progress and a net-worth trend and projection. It also answers *"where should my next rupee go?"* with rule-based recommendations.

| | |
|---|---|
| Port | `1616` |
| Base path | `/api/wealth` (gateway route `/api/wealth/**`) |
| DB | MySQL, database `wealth` (auto-created) |
| Package | `com.abhi.saarthi.wealth` |

**How it relates to cashflow-service:** cashflow logs *transactions* (each expense, each salary credit). wealth-service holds *positions* (what each holding is worth now) and the *standing* income and EMI picture used for planning. The two can stay independent. A natural next step is pulling actual monthly spend from cashflow instead of entering `monthlyExpenses` by hand.

## Quick start

1. `PUT /api/wealth/profile` with your birth year, risk appetite (`CONSERVATIVE` / `MODERATE` / `AGGRESSIVE`) and monthly expenses.
2. `POST /api/wealth/incomes/income` to add your salary and other income sources.
3. `POST /api/wealth/assets/asset` to add your savings, FDs, mutual funds, PPF/EPF/NPS, gold and so on.
4. `POST /api/wealth/liabilities/liability` to add your loans and credit cards.
5. `POST /api/wealth/goals/goal` to add goals. Earmark assets to a goal with `goalRefId`.
6. `GET /api/wealth/dashboard?username=...` returns the full wealth map.

`http/wealth-api.http` has ready-to-run requests for every endpoint.

## Endpoints

All record types follow the cashflow-service shape: list bodies, wrapped in `RestApiResponse`.

| Resource | Path | Ops |
|---|---|---|
| Assets | `/api/wealth/assets/asset` | `POST` add, `PUT` update (non-null fields only), `DELETE`, `POST /search`, `GET /{refId}`, `PATCH /valuations` (refresh NAV/balance) |
| Income sources | `/api/wealth/incomes/income` | same CRUD |
| Liabilities | `/api/wealth/liabilities/liability` | same CRUD |
| Goals | `/api/wealth/goals/goal` | same CRUD (deleting a goal un-links its assets) |
| Profile | `/api/wealth/profile` | `GET ?username=`, `PUT` (upsert) |
| Snapshots | `/api/wealth/snapshots` | `POST ?username=` capture today, `GET ?username=&from=&to=` |
| Dashboard | `/api/wealth/dashboard` | `GET ?username=&projectionYears=10`, `/recommendations`, `/surplus-plan`, `/projection?years=` |

Search body: `{"username": "...", "type": "MUTUAL_FUND", "institution": "hdfc", "goalRefId": "...", "status": "active", "sortBy": "createdAt", "sortDir": "desc"}`. `username` is required.

## What you can track

`assetType`: `SAVINGS_ACCOUNT`, `CASH`, `FIXED_DEPOSIT`, `RECURRING_DEPOSIT`, `MUTUAL_FUND` (needs `mutualFundCategory`), `STOCK`, `ETF`, `BOND`, `EPF`, `PPF`, `NPS`, `SMALL_SAVINGS_SCHEME` (NSC/KVP/SCSS/SSY), `SOVEREIGN_GOLD_BOND`, `PHYSICAL_GOLD`, `DIGITAL_GOLD`, `REAL_ESTATE`, `INSURANCE_SAVINGS_POLICY`, `CRYPTO`, `OTHER`.

**How an asset's value is resolved** (`effectiveValue`):
1. `units × unitPrice` (mutual funds, stocks, SGB)
2. otherwise `currentValue` (statement balance)
3. otherwise, for FD/RD/PPF/EPF/small savings, principal grown at `interestRate` from `startDate` (FD/RD compound quarterly by default; RD compounds each instalment separately; accrual stops at maturity)
4. otherwise `investedAmount`

**Look-through exposure.** A hybrid fund is split into its equity and debt parts. For example, a balanced-advantage fund counts as roughly 50/50 and an aggressive hybrid as 75/25. NPS defaults to 50/50, and you can set `equityPercent` to your actual mix. Liquid and overnight funds count as cash. So "allocation" reflects your real economic exposure, not just fund labels.

**Liquidity buckets:** `INSTANT`, `WITHIN_A_WEEK`, `PENALTY_TO_EXIT` (FD/RD), `LOCKED_IN` (EPF/PPF/NPS, and ELSS for its first 3 years), `ILLIQUID` (property).

## The advisor

All assumptions live in `application.yaml` under `wealth.advisor.*`.

**Target allocation.** Equity = `100 − age`, shifted by risk appetite (−15 / 0 / +15) and clamped to 20–80%. Gold is fixed at 10% and the rest goes to debt. The emergency fund and real estate sit outside the target. You can override the target in the profile (`targetEquityPercent`, `targetDebtPercent`, `targetGoldPercent`).

**Recommendation rules** are evaluated in this order and returned most-severe first. Each rule is a `RecommendationRule` component, so adding a rule only takes a new class.

| Code | Trigger |
|---|---|
| `PAY_HIGH_INTEREST_DEBT` | Loan ≥ 12% p.a., any credit card or BNPL balance |
| `BUILD_EMERGENCY_FUND` | Liquid money (savings, cash, FD/RD, liquid funds) < N × (expenses + EMIs) |
| `HIGH_EMI_BURDEN` / `NEGATIVE_CASHFLOW` | EMIs > 40% of income, or spending > income |
| `DEPLOY_IDLE_CASH` | Savings/cash well above the emergency target |
| `UNDERWEIGHT_*` / `OVERWEIGHT_*` | Equity/debt/gold drift > ±5 pts from target. If the overweight part is locked in (EPF/PPF), it advises redirecting new money rather than selling |
| `DEPOSIT_INSURANCE_LIMIT` | Savings + FDs at one bank above DICGC cover (₹5 lakh, configurable) |
| `SINGLE_STOCK_CONCENTRATION` / `ALTERNATIVE_OVER_CAP` | One stock > 10%, or crypto/other > 5% of financial assets |
| `MATURING_SOON` / `MATURED_ASSET` | FD/RD/bond maturing within 45 days, or already matured |
| `GOAL_SHORTFALL` / `GOAL_DUE` | Projected corpus < inflation-adjusted target |
| `COMPLETE_PROFILE` / `ADD_INCOME_SOURCES` | Missing inputs |

**Surplus plan** (`/dashboard/surplus-plan`). The monthly surplus is income − expenses − EMIs − existing SIPs/RD/EPF contributions. It is allocated as a waterfall:
1. Prepay high-interest debt.
2. Close the emergency-fund gap over 6 months.
3. Fund goal shortfalls (essential goals first), with instruments chosen by horizon: under 3 years debt, 3–7 years hybrid, 7+ years equity.
4. Fill the most underweight of equity, debt and gold.

Suggestions are instrument *categories* (for example, "Nifty 50 index fund"), never specific schemes.

**Goals.** The target (entered in today's money) is inflated at 6% by default. The engine projects the earmarked corpus plus its SIPs and solves for the monthly SIP that closes the gap. The assumed return depends on the horizon unless you set one.

**Projection.** Each asset class compounds at its expected return. Existing contributions continue, the surplus is invested per the target, and loans amortise with their EMI, which gets invested once the loan closes. Income is held flat and goal withdrawals are not deducted, so read the projection as "if nothing is spent".

**Snapshots.** A snapshot is recorded automatically on the 1st of every month at 06:00 IST (`wealth.snapshot.cron`) for every user with assets, and you can also record one any time with `POST /snapshots`.

> Rule-based estimates from your own data. Not investment, tax or legal advice.

## Build and run

```bash
mvn clean package            # runs the unit tests
java -jar target/wealth-service.jar --spring.profiles.active=dev
docker build -t localhost:5000/wealth-service:latest . && docker push localhost:5000/wealth-service:latest
kubectl apply -f wealth-service-k8s.yaml
```
