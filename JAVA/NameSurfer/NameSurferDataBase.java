/*
 * File: NameSurferDataBase.java
 * -----------------------------
 * This class keeps track of the complete database of names.
 * The constructor reads in the database from a file, and
 * the only public method makes it possible to look up a
 * name and get back the corresponding NameSurferEntry.
 * Names are matched independent of case, so that "Eric"
 * and "ERIC" are the same names.
 */
import java.io.*;
import java.util.*;
import acm.util.*;

public class NameSurferDataBase implements NameSurferConstants {
	private Map<String, NameSurferEntry> nameDatabase;

	//Post-condition: Initializes the database by reading entries from the file.
	public NameSurferDataBase(String filename) {
		nameDatabase = new HashMap<String, NameSurferEntry>();
        try {
            BufferedReader rd = new BufferedReader(new FileReader(filename));
            while (true) {
                String line = rd.readLine();
                if (line == null) break;
                NameSurferEntry entry = new NameSurferEntry(line);
                nameDatabase.put(entry.getName().toLowerCase(), entry);
            }
            rd.close();
        } catch (IOException ex) {
            throw new ErrorException("Error reading file: " + filename);
        }
	}

	//Post-condition: Returns the NameSurferEntry for the name.
	public NameSurferEntry findEntry(String name) {
		  return nameDatabase.get(name.toLowerCase());
	}
}

