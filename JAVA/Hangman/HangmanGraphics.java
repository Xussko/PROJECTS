import acm.graphics.*;
import java.awt.Color;

public class HangmanGraphics extends GCanvas {
	private GLabel wordLabel;
	private GLabel incorrectGuessesLabel;
	private String incorrectGuesses = "";
	private int incorrectGuessCount;

	// Post-condition: More detailed and stylized scaffold and body parts.
	public void reset() {
		removeAll();
		drawStylizedScaffold();
		incorrectGuessCount = 0;
		wordLabel = new GLabel("", getWidth() / 6.0, getHeight() - 50);
		wordLabel.setColor(Color.DARK_GRAY);
		add(wordLabel);
		incorrectGuessesLabel = new GLabel("", getWidth() / 6.0, getHeight() - 20);
		incorrectGuessesLabel.setColor(Color.RED);
		add(incorrectGuessesLabel);
	}

	// Post-condition: Better scaffold.
	private void drawStylizedScaffold() {
		double centerX = getWidth() / 4.0;
		double centerY = getHeight() / 20.0;

		GRect beamY = new GRect(centerX, centerY, 20, getHeight() - 150); // Had
																			// to
																			// rearrange.
		beamY.setFilled(true);
		beamY.setColor(new Color(139, 69, 19)); // Made it more wooden style.
		add(beamY);

		GRect beamX = new GRect(centerX, centerY, BEAM_LENGTH, 20);
		beamX.setFilled(true);
		beamX.setColor(new Color(101, 67, 33));
		add(beamX);

		GOval ropeLoop = new GOval(centerX + BEAM_LENGTH - 10, centerY + 10, 20, 20);
		ropeLoop.setFilled(true);
		ropeLoop.setColor(Color.GRAY);
		add(ropeLoop);
	}

	public void displayWord(String word) {
		wordLabel.setLabel(word);
		wordLabel.setFont("Arial-Bold-30");
	}

	public void noteIncorrectGuess(char letter) {
		incorrectGuesses += letter;
		incorrectGuessesLabel.setLabel("Incorrect guesses: " + incorrectGuesses);
		incorrectGuessesLabel.setFont("Arial-15");
		incorrectGuessCount++;
		drawNextBodyPart();
	}

	// Post-condition: Better body.
	private void drawNextBodyPart() {
		double centerX = getWidth() / 4.0 + BEAM_LENGTH;
		double centerY = getHeight() / 20.0 + ROPE_LENGTH;

		if (incorrectGuessCount == 1) {
			GOval head = new GOval(centerX - HEAD_RADIUS, centerY, HEAD_RADIUS * 2, HEAD_RADIUS * 2);
			head.setFilled(true);
			head.setColor(Color.RED);
			add(head);
		} else if (incorrectGuessCount == 2) {
			GLine body = new GLine(centerX, centerY + HEAD_RADIUS * 2, centerX,
					centerY + HEAD_RADIUS * 2 + BODY_LENGTH);
			body.setColor(Color.RED);
			add(body);
		} else if (incorrectGuessCount == 3) {
			GLine leftUpperArm = new GLine(centerX, centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD,
					centerX - UPPER_ARM_LENGTH, centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD);
			leftUpperArm.setColor(Color.BLUE);
			add(leftUpperArm);

			GLine leftLowerArm = new GLine(centerX - UPPER_ARM_LENGTH, centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD,
					centerX - UPPER_ARM_LENGTH, centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD + LOWER_ARM_LENGTH);
			leftLowerArm.setColor(Color.BLUE);
			add(leftLowerArm);
		} else if (incorrectGuessCount == 4) {
			GLine rightUpperArm = new GLine(centerX, centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD,
					centerX + UPPER_ARM_LENGTH, centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD);
			rightUpperArm.setColor(Color.BLUE);
			add(rightUpperArm);

			GLine rightLowerArm = new GLine(centerX + UPPER_ARM_LENGTH,
					centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD, centerX + UPPER_ARM_LENGTH,
					centerY + HEAD_RADIUS * 2 + ARM_OFFSET_FROM_HEAD + LOWER_ARM_LENGTH);
			rightLowerArm.setColor(Color.BLUE);
			add(rightLowerArm);
		} else if (incorrectGuessCount == 5) {
			GLine leftUpperLeg = new GLine(centerX, centerY + HEAD_RADIUS * 2 + BODY_LENGTH, centerX - HIP_WIDTH,
					centerY + HEAD_RADIUS * 2 + BODY_LENGTH + LEG_LENGTH);
			leftUpperLeg.setColor(Color.GREEN);
			add(leftUpperLeg);
		} else if (incorrectGuessCount == 6) {
			GLine rightUpperLeg = new GLine(centerX, centerY + HEAD_RADIUS * 2 + BODY_LENGTH, centerX + HIP_WIDTH,
					centerY + HEAD_RADIUS * 2 + BODY_LENGTH + LEG_LENGTH);
			rightUpperLeg.setColor(Color.GREEN);
			add(rightUpperLeg);
		} else if (incorrectGuessCount == 7) {
			GLine leftFoot = new GLine(centerX - HIP_WIDTH, centerY + HEAD_RADIUS * 2 + BODY_LENGTH + LEG_LENGTH,
					centerX - HIP_WIDTH - FOOT_LENGTH, centerY + HEAD_RADIUS * 2 + BODY_LENGTH + LEG_LENGTH);
			leftFoot.setColor(Color.RED);
			add(leftFoot);
		} else if (incorrectGuessCount == 8) {
			GLine rightFoot = new GLine(centerX + HIP_WIDTH, centerY + HEAD_RADIUS * 2 + BODY_LENGTH + LEG_LENGTH,
					centerX + HIP_WIDTH + FOOT_LENGTH, centerY + HEAD_RADIUS * 2 + BODY_LENGTH + LEG_LENGTH);
			rightFoot.setColor(Color.RED);
			add(rightFoot);
		}
	}

	// Rest of the constants remain the same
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