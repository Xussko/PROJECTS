
/*
 * File: HangmanCanvas.java
 * ------------------------
 * This file keeps track of the Hangman display.
 */

import java.awt.Color;

import acm.graphics.*;

public class HangmanCanvas extends GCanvas {
	private GLabel wordLabel;
	private GLabel incorrectGuessesLabel;
	private String incorrectGuesses = "";
	private int incorrectGuessCount;

	// Post-condition: Scaffold, word and incorrectGuesses are added, count
	// initilized.
	public void reset() {
		removeAll();
		drawScaffold();
		incorrectGuessCount = 0;
		wordLabel = new GLabel("", getWidth() / 6.0, getHeight() - 50);
		add(wordLabel);
		incorrectGuessesLabel = new GLabel("", getWidth() / 6.0, getHeight() - 20);
		add(incorrectGuessesLabel);
	}

	// Post-condition: Scaffold is assembled.
	private void drawScaffold() {
		double centerX = getWidth() / 4.0;
		double centerY = getHeight() / 20.0;
		GLine beamX = new GLine(centerX, centerY, centerX + BEAM_LENGTH, centerY);
		add(beamX);
		GLine beamY = new GLine(centerX, centerY, centerX, centerY + SCAFFOLD_HEIGHT);
		add(beamY);
		GLine rope = new GLine(centerX + BEAM_LENGTH, centerY, centerX + BEAM_LENGTH, centerY + ROPE_LENGTH);
		add(rope);
	}

	// Post-condition: Can be used in console to display guessedWord on canvas.
	public void displayWord(String word) {
		wordLabel.setLabel(word);
		wordLabel.setFont("Arial-Bold-30");
	}

	// Post-condition: Can be used in console to display incorrectly guessed
	// chars on canvas (no repetitions).
	public void noteIncorrectGuess(char letter) {
		incorrectGuesses += letter;
		incorrectGuessesLabel.setLabel("Incorrect guesses: " + incorrectGuesses);
		incorrectGuessesLabel.setFont("Arial-15");
		incorrectGuessCount++;
		drawNextBodyPart();
	}

	// Post-condtion: Draw the body parts
	private void drawNextBodyPart() {
		double centerX = getWidth() / 4.0 + BEAM_LENGTH;
		double centerY = getHeight() / 20.0 + ROPE_LENGTH;

		if (incorrectGuessCount == 1) {
			GOval head = new GOval(centerX - HEAD_RADIUS, centerY, HEAD_RADIUS * 2, HEAD_RADIUS * 2);
			add(head);
		} else if (incorrectGuessCount == 2) {
			GLine body = new GLine(centerX, centerY + HEAD_RADIUS * 2, centerX,
					centerY + HEAD_RADIUS * 2 + BODY_LENGTH);
			add(body);
		} else if (incorrectGuessCount == 3) {
			GLine leftUpperArm = new GLine(centerX, centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD,
					centerX - UPPER_ARM_LENGTH, centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD);
			add(leftUpperArm);

			GLine leftLowerArm = new GLine(centerX - UPPER_ARM_LENGTH, centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD,
					centerX - UPPER_ARM_LENGTH, centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD + LOWER_ARM_LENGTH);
			add(leftLowerArm);
		} else if (incorrectGuessCount == 4) {
			GLine rightUpperArm = new GLine(centerX, centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD,
					centerX + UPPER_ARM_LENGTH, centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD);
			add(rightUpperArm);

			GLine rightLowerArm = new GLine(centerX + UPPER_ARM_LENGTH,
					centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD, centerX + UPPER_ARM_LENGTH,
					centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD + LOWER_ARM_LENGTH);
			add(rightLowerArm);
		} else if (incorrectGuessCount == 5) {
			GLine leftUpperLeg = new GLine(centerX, centerY + HEAD_RADIUS * 2 + BODY_LENGTH, centerX - HIP_WIDTH,
					centerY + HEAD_RADIUS * 2 + BODY_LENGTH + LEG_LENGTH);
			add(leftUpperLeg);
		} else if (incorrectGuessCount == 6) {
			GLine rightUpperLeg = new GLine(centerX, centerY + HEAD_RADIUS * 2 + BODY_LENGTH, centerX + HIP_WIDTH,
					centerY + HEAD_RADIUS * 2 + BODY_LENGTH + LEG_LENGTH);
			add(rightUpperLeg);
		} else if (incorrectGuessCount == 7) {
			GLine leftFoot = new GLine(centerX - HIP_WIDTH, centerY + HEAD_RADIUS * 2 + BODY_LENGTH + LEG_LENGTH,
					centerX - HIP_WIDTH - FOOT_LENGTH, centerY + HEAD_RADIUS * 2 + BODY_LENGTH + LEG_LENGTH);
			add(leftFoot);
		} else if (incorrectGuessCount == 8) {
			GLine rightFoot = new GLine(centerX + HIP_WIDTH, centerY + HEAD_RADIUS * 2 + BODY_LENGTH + LEG_LENGTH,
					centerX + HIP_WIDTH + FOOT_LENGTH, centerY + HEAD_RADIUS * 2 + BODY_LENGTH + LEG_LENGTH);
			add(rightFoot);
		}
	}

	/* Constants for the simple version of the picture (in pixels) */
	private static final int SCAFFOLD_HEIGHT = 360;
	private static final int BEAM_LENGTH = 144;
	private static final int ROPE_LENGTH = 18;
	private static final int HEAD_RADIUS = 36;
	private static final int BODY_LENGTH = 144;
	private static final int ARM_OFFSET_FROM_HEAD = 28;
	private static final int UPPER_ARM_LENGTH = 72;
	private static final int LOWER_ARM_LENGTH = 44;
	private static final int HIP_WIDTH = 36;
	private static final int LEG_LENGTH = 108;
	private static final int FOOT_LENGTH = 28;

}
