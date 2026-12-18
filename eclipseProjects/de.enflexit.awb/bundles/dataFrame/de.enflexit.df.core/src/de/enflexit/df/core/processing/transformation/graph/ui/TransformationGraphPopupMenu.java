package de.enflexit.df.core.processing.transformation.graph.ui;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import de.enflexit.df.core.processing.transformation.AbstractDataTransformation.InputType;
import de.enflexit.df.core.processing.transformation.DataTransformationRegistry;
import de.enflexit.df.core.processing.transformation.DataTransformationService;
import de.enflexit.df.core.processing.transformation.graph.DataTableNode;
import de.enflexit.df.core.processing.transformation.graph.DataTableNodeDataSource;
import de.enflexit.df.core.processing.transformation.graph.DataTableNodeTransformationResult;
import de.enflexit.df.core.processing.transformation.graph.DataTransformationEdge;

/**
 * This class implements the popup menu for the transformation graph editor.
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class TransformationGraphPopupMenu implements ActionListener {
	
	private TransformationGraphEditorPanel graphEditorPanel;
	
	private JMenuItem jMenuItemRemoveDataSource;
	private JMenuItem jMenuItemRemoveTransformation;

	/**
	 * Instantiates a new transformation graph popup menu.
	 * @param editorPanel the editor panel
	 */
	public TransformationGraphPopupMenu(TransformationGraphEditorPanel editorPanel) {
		this.graphEditorPanel = editorPanel;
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
			popupMenu.add(this.buildTransformationsSubMenu());
			
		}
		popupMenu.show(component, posX, posY);
	}
	
	/**
	 * Builds the transformations sub menu.
	 * @return the sub menu
	 */
	private JMenu buildTransformationsSubMenu() {
		InputType inputType = this.graphEditorPanel.getSelectionController().getSelectedNodes().size()>1 ? InputType.MULTI_TABLE : InputType.SINGLE_TABLE;
		List<DataTransformationService> transformationsToAdd = this.getTransformationsWithInputType(inputType);
		
		JMenu subMenuTransformations = new JMenu("Add Transformation");
		for (DataTransformationService transformation : transformationsToAdd) {
			JMenuItem transformationItem = new JMenuItem(transformation.getName());
			transformationItem.addActionListener(new ActionListener() {
				
				/* (non-Javadoc)
				 * @see java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
				 */
				@Override
				public void actionPerformed(ActionEvent ae) {
					TransformationGraphPopupMenu.this.createNewTransformation(transformation);
				}
			});
			
			subMenuTransformations.add(transformationItem);
		}
		return subMenuTransformations;
	}
	
	/**
	 * Creates a new transformation based on the current selection.
	 * @param transformationService the transformation service
	 */
	private void createNewTransformation(DataTransformationService transformationService) {
		List<DataTableNode> inputNodes = new ArrayList<DataTableNode>(this.graphEditorPanel.getSelectionController().getSelectedNodes());
		this.graphEditorPanel.createNewDataTransformation(inputNodes, transformationService);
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
			this.graphEditorPanel.removeSelectedElements();
		}
	}
	
	/**
	 * Gets the transformations with the specified input type (either single table or multiple tables).
	 * @param inputType the input type
	 * @return the transformations with input type
	 */
	private List<DataTransformationService> getTransformationsWithInputType(InputType inputType){
		ArrayList<DataTransformationService> matchingTransformations = new ArrayList<DataTransformationService>();
		List<DataTransformationService> allTransformations = DataTransformationRegistry.getInstance().getKnownDataTransformations();
		for (DataTransformationService transformation : allTransformations) {
			if (transformation.getInputType()==inputType) {
				matchingTransformations.add(transformation);
			}
		}
		return matchingTransformations;
	}

}
