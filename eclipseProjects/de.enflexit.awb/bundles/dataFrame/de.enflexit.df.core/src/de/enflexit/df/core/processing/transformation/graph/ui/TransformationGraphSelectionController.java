package de.enflexit.df.core.processing.transformation.graph.ui;

import java.awt.Rectangle;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import de.enflexit.df.core.processing.transformation.graph.DataTableNode;
import de.enflexit.df.core.processing.transformation.graph.DataTransformationEdge;
import edu.uci.ics.jung.algorithms.layout.Layout;
import edu.uci.ics.jung.visualization.VisualizationViewer;
import edu.uci.ics.jung.visualization.picking.PickedState;

/**
 * This class handles the selection of graph elements in a transformation graph.
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class TransformationGraphSelectionController {
	
	private final VisualizationViewer<DataTableNode, DataTransformationEdge> visualizationViewer;

	/**
	 * Instantiates a new transformation graph selection controller.
	 * @param visualizationViewer the visualization viewer
	 */
	public TransformationGraphSelectionController(VisualizationViewer<DataTableNode, DataTransformationEdge> visualizationViewer) {
		this.visualizationViewer = visualizationViewer;
	}
	
	/**
	 * Gets the picked nodes.
	 * @return the picked nodes
	 */
	private PickedState<DataTableNode> getPickedNodes() {
		return this.visualizationViewer.getPickedVertexState();
	}

	/**
	 * Gets the picked edges.
	 * @return the picked edges
	 */
	private PickedState<DataTransformationEdge> getPickedEdges() {
		return this.visualizationViewer.getPickedEdgeState();
	}
	
	/**
	 * Selects a node. If in toggle mode, it will be added to or removed from the selection. Otherwise, it will be selected as a single element.
	 * @param node the node
	 * @param toggle the toggle
	 */
	public void selectNode(DataTableNode node, boolean toggle) {

		if (node == null) return;
		
		// --- If not in toggle mode, clear the previous selection --
		if (toggle==false) {
			this.clearSelection();
		}

		// --- If in toggle mode, invert the selection, otherwise just set selected
		boolean selected = this.getPickedNodes().isPicked(node);
		this.getPickedNodes().pick(node, toggle ? !selected : true);
		this.repaint();
	}

	/**
	 * Selects an edge. If in toggle mode, it will be added to or removed from the selection. Otherwise, it will be selected as a single element.
	 * @param edge the edge
	 * @param toggle the toggle
	 */
	public void selectEdge(DataTransformationEdge edge, boolean toggle) {

		if (edge == null) return;

		// --- If not in toggle mode, clear the previous selection --
		if (toggle==false) {
			this.clearSelection();
		}

		// --- If in toggle mode, invert the selection, otherwise just set selected
		boolean selected = this.getPickedEdges().isPicked(edge);
		this.getPickedEdges().pick(edge, toggle ? !selected : true);
		this.repaint();
	}
	
	/**
	 * Selects all elements in the specified rectangle.
	 * @param rectangle the rectangle
	 * @param extend determines if a previous selection will be extended or replaced.
	 */
	public void selectNodesInRectangle(Rectangle rectangle, boolean extend) {

		if (extend==false) {
			this.clearSelection();
		}

		Layout<DataTableNode, DataTransformationEdge> layout = this.visualizationViewer.getGraphLayout();
		Collection<DataTableNode> nodes = this.visualizationViewer.getPickSupport().getVertices(layout, rectangle);

		for (DataTableNode node : nodes) {
			this.getPickedNodes().pick(node, true);
		}

		this.repaint();
	}

	/**
	 * Clears the complete selection.
	 */
	public void clearSelection() {
		this.getPickedNodes().clear();
		this.getPickedEdges().clear();
		this.repaint();
	}
	/**
	 * Returns all currently selected nodes.
	 */
	public Set<DataTableNode> getSelectedNodes() {
		return new HashSet<>(this.getPickedNodes().getPicked());
	}

	/**
	 * Returns all currently selected edges.
	 */
	public Set<DataTransformationEdge> getSelectedEdges() {
		return new HashSet<>(this.getPickedEdges().getPicked());
	}

	/**
	 * Checks whether at least one element is selected.
	 */
	public boolean hasSelection() {
		return this.getPickedNodes().getPicked().isEmpty()==false || this.getPickedEdges().getPicked().isEmpty()==false;
	}
	/**
	 * Checks if the provided node is selected.
	 * @param node the node
	 * @return true, if is selected
	 */
	public boolean isSelected(DataTableNode node) {
		return node!=null && this.getPickedNodes().isPicked(node);
	}
	
	/**
	 * Checks if the provided edge is selected.
	 * @param edge the edge
	 * @return true, if is selected
	 */
	public boolean isSelected(DataTransformationEdge edge) {
		return edge!=null && this.getPickedEdges().isPicked(edge);
	}

	/**
	 * Repaints the graph.
	 */
	private void repaint() {
		this.visualizationViewer.repaint();
	}

}
