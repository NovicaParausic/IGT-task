Technical Assessment: 5x3 Slot Game (Backend Developer)
=======================================================

Hello! Thank you for your interest in the Backend Developer position at our
gaming studio.

To help us better understand your approach to algorithm design, data
structures, and code quality, we have prepared a practical assignment. The goal
of this task is to develop a simplified version of a slot game core logic (Slot
Engine).

Your task is to create a code, written in Java, that allows a player to deposit
money, check their balance, and place a spin on a 5-reel slot game.


Technical Requirements
----------------------

Reels and Symbols Configuration:

The game grid is a 5x3 matrix (5 reels, 3 rows).

All 5 reels use the exact same fixed strip of 10 symbols in this specific order
(indexed 0 to 9):

    [Q, A, K, W, W, A, Q, K, K, W]

Symbol Payout Multipliers (based on consecutive winning symbols from left to
right):

    Symbol | 5-of-a-kind | 4-of-a-kind | 3-of-a-kind
    -------+-------------+-------------+------------
    A      |     10x     |      5x     |     2x
    K      |      5x     |      3x     |     1x
    Q      |      2x     |      1x     |     0.5x

Wild Logic (W): The Wild symbol substitutes any other symbol (Q, K, or A) to
form a winning combination.

RNG Generation: To simulate a spin, your code must randomly choose a stopping
position (index 0 to 9) for each of the 5 reels. This stopping position
determines which 3 consecutive symbols from the strip appear on that reel's 3
rows.
(Note: The strip wraps around to the beginning. For example, if a reel stops at
index 9, the symbols shown on that reel from top to bottom will be index 9,
index 0, and index 1 -> W, Q, A).


Wager and Payout Logic (5 Fixed Paylines):

Every spin has a fixed total wager of 5 (which means 1 currency unit is bet per
payline).

The game evaluates 5 fixed paylines from left to right (Reel 1 to Reel 5).

A payline wins if it has at least 3 consecutive identical symbols (or matching
Wilds) starting from Reel 1. Only the highest win per payline is paid out (e.g.,
if a line has 4 matching symbols, it pays out the 4-of-a-kind multiplier, NOT
the 3-of-a-kind).

Define the 5 paylines using the following matrix coordinates [row, column]
(rows 0-2, columns/reels 0-4):

    Line 1: [0,0], [0,1], [0,2], [0,3], [0,4]  (Top Horizontal Row)
    Line 2: [1,0], [1,1], [1,2], [1,3], [1,4]  (Middle Horizontal Row)
    Line 3: [2,0], [2,1], [2,2], [2,3], [2,4]  (Bottom Horizontal Row)
    Line 4: [0,0], [1,1], [2,2], [1,3], [0,4]  (V-Shape)
    Line 5: [2,0], [1,1], [0,2], [1,3], [2,4]  (Inverted V-Shape)

Calculation: Since the bet per line is exactly 1, a winning line pays out:
1 * Symbol Multiplier. If multiple paylines win on a single spin, their winnings
are accumulated.


Endpoints & Payload Examples
----------------------------

Returns the current balance of the player.

Deposits money into the player's account.
Request Body: {"amount": 100.00}

Executes a slot spin with a fixed wager of 5.
Request Body: {"betAmount": 5}
(Verify that the client always sends 5; reject other amounts or default
to 5).

Expected Response Body Example (Winning Spin):

    {
      "matrix": [
        ["A", "W", "A", "A", "A"],
        ["Q", "K", "Q", "X", "K"],
        ["K", "Q", "W", "W", "Q"]
      ],
      "winningLines": [
        {
          "lineId": 1,
          "winningSymbol": "A",
          "payout": 10
        }
      ],
      "totalWin": 10,
      "newBalance": 105.00
    }


Mandatory Test Scenarios for Unit Tests
---------------------------------------

To ensure your evaluation engine works correctly, implement unit tests that mock
the matrix outcome for the following edge cases:

Scenario A (Pure Win): Matrix Line 1 contains [K, K, K, Q, A].
Result: Line 1 wins 3-of-a-kind for symbol K, payout is 1.

Scenario B (Wild Substitution): Matrix Line 3 contains: [A, W, A, A, Q].
Result: Line 3 wins 4-of-a-kind for symbol A (the Wild substitutes for A).
Payout is 5.

Scenario C (Mixed Wilds): Matrix Line 4 (V-Shape) contains [W, W, W, W, W].
Result: Line 4 wins. (Note: Since a pure Wild line can match anything,
evaluate it as the highest paying symbol, which is A, paying out 10).
