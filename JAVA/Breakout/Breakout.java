/*
 * File: Breakout.java
 * -------------------
 * Name:
 * Section Leader:
 * 
 * This file will eventually implement the game of Breakout.
 */

import acm.graphics.*;
import acm.program.*;
import acm.util.*;

import java.applet.*;
import java.awt.*;
import java.awt.event.*;

public class Breakout extends GraphicsProgram {

	/** Width and height of application window in pixels */
	public static final int APPLICATION_WIDTH = 400;
	public static final int APPLICATION_HEIGHT = 600;

	/** Dimensions of game board (usually the same) */
	private static final int WIDTH = APPLICATION_WIDTH;
	private static final int HEIGHT = APPLICATION_HEIGHT;

	/** Dimensions of the paddle */
	private static final int PADDLE_WIDTH = 60;
	private static final int PADDLE_HEIGHT = 10;

	/** Offset of the paddle up from the bottom */
	private static final int PADDLE_Y_OFFSET = 30;

	/** Number of bricks per row */
	private static final int NBRICKS_PER_ROW = 10;

	/** Number of rows of bricks */
	private static final int NBRICK_ROWS = 10;

	/** Separation between bricks */
	private static final int BRICK_SEP = 4;

	/** Width of a brick */
	private static final int BRICK_WIDTH = (WIDTH - (NBRICKS_PER_ROW - 1) * BRICK_SEP) / NBRICKS_PER_ROW;

	/** Height of a brick */
	private static final int BRICK_HEIGHT = 8;

	/** Radius of the ball in pixels */
	private static final int BALL_RADIUS = 10;

	/** Offset of the top brick row from the top */
	private static final int BRICK_Y_OFFSET = 70;

	/** Number of turns */
	private static int NTURNS = 3;

	/* Method: run() */
	/** Runs the Breakout program. */

	private GRect paddle;
	private GOval ball;
	private double vx, vy;
	private int remainingBricks = NBRICK_ROWS * NBRICKS_PER_ROW;
	private static final double BALL_DIAMETER = 2 * BALL_RADIUS;
	private boolean gameRunning = true;

	private RandomGenerator rgen = RandomGenerator.getInstance();

	/*
	 * The objective is to clear all the bricks by bouncing the ball off the
	 * paddle and avoid letting the ball fall below the paddle. I first set up
	 * the game with bricks, paddle and ball and then begin the game loop, as
	 * asked.
	 */

	public void run() {
		setupGame();
		addMouseListeners();
		playGame();
	}

	/*
	 * Pre-condition: No objects are present on the canvas. Post-condition: The
	 * bricks, paddle, and ball are initialized and added to the canvas.
	 */

	private void setupGame() {
		setupBricks();
		setupPaddle();
		setupBall();
	}

	/*
	 * Pre-condition: An empty canvas is present. Post-condition: Bricks are
	 * added in rows with specific colors depending on the row.
	 */

	private void setupBricks() {
		for (int row = 0; row < NBRICK_ROWS; row++) {
			for (int col = 0; col < NBRICKS_PER_ROW; col++) {
				double x = (getWidth() - NBRICKS_PER_ROW * BRICK_WIDTH - (NBRICKS_PER_ROW - 1) * BRICK_SEP) / 2
						+ col * (BRICK_WIDTH + BRICK_SEP);
				double y = BRICK_Y_OFFSET + row * (BRICK_HEIGHT + BRICK_SEP);
				GRect brick = new GRect(x, y, BRICK_WIDTH, BRICK_HEIGHT);
				brick.setFilled(true);
				brick.setColor(getBrickColor(row));
				add(brick);
			}
		}
	}

	/*
	 * Pre-condition: Bricks are without color. Post-condition: Paints bricks
	 * with the associated rows.
	 */

	private Color getBrickColor(int row) {
		if (row < 2)
			return Color.RED;
		if (row < 4)
			return Color.ORANGE;
		if (row < 6)
			return Color.YELLOW;
		if (row < 8)
			return Color.GREEN;
		return Color.CYAN;
	}

	/*
	 * Pre-condition: The paddle is not present. Post-condition: A paddle is
	 * added at the bottom center of the screen.
	 */

	private void setupPaddle() {
		double x = (getWidth() - PADDLE_WIDTH) / 2;
		double y = getHeight() - PADDLE_Y_OFFSET - PADDLE_HEIGHT;
		paddle = new GRect(x, y, PADDLE_WIDTH, PADDLE_HEIGHT);
		paddle.setFilled(true);
		paddle.setColor(Color.BLACK);
		add(paddle);
	}

	/*
	 * Pre-condition: The paddle does not respond to mouse movements.
	 * Post-condition: The paddle follows the mouse horizontally concentrating
	 * only on X axis.
	 */

	public void mouseMoved(MouseEvent e) {
		double mouseX = e.getX();
		double paddleX = Math.min(mouseX - PADDLE_WIDTH / 2, getWidth() - PADDLE_WIDTH);
		paddleX = Math.max(paddleX, 0);
		paddle.setLocation(paddleX, paddle.getY());
	}

	/*
	 * Pre-condition: The ball is not present. Post-condition: The ball is added
	 * at the center of the screen with an initial velocity.
	 */

	private void setupBall() {
		double x = (getWidth() - BALL_DIAMETER) / 2;
		double y = (getHeight() - BALL_DIAMETER) / 2;
		ball = new GOval(x, y, BALL_DIAMETER, BALL_DIAMETER);
		ball.setFilled(true);
		ball.setColor(Color.BLACK);
		add(ball);

		setInitialBallVelocity();
	}

	/*
	 * Pre-condition: The ball has no initial velocity. Post-condition: The ball
	 * has a random horizontal velocity (vx) and set vertical velocity (vy).
	 */

	private void setInitialBallVelocity() {
		vx = rgen.nextDouble(1.0, 3.0);
		if (rgen.nextBoolean(0.5)) {
			vx = -vx;
		}
		vy = 3.0;
	}

	/*
	 * Now that game objects are initialized, we want the ball to clear all the
	 * bricks and stay in the boundaries.
	 */

	private void playGame() {
		while (NTURNS > 0 && gameRunning) {
			moveBall();
			checkForCollisions();
			pause(10);
		}

	}

	/*
	 * Pre-condition: The ball is without set boundaries and collision rules.
	 * Post-condition: The ball bounces off walls and handles falling below the
	 * paddle. (I could do ball.getX() <= 0, however, it caused ball getting stuck 
	 * in walls problem in my extension, so changing it to just above walls helped.
	 */

	private void moveBall() {
		ball.move(vx, vy);

		// Bounce off the left and right walls.
		if (ball.getX() <= 0.1 || ball.getX() + BALL_DIAMETER >= getWidth()) {
			vx = -vx;
		}

		// Bounce off the top wall.
		if (ball.getY() <= 0.1) {
			vy = -vy;
		}

		// Check if the ball falls below the paddle.
		if (ball.getY() + BALL_DIAMETER >= getHeight()) {
			NTURNS--;
			if (NTURNS > 0) {
				resetBall();
			} else {
				displayLossMessage();
				gameRunning = false;
			}
		}
	}

	/*
	 * Pre-condition: The ball is out of set boundaries. Post-condition: The
	 * ball resets at the initial location and waits a bit.
	 */

	private void resetBall() {
		ball.setLocation((getWidth() - BALL_DIAMETER) / 2, (getHeight() - BALL_DIAMETER) / 2);
		setInitialBallVelocity();
		pause(1000);
	}
	
	// Checking all four corners of the ball.

	private GObject getCollidingObject() {
		double x = ball.getX();
		double y = ball.getY();
		double d = BALL_DIAMETER;

		if (getElementAt(x, y) != null) {
			return getElementAt(x, y);
		}
		if (getElementAt(x + d, y) != null) {
			return getElementAt(x + d, y);
		}
		if (getElementAt(x, y + d) != null) {
			return getElementAt(x, y + d);
		}
		if (getElementAt(x + d, y + d) != null) {
			return getElementAt(x + d, y + d);
		}

		return null;
	}

	/*
	 * Pre-condition: The ball is in boundaries but does not hit other objects.
	 * Post-condition: The ball recognizes the paddle and bouncess off at a
	 * reversed angle and recognizes the bricks, removing them once hitting
	 * them.
	 */

	private void checkForCollisions() {
		GObject collider = getCollidingObject();												

		if (collider != null) {
			// Collision with the paddle.

			if (collider == paddle) {
				vy = -Math.abs(vy);
				ball.setLocation(ball.getX(), paddle.getY() - BALL_DIAMETER - 1);
				/*
				 * The solution to the problem of the paddle and the ball
				 * sticking together was to offset the ball a bit after hitting
				 * the paddle so that the ball's and the paddle's pixels don't
				 * mix up.
				 */
			}
			// Collision with a brick.
			
			else if (collider instanceof GRect) {
				remove(collider);
				vy = -vy;
				remainingBricks--;
				if (remainingBricks == 0) {
					displayWinMessage();
					gameRunning = false; 
				}
			}
		}
	}
	// Display a loss message when the game is lost.
	private void displayLossMessage() {
		GLabel lossLabel = new GLabel("Game Over!");
		lossLabel.setFont("SansSerif-36");
		lossLabel.setColor(Color.RED);
		add(lossLabel, (getWidth() - lossLabel.getWidth()) / 2, getHeight() / 2);
		gameRunning = false;
	}

	// Display a win message when all the bricks are cleared.
	private void displayWinMessage() {
		GLabel winLabel = new GLabel("You Win!");
		winLabel.setFont("SansSerif-36");
		winLabel.setColor(Color.GREEN);
		add(winLabel, (getWidth() - winLabel.getWidth()) / 2, getHeight() / 2);
	}
	

}
