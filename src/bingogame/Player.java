/*
 * Player.java — Represents a Bingo player (human or CPU).
 */
package bingogame;

/**
 * Wraps a BingoCard with player identity, type (human/CPU),
 * and a score counter for multi-round play.
 *
 * @author hp
 */
public class Player {

    private final String name;
    private final boolean isHuman;
    private BingoCard card;
    private int score;

    /**
     * Creates a new player with a fresh Bingo card.
     *
     * @param name    the player's display name
     * @param isHuman true for a human player, false for CPU
     */
    public Player(String name, boolean isHuman) {
        this.name = name;
        this.isHuman = isHuman;
        this.score = 0;
        this.card = new BingoCard();
    }

    /** Returns the player's display name. */
    public String getName() {
        return name;
    }

    /** Returns the player's current Bingo card. */
    public BingoCard getCard() {
        return card;
    }

    /** Returns true if this is a human player. */
    public boolean isHuman() {
        return isHuman;
    }

    /** Returns the number of rounds this player has won. */
    public int getScore() {
        return score;
    }

    /** Increments the player's win count by 1. */
    public void addWin() {
        score++;
    }

    /**
     * Generates a new Bingo card for the next round,
     * replacing the current card.
     */
    public void newCard() {
        this.card = new BingoCard();
    }

    /**
     * Sets a custom Bingo card.
     */
    public void setCard(BingoCard card) {
        this.card = card;
    }
}
