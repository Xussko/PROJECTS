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

public class Breakin extends GraphicsProgram {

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

	// new extensions: sounds, scores and lifeballs.
	AudioClip bounceClip = MediaTools.loadAudioClip("bounce.au");
	private int score = 0;
	private GLabel scoreLabel;
	private GOval lifeBall1, lifeBall2, lifeBall3; 
	private int paddleHitCount = 0;

	/*
	 * I will be writing only the new comments. I added few things.
	 * 
	 * 1. Sound when ball hits objects.
	 * 2. Paddle changing the ball valocity more freely.
	 * 3. score count down in the left corner.
	 * 4. three life balls up in the right corner.
	 * 5. doubling the velocity after 7th hit.
	 * 6. paddle changing the color to the color of the broken brick.
	 */

	public void run() {
		setupGame();
		addMouseListeners();
		playGame();
	}

     // I add life balls and score label here.

	private void setupGame() {
		setupBricks();
		setupPaddle();
		setupBall();
		setupLifeBalls();

		// adding score count:
		scoreLabel = new GLabel("Score: 0");
		scoreLabel.setFont("SansSerif-18");
		add(scoreLabel, 10, getHeight() - 10);
	}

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

	private void setupPaddle() {
		double x = (getWidth() - PADDLE_WIDTH) / 2;
		double y = getHeight() - PADDLE_Y_OFFSET - PADDLE_HEIGHT;
		paddle = new GRect(x, y, PADDLE_WIDTH, PADDLE_HEIGHT);
		paddle.setFilled(true);
		paddle.setColor(Color.BLACK);
		add(paddle);
	}

	public void mouseMoved(MouseEvent e) {
		double mouseX = e.getX();
		double paddleX = Math.min(mouseX - PADDLE_WIDTH / 2, getWidth() - PADDLE_WIDTH);
		paddleX = Math.max(paddleX, 0);
		paddle.setLocation(paddleX, paddle.getY());
	}

	private void setupBall() {
		double x = (getWidth() - BALL_DIAMETER) / 2;
		double y = (getHeight() - BALL_DIAMETER) / 2;
		ball = new GOval(x, y, BALL_DIAMETER, BALL_DIAMETER);
		ball.setFilled(true);
		ball.setColor(Color.BLACK);
		add(ball);

		setInitialBallVelocity();
	}

	private void setInitialBallVelocity() {
		vx = rgen.nextDouble(1.0, 3.0);
		if (rgen.nextBoolean(0.5)) {
			vx = -vx;
		}
		vy = 3.0;
	}

	private void playGame() {
		while (NTURNS > 0 && gameRunning) {
			moveBall();
			checkForCollisions();
			pause(10);
		}
	}

	//Only new addition is that after evety turn a life ball 
	//is removed and if no turn is left lossmessage is presented.
	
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
				removeLifeBall();
				resetBall();
			} else {
				// if you lose it says "You lose!"
				displayLossMessage();
				gameRunning = false;
			}
		}
	}

	private void resetBall() {
		ball.setLocation((getWidth() - BALL_DIAMETER) / 2, (getHeight() - BALL_DIAMETER) / 2);
		setInitialBallVelocity();
		pause(1000);
	}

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
	 * Here goes on all the change: first, the paddlecenter and ballcenter are 
	 * found out so that velocity vx can be adjusted depending on the hitting place.
	 * Second, we get the hit brick's color so that paddle's color can be changed.
	 * Third, score count is established (one brick is 10 points, however as you get more,
	 * the more points you get per brick).
	 * Fourth, the audio is added to both paddle collision and brick collision.
	 * Fifth, Win message comes out if all bricks are removed.
	 * 
	 */
	
	private void checkForCollisions() {
		GObject collider = getCollidingObject();

		if (collider != null) {
			if (collider == paddle) {
				paddleHitCount++; // Counting the paddle hits.
				// Here's the velocity change extension.
				// We adjust the ball's vx based on where it hits the paddle.
				double paddleCenter = paddle.getX() + PADDLE_WIDTH / 2;
				double ballCenter = ball.getX() + BALL_DIAMETER / 2;
				vx = (ballCenter - paddleCenter) * 0.05; // 0.05 is good enough for reducing the impact of 
				                                        // ball's center's distance from paddle's.
				vy = -Math.abs(vy);
				// Here.s the audio extension.
				bounceClip.play();
				// And Here's the velocity doubling.
				if(paddleHitCount == 7){
					vx *= 2;
					paddleHitCount = 0; // Reseting the hit counter.
				}
			}
			else if (collider instanceof GRect) {
				// Here's the removed brickcolor extension.
				Color brickColor = ((GRect) collider).getColor(); // Get the brick's color.
				remove(collider);
				// Here I decided to find out which row the brick is broken on so that i get better scores.
				int row = (int) ((collider.getY() - BRICK_Y_OFFSET) / (BRICK_HEIGHT + BRICK_SEP));
				int points = (NBRICK_ROWS - row) * 10; // Higher bricks score more.
				updateScore(points);
				vy = -vy;
				remainingBricks--;
				paddle.setColor(brickColor); // Set the paddle's color.
				bounceClip.play(); 
				if (remainingBricks == 0) {
					gameRunning = false;
					displayWinMessage();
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
	
	// Keeping up with the score.

	private void updateScore(int points) {
		score += points;
		scoreLabel.setLabel("Score: " + score);
	}
	
	/*
	 * Pre-condition: No life balls are present.
	 * Post-condition: Three life balls are added to the top-right corner.
	 */
	
	private void setupLifeBalls() {
	    double x1 = getWidth() - 3 * BALL_DIAMETER - 10; 
	    double x2 = x1 + BALL_DIAMETER + 5; 
	    double x3 = x2 + BALL_DIAMETER + 5; 
	    double y = 5; 

	    lifeBall1 = new GOval(x1, y, BALL_DIAMETER, BALL_DIAMETER);
	    lifeBall1.setFilled(true);
	    lifeBall1.setColor(Color.RED);
	    add(lifeBall1);

	    lifeBall2 = new GOval(x2, y, BALL_DIAMETER, BALL_DIAMETER);
	    lifeBall2.setFilled(true);
	    lifeBall2.setColor(Color.RED);
	    add(lifeBall2);

	    lifeBall3 = new GOval(x3, y, BALL_DIAMETER, BALL_DIAMETER);
	    lifeBall3.setFilled(true);
	    lifeBall3.setColor(Color.RED);
	    add(lifeBall3);
	}
	/*
	 * Pre-condition: Life balls are present.
	 * Post-condition: Removes one life ball when a turn is lost.
	 */
	private void removeLifeBall() {
	    if (NTURNS == 2) {
	        remove(lifeBall3); 
	    } else if (NTURNS == 1) {
	        remove(lifeBall2); 
	    } else if (NTURNS == 0) {
	        remove(lifeBall1); 
	    }
	}
}
