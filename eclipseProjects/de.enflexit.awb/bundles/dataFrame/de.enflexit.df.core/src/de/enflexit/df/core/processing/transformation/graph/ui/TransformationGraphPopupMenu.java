package de.enflexit.df.core.processing.transformation.graph.ui;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import de.enflexit.df.core.processing.transformation.graph.DataTableNode;
import de.enflexit.df.core.processing.transformation.graph.DataTableNodeDataSource;
import de.enflexit.df.core.processing.transformation.graph.DataTableNodeTransformationResult;
import de.enflexit.df.core.processing.transformation.graph.DataTransformationEdge;

/**
 * This class implements the popup menu for the transformation graph editor.
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class TransformationGraphPopupMenu implements ActionListener {
	
	private TransformationGraphEditorPanel editorPanel;
	
	private JMenuItem jMenuItemRemoveDataSource;
	private JMenuItem jMenuItemRemoveTransformation;

	/**
	 * Instantiates a new transformation graph popup menu.
	 * @param editorPanel the editor panel
	 */
	public TransformationGraphPopupMenu(TransformationGraphEditorPanel editorPanel) {
		this.editorPanel = editorPanel;
	}
	
	/**
	 * Gets the j menu item remove data source.
	 * @return the j menu item remove data source
	 */
	private JMenuItem getjMenuItemRemoveDataSource() {
		if (jMenuItemRemoveDataSource==null) {
			jMenuItemRemoveDataSource = new JMenuItem("Remove data source");
			jMenuItemRemoveDataSource.addActionListener(this);
		}
		return jMenuItemRemoveDataSource;
	}
	/**
	 * Gets the j menu item remove transformation.
	 * @return the j menu item remove transformation
	 */
	private JMenuItem getJMenuItemRemoveTransformation() {
		if (jMenuItemRemoveTransformation==null) {
			jMenuItemRemoveTransformation = new JMenuItem("Remove data transformation");
			jMenuItemRemoveTransformation.addActionListener(this);
		}
		return jMenuItemRemoveTransformation;
	}
	
	/**
	 * Shows the popup menu for a graph node.
	 * @param node the node
	 * @param component the component
	 * @param posX the x position
	 * @param posY the y position
	 */
	public void showNodePopupMenu(DataTableNode node, Component component, int posX, int posY) {
		JPopupMenu popupMenu = new JPopupMenu();
		if (node instanceof DataTableNodeDataSource) {
			popupMenu.add(this.getjMenuItemRemoveDataSource());
		} else if (node instanceof DataTableNodeTransformationResult) {
			popupMenu.add(this.getJMenuItemRemoveTransformation());
			popupMenu.addSeparator();

			JMenu subMenuTransformations = new JMenu("Add Transformation");
			subMenuTransformations.add(new JMenuItem("Select Columns"));
			subMenuTransformations.add(new JMenuItem("Filter Rows"));
			subMenuTransformations.add(new JMenuItem("Calculate Metrics"));
			
			popupMenu.add(subMenuTransformations);
			
		}
		popupMenu.show(component, posX, posY);
	}
	
	/**
	 * Shows the popup menu for a graph edge.
	 * @param edge the edge
	 * @param component the component
	 * @param posX the pos X
	 * @param posY the pos Y
	 */
	public void showEdgePopupMenu(DataTransformationEdge edge, Component component, int posX, int posY) {
		JPopupMenu popupMenu = new JPopupMenu();
		popupMenu.add(this.getJMenuItemRemoveTransformation());
		popupMenu.show(component, posX, posY);
		
	}

	/* (non-Javadoc)
	 * @see java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
	 */
	@Override
	public void actionPerformed(ActionEvent ae) {
		if (ae.getSource()==this.getJMenuItemRemoveTransformation() || ae.getSource()==this.getjMenuItemRemoveDataSource()) {
			this.editorPanel.removeSelectedElements();
		}
	}

}
