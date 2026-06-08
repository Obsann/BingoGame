/*
 * BingoCard.java — Represents a standard 5x5 Bingo card.
 * Columns: B(1-15), I(16-30), N(31-45), G(46-60), O(61-75)
 * Center cell is a FREE space (pre-marked).
 */
package bingogame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * A standard 5x5 Bingo card with column-ranged number generation,
 * number marking, win condition checking, and formatted display.
 *
 * @author hp
 */
public class BingoCard {

    public static final int SIZE = 5;
    public static final String[] LETTERS = {"B", "I", "N", "G", "O"};
    public static final int[][] COLUMN_RANGES = {
        {1, 15}, {16, 30}, {31, 45}, {46, 60}, {61, 75}
    };

    private final int[][] numbers;
    private final boolean[][] marked;

    /**
     * Creates a new Bingo card with randomly generated numbers
     * and the center FREE space pre-marked.
     */
    public BingoCard() {
        numbers = new int[SIZE][SIZE];
        marked = new boolean[SIZE][SIZE];
        generateCard();
    }

    /**
     * Creates a new Bingo card with user-specified numbers
     * and the center FREE space pre-marked.
     *
     * @param customNumbers 5x5 array containing the custom numbers (center cell is ignored)
     */
    public BingoCard(int[][] customNumbers) {
        this.numbers = new int[SIZE][SIZE];
        this.marked = new boolean[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (r == 2 && c == 2) {
                    this.numbers[r][c] = 0;
                } else {
                    this.numbers[r][c] = customNumbers[r][c];
                }
            }
        }
        marked[2][2] = true;
    }

    /**
     * Resets all markings on the card, keeping only the center FREE space marked.
     */
    public void resetMarks() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                marked[r][c] = (r == 2 && c == 2);
            }
        }
    }

    /**
     * Returns the number at the specified position.
     */
    public int getNumber(int row, int col) {
        return numbers[row][col];
    }

    /**
     * Returns whether the cell at the specified position is marked.
     */
    public boolean isMarked(int row, int col) {
        return marked[row][col];
    }

    /**
     * Returns the 2D array of numbers.
     */
    public int[][] getNumbers() {
        return numbers;
    }

    /**
     * Fills each column with 5 random unique numbers from its valid range.
     * Sets the center cell (row 2, col 2) as the FREE space.
     */
    private void generateCard() {
        Random random = new Random();
        for (int col = 0; col < SIZE; col++) {
            List<Integer> pool = new ArrayList<>();
            for (int num = COLUMN_RANGES[col][0]; num <= COLUMN_RANGES[col][1]; num++) {
                pool.add(num);
            }
            Collections.shuffle(pool, random);
            for (int row = 0; row < SIZE; row++) {
                numbers[row][col] = pool.get(row);
            }
        }
        // Free space in the center
        numbers[2][2] = 0;
        marked[2][2] = true;
    }

    /**
     * Checks if the given number exists anywhere on this card.
     *
     * @param number the number to search for
     * @return true if found on the card
     */
    public boolean hasNumber(int number) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (numbers[row][col] == number) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Marks the given number on the card if it exists and is not already marked.
     *
     * @param number the number to mark
     * @return true if the number was found and newly marked
     */
    public boolean markNumber(int number) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (numbers[row][col] == number && !marked[row][col]) {
                    marked[row][col] = true;
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks if any traditional win pattern is complete:
     * any full row, full column, or full diagonal.
     *
     * @return true if a winning pattern is found
     */
    public boolean checkWin() {
        // Check all rows
        for (int row = 0; row < SIZE; row++) {
            if (isLineComplete(row, 0, 0, 1)) return true;
        }
        // Check all columns
        for (int col = 0; col < SIZE; col++) {
            if (isLineComplete(0, col, 1, 0)) return true;
        }
        // Check both diagonals
        if (isLineComplete(0, 0, 1, 1)) return true;
        if (isLineComplete(0, SIZE - 1, 1, -1)) return true;
        return false;
    }

    /**
     * Checks if a line of 5 cells (defined by a start position and direction)
     * is fully marked.
     */
    private boolean isLineComplete(int startRow, int startCol, int dRow, int dCol) {
        for (int i = 0; i < SIZE; i++) {
            if (!marked[startRow + i * dRow][startCol + i * dCol]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the Bingo column letter for a given number.
     *
     * @param number a number between 1 and 75
     * @return "B", "I", "N", "G", or "O"
     */
    public static String getLetterForNumber(int number) {
        if (number >= 1 && number <= 15) return "B";
        if (number >= 16 && number <= 30) return "I";
        if (number >= 31 && number <= 45) return "N";
        if (number >= 46 && number <= 60) return "G";
        if (number >= 61 && number <= 75) return "O";
        return "?";
    }

    /**
     * Returns the count of currently marked cells on this card.
     *
     * @return number of marked cells
     */
    public int getMarkedCount() {
        int count = 0;
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (marked[row][col]) count++;
            }
        }
        return count;
    }

    /**
     * Renders the card as a formatted ASCII table string.
     *
     * @param useColors if true, includes ANSI color codes
     * @return the formatted card string
     */
    public String toFormattedString(boolean useColors) {
        String RST = useColors ? "\u001B[0m"  : "";
        String BLD = useColors ? "\u001B[1m"  : "";
        String YLW = useColors ? "\u001B[33m" : "";
        String GRN = useColors ? "\u001B[32m" : "";
        String CYN = useColors ? "\u001B[36m" : "";
        String MGT = useColors ? "\u001B[35m" : "";

        StringBuilder sb = new StringBuilder();

        // Column header
        sb.append("  ").append(BLD).append(YLW);
        sb.append("  B    I    N    G    O");
        sb.append(RST).append("\n");

        // Top border
        sb.append("  ").append(CYN).append("+----+----+----+----+----+").append(RST).append("\n");

        for (int row = 0; row < SIZE; row++) {
            sb.append("  ").append(CYN).append("|").append(RST);
            for (int col = 0; col < SIZE; col++) {
                if (row == 2 && col == 2) {
                    // FREE space — always highlighted
                    sb.append(MGT).append(BLD).append("FREE").append(RST);
                } else if (marked[row][col]) {
                    // Marked number — green with brackets
                    sb.append(GRN).append(BLD);
                    sb.append(String.format("[%2d]", numbers[row][col]));
                    sb.append(RST);
                } else {
                    // Unmarked number
                    sb.append(String.format(" %2d ", numbers[row][col]));
                }
                sb.append(CYN).append("|").append(RST);
            }
            sb.append("\n");

            // Row separator
            sb.append("  ").append(CYN).append("+----+----+----+----+----+").append(RST).append("\n");
        }

        return sb.toString();
    }

    @Override
    public String toString() {
        return toFormattedString(true);
    }
}
