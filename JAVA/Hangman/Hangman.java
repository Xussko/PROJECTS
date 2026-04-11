/*
 * File: Hangman.java
 * ------------------
 * This program will eventually play the Hangman game from
 * Assignment #4.
 */


import acm.program.*;
import acm.util.*;

public class Hangman extends ConsoleProgram {

	// Sorry for long comments on the previous assignment.
	private HangmanLexicon lexicon;
	private String secretWord;
	private String guessedWord;
	private int guessesLeft = 8;
	private HangmanCanvas canvas;
	RandomGenerator rgen = RandomGenerator.getInstance();

	// Pre-condtion: Just console canvas present.
	// Post-condition: Graphics canvas present.
	public void init() {
		canvas = new HangmanCanvas();
		add(canvas);
	}

	// Pre-condtion: Can't play game, canvas does not reset.
	// Post-condition: Every new game canvas resets and if n you end the game.
	public void run() {
		println("Welcome to Hangman!");
		lexicon = new HangmanLexicon();
		while (true) {
			canvas.reset();
			initilizeGame();
			playGame();
			if (!playAgain()) {
				println("Thank you for playing!");
				break;
			}
		}
	}
	
	// Post-condition: Random dashed secretWord on canvases.
	private void initilizeGame(){
		int numWords = lexicon.getWordCount();
		int randomWord = rgen.nextInt(numWords);
		secretWord = lexicon.getWord(randomWord);
		guessedWord = dashGuessedWord(secretWord.length());
		canvas.displayWord(guessedWord); // display dashedWord on canvas.
	}

	// Post-condition: Guesses get checked, win and loss messages present.
	private void playGame() {
		guessesLeft = 8;

		while (guessesLeft > 0 && !guessedWord.equals(secretWord)) {
			println("The word now looks like this: " + guessedWord);
			println("You have " + guessesLeft + " guesses left.");
			char guess = readCharacter();
			if (isValidGuess(guess)) {
				analyzeGuess(guess);
				canvas.displayWord(guessedWord); // display updatedWord on
													// canvas.
			} else {
				println("Invalid guess. Please enter a single letter.");
			}
		}

		if (guessedWord.equals(secretWord)) {
			println("You guessed the word: " + secretWord);
			println("You win.");
		} else {
			println("You're completely hung.");
			println("The word was: " + secretWord);
			println("You lose.");
		}
	}

	// Post-condition: secretWord gets dashed.
	private String dashGuessedWord(int length) {
		String res = "";
		for (int i = 0; i < length; i++) {
			res += "-";
		}
		return res;
	}

	// Post-condition: Only one character (uppercased) is guessed.
	private char readCharacter() {
		String input = "";
		while (input.length() != 1) {
			input = readLine("Your guess: ").toUpperCase();
		}
		return input.charAt(0);
	}

	// Post-condition: Makes sure guessed character is a letter.
	private boolean isValidGuess(char guess) {
		return Character.isLetter(guess);
	}

	// Pre-condition: Dashed guessedWord, unchecked guess.
	// Post-condition: secretWord's every character is checked with guess,
	// guessedWord is updated.
	private void analyzeGuess(char guess) {
		boolean guessWasRight = false;
		String updatedWord = "";
		for (int i = 0; i < secretWord.length(); i++) {
			if (secretWord.charAt(i) == guess) {
				updatedWord += guess;
				guessWasRight = true;
			} else {
				updatedWord += guessedWord.charAt(i);
			}
		}

		if (guessWasRight) {
			println("That guess is correct.");
		} else {
			println("There are no " + guess + "'s in the word.");
			guessesLeft--;
			canvas.noteIncorrectGuess(guess); // desplayed on canvas.
		}
		guessedWord = updatedWord;
	}

	private boolean playAgain() {
		String playAgain = readLine("Wanna play again? Answer y or n: ").toLowerCase();
		while (!playAgain.equals("y") && !playAgain.equals("n")) {
			println("Please enter 'y' for yes or 'n' for no.");
			playAgain = readLine("Wanna play again? Answer y or n: ").toLowerCase();
		}
		return playAgain.equals("y");
	}
}
