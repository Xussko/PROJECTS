
/*
 * File: Yahtzee.java
 * ------------------
 * This program will eventually play the Yahtzee game.
 */

/*
 * File: Yahtzee.java
 * ------------------
 * This program will eventually play the Yahtzee game.
 */

import acm.io.*;
import acm.program.*;
import acm.util.*;

public class Yahtzee extends GraphicsProgram implements YahtzeeConstants {
	private static final int UPPER_SECTION_BONUS_THRESHOLD = 63;
	private static final int UPPER_SECTION_BONUS_POINTS = 35;
	private static final int FULL_HOUSE_SCORE = 25;
	private static final int SMALL_STRAIGHT_SCORE = 30;
	private static final int LARGE_STRAIGHT_SCORE = 40;
	private static final int YAHTZEE_SCORE = 50;

	public static void main(String[] args) {
		new Yahtzee().start(args);
	}

	public void run() {
		setupGame();
		playGame();
		displayWinner();
	}

	// Post-condition: Initializes the game by setting up players, their names,
	// and the game display.
	private void setupGame() {
		IODialog dialog = getDialog();
		nPlayers = dialog.readInt("Enter number of players:");
		playerNames = new String[nPlayers];
		for (int i = 0; i < nPlayers; i++) {
			playerNames[i] = dialog.readLine("Enter name for player " + (i + 1) + ":");
		}

		scorecard = new int[nPlayers][N_CATEGORIES];
		categoriesUsed = new boolean[nPlayers][N_CATEGORIES];
		display = new YahtzeeDisplay(getGCanvas(), playerNames);
	}

	// Post-condition: Enures all rounds and turns are completed.
	private void playGame() {
		for (int round = 0; round < N_SCORING_CATEGORIES; round++) {
			for (int player = 0; player < nPlayers; player++) {
				takeTurn(player);
			}
		}
	}

	// Post-condition: Handles a single player's turn, updating their scorecard
	// based on their dice roll and category selection.
	private void takeTurn(int player) {
		display.printMessage(playerNames[player] + "'s turn! Click 'Roll Dice'");
		display.waitForPlayerToClickRoll(player + 1);
		rollDice();
		display.displayDice(dice);

		for (int i = 0; i < 2; i++) {
			display.printMessage("Select dice to reroll and click 'Roll Again'");
			display.waitForPlayerToSelectDice();
			rerollSelectedDice();
			display.displayDice(dice);
		}

		display.printMessage("Select a category for this roll");
		int category;
		while (true) {
			category = display.waitForPlayerToSelectCategory();
			if (!categoriesUsed[player][category - 1]) {
				break;
			}
			display.printMessage("Category already used. Select another.");
		}

		int score = calculateScore(category);
		scorecard[player][category - 1] = score;
		categoriesUsed[player][category - 1] = true;
		display.updateScorecard(category, player + 1, score);
	}

	// Post-condition: Randomizes the values of all dice.
	private void rollDice() {
		for (int i = 0; i < N_DICE; i++) {
			dice[i] = rgen.nextInt(1, 6);
		}
	}

	// Post-condition: Updates selected dice with new random values.
	private void rerollSelectedDice() {
		for (int i = 0; i < N_DICE; i++) {
			if (display.isDieSelected(i)) {
				dice[i] = rgen.nextInt(1, 6);
			}
		}
	}

	// Post-condition: Returns the calculated score for the selected category
	// based on current dice values.
	private int calculateScore(int category) {
		if (category == ONES || category == TWOS || category == THREES || category == FOURS || category == FIVES
				|| category == SIXES) {
			return calculateUpperCategoryScore(category);
		} else if (category == THREE_OF_A_KIND) {
			if (hasNOfAKind(3)) {
				return sumDice();
			} else {
				return 0;
			}
		} else if (category == FOUR_OF_A_KIND) {
			if (hasNOfAKind(4)) {
				return sumDice();
			} else {
				return 0;
			}
		} else if (category == FULL_HOUSE) {
			if (isFullHouse()) {
				return FULL_HOUSE_SCORE;
			} else {
				return 0;
			}
		} else if (category == SMALL_STRAIGHT) {
			if (hasStraight(4)) {
				return SMALL_STRAIGHT_SCORE;
			} else {
				return 0;
			}
		} else if (category == LARGE_STRAIGHT) {
			if (hasStraight(5)) {
				return LARGE_STRAIGHT_SCORE;
			} else {
				return 0;
			}
		} else if (category == YAHTZEE) {
			if (hasNOfAKind(5)) {
				return YAHTZEE_SCORE;
			} else {
				return 0;
			}
		} else if (category == CHANCE) {
			return sumDice();
		} else {
			return 0;
		}
	}

	// Post-condition: Returns the score for upper section categories by summing
	// matching dice values.
	private int calculateUpperCategoryScore(int category) {
	    int score = 0;
	    for (int i = 0; i < dice.length; i++) {
	        if (dice[i] == category) {
	            score += category;
	        }
	    }
	    return score;
	}

	// Post-condition: Returns true if there are at least `n` dice of the same value.
	private boolean hasNOfAKind(int n) {
	    int[] counts = new int[6];
	    for (int i = 0; i < dice.length; i++) {
	        counts[dice[i] - 1]++;
	    }
	    for (int i = 0; i < counts.length; i++) {
	        if (counts[i] >= n) {
	            return true;
	        }
	    }
	    return false;
	}

	// Post-condition: Returns true if the dice represent a full house.
	private boolean isFullHouse() {
	    int[] counts = new int[6];
	    boolean hasThree = false, hasTwo = false;
	    for (int i = 0; i < dice.length; i++) {
	        counts[dice[i] - 1]++;
	    }
	    for (int i = 0; i < counts.length; i++) {
	        if (counts[i] == 3) hasThree = true;
	        if (counts[i] == 2) hasTwo = true;
	    }
	    return hasThree && hasTwo;
	}

	// Post-condition: Returns true if there is a straight of at least the given length in the dice.
	private boolean hasStraight(int length) {
	    boolean[] present = new boolean[6];
	    for (int i = 0; i < dice.length; i++) {
	        present[dice[i] - 1] = true;
	    }

	    int consecutive = 0;
	    for (int i = 0; i < present.length; i++) {
	        if (present[i]) {
	            consecutive++;
	            if (consecutive == length) return true;
	        } else {
	            consecutive = 0;
	        }
	    }
	    return false;
	}

	// Post-condition: Returns the sum of all dice values.
	private int sumDice() {
	    int sum = 0;
	    for (int i = 0; i < dice.length; i++) {
	        sum += dice[i];
	    }
	    return sum;
	}

	// Post-condition: Determines the winner of the game and displays their name
	// and score.
	private void displayWinner() {
		int maxScore = -1;
		String winner = "";
		for (int i = 0; i < nPlayers; i++) {
			int totalScore = calculateTotalScore(i);
			if (totalScore > maxScore) {
				maxScore = totalScore;
				winner = playerNames[i];
			}
			display.updateScorecard(TOTAL, i + 1, totalScore);
		}
		display.printMessage("Congratulations, " + winner + "! You won with a score of " + maxScore + "!");
	}

	// Post-condition: Returns the total score for a player, including bonuses
	// if applicable.
	private int calculateTotalScore(int player) {
		int upperScore = 0;
		int lowerScore = 0;

		for (int i = 0; i < SIXES; i++) {
			upperScore += scorecard[player][i];
		}

		for (int i = THREE_OF_A_KIND - 1; i < CHANCE; i++) {
			lowerScore += scorecard[player][i];
		}

		if (upperScore >= UPPER_SECTION_BONUS_THRESHOLD) {
			upperScore += UPPER_SECTION_BONUS_POINTS;
		}

		return upperScore + lowerScore;
	}

	private int nPlayers;
	private String[] playerNames;
	private YahtzeeDisplay display;
	private RandomGenerator rgen = new RandomGenerator();
	private int[] dice = new int[N_DICE];
	private int[][] scorecard;
	private boolean[][] categoriesUsed;
}
