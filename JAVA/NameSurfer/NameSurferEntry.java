/*
 * File: NameSurferEntry.java
 * --------------------------
 * This class represents a single entry in the database.  Each
 * NameSurferEntry contains a name and a list giving the popularity
 * of that name for each decade stretching back to 1900.
 */

import acm.util.*;
import java.util.*;

public class NameSurferEntry implements NameSurferConstants {
	private String name;
	private int[] ranks;

	//Post-condition: Sets up the name and ranks array from the line.
	public NameSurferEntry(String line) {
		String[] parts = line.split(" ");
		name = parts[0];
		ranks = new int[NDECADES];
		for(int i = 1; i < parts.length; i++){
			ranks[i - 1] = Integer.parseInt(parts[i]);
		}
	}

	public String getName() {
		return name;
	}

	//Post-condition: Returns the rank for the given decade, or 0 if out of bounds.
	public int getRank(int decade) {	
		int index = (decade - START_DECADE) / 10;
		if (index >= 0 && index < NDECADES) {
			return ranks[index];
		}
		return 0;
	}

	//Post-condition: Builds and returns the string representation of the entry.
	public String toString() {
		StringBuilder result = new StringBuilder();
		result.append(name).append(" [");
		for(int i = 0; i < ranks.length; i++){
			result.append(ranks[i]);
			if(i < ranks.length - 1){
				result.append(" ");
			}
		}
		result.append("]");
		return result.toString();
	}
}

