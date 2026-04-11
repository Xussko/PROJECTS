
/*
 * File: FacePamphletProfile.java
 * ------------------------------
 * This class keeps track of all the information for one profile
 * in the FacePamphlet social network.  Each profile contains a
 * name, an image (which may not always be set), a status (what 
 * the person is currently doing, which may not always be set),
 * and a list of friends.
 */

import acm.graphics.*;
import java.util.*;

public class FacePamphletProfile implements FacePamphletConstants {
	
	private String name;
	private GImage image;
	private String status;
	private ArrayList<String> friends;

	// Post-condition: Initializes a profile with the specified name, no image,
	// no status, and an empty friends list.
	public FacePamphletProfile(String name) {
		this.name = name;
		this.image = null;
		this.status = "";
		this.friends = new ArrayList<String>();
	}

	// Post-condition: Returns the name associated with the profile.
	public String getName() {
		return name;
	}

	// Post-condition: Returns the image associated with the profile.
	public GImage getImage() {
		return image;
	}

	// Post-condition: Sets the image associated with the profile.
	public void setImage(GImage image) {
		this.image = image;
	}

	// Post-condition: Returns the status associated with the profile.
	public String getStatus() {
		return status;
	}

	// Post-condition: Sets the status associated with the profile.
	public void setStatus(String status) {
		this.status = status;
	}

	/*
	 * Post-condition: Adds the specified friend to the profile's friends list
	 * if not already present. Returns true if the friend was added
	 * successfully, false if the friend was already in the list.
	 */
	public boolean addFriend(String friend) {
		if (!friends.contains(friend)) {
			friends.add(friend);
			return true;
		}
		return false;
	}

	/*
	 * Post-condition: Removes the specified friend from the profile's friends
	 * list if present. Returns true if the friend was removed
	 * successfully, false if the friend was not in the list.
	 */ 
	public boolean removeFriend(String friend) {
		if (friends.contains(friend)) {
			friends.remove(friend);
			return true;
		}
		return false;
	}

	// Post-condition: Returns an iterator over the names of the friends.
	public Iterator<String> getFriends() {
		return friends.iterator();
	}

	// Post-condition: Returns a string representation of the profile in the
	// format: "name (status): friend1, friend2, ..."
	public String toString() {
		String result = name;
		if (!status.equals("")) {
			result += " (" + status + ")";
		}
		result += ": ";
		
		if (!friends.isEmpty()) {
			for (int i = 0; i < friends.size() - 1; i++) {
				result += friends.get(i) + ", ";
			}
			result += friends.get(friends.size() - 1);
		}
		return result;
	}
}
