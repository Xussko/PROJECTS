
/* 
 * File: FacePamphlet.java
 * -----------------------
 * When it is finished, this program will implement a basic social network
 * management system.
 */

import acm.program.*;
import acm.graphics.*;
import acm.util.*;
import java.awt.event.*;
import javax.swing.*;

public class FacePamphlet extends Program implements FacePamphletConstants {

	private JTextField nameField;
	private JTextField statusField;
	private JTextField pictureField;
	private JTextField friendField;

	private FacePamphletDatabase database;
	private FacePamphletProfile currentProfile;
	private FacePamphletCanvas canvas;

	public void init() {
		initializeComponents();
		initializeLayout();
		addActionListeners();
	}

	// Post-condition: Sets up the database and canvas.
	private void initializeComponents() {
		database = new FacePamphletDatabase();
		canvas = new FacePamphletCanvas();
		add(canvas);
	}

	// Post-condition: Sets up the graphical layout.
	private void initializeLayout() {
		addNorthComponents();
		addWestComponents();
	}

	// Post-condition: Adds components to the north region.
	private void addNorthComponents() {
		JLabel nameLabel = new JLabel("Name:");
		nameField = new JTextField(TEXT_FIELD_SIZE);
		add(nameLabel, NORTH);
		add(nameField, NORTH);

		add(new JButton("Add"), NORTH);
		add(new JButton("Delete"), NORTH);
		add(new JButton("Lookup"), NORTH);
	}

	// Post-condition: Adds components to the west region.
	private void addWestComponents() {
		statusField = new JTextField(TEXT_FIELD_SIZE);
		add(statusField, WEST);
		add(new JButton("Change Status"), WEST);

		add(new JLabel(EMPTY_LABEL_TEXT), WEST);

		pictureField = new JTextField(TEXT_FIELD_SIZE);
		add(pictureField, WEST);
		add(new JButton("Change Picture"), WEST);

		add(new JLabel(EMPTY_LABEL_TEXT), WEST);

		friendField = new JTextField(TEXT_FIELD_SIZE);
		add(friendField, WEST);
		add(new JButton("Add Friend"), WEST);
	}

	// Post-condition: Handles button actions based on the input.
	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();

		if (cmd.equals("Add")) {
			handleAddProfile();
		} else if (cmd.equals("Delete")) {
			handleDeleteProfile();
		} else if (cmd.equals("Lookup")) {
			handleLookupProfile();
		} else if (cmd.equals("Change Status")) {
			handleChangeStatus();
		} else if (cmd.equals("Change Picture")) {
			handleChangePicture();
		} else if (cmd.equals("Add Friend")) {
			handleAddFriend();
		}
	}

	// Post-condition: Adds a new profile to the database or selects an existing
	// profile.
	private void handleAddProfile() {
		String name = nameField.getText();
		if (name.isEmpty())
			return;

		if (database.containsProfile(name)) {
			selectExistingProfile(name);
		} else {
			createNewProfile(name);
		}
	}

	// Post-condition: Displays an existing profile and notifies user.
	private void selectExistingProfile(String name) {
		currentProfile = database.getProfile(name);
		canvas.displayProfile(currentProfile);
		canvas.showMessage("A profile with the name " + name + " already exists");
	}

	// Post-condition: Creates and displays a new profile.
	private void createNewProfile(String name) {
		currentProfile = new FacePamphletProfile(name);
		database.addProfile(currentProfile);
		canvas.displayProfile(currentProfile);
		canvas.showMessage("New profile created");
	}

	// Post-condition: Deletes a profile if it exists or notifies the user if it
	// does not.
	private void handleDeleteProfile() {
		String name = nameField.getText();
		if (name.isEmpty())
			return;

		if (database.containsProfile(name)) {
			deleteExistingProfile(name);
		} else {
			notifyProfileNotFound(name);
		}
	}

	// Post-condition: Removes the profile and updates the display.
	private void deleteExistingProfile(String name) {
		database.deleteProfile(name);
		currentProfile = null;
		canvas.clear();
		canvas.showMessage("Profile of " + name + " deleted");
	}

	// Post-condition: Clears the display and notifies the user of a missing
	// profile.
	private void notifyProfileNotFound(String name) {
		currentProfile = null;
		canvas.clear();
		canvas.showMessage("A profile with the name " + name + " does not exist");
	}

	// Post-condition: Looks up and displays a profile or notifies the user if
	// it does not exist.
	private void handleLookupProfile() {
		String name = nameField.getText();
		if (name.isEmpty())
			return;

		if (database.containsProfile(name)) {
			displayExistingProfile(name);
		} else {
			notifyProfileNotFound(name);
		}
	}

	// Post-condition: Displays the selected profile.
	private void displayExistingProfile(String name) {
		currentProfile = database.getProfile(name);
		canvas.displayProfile(currentProfile);
		canvas.showMessage("Displaying " + name);
	}

	// Post-condition: Updates the status of the current profile or notifies the
	// user if no profile is selected.
	private void handleChangeStatus() {
		String status = statusField.getText();
		if (status.isEmpty())
			return;

		if (currentProfile != null) {
			updateStatus(status);
		} else {
			notifyNoProfileSelectedForStatus();
		}
	}

	// Post-condition: Updates and displays the new status for the current
	// profile.
	private void updateStatus(String status) {
		currentProfile.setStatus(status);
		canvas.displayProfile(currentProfile);
		canvas.showMessage("Status updated to " + status);
	}

	// Post-condition: Notifies the user that no profile is selected for status
	// change.
	private void notifyNoProfileSelectedForStatus() {
		canvas.showMessage("Please select a profile to change status");
	}

	// Post-condition: Updates the profile picture or notifies the user if no
	// profile is selected.
	private void handleChangePicture() {
		String filename = pictureField.getText();
		if (filename.isEmpty())
			return;

		if (currentProfile != null) {
			updatePicture(filename);
		} else {
			notifyNoProfileSelectedForPicture();
		}
	}

	// Post-condition: Updates the profile picture.
	private void updatePicture(String filename) {
		GImage image = null;
		try {
			image = new GImage(filename);
			currentProfile.setImage(image);
			canvas.displayProfile(currentProfile);
			canvas.showMessage("Picture updated");
		} catch (ErrorException ex) {
			canvas.showMessage("Unable to open image file: " + filename);
		}
	}

	// Post-condition: Notifies the user that no profile is selected for picture
	// change.
	private void notifyNoProfileSelectedForPicture() {
		canvas.showMessage("Please select a profile to change picture");
	}

	// Post-condition: Adds a friend to the current profile if valid.
	private void handleAddFriend() {
		String friend = friendField.getText().trim();
		if (!ensureProfileSelected())
			return;

		if (currentProfile == null) {
			notifyNoProfileSelectedForFriend();
			return;
		}

		if (database.containsProfile(friend)) {
			processFriendRequest(friend);
		} else {
			notifyFriendDoesNotExist(friend);
		}
	}

	// Post-condition: Notifies the user that no profile is selected for adding
	// friends.
	private void notifyNoProfileSelectedForFriend() {
		canvas.showMessage("Please select a profile to add friend");
	}

	// Post-condition: Processes the friend request and updates profiles if
	// valid.
	private void processFriendRequest(String friend) {
		if (friend.equals(currentProfile.getName())) {
			notifyCannotAddSelfAsFriend();
		} else if (currentProfile.addFriend(friend)) {
			addFriend(friend);
		} else {
			notifyAlreadyFriends(friend);
		}
	}

	// Post-condition: Adds the friend and updates the display.
	private void addFriend(String friend) {
		FacePamphletProfile friendProfile = database.getProfile(friend);
		friendProfile.addFriend(currentProfile.getName());
		canvas.displayProfile(currentProfile);
		canvas.showMessage(friend + " added as a friend");
	}

	// Post-condition: Notifies the user that they cannot add themselves as a
	// friend.
	private void notifyCannotAddSelfAsFriend() {
		canvas.showMessage("You cannot add yourself as a friend");
	}

	// Post-condition: Notifies the user that the friend is already in the
	// friend list.
	private void notifyAlreadyFriends(String friend) {
		canvas.showMessage(currentProfile.getName() + " already has " + friend + " as a friend");
	}

	// Post-condition: Notifies the user that the specified friend does not
	// exist.
	private void notifyFriendDoesNotExist(String friend) {
		canvas.showMessage(friend + " does not exist");
	}

	// Post-condition: Ensures that a profile is selected for friend addition.
	private boolean ensureProfileSelected() {
		if (currentProfile == null) {
			canvas.showMessage("Please select a profile first");
			return false;
		}
		return true;
	}
}
