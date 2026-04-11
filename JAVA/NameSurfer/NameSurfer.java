
/*
 * File: NameSurfer.java
 * ---------------------
 * When it is finished, this program will implements the viewer for
 * the baby-name database described in the assignment handout.
 */

import acm.program.*;
import java.awt.event.*;
import javax.swing.*;

public class NameSurfer extends Program implements NameSurferConstants {
	private JLabel nameLabel;
	private JTextField nameField;
	private JButton graphButton;
	private JButton clearButton;

	private NameSurferGraph graph;
	private NameSurferDataBase database;

	// Post-condition: Initializes the JComponents and sets up the database and
	// graph.
	public void init() {
		initializeGraphAndDatabase();
		initializeJComponents();
		addActionListeners();
	}

	private void initializeGraphAndDatabase() {
		graph = new NameSurferGraph();
		add(graph, CENTER);
		database = new NameSurferDataBase(NAMES_DATA_FILE);
	}

	private void initializeJComponents() {
		nameLabel = new JLabel("Name: ");
		add(nameLabel, SOUTH);

		nameField = new JTextField(20);
		add(nameField, SOUTH);
		nameField.addActionListener(this);

		graphButton = new JButton("Graph");
		add(graphButton, SOUTH);

		clearButton = new JButton("Clear");
		add(clearButton, SOUTH);
	}

	// Post-condition: Processes the user actions.
	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();
		if (cmd.equals("Graph") || e.getSource() == nameField) {
			processGraphRequest();
		} else if (cmd.equals("Clear")) {
			graph.clear();
		}
	}

	private void processGraphRequest() {
		String name = nameField.getText();
		if (!name.equals("")) {
			NameSurferEntry entry = database.findEntry(name);
			if (entry != null) {
				graph.addEntry(entry);
			} else {
				println("Name not found: " + name);
			}
		}
	}
}
