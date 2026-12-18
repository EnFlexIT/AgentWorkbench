package de.enflexit.df.core.processing.transformation.ui;

import javax.swing.JPanel;
import java.awt.GridBagLayout;
import javax.swing.JLabel;
import javax.swing.JList;

import java.awt.GridBagConstraints;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JScrollPane;

import de.enflexit.common.properties.Properties;
import de.enflexit.common.swing.CheckBoxList;
import de.enflexit.common.swing.CheckBoxListSelectionEvent;
import de.enflexit.common.swing.CheckBoxListSelectionListener;
import de.enflexit.common.swing.RadioButtonList;
import de.enflexit.common.swing.RadioButtonListSelectionEvent;
import de.enflexit.common.swing.RadioButtonListSelectionListener;
import de.enflexit.df.core.processing.transformation.AbstractDataTransformation;
import de.enflexit.df.core.processing.transformation.AbstractDataTransformation.InputType;
import de.enflexit.df.core.processing.transformation.DataTransformationRegistry;
import de.enflexit.df.core.processing.transformation.graph.DataTableNode;
import de.enflexit.df.core.processing.transformation.graph.DataTransformationEdge;
import de.enflexit.df.core.processing.transformation.graph.ui.TransformationGraphEditorPanel;
import de.enflexit.df.core.processing.transformation.DataTransformationService;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JTextField;

/**
 * This panel provides a UI to configure data transformations.
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class DataTransformationConfigurationPanel extends JPanel implements ActionListener, CheckBoxListSelectionListener<DataTableNode>, RadioButtonListSelectionListener<DataTableNode> {
	
	private static final long serialVersionUID = -2310318384700465180L;
	
	// --- Events for notifying the parameters panel about selection changes ------------
	public static final String EVENT_ID_TABLE_SELECTED = "tableSelected";
	public static final String EVENT_ID_TABLE_ADDED = "tableAdded";
	public static final String EVENT_ID_TABLE_REMOVED = "tableRemoved";
	
	// --- Events for notifying about new or modified transformations -------------------
	public static final String EVENT_ID_TRANSFORMATION_CREATED = "transformationCreated";
	public static final String EVENT_ID_TRANSFORMATION_MODIFIED = "transformationModified";
	public static final String EVENT_ID_TRANSFORMATION_CANCELED = "transformaitonCanceled";
	
	private JLabel jLabelSelectTransformation;
	private JComboBox<Object> jComboBoxSelectTransformation;
	private DataTransformationServiceComboBoxModel dataTransformationComboBoxModel;
	private JLabel jLabelInputTables;
	private JScrollPane jScrollPaneTablesList;
	private JList<DataTableNode> tableNodesList;
	
	private CheckBoxList<DataTableNode> tableNodesCheckBoxList;
	private RadioButtonList<DataTableNode> tableNodesRadioButtonList;
	private DefaultListModel<DataTableNode> tableNodesListModel;
	
	private GridBagConstraints gbcParametersConfiguraitonPanel;
	private JPanel parametersConfigurationPanel;
	
	private TransformationGraphEditorPanel parentEditorPanel;
	
	private PropertyChangeSupport propertyChangeSupport;
	private JPanel jPanelButtons;
	private JButton jButtonApply;
	private JButton jButtonCancel;
	
	private AbstractDataTransformation dataTransformation;
	private JLabel jLabelResultTableName;
	private JTextField jTextFieldResultTableName;
	
	/**
	 * Instantiates a new j panel configure data transformation.
	 */
	public DataTransformationConfigurationPanel() {
		super();
		this.initialize();
	}

	/**
	 * Instantiates a new j panel configure data transformation.
	 * @param parentEditorPanel the editor panel
	 */
	public DataTransformationConfigurationPanel(TransformationGraphEditorPanel parentEditorPanel) {
		this.parentEditorPanel = parentEditorPanel;
		this.initialize();
		this.setToCurrentSelectionFromGraph();
	}
	
	/**
	 * Initializes the UI components.
	 */
	private void initialize() {
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[]{0, 0, 0};
		gridBagLayout.rowHeights = new int[]{0, 0, 0, 0, 0, 0, 0};
		gridBagLayout.columnWeights = new double[]{0.0, 1.0, Double.MIN_VALUE};
		gridBagLayout.rowWeights = new double[]{0.0, 0.0, 1.0, 0.0, 1.0, 0.0, Double.MIN_VALUE};
		setLayout(gridBagLayout);
		GridBagConstraints gbc_jLabelSelectTransformation = new GridBagConstraints();
		gbc_jLabelSelectTransformation.anchor = GridBagConstraints.WEST;
		gbc_jLabelSelectTransformation.insets = new Insets(5, 5, 5, 5);
		gbc_jLabelSelectTransformation.gridx = 0;
		gbc_jLabelSelectTransformation.gridy = 0;
		add(getJLabelSelectTransformation(), gbc_jLabelSelectTransformation);
		GridBagConstraints gbc_jComboBoxSelectTransformation = new GridBagConstraints();
		gbc_jComboBoxSelectTransformation.insets = new Insets(5, 5, 5, 10);
		gbc_jComboBoxSelectTransformation.fill = GridBagConstraints.HORIZONTAL;
		gbc_jComboBoxSelectTransformation.gridx = 1;
		gbc_jComboBoxSelectTransformation.gridy = 0;
		add(getJComboBoxSelectTransformation(), gbc_jComboBoxSelectTransformation);
		GridBagConstraints gbc_jLabelInputTables = new GridBagConstraints();
		gbc_jLabelInputTables.anchor = GridBagConstraints.NORTHWEST;
		gbc_jLabelInputTables.insets = new Insets(5, 5, 5, 5);
		gbc_jLabelInputTables.gridx = 0;
		gbc_jLabelInputTables.gridy = 1;
		add(getJLabelInputTables(), gbc_jLabelInputTables);
		GridBagConstraints gbc_jScrollPaneTablesList = new GridBagConstraints();
		gbc_jScrollPaneTablesList.gridwidth = 2;
		gbc_jScrollPaneTablesList.insets = new Insets(5, 5, 5, 10);
		gbc_jScrollPaneTablesList.fill = GridBagConstraints.BOTH;
		gbc_jScrollPaneTablesList.gridx = 0;
		gbc_jScrollPaneTablesList.gridy = 2;
		add(getJScrollPaneTablesList(), gbc_jScrollPaneTablesList);
		GridBagConstraints gbc_jLabelResultTableName = new GridBagConstraints();
		gbc_jLabelResultTableName.anchor = GridBagConstraints.WEST;
		gbc_jLabelResultTableName.insets = new Insets(5, 5, 5, 5);
		gbc_jLabelResultTableName.gridx = 0;
		gbc_jLabelResultTableName.gridy = 3;
		add(getJLabelResultTableName(), gbc_jLabelResultTableName);
		GridBagConstraints gbc_jTextFieldResultTableName = new GridBagConstraints();
		gbc_jTextFieldResultTableName.insets = new Insets(5, 5, 5, 10);
		gbc_jTextFieldResultTableName.fill = GridBagConstraints.HORIZONTAL;
		gbc_jTextFieldResultTableName.gridx = 1;
		gbc_jTextFieldResultTableName.gridy = 3;
		add(getJTextFieldResultTableName(), gbc_jTextFieldResultTableName);
		add(this.getParametersConfigurationPanel(), this.getGbcParametersConfiguraitonPanel());
		GridBagConstraints gbc_jPanelButtons = new GridBagConstraints();
		gbc_jPanelButtons.gridwidth = 2;
		gbc_jPanelButtons.fill = GridBagConstraints.BOTH;
		gbc_jPanelButtons.gridx = 0;
		gbc_jPanelButtons.gridy = 5;
		add(getJPanelButtons(), gbc_jPanelButtons);
	}

	private JLabel getJLabelSelectTransformation() {
		if (jLabelSelectTransformation == null) {
			jLabelSelectTransformation = new JLabel("Select Transformation");
			jLabelSelectTransformation.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelSelectTransformation;
	}
	private JComboBox<Object> getJComboBoxSelectTransformation() {
		if (jComboBoxSelectTransformation == null) {
			jComboBoxSelectTransformation = new JComboBox<Object>();
			jComboBoxSelectTransformation.setModel(this.getDataTransformationComboBoxModel());
			jComboBoxSelectTransformation.setFont(new Font("Dialog", Font.PLAIN, 12));
			jComboBoxSelectTransformation.setRenderer(new DataTransformationServiceComboBoxRenderer());
			jComboBoxSelectTransformation.addActionListener(this);
		}
		return jComboBoxSelectTransformation;
	}
	
	private DataTransformationServiceComboBoxModel getDataTransformationComboBoxModel() {
		HashMap<String, List<DataTransformationService>> servicesByCategory = new HashMap<String, List<DataTransformationService>>();
		List<DataTransformationService> transformationServices = DataTransformationRegistry.getInstance().getKnownDataTransformations();
		
		// --- Create a HashMap containing all available services ordered by their categories
		for (DataTransformationService service : transformationServices) {
			List<DataTransformationService> categoryServices = servicesByCategory.get(service.getCategory());
			if (categoryServices==null) {
				categoryServices = new ArrayList<DataTransformationService>();
				servicesByCategory.put(service.getCategory(), categoryServices);
			}
			categoryServices.add(service);
		}
		
		// --- Create the actual ComboBox model ---------------------
		dataTransformationComboBoxModel = new DataTransformationServiceComboBoxModel();
		ArrayList<String> categories = new ArrayList<String>(servicesByCategory.keySet());
		Collections.sort(categories);
		for (String category : categories) {
			dataTransformationComboBoxModel.addElement(category);
			List<DataTransformationService> categoryServices = servicesByCategory.get(category);
			for (DataTransformationService service : categoryServices) {
				dataTransformationComboBoxModel.addElement(service);
			}
		}
		
		return dataTransformationComboBoxModel;
	}
	
	private JLabel getJLabelInputTables() {
		if (jLabelInputTables == null) {
			jLabelInputTables = new JLabel("Select Input Table(s)");
			jLabelInputTables.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelInputTables;
	}
	private JScrollPane getJScrollPaneTablesList() {
		if (jScrollPaneTablesList == null) {
			jScrollPaneTablesList = new JScrollPane();
			jScrollPaneTablesList.setViewportView(this.getTableNodesList());
		}
		return jScrollPaneTablesList;
	}
	
	/**
	 * Gets the table nodes list, which is either a CheckBoxList or a RadioButtonList, depending on the current transformation.
	 * @return the table nodes list
	 */
	private JList<DataTableNode> getTableNodesList() {
		if (tableNodesList==null) {
			DataTransformationService currentTransformation = (DataTransformationService) this.getJComboBoxSelectTransformation().getSelectedItem();
			if (currentTransformation==null || currentTransformation.getInputType()==InputType.SINGLE_TABLE) {
				// --- Radio buttons list for single selection ------
				tableNodesList = this.getTableNodesRadioButtonList();
			} else {
				// --- Checkbox list for multiple selection ---------
				tableNodesList = this.getTableNodesCheckBoxList();
			}
		}
		return tableNodesList;
	}
	
	private CheckBoxList<DataTableNode> getTableNodesCheckBoxList() {
		if (tableNodesCheckBoxList==null) {
			tableNodesCheckBoxList = new CheckBoxList<DataTableNode>(this.getTableNodesListModel());
			tableNodesCheckBoxList.setEnabled(false);
			tableNodesCheckBoxList.addCheckBoxListSelectionListener(this);
		}
		return tableNodesCheckBoxList;
	}

	private RadioButtonList<DataTableNode> getTableNodesRadioButtonList() {
		if (tableNodesRadioButtonList==null) {
			tableNodesRadioButtonList = new RadioButtonList<DataTableNode>(this.getTableNodesListModel());
			tableNodesRadioButtonList.setEnabled(false);
			tableNodesRadioButtonList.addSelectionListener(this);
		}
		return tableNodesRadioButtonList;
	}

	/**
	 * Gets the tables list model.
	 * @return the tables list model
	 */
	private DefaultListModel<DataTableNode> getTableNodesListModel(){
		
		if (tableNodesListModel==null) {
			tableNodesListModel = new DefaultListModel<DataTableNode>();
			
			ArrayList<DataTableNode> nodesList =  new ArrayList<DataTableNode>(this.parentEditorPanel.getGraphController().getTransformationGraph().getVertices());
			nodesList.sort(Comparator.nullsFirst(Comparator.comparing(DataTableNode::getLongText, String.CASE_INSENSITIVE_ORDER)));
			tableNodesListModel.addAll(nodesList);
		}
		return tableNodesListModel;
	}

	/**
	 * Updates the table nodes list model.
	 */
	public void updateTableNodesListModel() {
		this.getTableNodesListModel().clear();
		ArrayList<DataTableNode> nodesList =  new ArrayList<DataTableNode>(this.parentEditorPanel.getGraphController().getTransformationGraph().getVertices());
		nodesList.sort(Comparator.nullsFirst(Comparator.comparing(DataTableNode::getLongText, String.CASE_INSENSITIVE_ORDER)));
		this.getTableNodesListModel().addAll(nodesList);
	}

	private void setToCurrentSelectionFromGraph() {
		// --- If an element was selected in the parent graph, pre-select it in the table selection list
		Object currentSelectionFromGraph = this.parentEditorPanel.getFocusedGraphElement();
		if (currentSelectionFromGraph!=null) {
			// --- Find the corresponding table node ------------
			DataTableNode currentSelectionNode = this.getTableNodeForGraphElement(currentSelectionFromGraph);
			int selectedElementIndex = this.getListIndexForTableNode(currentSelectionNode);
			
			if (selectedElementIndex>=0) {
				// --- Select it in the list --------------------
				tableNodesList.getSelectionModel().setSelectionInterval(selectedElementIndex, selectedElementIndex);
				// --- Trigger seleciton-related events ---------
				if (this.getTableNodesList() instanceof RadioButtonList<DataTableNode>) {
					this.getPropertyChangeSupport().firePropertyChange(EVENT_ID_TABLE_SELECTED, null, currentSelectionNode);
				} else if (this.getTableNodesList() instanceof CheckBoxList<DataTableNode>) {
					this.getPropertyChangeSupport().firePropertyChange(EVENT_ID_TABLE_ADDED, null, currentSelectionNode);
				}
			}
		} else {
			// --- If nothing is set pre-select the first transformation and table
//			this.getJComboBoxSelectTransformation().setSelectedIndex(0);
			if (this.getTableNodesListModel().size()>0) {
				this.getTableNodesList().setSelectedIndex(0);
				DataTableNode selectedNode = this.getTableNodesListModel().get(0);
				if (this.getTableNodesList() instanceof RadioButtonList<DataTableNode>) {
					this.getPropertyChangeSupport().firePropertyChange(EVENT_ID_TABLE_SELECTED, null, selectedNode);
				} else if (this.getTableNodesList() instanceof CheckBoxList<DataTableNode>) {
					this.getPropertyChangeSupport().firePropertyChange(EVENT_ID_TABLE_ADDED, null, selectedNode);
				}
			}
		}
	}
	
	/**
	 * Gets the table node for the provided graph element.
	 * @param graphElement the graph element
	 * @return the corresponding table node
	 */
	private DataTableNode getTableNodeForGraphElement(Object graphElement) {
		if (graphElement instanceof DataTableNode dtn) {
			// --- Table node, use directly ---------------
			return dtn;
		} else if (graphElement instanceof DataTransformationEdge dte) {
			// Transformation edge, use output node -------
			return dte.getDataTransformation().getOutputNode();
		} else {
			// --- Invalid graph element type -------------
			throw new IllegalArgumentException("Unexpected graph element type: " + graphElement.getClass().getName());
		}
	}
	
	/**
	 * Gets the list index for the provided graph element.
	 * @param graphElement the graph element
	 * @return the list index, -1 if not found
	 */
	private int getListIndexForTableNode(DataTableNode tableNode) {
		if (tableNode!=null) {
			
			// --- Find the corresponding index in the list model  ------------
			for (int i=0; i<this.getTableNodesListModel().size(); i++) {
				if (this.getTableNodesListModel().getElementAt(i)==tableNode) {
					return i;
				}
			}
		}
		return -1;
	}
	
	private JLabel getJLabelResultTableName() {
		if (jLabelResultTableName == null) {
			jLabelResultTableName = new JLabel("Result Table Name");
			jLabelResultTableName.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelResultTableName;
	}

	private JTextField getJTextFieldResultTableName() {
		if (jTextFieldResultTableName == null) {
			jTextFieldResultTableName = new JTextField();
			jTextFieldResultTableName.setFont(new Font("Dialog", Font.PLAIN, 12));
			jTextFieldResultTableName.setColumns(10);
		}
		return jTextFieldResultTableName;
	}

	private GridBagConstraints getGbcParametersConfiguraitonPanel() {
		if (gbcParametersConfiguraitonPanel==null) {
			gbcParametersConfiguraitonPanel = new GridBagConstraints();
			gbcParametersConfiguraitonPanel.gridwidth = 2;
			gbcParametersConfiguraitonPanel.insets = new Insets(5, 5, 5, 10);
			gbcParametersConfiguraitonPanel.fill = GridBagConstraints.BOTH;
			gbcParametersConfiguraitonPanel.gridx = 0;
			gbcParametersConfiguraitonPanel.gridy = 4;
		}
		return gbcParametersConfiguraitonPanel;
	}
	
	private JPanel getParametersConfigurationPanel() {
		if (parametersConfigurationPanel==null) {
			parametersConfigurationPanel = new JPanel();
			parametersConfigurationPanel.add(new JLabel("No transformation selected"));
		}
		return parametersConfigurationPanel;
	}
	
	private void setParametersConfigurationPanel(AbstractTransformationParameterConfigurationPanel paramConfigPanel) {
		
		// --- Remove the previous panel --------
		if (this.parametersConfigurationPanel!=null) {
			this.remove(parametersConfigurationPanel);
			this.getPropertyChangeSupport().removePropertyChangeListener(paramConfigPanel);
		}
		
		// --- Set the new panel ----------------
		paramConfigPanel.setDataController(this.parentEditorPanel.getDataController());
		this.parametersConfigurationPanel = paramConfigPanel;
		
		// --- Put into the right position in the layout
		this.add(this.parametersConfigurationPanel, this.getGbcParametersConfiguraitonPanel());
		this.getPropertyChangeSupport().addPropertyChangeListener(paramConfigPanel);
		this.revalidate();
		this.repaint();
	}
	
	private JPanel getJPanelButtons() {
		if (jPanelButtons == null) {
			jPanelButtons = new JPanel();
			GridBagLayout gbl_jPanelButtons = new GridBagLayout();
			gbl_jPanelButtons.columnWidths = new int[]{0, 0, 0};
			gbl_jPanelButtons.rowHeights = new int[]{0, 0};
			gbl_jPanelButtons.columnWeights = new double[]{1.0, 1.0, Double.MIN_VALUE};
			gbl_jPanelButtons.rowWeights = new double[]{0.0, Double.MIN_VALUE};
			jPanelButtons.setLayout(gbl_jPanelButtons);
			GridBagConstraints gbc_jButtonApply = new GridBagConstraints();
			gbc_jButtonApply.anchor = GridBagConstraints.EAST;
			gbc_jButtonApply.insets = new Insets(5, 0, 5, 10);
			gbc_jButtonApply.gridx = 0;
			gbc_jButtonApply.gridy = 0;
			jPanelButtons.add(getJButtonApply(), gbc_jButtonApply);
			GridBagConstraints gbc_jButtonCancel = new GridBagConstraints();
			gbc_jButtonCancel.insets = new Insets(5, 10, 5, 0);
			gbc_jButtonCancel.anchor = GridBagConstraints.WEST;
			gbc_jButtonCancel.gridx = 1;
			gbc_jButtonCancel.gridy = 0;
			jPanelButtons.add(getJButtonCancel(), gbc_jButtonCancel);
		}
		return jPanelButtons;
	}
	protected JButton getJButtonApply() {
		if (jButtonApply == null) {
			jButtonApply = new JButton("Apply");
			jButtonApply.addActionListener(this);
			jButtonApply.setEnabled(false);
		}
		return jButtonApply;
	}
	protected JButton getJButtonCancel() {
		if (jButtonCancel == null) {
			jButtonCancel = new JButton("Cancel");
			jButtonCancel.addActionListener(this);
		}
		return jButtonCancel;
	}
	

	/* (non-Javadoc)
	 * @see java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
	 */
	@Override
	public void actionPerformed(ActionEvent ae) {
		
		// --- New data transformation selected ---------------------
		if (ae.getSource()==this.getJComboBoxSelectTransformation()) {
			
			DataTransformationService selectedTransformation = this.getSelectedTransformationService();
			
			if (selectedTransformation!=null) {
				// --- Re-initialize the table nodes list if it is the wrong type for the current transformation
				if (	selectedTransformation.getInputType()==InputType.MULTI_TABLE && this.getTableNodesList() instanceof RadioButtonList<DataTableNode> 
				|| selectedTransformation.getInputType()==InputType.SINGLE_TABLE && this.getTableNodesList() instanceof CheckBoxList<DataTableNode>	) {
					this.tableNodesList = null;
					this.getJScrollPaneTablesList().setViewportView(this.getTableNodesList());
				}
				
				AbstractTransformationParameterConfigurationPanel configPanel = this.getParameterConfigurationPanel(selectedTransformation);
				this.setParametersConfigurationPanel(configPanel);
				if (this.parentEditorPanel.getFocusedGraphElement() instanceof DataTableNode) {
					this.setToCurrentSelectionFromGraph();
				}
			}
			
			this.getTableNodesList().setEnabled(this.isTransformationSelected());
			this.getJButtonApply().setEnabled(this.isTransformationSelected());
			
		// --- Apply button clicked ---------------------------------
		} else if (ae.getSource()==this.getJButtonApply()) {
			
			String eventID = null;
			if (this.dataTransformation==null) {
				eventID = EVENT_ID_TRANSFORMATION_CREATED;
				this.dataTransformation = this.getSelectedTransformationService().getNewInstance();
				this.dataTransformation.getInputNodes().addAll(this.getSelectedInputNodes());
			} else {
				eventID = EVENT_ID_TRANSFORMATION_MODIFIED;
			}
			
			// --- Set the configured parameters to the transformation --------
			this.dataTransformation.getTransformationParameters().clear();
			this.dataTransformation.setTransformationParameters(this.getConfiguredTransformationParameters());
			
			// --- Reset the results table, if already existing ---------------
			if (this.dataTransformation.getOutputNode()!=null) {
				this.dataTransformation.getOutputNode().resetResultTable();
			}
			this.dataTransformation.setOutputTableName(this.getJTextFieldResultTableName().getText());
			this.getPropertyChangeSupport().firePropertyChange(eventID, null, this.dataTransformation);
			
		// --- Cancel button clicked ------------------------------------------
		} else if (ae.getSource()==this.getJButtonCancel()) {
			if (this.dataTransformation==null) {
				// --- Creating a new transformation was canceled, notify the parent UI to close the panel
				this.getPropertyChangeSupport().firePropertyChange(EVENT_ID_TRANSFORMATION_CANCELED, null, null);
			} else {
				// --- Editing an existing transformation was canceled, replace UI contents with the original values. 
				this.setModelToForm(this.dataTransformation);
			}
		}
	}
	
	/**
	 * Gets the corresponding parameter configuration panel for the provided transformation service.
	 * @param transformaitonService the transformaiton service
	 * @return the parameter configuration panel
	 */
	private AbstractTransformationParameterConfigurationPanel getParameterConfigurationPanel(DataTransformationService transformaitonService) {
		
		// --- Check for a service-specific implementation first ---- 
		AbstractTransformationParameterConfigurationPanel parameterConfigurationPanel = transformaitonService.getParameterConfigurationPanel();
		
		// --- If there is none, use the default --------------------
		if (parameterConfigurationPanel == null) {
			parameterConfigurationPanel = new DefaultTransformationParameterConfigurationPanel(transformaitonService);
		}

		parameterConfigurationPanel.setGraphController(this.parentEditorPanel.getGraphController());
		return parameterConfigurationPanel;
	}
	
	/**
	 * Checks if a transformation is selected.
	 * @return true, if is transformation selected
	 */
	private boolean isTransformationSelected() {
		return this.getJComboBoxSelectTransformation().getSelectedItem()!=null;
	}
	
	/**
	 * Gets the selected data transformation.
	 * @return the selected data transformation
	 */
	public DataTransformationService getSelectedTransformationService() {
		Object selectedEntry = this.getJComboBoxSelectTransformation().getSelectedItem(); 
		if (selectedEntry instanceof DataTransformationService serviceEntry) {
			return serviceEntry;
		} else {
			return null;
		}
	}
	
	/**
	 * Sets the selected transformation service.
	 * @param transformationService the new selected transformation service
	 */
	public void setSelectedTransformationService(DataTransformationService transformationService) {
		this.getJComboBoxSelectTransformation().setSelectedItem(transformationService);
	}
	
	/**
	 * Gets the selected input nodes.
	 * @return the selected input nodes
	 */
	public ArrayList<DataTableNode> getSelectedInputNodes(){
		ArrayList<DataTableNode> selectedNodes = new ArrayList<DataTableNode>();
		
		int[] selectedIndices = this.getTableNodesList().getSelectedIndices();
		
		for(int i=0; i<selectedIndices.length; i++) {
			selectedNodes.add(this.getTableNodesList().getModel().getElementAt(selectedIndices[i]));
		}
		
		return selectedNodes;
	}
	
	/**
	 * Sets the selected input nodes.
	 * @param inputNodesToSelect the new selected input nodes
	 */
	public void setSelectedInputNodes(List<DataTableNode> inputNodesToSelect) {
		
		ArrayList<Integer> indicesList = new ArrayList<Integer>();
		for (DataTableNode tableNode : inputNodesToSelect) {
			int tableNodeIndex = this.getListIndexForTableNode(tableNode);
			if (tableNodeIndex>=0) {
				indicesList.add(tableNodeIndex);
			}
		}
		
		int[] indicesToSelect = indicesList.stream().mapToInt(Integer::intValue).toArray();
		this.getTableNodesList().setSelectedIndices(indicesToSelect);
	}
	
	/**
	 * Gets the configured transformation parameters.
	 * @return the transformation parameters
	 */
	public Properties getConfiguredTransformationParameters(){
		return ((AbstractTransformationParameterConfigurationPanel)this.getParametersConfigurationPanel()).getConfiguredParameters();
	}

	/* (non-Javadoc)
	 * @see de.enflexit.df.core.processing.ui.RadioButtonListSelectionListener#selectionChanged(de.enflexit.df.core.processing.ui.RadioButtonListSelectionEvent)
	 */
	@Override
	public void selectionChanged(RadioButtonListSelectionEvent<DataTableNode> selectionEvent) {
		if (selectionEvent.getSource()==this.getTableNodesList()) {
			this.getPropertyChangeSupport().firePropertyChange(EVENT_ID_TABLE_SELECTED, null, selectionEvent.getItem());
		}
	}

	/* (non-Javadoc)
	 * @see de.enflexit.df.core.processing.ui.CheckBoxListSelectionListener#selectionChanged(de.enflexit.df.core.processing.ui.CheckBoxListSelectionEvent)
	 */
	@Override
	public void selectionChanged(CheckBoxListSelectionEvent<DataTableNode> selectionEvent) {
		
		if (selectionEvent.getSource()==this.getTableNodesList() && selectionEvent.isBulkChange()==false) {
			if (selectionEvent.isSelected()==true) {
				this.getPropertyChangeSupport().firePropertyChange(EVENT_ID_TABLE_ADDED, null, selectionEvent.getItem());
			} else {
				this.getPropertyChangeSupport().firePropertyChange(EVENT_ID_TABLE_REMOVED, selectionEvent.getItem(), null);
			}
		}
	}
	
	/**
	 * Gets the property change support.
	 * @return the property change support
	 */
	private PropertyChangeSupport getPropertyChangeSupport() {
		if (propertyChangeSupport==null) {
			propertyChangeSupport = new PropertyChangeSupport(this);
		}
		return propertyChangeSupport;
	}
	
	/**
	 * Adds a change listener.
	 * @param changeListener the change listener
	 */
	public void addChangeListener(PropertyChangeListener changeListener) {
		this.getPropertyChangeSupport().addPropertyChangeListener(changeListener);
	}
	
	/**
	 * Removes a change listener.
	 * @param changeListener the change listener
	 */
	public void removeChangeListener(PropertyChangeListener changeListener) {
		this.getPropertyChangeSupport().removePropertyChangeListener(changeListener);
	}

	/**
	 * Adds external action listeners to the buttons.
	 * @param actionListener the action listener
	 */
	public void addActionListenerToButtons(ActionListener actionListener) {
		this.getJButtonApply().addActionListener(actionListener);
		this.getJButtonCancel().addActionListener(actionListener);
	}
	
	/**
	 * Sets the data transformation.
	 * @param transformation the new data transformation
	 */
	public void setDataTransformation(AbstractDataTransformation transformation) {
		this.dataTransformation = transformation;
		this.setModelToForm(transformation);
	}
	
	/**
	 * Sets the UI elements contents according to the provided transformation instance.
	 * @param transformation the transformation
	 */
	private void setModelToForm(AbstractDataTransformation transformation) {
		
		if (transformation!=null) {
			// --- Set the corresponding transformation -------
			for (int i=0; i<this.getDataTransformationComboBoxModel().getSize(); i++) {
				Object comboBoxItem = this.getDataTransformationComboBoxModel().getElementAt(i);
				if (comboBoxItem instanceof DataTransformationService ts && ts.getName().equals(transformation.getTransformationName())) {
					this.getJComboBoxSelectTransformation().setSelectedItem(comboBoxItem);
				}
			}
			if (this.getTableNodesList() instanceof CheckBoxList<DataTableNode>) {
				this.getTableNodesCheckBoxList().setSelectedItems(transformation.getInputNodes());
			} else if (this.getTableNodesList() instanceof RadioButtonList<DataTableNode>) {
				this.getTableNodesRadioButtonList().setSelectedItem(transformation.getInputNodes().get(0));
			}
			// --- Cannot change the input tables for an existing transformation --
			this.getTableNodesList().setEnabled(false);
			
			this.getJTextFieldResultTableName().setText(transformation.getOutputTableName());
			
			((AbstractTransformationParameterConfigurationPanel)this.getParametersConfigurationPanel()).setConfiguredParameters(transformation.getTransformationParameters());
		}
		
	}

}
