package de.enflexit.df.core.processing.transformation.graph.ui;

import javax.swing.JPanel;
import java.awt.GridBagLayout;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

import java.awt.GridBagConstraints;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Insets;
import java.util.ArrayList;

import javax.swing.JScrollPane;
import javax.swing.tree.DefaultMutableTreeNode;

import de.enflexit.common.swing.AwbLookAndFeelAdjustments;
import de.enflexit.common.swing.CheckBoxList;
import de.enflexit.common.swing.CheckBoxListSelectionEvent;
import de.enflexit.common.swing.CheckBoxListSelectionListener;
import de.enflexit.df.core.dataSources.DefaultDataSource;
import de.enflexit.df.core.dataSources.integration.AbstractDataSourceDTNO;
import de.enflexit.df.core.model.DataController;
import de.enflexit.df.core.model.treeNode.DTNO_Base;

/**
 * This panel provides a list of data sources from the current workbook, and allows to
 * select and deselect them to specify the starting nodes of a transformation graph.
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class DataSourceSelectionPanel extends JPanel implements CheckBoxListSelectionListener<AbstractDataSourceDTNO<?>>{
	
	private static final long serialVersionUID = -2860160566604926918L;
	
	private JLabel jLabelHeader;
	private JScrollPane scrollPane;
	private CheckBoxList<AbstractDataSourceDTNO<?>> jListSourceTables;
	private DefaultListModel<AbstractDataSourceDTNO<?>> dataSourcesListModel;
	
	private DataController dataController;
	private TransformationGraphEditorPanel parentEditor;
	
	private boolean pauseSelectionListener;
	
	/**
	 * Instantiates a new j panel source table selection.
	 */
	public DataSourceSelectionPanel(DataController dataController, TransformationGraphEditorPanel parentEditor) {
		this.dataController = dataController;
		this.parentEditor = parentEditor;
		initialize();
	}
	
	/**
	 * Initializes the UI components.
	 */
	private void initialize() {
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[]{0, 0};
		gridBagLayout.rowHeights = new int[]{0, 0, 0};
		gridBagLayout.columnWeights = new double[]{1.0, Double.MIN_VALUE};
		gridBagLayout.rowWeights = new double[]{0.0, 1.0, Double.MIN_VALUE};
		setLayout(gridBagLayout);
		GridBagConstraints gbc_jScrollPaneSourceTableList = new GridBagConstraints();
		gbc_jScrollPaneSourceTableList.anchor = GridBagConstraints.WEST;
		gbc_jScrollPaneSourceTableList.insets = new Insets(5, 5, 5, 0);
		gbc_jScrollPaneSourceTableList.gridx = 0;
		gbc_jScrollPaneSourceTableList.gridy = 0;
		add(getJLabelHeader(), gbc_jScrollPaneSourceTableList);
		GridBagConstraints gbc_scrollPane = new GridBagConstraints();
		gbc_scrollPane.fill = GridBagConstraints.BOTH;
		gbc_scrollPane.gridx = 0;
		gbc_scrollPane.gridy = 1;
		add(getScrollPane(), gbc_scrollPane);
		
		Color borderColor = AwbLookAndFeelAdjustments.isDarkLookAndFeel() ? new Color(75, 110, 175) : Color.BLACK;
		this.setBorder(BorderFactory.createLineBorder(borderColor, 1));
	}

	private JLabel getJLabelHeader() {
		if (jLabelHeader == null) {
			jLabelHeader = new JLabel("Data source tables");
			jLabelHeader.setFont(new Font("Dialog", Font.BOLD, 12));
			jLabelHeader.setBorder(null);
		}
		return jLabelHeader;
	}
	private JScrollPane getScrollPane() {
		if (scrollPane == null) {
			scrollPane = new JScrollPane();
			scrollPane.setViewportView(getJListSourceTables());
		}
		return scrollPane;
	}
	private CheckBoxList<AbstractDataSourceDTNO<?>> getJListSourceTables() {
		if (jListSourceTables == null) {
			jListSourceTables = new CheckBoxList<AbstractDataSourceDTNO<?>>(this.getDataSourcesListModel());
			this.setInitialSelection();
			jListSourceTables.addCheckBoxListSelectionListener(this);
			jListSourceTables.setBorder(null);
		}
		return jListSourceTables;
	}
	
	/**
	 * Sets the initial selection according to the current graph state.
	 */
	private void setInitialSelection() {
		this.pauseSelectionListener = true;
		
		// --- Check if there is already a graph node for the data sources
		for (int i=0; i<this.getDataSourcesListModel().size(); i++) {
			AbstractDataSourceDTNO<?> dtno = this.getDataSourcesListModel().getElementAt(i);
			
			// --- If so, set the corresponding entry to be initially selected
			if (this.parentEditor.findCorrespondingTableNode(dtno.getTable())!=null) {
				this.getJListSourceTables().getSelectionModel().addSelectionInterval(i, i);
			}
		}
		
		this.pauseSelectionListener = false;
	}
	
	/**
	 * Gets the data sources list model.
	 * @return the data sources list model
	 */
	private DefaultListModel<AbstractDataSourceDTNO<?>> getDataSourcesListModel() {
		if (dataSourcesListModel==null) {
			
			dataSourcesListModel = new DefaultListModel<AbstractDataSourceDTNO<?>>();
			dataSourcesListModel.addAll(this.getRelevantDataSources());
			
		}
		return dataSourcesListModel;
	}
	
	/**
	 * Gets the relevant data sources, i.e. those that actually provide a table. 
	 * @return the relevant data sources
	 */
	private ArrayList<AbstractDataSourceDTNO<?>> getRelevantDataSources(){
		DefaultMutableTreeNode workbookNode = this.dataController.getSelectionModel().getSelectedDataWorkbookTreeNode();
		ArrayList<AbstractDataSourceDTNO<?>> relevantDataSources = new ArrayList<AbstractDataSourceDTNO<?>>();
		this.recursivelyCollectRelevantDataSources(workbookNode, relevantDataSources);
		return relevantDataSources;
	}
	
	/**
	 * Recursively searches for relevant data sources, starting from the provided start node.
	 * @param startNode the start node
	 * @param sourcesList the sources list
	 */
	private void recursivelyCollectRelevantDataSources(DefaultMutableTreeNode startNode, ArrayList<AbstractDataSourceDTNO<?>> sourcesList) {
		
		// --- Ignore the sub-tree for the current data source - transformation results from the same graph should not be listed 
		if(this.isCurrentTransformationTreeNode(startNode)==true) return;
		
		// --- Check if the start node is relevant ------------------
		DTNO_Base dtno = (DTNO_Base) startNode.getUserObject();
		if (dtno instanceof AbstractDataSourceDTNO<?>) {
			DefaultDataSource dataSource = ((AbstractDataSourceDTNO<?>) dtno).getDataSource();
			if (dataSource.requiresSubConfiguration()==false) {
				sourcesList.add((AbstractDataSourceDTNO<?>) dtno);
			}
		}
		
		// --- Check all child nodes recursively --------------------
		for (int i=0; i<startNode.getChildCount(); i++) {
			this.recursivelyCollectRelevantDataSources((DefaultMutableTreeNode) startNode.getChildAt(i), sourcesList);
		}
	}
	
	private boolean isCurrentTransformationTreeNode(DefaultMutableTreeNode treeNode) {
		DefaultMutableTreeNode currentDataSourceTreeNode = this.dataController.getSelectionModel().getSelectedDataTreeNode();
		return (currentDataSourceTreeNode==treeNode);
	}

	/**
	 * Adds the check box list selection listener.
	 * @param listener the listener
	 */
	public void addCheckBoxListSelectionListener(CheckBoxListSelectionListener<AbstractDataSourceDTNO<?>> listener) {
		this.getJListSourceTables().addCheckBoxListSelectionListener(listener);
	}
	
	/**
	 * Removes the check box list selection listener.
	 * @param listener the listener
	 */
	public void removeCheckBoxListSelectionListener(CheckBoxListSelectionListener<AbstractDataSourceDTNO<?>> listener) {
		this.getJListSourceTables().removeCheckBoxListSelectionListener(listener);
	}

	/* (non-Javadoc)
	 * @see de.enflexit.df.core.processing.ui.CheckBoxListSelectionListener#selectionChanged(de.enflexit.df.core.processing.ui.CheckBoxListSelectionEvent)
	 */
	@Override
	public void selectionChanged(CheckBoxListSelectionEvent<AbstractDataSourceDTNO<?>> checkboxListSelectionEvent) {
		if (this.pauseSelectionListener==false) {
			AbstractDataSourceDTNO<?> affectedDataSourceDTNO = checkboxListSelectionEvent.getItem();
			if (checkboxListSelectionEvent.isSelected()==true) {
				this.parentEditor.addDataSourceGraphNode(affectedDataSourceDTNO);
			} else {
				boolean couldBeRemoved = this.parentEditor.removeDataSourceGraphNode(affectedDataSourceDTNO);
				if (couldBeRemoved==false) {
					// --- Unable to remove, set selected again ---------------
					this.pauseSelectionListener = true;
					this.getJListSourceTables().addItemToSelection(affectedDataSourceDTNO);
					this.pauseSelectionListener = false;
					
					JOptionPane.showMessageDialog(this, "The selected node is an input for at least one subsequent transformation!\nIf you want to remove it, remove or reconfigure the transformation first.", "Currently not possible", JOptionPane.WARNING_MESSAGE);
				}
			}
		}
		
	}
	
	/**
	 * Gets the (preferred) width for the longest list element. 
	 * @return the widest list entry width
	 */
	protected int getWidestListEntryWidth() {
		int maxWidth = 0;
		for (int i=0; i<this.getDataSourcesListModel().getSize(); i++) {
			AbstractDataSourceDTNO<?> listElement = this.getDataSourcesListModel().get(i);
			Component rendererComponent = this.getJListSourceTables().getCellRenderer().getListCellRendererComponent(this.getJListSourceTables(), listElement, i, false, false);
			int elementWidth = rendererComponent.getPreferredSize().width;
			if (elementWidth>maxWidth) {
				maxWidth = elementWidth;
			}
		}
		return maxWidth;
	}
		
}
