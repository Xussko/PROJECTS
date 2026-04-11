
/*
 * File: FacePamphletDatabase.java
 * -------------------------------
 * This class keeps track of the profiles of all users in the
 * FacePamphlet application.  Note that profile names are case
 * sensitive, so that "ALICE" and "alice" are NOT the same name.
 */

import java.util.*;

public class FacePamphletDatabase implements FacePamphletConstants {

	private HashMap<String, FacePamphletProfile> profiles;

	// Post-condition: Initializes an empty database for storing profiles.
	public FacePamphletDatabase() {
		profiles = new HashMap<>();
	}

	// Post-condition: Adds a profile to the database. If a profile with the
	// same name exists, it is replaced.
	public void addProfile(FacePamphletProfile profile) {
		profiles.put(profile.getName(), profile);
	}

	// Post-condition: Retrieves the profile with the specified name.
	public FacePamphletProfile getProfile(String name) {
		return profiles.get(name);
	}

	// Post-condition: Deletes the profile with the specified name and removes
	// it from friends' lists.
	public void deleteProfile(String name) {
		FacePamphletProfile profileToDelete = profiles.get(name);
		if (profileToDelete != null) {
			removeProfileFromFriends(name, profileToDelete);
			removeProfileFromDatabase(name);
		}
	}

	// Post-condition: Removes the profile from the database.
	private void removeProfileFromDatabase(String name) {
		profiles.remove(name);
	}

	// Post-condition: Removes the specified profile from the friends lists of
	// its friends.
	private void removeProfileFromFriends(String name, FacePamphletProfile profileToDelete) {
		Iterator<String> friendsIterator = profileToDelete.getFriends();
		while (friendsIterator.hasNext()) {
			String friendName = friendsIterator.next();
			FacePamphletProfile friendProfile = profiles.get(friendName);
			if (friendProfile != null) {
				friendProfile.removeFriend(name);
			}
		}
	}

	// Post-condition: Returns true if the database contains a profile with the
	// specified name.
	public boolean containsProfile(String name) {
		return profiles.containsKey(name);
	}
}
