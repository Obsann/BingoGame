/*
 * BingoCaller.java — Draws Bingo numbers 1-75 in random order.
 */
package bingogame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Simulates a Bingo caller by shuffling numbers 1–75 and
 * drawing them one at a time with no repeats.
 *
 * @author hp
 */
public class BingoCaller {

    private final List<Integer> drawPool;
    private final List<Integer> calledNumbers;
    private int currentIndex;

    /**
     * Creates a new caller with a freshly shuffled pool of 1–75.
     */
    public BingoCaller() {
        drawPool = new ArrayList<>();
        for (int i = 1; i <= 75; i++) {
            drawPool.add(i);
        }
        Collections.shuffle(drawPool);
        calledNumbers = new ArrayList<>();
        currentIndex = 0;
    }

    /**
     * Draws and returns the next number.
     *
     * @return the called number
     * @throws IllegalStateException if all 75 numbers have been called
     */
    public int callNext() {
        if (!hasMore()) {
            throw new IllegalStateException("All 75 numbers have been called!");
        }
        int number = drawPool.get(currentIndex++);
        calledNumbers.add(number);
        return number;
    }

    /**
     * Checks if there are still numbers left to call.
     *
     * @return true if more numbers remain
     */
    public boolean hasMore() {
        return currentIndex < drawPool.size();
    }

    /**
     * Returns a copy of all numbers called so far, in order.
     *
     * @return list of called numbers
     */
    public List<Integer> getCalledNumbers() {
        return new ArrayList<>(calledNumbers);
    }

    /**
     * Returns the total count of numbers called so far.
     *
     * @return call count
     */
    public int getCallCount() {
        return calledNumbers.size();
    }

    /**
     * Returns a formatted string of the most recently called numbers
     * (up to the specified count), with Bingo letter prefixes.
     *
     * @param maxRecent maximum number of recent calls to include
     * @return formatted string like "B-7, I-22, N-31"
     */
    public String getRecentCallsString(int maxRecent) {
        StringBuilder sb = new StringBuilder();
        int start = Math.max(0, calledNumbers.size() - maxRecent);
        for (int i = calledNumbers.size() - 1; i >= start; i--) {
            int num = calledNumbers.get(i);
            if (sb.length() > 0) sb.append(", ");
            sb.append(BingoCard.getLetterForNumber(num)).append("-").append(num);
        }
        return sb.toString();
    }
}
