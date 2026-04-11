/*
 * File: NameSurferGraph.java
 * ---------------------------
 * This class represents the canvas on which the graph of
 * names is drawn. This class is responsible for updating
 * (redrawing) the graphs whenever the list of entries changes or the window is resized.
 */

import acm.graphics.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.awt.*;

public class NameSurferGraph extends GCanvas implements NameSurferConstants, ComponentListener {
	private List<NameSurferEntry> entries;
	private static final Color[] COLORS = { Color.BLACK, Color.RED, Color.BLUE, Color.MAGENTA };

	//Post-condition: Initializes the graph and prepares it to display entries.
	public NameSurferGraph() {
		addComponentListener(this);
		entries = new ArrayList<>();
		update();
	}

	public void clear() {
		entries.clear();
		update();
	}

	public void addEntry(NameSurferEntry entry) {
		entries.add(entry);
		update();
	}

	public void update() {
		removeAll();
		drawBackgroundGrid();
		drawDataLines();
	}

	private void drawBackgroundGrid() {
		double width = getWidth();
		double height = getHeight();
		double decadeWidth = width / NDECADES;
		for (int i = 0; i <= NDECADES; i++) {
			double x = i * decadeWidth;
			add(new GLine(x, 0, x, height));
			if (i < NDECADES) {
				int decade = START_DECADE + (i * 10);
				GLabel label = new GLabel(String.valueOf(decade));
				add(label, x + 2, height - GRAPH_MARGIN_SIZE / 3);
			}
		}
		add(new GLine(0, GRAPH_MARGIN_SIZE, width, GRAPH_MARGIN_SIZE));
		add(new GLine(0, height - GRAPH_MARGIN_SIZE, width, height - GRAPH_MARGIN_SIZE));
	}

	private void drawDataLines() {
		double width = getWidth();
		double height = getHeight();
		double decadeWidth = width / NDECADES;
		for (int i = 0; i < entries.size(); i++) {
			NameSurferEntry entry = entries.get(i);
			Color color = COLORS[i % COLORS.length];
			drawEntry(entry, color, decadeWidth, height);
		}
	}

	//Pre-condition: A valid entry, color, decade width, and graph height are provided.
    //Post-condition: Draws the data lines and labels for a single entry.
	private void drawEntry(NameSurferEntry entry, Color color, double decadeWidth, double height) {
		double x1, y1, x2, y2;
		for (int i = 0; i < NDECADES; i++) {
			x1 = i * decadeWidth;
			int decade = START_DECADE + i * 10;
	        int rank = entry.getRank(decade);
			y1 = getYCoordinate(rank, height);
			if (i < NDECADES - 1) {
				x2 = (i + 1) * decadeWidth;
				int nextRank = entry.getRank(decade + 10);
				y2 = getYCoordinate(nextRank, height);
				GLine line = new GLine(x1, y1, x2, y2);
	            line.setColor(color);
	            add(line);
			}
			String label = entry.getName() + " ";
			if (rank == 0) {
			    label += "*";
			} else {
			    label += rank;
			}
			GLabel gLabel = new GLabel(label, x1 + 2, y1 - 2);
			gLabel.setColor(color);
			add(gLabel);
		}
	}

	//Post-condition: Returns the y-coordinate for a given rank.
	private double getYCoordinate(int rank, double height) {
		if (rank == 0){ 
			return height - GRAPH_MARGIN_SIZE;
		}
		return GRAPH_MARGIN_SIZE + (height - 2 * GRAPH_MARGIN_SIZE) * rank / MAX_RANK;	
	}

	public void componentHidden(ComponentEvent e) { }
	public void componentMoved(ComponentEvent e) { }
	public void componentResized(ComponentEvent e) { update(); }
	public void componentShown(ComponentEvent e) { }
}
