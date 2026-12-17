package de.enflexit.df.core.processing.transformation.graph.ui;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.swing.SwingUtilities;

import de.enflexit.df.core.processing.transformation.graph.DataTableNode;
import de.enflexit.df.core.processing.transformation.graph.DataTransformationEdge;
import edu.uci.ics.jung.algorithms.layout.Layout;
import edu.uci.ics.jung.visualization.Layer;
import edu.uci.ics.jung.visualization.VisualizationViewer;
import edu.uci.ics.jung.visualization.picking.PickedState;

/**
 * {@link MouseAdapter} implementation for the transformation graph.
 * 
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class TransformationGraphMouseAdapter extends MouseAdapter {
	
	// --- Below this distance, a drag will be ignored, to prevent problems with minimal movements during clicks
	private static final int MIN_DISTANCE_FOR_DRAG = 3;

	private TransformationGraphEditorPanel graphEditorPanel;

	private int activeMouseButton = MouseEvent.NOBUTTON;

	private Point pressPoint;
	private Point panPoint;

	private boolean leftDrag;
	private boolean rightDrag;

	private boolean additiveSelection;
	private boolean popupTriggerDetected;

	private Rectangle selectionRectangle;

	private Set<DataTableNode> nodesToMove;
	private Map<DataTableNode, Point2D> originalNodePositions;
	private Point2D dragOffset;
	private DataTableNode draggedNode;

	private TransformationGraphPopupMenu popupMenu;

	public TransformationGraphMouseAdapter(TransformationGraphEditorPanel graphEditorPanel) {
		this.graphEditorPanel = graphEditorPanel;
	}

	/*
	 * (non-Javadoc)
	 * @see java.awt.event.MouseAdapter#mousePressed(java.awt.event.MouseEvent)
	 */
	@Override
	public void mousePressed(MouseEvent me) {
		
		// --- Check if the context menu was triggered --------------
		if (me.isPopupTrigger()) {
			this.popupTriggerDetected = true;
			return;
		}
	
		this.pressPoint = me.getPoint();
	
		// --- Only left mouse button triggers drag -------
		if (SwingUtilities.isLeftMouseButton(me)) {
			this.activeMouseButton = MouseEvent.BUTTON1;
			this.leftDrag = false;
			this.additiveSelection = me.isControlDown();
	
			DataTableNode nodeClicked = this.getNodeAt(me);
			
			if (nodeClicked != null) {
				PickedState<DataTableNode> pickedNodes = this.getVisualizationViewer().getPickedVertexState();
				
				// --- Node currently not selected, control not pressed -> select this node only --
				if (pickedNodes.isPicked(nodeClicked)==false && this.additiveSelection==false) {
					this.clearSelection();
					this.graphEditorPanel.getSelectionController().selectNode(nodeClicked, false);
				
				// --- Control pressed -> add to or remove from existing selection ---------------- 
				} else if (this.additiveSelection==true) {
					boolean selected = pickedNodes.isPicked(nodeClicked);
					this.graphEditorPanel.getSelectionController().selectNode(nodeClicked, true);
					
					if (selected==true) {
						this.draggedNode = null;
	                    return;
					}
				}
				
				// --- Prepare for a possible drag event ----------------------
				if (pickedNodes.isPicked(nodeClicked)) {
	                this.draggedNode = nodeClicked;
	                this.nodesToMove = new HashSet<>(pickedNodes.getPicked());
	                this.prepareNodeDrag(me);
	            }
				
			}
			
		} else if (SwingUtilities.isRightMouseButton(me)) {
			this.activeMouseButton = MouseEvent.BUTTON3;
			this.rightDrag = false;
			this.panPoint = me.getPoint();
		}
	}

	/*
	 * (non-Javadoc)
	 * @see java.awt.event.MouseAdapter#mouseDragged(java.awt.event.MouseEvent)
	 */
	@Override
	public void mouseDragged(MouseEvent me) {
		
		if (this.pressPoint == null) return;
		
		// --- Left button, drag node or draw selection rectangle ---
		if (this.activeMouseButton==MouseEvent.BUTTON1) {
			
			// --- Is a drag happening actually? --------------------
			if (this.leftDrag==false && this.pressPoint.distance(me.getPoint())>MIN_DISTANCE_FOR_DRAG) {
				this.leftDrag = true;
			}
			if (this.leftDrag==false) return;
			
			if (this.draggedNode!=null) {
				this.moveSelectedNodes(me);
			} else {
				this.selectionRectangle = this.createSelectionRectangle(this.pressPoint, me.getPoint());
				this.graphEditorPanel.getSelectionRectanglePainter().setRectangle(this.selectionRectangle);
			}
			
			this.getVisualizationViewer().repaint();
			
		// --- Right button, move the graph -------------------------
		} else if (this.activeMouseButton==MouseEvent.BUTTON3) {
			if (this.rightDrag ==false && this.pressPoint.distance(me.getPoint())>MIN_DISTANCE_FOR_DRAG) {
				this.rightDrag = true;
			}
			
			if (this.rightDrag==true && this.panPoint!=null) {
				int dx = me.getX() - this.panPoint.x;
				int dy = me.getY() - this.panPoint.y;
				this.getVisualizationViewer().getRenderContext().getMultiLayerTransformer().getTransformer(Layer.VIEW).translate(dx, dy);
				this.panPoint = me.getPoint();
				this.getVisualizationViewer().repaint();
			}
		}
	}

	/*
	 * (non-Javadoc)
	 * @see java.awt.event.MouseAdapter#mouseReleased(java.awt.event.MouseEvent)
	 */
	@Override
	public void mouseReleased(MouseEvent me) {
		
		if (this.activeMouseButton==MouseEvent.BUTTON1) {
			
			// --- Mouse released after creating a selection rectangle --------
			if (this.leftDrag==true && this.draggedNode==null && this.selectionRectangle!=null) {
				// --- Select all nodes inside the rectangle ------------------
				this.graphEditorPanel.getSelectionController().selectNodesInRectangle(this.selectionRectangle, this.additiveSelection);
			}
		} else if (this.activeMouseButton==MouseEvent.BUTTON3) {
			// --- Check for popup trigger (depending on the system it's either triggered by mousePressed or mouseReleased).
			this.popupTriggerDetected |= me.isPopupTrigger();
			if (this.rightDrag==false && this.popupTriggerDetected==true) {
				this.handlePopupTrigger(me);
			}
		}
	
		// --- Reset several state variables ------------------------
		this.activeMouseButton = MouseEvent.NOBUTTON;
	
		this.pressPoint = null;
		this.panPoint = null;
	
		this.draggedNode = null;
		this.dragOffset = null;
		this.nodesToMove = null;
		this.originalNodePositions = null;
	
		this.leftDrag = false;
		this.rightDrag = false;
	
		this.selectionRectangle = null;
		this.graphEditorPanel.getSelectionRectanglePainter().setRectangle(null);
		
		this.popupTriggerDetected = false;
	
		// --- Trigger repaint --------------------------------------
		this.getVisualizationViewer().repaint();
		
	}

	/*
	 * (non-Javadoc)
	 * @see java.awt.event.MouseAdapter#mouseClicked(java.awt.event.MouseEvent)
	 */
	@Override
	public void mouseClicked(MouseEvent me) {
		
		// --- Handle left clicks only ------------------------------ 
		if (SwingUtilities.isLeftMouseButton(me) == false) return;
		
		boolean toggleMode = me.isControlDown();

		// --- Node clicked -----------------------------------------
		DataTableNode nodeClicked = this.getNodeAt(me);
		if (nodeClicked != null) {
			if (this.graphEditorPanel.getSelectionController().isSelected(nodeClicked)) {
	            this.graphEditorPanel.showGraphElementDetails(nodeClicked);
	        } else if (nodeClicked.equals(this.graphEditorPanel.getFocusedGraphElement())) {
	            this.graphEditorPanel.clearGraphElementDetails();
	        }
			return;
		}

		// --- Edge clicked -----------------------------------------
		DataTransformationEdge edgeClicked = this.getEdgeAt(me);
		if (edgeClicked != null) {

			this.graphEditorPanel.getSelectionController().selectEdge(edgeClicked, toggleMode);

	        if (this.graphEditorPanel.getSelectionController().isSelected(edgeClicked)) {
	            this.graphEditorPanel.showGraphElementDetails(edgeClicked);
	        } else if (edgeClicked.equals(this.graphEditorPanel.getFocusedGraphElement())) {
	            this.graphEditorPanel.clearGraphElementDetails();
	        }
	        return;

		}
		
		// --- Background clicked -----------------------------------
		if (toggleMode==false) {
			this.clearSelection();
		}

//		this.getVisViewer().repaint();
	}

	/**
	 * Prepares for a possible node drag.
	 * @param me the me
	 */
	private void prepareNodeDrag(MouseEvent me) {
		
		// --- Determine the offset between the click position and the actual layout position of the clicked node
		Layout<DataTableNode, DataTransformationEdge> layout = this.getVisualizationViewer().getGraphLayout();
		Point2D mouseLayout = this.getVisualizationViewer().getRenderContext().getMultiLayerTransformer().inverseTransform(me.getPoint());
		Point2D nodePosition = layout.apply(this.draggedNode);
		this.dragOffset = new Point2D.Double(mouseLayout.getX() - nodePosition.getX(),mouseLayout.getY() - nodePosition.getY());
		
		// --- Remember the original positions of the nodes ---------
		this.originalNodePositions = new HashMap<>();
		for (DataTableNode node : this.nodesToMove) {
			Point2D position = layout.apply(node);
			this.originalNodePositions.put(node, new Point2D.Double(position.getX(), position.getY()));
		}
	}

	/**
	 * Gets the node at the location of the provided MouseEvent.
	 * @param me the mouse event
	 * @return the node
	 */
	private DataTableNode getNodeAt(MouseEvent me) {
		return this.getVisualizationViewer().getPickSupport().getVertex(this.getVisualizationViewer().getGraphLayout(), me.getX(), me.getY());
	}
	
	/**
	 * Gets the edge at the location of the provided MouseEvent.
	 * @param me the mouse event
	 * @return the edge
	 */
	private DataTransformationEdge getEdgeAt(MouseEvent me) {

	    return this.getVisualizationViewer().getPickSupport().getEdge(
	        this.getVisualizationViewer().getGraphLayout(),
	        me.getX(),
	        me.getY()
	    );
	}
	
	/**
	 * Creates a selection rectangle, defined by the specified points.
	 * @param p1 the first point
	 * @param p2 the second point
	 * @return the rectangle
	 */
	private Rectangle createSelectionRectangle(Point p1, Point p2) {
		int x = Math.min(p1.x, p2.x);
		int y = Math.min(p1.y, p2.y);
		int width = Math.abs(p2.x - p1.x);
		int height = Math.abs(p2.y - p1.y);
		return new Rectangle(x, y, width, height);
	}

	/**
	 * Clears the current selection.
	 */
	private void clearSelection() {
		this.graphEditorPanel.getSelectionController().clearSelection();
		this.graphEditorPanel.clearGraphElementDetails();;
	}

	/**
	 * Moves all currently selected nodes.
	 * @param me the me
	 */
	private void moveSelectedNodes(MouseEvent me) {
		
		// --- Determine the distance between the current mouse position and the reference node's original position
		Point2D mouseLayoutPosition = this.getVisualizationViewer().getRenderContext().getMultiLayerTransformer().inverseTransform(me.getPoint());
		Point2D originalAnchor = this.originalNodePositions.get(this.draggedNode);
		double newAnchorX = mouseLayoutPosition.getX() - this.dragOffset.getX();
		double newAnchorY = mouseLayoutPosition.getY() - this.dragOffset.getY();
		double dx = newAnchorX - originalAnchor.getX();
	    double dy = newAnchorY - originalAnchor.getY();
	    
	    // --- Move all selected nodes accordingly ----------------------------
	    Layout<DataTableNode, DataTransformationEdge> layout = this.getVisualizationViewer().getGraphLayout();
		for (Map.Entry<DataTableNode, Point2D> entry : this.originalNodePositions.entrySet()) {
			Point2D original = entry.getValue();
			Point2D newPosition = new Point2D.Double(original.getX() + dx, original.getY() + dy);
			layout.setLocation(entry.getKey(), newPosition);
			entry.getKey().setPosition(new Point2D.Double(newPosition.getX(), newPosition.getY()));
		}
		
		this.graphEditorPanel.setGraphChanged(true);
	}
	
	/**
	 * Gets the visualization viewer.
	 * @return the visualization viewer
	 */
	private VisualizationViewer<DataTableNode, DataTransformationEdge> getVisualizationViewer() {
		return this.graphEditorPanel.getVisualizationViewer();
	};

	/**
	 * Handles the popup menu trigger event.
	 * @param me the {@link MouseEvent} that triggered the popup men.
	 */
	private void handlePopupTrigger(MouseEvent me) {

		if (!me.isPopupTrigger()) {
			return;
		}

		// --- Determine if a node was clicked ------------
		DataTableNode node = this.getVisualizationViewer().getPickSupport().getVertex(this.getVisualizationViewer().getGraphLayout(), me.getX(), me.getY());
		if (node != null) {
			// --- Set selection state --------------------
			if (this.graphEditorPanel.getSelectionController().isSelected(node)==false) {
				this.graphEditorPanel.getSelectionController().selectNode(node, false);
			}

			// --- Show details view and popup ------------
			this.graphEditorPanel.showGraphElementDetails(node);
			this.getPopupMenu().showNodePopupMenu(node, me.getComponent(), me.getX(), me.getY());
			return;
		}

		// --- Determine if an edge was clicked -------------
		DataTransformationEdge edge = this.getVisualizationViewer().getPickSupport().getEdge(this.getVisualizationViewer().getGraphLayout(), me.getX(), me.getY());
		if (edge != null) {
			// --- Set selection state --------------------
			if (this.graphEditorPanel.getSelectionController().isSelected(edge)==false) {
				this.graphEditorPanel.getSelectionController().selectEdge(edge, false);
			}
			
			// --- Show details view and popup ------------
			this.graphEditorPanel.showGraphElementDetails(edge);
			this.getPopupMenu().showEdgePopupMenu(edge, me.getComponent(), me.getX(), me.getY());
			return;
		}

		this.graphEditorPanel.clearGraphElementDetails();
	}

	/**
	 * Gets the popup menu.
	 * @return the popup menu
	 */
	private TransformationGraphPopupMenu getPopupMenu() {
		if (popupMenu == null) {
			popupMenu = new TransformationGraphPopupMenu(this.graphEditorPanel);
		}
		return popupMenu;
	}

}
