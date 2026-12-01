package de.enflexit.df.core.charts;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Ellipse2D;
import java.time.ZoneId;

import org.jfree.chart.plot.DefaultDrawingSupplier;

/**
 * This class provides several helper methods to create different chart representations from TableSaw tables.
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class ChartHelper {
	
	public static ZoneId DEFAULT_TIME_ZONE = ZoneId.systemDefault();
	
	public static final Color[] DEFAULT_CHART_COLORS = {
			new Color(91, 155, 213), 
			new Color(237, 125, 49), 
			new Color(255, 192, 0), 
			new Color(165, 165, 165), 
			new Color(68, 114, 196), 
			new Color(112, 173, 71), 
			new Color(37, 94, 145), 
			new Color(158, 72, 14), 
			new Color(99, 99, 99), 
			new Color(153, 115, 0)
		};
	
	private static final float DEFAULT_CHART_LINE_WIDTH = 1.5f;
	
	
	/**
	 * Creates the default drawing supplier with the AWB chart colors.
	 * @return the drawing supplier
	 */
	public static DefaultDrawingSupplier createDrawingSupplier() {
		return new DefaultDrawingSupplier(
				DEFAULT_CHART_COLORS,
				DefaultDrawingSupplier.DEFAULT_OUTLINE_PAINT_SEQUENCE,
				new Stroke[] { new BasicStroke(DEFAULT_CHART_LINE_WIDTH) },                       // line width for all series
				DefaultDrawingSupplier.DEFAULT_OUTLINE_STROKE_SEQUENCE,
				new Shape[] { new Ellipse2D.Double(-3.0, -3.0, 6.0, 6.0) });  // circles as points
	}
	
}
