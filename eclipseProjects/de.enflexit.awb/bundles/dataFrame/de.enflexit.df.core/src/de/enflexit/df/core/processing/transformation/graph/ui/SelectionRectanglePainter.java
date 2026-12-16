package de.enflexit.df.core.processing.transformation.graph.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import edu.uci.ics.jung.visualization.VisualizationServer;

/**
 * This Paintable implementation draws a selection rectangle into a JUNG visualization viewer.  
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class SelectionRectanglePainter implements VisualizationServer.Paintable {
	
	private Rectangle rectangle;

    /**
     * Sets the rectangle to draw.
     * @param rectangle the new rectangle
     */
	public void setRectangle(Rectangle rectangle) {
		this.rectangle = rectangle;
	}

	/* (non-Javadoc)
	 * @see edu.uci.ics.jung.visualization.VisualizationServer.Paintable#paint(java.awt.Graphics)
	 */
	@Override
	public void paint(Graphics graphics) {
		if (this.rectangle == null) {
			return;
		}

		Graphics2D g2 = (Graphics2D) graphics.create();

		try {
			// --- Filling ----------------------
			g2.setColor(new Color(70, 130, 220, 40));
			g2.fill(this.rectangle);

			// --- Border -----------------------
			g2.setColor(new Color(70, 130, 220));
			g2.setStroke(new BasicStroke(1.0f));
			g2.draw(this.rectangle);

		} finally {
			g2.dispose();
		}

	}

	/* (non-Javadoc)
	 * @see edu.uci.ics.jung.visualization.VisualizationServer.Paintable#useTransform()
	 */
	@Override
	public boolean useTransform() {
		return false;
	}

}
