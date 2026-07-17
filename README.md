# 5×3 Slot Game — Slot Engine

A small Spring Boot service implementing the core logic of a 5-reel, 3-row slot
game. A player can deposit money, check their balance, and spin. Each spin
draws a 5×3 grid from a fixed reel strip, evaluates 5 fixed paylines (with Wild
substitution), and settles the wager against an in-memory balance.

Built for the backend technical assessment in [`ASSIGNMENT.md`](ASSIGNMENT.md).

---

## Stack

- **Java 17+** (developed and tested on Java 21)
- **Spring Boot 4.1** — Web MVC + Bean Validation
- **Maven** build
- **Lombok** (constructor injection boilerplate)
- No database — the balance is held in memory for a single player (see
  [Design notes](#design-notes)).

---

## Build & Run

```bash
# Run the unit tests
mvn test

# Start the app on http://localhost:8080
mvn spring-boot:run

# Package a runnable jar
mvn package        # produces target/slot-machine-0.0.1-SNAPSHOT.jar
```

---

## Game rules

The rules are fixed in [`GameConfig`](src/main/java/com/example/slot_machine/config/GameConfig.java).

**Grid** — 5 reels × 3 rows. All reels share one strip of 10 symbols:

```
index:  0  1  2  3  4  5  6  7  8  9
symbol: Q  A  K  W  W  A  Q  K  K  W
```

**Spin** — each reel picks a random stop index `0..9`; the 3 rows are the symbols
at `stop`, `stop+1`, `stop+2`, wrapping around the end of the strip.

**Symbols** — `A`, `K`, `Q` (paying) and `W` (Wild, substitutes for any paying
symbol).

**Paylines** — 5 fixed lines evaluated left→right from reel 1:

| Line | Shape | Coordinates `[row,reel]` |
|------|-------|--------------------------|
| 1 | Top row | `[0,0] [0,1] [0,2] [0,3] [0,4]` |
| 2 | Middle row | `[1,0] [1,1] [1,2] [1,3] [1,4]` |
| 3 | Bottom row | `[2,0] [2,1] [2,2] [2,3] [2,4]` |
| 4 | V-shape | `[0,0] [1,1] [2,2] [1,3] [0,4]` |
| 5 | Inverted V | `[2,0] [1,1] [0,2] [1,3] [2,4]` |

**Payout multipliers** (bet is 1 per line, so payout = multiplier):

| Symbol | 5-of-a-kind | 4-of-a-kind | 3-of-a-kind |
|--------|-------------|-------------|-------------|
| A | 10× | 5× | 2× |
| K | 5× | 3× | 1× |
| Q | 2× | 1× | 0.5× |

**Win logic**
- A line's paying symbol is its first non-Wild symbol (an all-Wild line counts as
  `A`, the highest payer).
- Count matches consecutively from reel 1, stopping at the first mismatch; Wilds
  substitute for the paying symbol.
- A line pays only its **highest** tier (4-of-a-kind pays 4×, not also 3×).
- Winnings from all winning lines are summed into `totalWin`.

---

## API

Base path: `/api`. All money values are JSON numbers backed by `BigDecimal`.

### `GET /api/balance`
Returns the current balance.

```json
{ "balance": 100.00 }
```

### `POST /api/deposit`
Adds funds. Amount must be positive.

```json
// request
{ "amount": 100.00 }
// response
{ "balance": 100.00 }
```

### `POST /api/spin`
Spins once. The wager is fixed at **5**; `betAmount` must equal 5.

```json
// request
{ "betAmount": 5 }
```

```json
// response (a winning spin)
{
  "matrix": [
    ["A", "W", "A", "A", "A"],
    ["Q", "K", "Q", "K", "K"],
    ["K", "Q", "W", "W", "Q"]
  ],
  "winningLines": [
    { "lineId": 1, "winningSymbol": "A", "payout": 10 }
  ],
  "totalWin": 10,
  "newBalance": 105.00
}
```

`matrix` is `[row][reel]` — three rows of five symbols.

### Errors

Handled centrally in
[`GlobalExceptionHandler`](src/main/java/com/example/slot_machine/exception/GlobalExceptionHandler.java),
returned as an `ApiError` `{ status, error, message }`.

| Situation | Status |
|-----------|--------|
| `betAmount` missing / not positive (bean validation) | `400 Bad Request` |
| `betAmount` present but ≠ 5 (`InvalidBetException`) | `400 Bad Request` |
| Deposit amount not positive | `400 Bad Request` |
| Balance below the wager (`InsufficientFundsException`) | `422 Unprocessable Entity` |

---

## Design notes

- **Money is `BigDecimal`, never `double`** — floating-point rounding is
  unacceptable for balances and payouts (e.g. the `0.5×` tier). Bet equality uses
  `compareTo`, so `5`, `5.0`, and `5.00` are all accepted as the wager.
- **Engine is pure and stateless** —
  [`SlotEngineService`](src/main/java/com/example/slot_machine/service/SlotEngineService.java)
  (`spin` + `evaluate`) has no side effects and takes the `Random` as a
  parameter, which makes payline evaluation trivially unit-testable with a
  hand-built grid.
- **Balance is in-memory and single-player** —
  [`GameServiceImpl`](src/main/java/com/example/slot_machine/service/impl/GameServiceImpl.java)
  holds one `BigDecimal`, guarded by a lock so debit-and-credit on a spin is
  atomic. This matches the assignment's scope; a real system would persist
  per-player balances in a transactional store.
- **RNG is `SecureRandom`** — wired as a bean in
  [`GameBeans`](src/main/java/com/example/slot_machine/config/GameBeans.java) and
  injected, so it can be swapped (e.g. a seeded `Random`) in tests or other
  profiles.
- **`SpinResult` deep-copies its grid** — the record defends its own
  immutability so a `Symbol[][]` reference can't be mutated after evaluation.

---

## Tests

```bash
mvn test
```

- **`SlotEngineServiceImplTest`** — payline evaluation on fixed grids, including
  the mandated scenarios: pure 3-of-a-kind, Wild substitution (4-of-a-kind), and
  an all-Wild line paying as `A`.
- **`GameServiceImplTest`** — deposit, bet validation, insufficient funds, and
  atomic debit/credit.
- **`GameControllerTest`** — `@WebMvcTest` slice over `/api/spin` covering the
  bad-bet → `400` paths and a valid spin → `200`.
