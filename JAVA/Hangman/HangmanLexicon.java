
/*
 * File: HangmanLexicon.java
 * -------------------------
 * This file contains a stub implementation of the HangmanLexicon
 * class that you will reimplement for Part III of the assignment.
 */
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class HangmanLexicon {
	private ArrayList<String> words;
	private int wordCount;

	// Post-condition: Reading words from HangmanLexicon.txt
	public HangmanLexicon() {
		words = new ArrayList<String>();
		try {
			BufferedReader reader = new BufferedReader(new FileReader("HangmanLexicon.txt"));
			String line;
			while ((line = reader.readLine()) != null) {
				words.add(line);
				wordCount++;
			}
			reader.close();
		} catch (IOException e) {
			// Doesn't let me write println("Sorry pal, couldn't read the
			// file");
		}
	}

	// Post-condition: Getting the word count.
	public int getWordCount() {
		return words.size();
	}

	// Post-condition: Getting the word.
	public String getWord(int index) {
		if (index >= 0 && index < wordCount) {
			return words.get(index);
		}
		return "Invalid Index";
	}
}