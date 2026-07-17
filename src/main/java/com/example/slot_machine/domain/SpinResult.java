package com.example.slot_machine.domain;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public record SpinResult(
        // Raw array component: the generated equals/hashCode/toString use array
        // identity, not contents. That is fine here — the grid is only serialized
        // (Jackson) and read, never compared or printed for equality. To keep the
        // record genuinely immutable we deep-copy on the way in (compact
        // constructor) and on the way out (accessor), so no caller can mutate the
        // stored grid.
        Symbol[][] matrix,
        List <LineWin> winningLines,
        BigDecimal totalWin
) {
    public SpinResult {
        matrix = deepCopy(matrix);
    }

    @Override
    public Symbol[][] matrix() {
        return deepCopy(matrix);
    }

    private static Symbol[][] deepCopy(Symbol[][] grid) {
        if (grid == null) {
            return null;
        }
        Symbol[][] copy = new Symbol[grid.length][];
        for (int row = 0; row < grid.length; row++) {
            copy[row] = Arrays.copyOf(grid[row], grid[row].length);
        }
        return copy;
    }
}
