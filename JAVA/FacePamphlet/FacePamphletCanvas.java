
/*
 * File: FacePamphletCanvas.java
 * -----------------------------
 * This class represents the canvas on which the profiles in the social
 * network are displayed.  NOTE: This class does NOT need to update the
 * display when the window is resized.
 */

import acm.graphics.*;
import java.awt.*;
import java.util.*;

public class FacePamphletCanvas extends GCanvas implements FacePamphletConstants {

	private GLabel messageLabel;

	// Got to leave it empty.
	public FacePamphletCanvas() {
	}

	// Post-condition: Displays a message at the bottom of the canvas.
	public void showMessage(String msg) {
		removePreviousMessage();
		addNewMessage(msg);
	}

	// Post-condition: Removes the previous message from the canvas.
	private void removePreviousMessage() {
		if (messageLabel != null) {
			remove(messageLabel);
		}
	}

	// Post-condition: Adds a new message at the bottom center of the canvas.
	private void addNewMessage(String msg) {
		messageLabel = new GLabel(msg);
		messageLabel.setFont(MESSAGE_FONT);
		double x = (getWidth() - messageLabel.getWidth()) / 2;
		double y = getHeight() - BOTTOM_MESSAGE_MARGIN;
		add(messageLabel, x, y);
	}

	// Post-condition: Displays a profile on the canvas, including name, image,
	// status, and friends.
	public void displayProfile(FacePamphletProfile profile) {
		if (profile == null) {
			clear();
			return;
		}
		removeAll();

		displayProfileName(profile);
		displayProfileImage(profile);
		displayProfileStatus(profile);
		displayProfileFriends(profile);
	}
	
	// Post-condition: Clears all components from the canvas and retains the
	// last message if any.
	public void clear() {
		removeAll();
		if (messageLabel != null) {
			add(messageLabel);
		}
	}

	// Post-condition: Displays the profile's name at the top left corner of the
	// canvas.
	private void displayProfileName(FacePamphletProfile profile) {
		GLabel nameLabel = new GLabel(profile.getName());
		nameLabel.setFont(PROFILE_NAME_FONT);
		nameLabel.setColor(Color.BLUE);
		double nameX = LEFT_MARGIN;
		double nameY = TOP_MARGIN + nameLabel.getAscent();
		add(nameLabel, nameX, nameY);
	}

	// Post-condition: Displays the profile's image or a placeholder if no image
	// exists.
	private void displayProfileImage(FacePamphletProfile profile) {
		double imageX = LEFT_MARGIN;
		double imageY = TOP_MARGIN + new GLabel(profile.getName()).getAscent() + IMAGE_MARGIN;

		if (profile.getImage() != null) {
			GImage image = profile.getImage();
			image.setBounds(imageX, imageY, IMAGE_WIDTH, IMAGE_HEIGHT);
			add(image);
		} else {
			drawImagePlaceholder(imageX, imageY);
		}
	}

	// Post-condition: Draws a placeholder rectangle for the profile image and
	// displays "No Image" text.
	private void drawImagePlaceholder(double imageX, double imageY) {
		GRect imagePlaceholder = new GRect(imageX, imageY, IMAGE_WIDTH, IMAGE_HEIGHT);
		add(imagePlaceholder);

		GLabel noImageLabel = new GLabel("No Image");
		noImageLabel.setFont(PROFILE_IMAGE_FONT);
		double textX = imageX + (IMAGE_WIDTH - noImageLabel.getWidth()) / 2;
		double textY = imageY + (IMAGE_HEIGHT - noImageLabel.getHeight()) / 2 + noImageLabel.getAscent();
		add(noImageLabel, textX, textY);
	}

	// Post-condition: Displays the profile's status below the image or "No
	// current status" if empty.
	private void displayProfileStatus(FacePamphletProfile profile) {
		String status = profile.getStatus();
		if (status.isEmpty()) {
			status = "No current status";
		} else {
			status = profile.getName() + " is " + status;
		}
		GLabel statusLabel = new GLabel(status);
		statusLabel.setFont(PROFILE_STATUS_FONT);
		double statusX = LEFT_MARGIN;
		double statusY = TOP_MARGIN + new GLabel(profile.getName()).getAscent() + IMAGE_HEIGHT + IMAGE_MARGIN
				+ STATUS_MARGIN + statusLabel.getAscent();
		add(statusLabel, statusX, statusY);
	}

	// Post-condition: Displays the profile's friends list to the right of the
	// image.
	private void displayProfileFriends(FacePamphletProfile profile) {
		GLabel friendsLabel = new GLabel("Friends:");
		friendsLabel.setFont(PROFILE_FRIEND_LABEL_FONT);
		double friendsX = getWidth() / 2;
		double friendsY = TOP_MARGIN + new GLabel(profile.getName()).getAscent() + IMAGE_MARGIN;
		add(friendsLabel, friendsX, friendsY);

		Iterator<String> friendsIterator = profile.getFriends();
		double friendListY = friendsY + friendsLabel.getAscent() + LEFT_MARGIN;
		if (!friendsIterator.hasNext()) {
			addNoFriendsMessage(friendsX, friendListY);
		} else {
			addFriendList(friendsIterator, friendsX, friendListY);
		}
	}

	// Post-condition: Displays "No friends" if the profile has no friends.
	private void addNoFriendsMessage(double x, double y) {
		GLabel noFriendsLabel = new GLabel("No friends");
		noFriendsLabel.setFont(PROFILE_FRIEND_FONT);
		add(noFriendsLabel, x, y);
	}

	// Post-condition: Displays the list of friends below the "Friends:" label.
	private void addFriendList(Iterator<String> friendsIterator, double x, double y) {
		while (friendsIterator.hasNext()) {
			String friendName = friendsIterator.next();
			GLabel friendNameLabel = new GLabel(friendName);
			friendNameLabel.setFont(PROFILE_FRIEND_FONT);
			add(friendNameLabel, x, y);
			y += friendNameLabel.getHeight();
		}
	}
}

