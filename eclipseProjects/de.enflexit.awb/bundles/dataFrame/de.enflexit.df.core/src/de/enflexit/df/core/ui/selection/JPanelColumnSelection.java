package de.enflexit.df.core.ui.selection;

import javax.swing.JPanel;
import java.awt.GridBagLayout;

import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import java.awt.GridBagConstraints;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JScrollPane;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Function;

import de.enflexit.common.swing.CheckBoxList;
import de.enflexit.common.swing.CheckBoxListSelectionEvent;
import de.enflexit.common.swing.CheckBoxListSelectionListener;
import de.enflexit.common.swing.RadioButtonList;
import de.enflexit.common.swing.RadioButtonListSelectionEvent;
import de.enflexit.common.swing.RadioButtonListSelectionListener;
import de.enflexit.df.core.BundleHelper;
import de.enflexit.df.core.extension.ColumnDescription;
import de.enflexit.df.core.ui.selection.JPanelColumnSelection.ColumnSelectionChangeEvent.SelectionSourceType;

import javax.swing.JTextField;
import javax.swing.ListModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.JButton;

/**
 * The Class JPanelColumnSelection.
 * 
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class JPanelColumnSelection extends JPanel {

	private static final long serialVersionUID = 903249138584365791L;
	
	public enum SelectionMode {
		SingleSelection,
		MultipleSelection
	}
	
	private SelectionMode selectionMode;
	private List<ColumnDescription> selectedColumnDescriptions;
	
	private JLabel jLableColumnSelection;
	private JButton jButtonSelectAll;
	private JButton jButtonClearSelection;

	private JScrollPane jScrollPaneColumnSelection;
	private DefaultListModel<ColumnDescription> listModel; 
	private CheckBoxList<ColumnDescription> jCheckBoxList;
	private RadioButtonList<ColumnDescription> jRadioButtonList;
	
	private JLabel jLabelSearch;
	private JTextField JTextFieldSearch;
	private JButton jButtonSearchReset;

	/**
	 * Instantiates a new JPanelColumnSelection.
	 */
	public JPanelColumnSelection() {
		this(null);
	}
	/**
	 * Instantiates a new JPanelColumnSelection.
	 * @param headerText the header text
	 */
	public JPanelColumnSelection(String headerText) {
		this(headerText, SelectionMode.MultipleSelection);
	}
	/**
	 * Instantiates a new j panel column selection.
	 *
	 * @param headerText the header text
	 * @param selectionMode the selection mode
	 */
	public JPanelColumnSelection(String headerText, SelectionMode selectionMode) {
		this.initialize();
		if (headerText!=null) {
			this.setHeader(headerText);
		}
		this.setSelectionMode(selectionMode);
	}
	private void initialize() {
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[]{0, 0, 0, 0, 0};
		gridBagLayout.rowHeights = new int[]{26, 0, 0, 0};
		gridBagLayout.columnWeights = new double[]{0.0, 1.0, 0.0, 0.0, Double.MIN_VALUE};
		gridBagLayout.rowWeights = new double[]{0.0, 1.0, 0.0, Double.MIN_VALUE};
		setLayout(gridBagLayout);
		GridBagConstraints gbc_jLableColumnSelection = new GridBagConstraints();
		gbc_jLableColumnSelection.gridwidth = 2;
		gbc_jLableColumnSelection.anchor = GridBagConstraints.SOUTHWEST;
		gbc_jLableColumnSelection.gridx = 0;
		gbc_jLableColumnSelection.gridy = 0;
		add(getJLableColumnSelection(), gbc_jLableColumnSelection);
		GridBagConstraints gbc_jButtonSelectAll = new GridBagConstraints();
		gbc_jButtonSelectAll.anchor = GridBagConstraints.EAST;
		gbc_jButtonSelectAll.insets = new Insets(0, 0, 0, 5);
		gbc_jButtonSelectAll.gridx = 2;
		gbc_jButtonSelectAll.gridy = 0;
		add(getJButtonSelectAll(), gbc_jButtonSelectAll);
		GridBagConstraints gbc_jButtonClearSelection = new GridBagConstraints();
		gbc_jButtonClearSelection.gridx = 3;
		gbc_jButtonClearSelection.gridy = 0;
		add(getJButtonClearSelection(), gbc_jButtonClearSelection);
		GridBagConstraints gbc_jScrollPaneColumnSelection = new GridBagConstraints();
		gbc_jScrollPaneColumnSelection.gridwidth = 4;
		gbc_jScrollPaneColumnSelection.insets = new Insets(5, 0, 0, 0);
		gbc_jScrollPaneColumnSelection.fill = GridBagConstraints.BOTH;
		gbc_jScrollPaneColumnSelection.gridx = 0;
		gbc_jScrollPaneColumnSelection.gridy = 1;
		add(getJScrollPaneColumnSelection(), gbc_jScrollPaneColumnSelection);
		GridBagConstraints gbc_jLabelSearch = new GridBagConstraints();
		gbc_jLabelSearch.anchor = GridBagConstraints.WEST;
		gbc_jLabelSearch.insets = new Insets(5, 0, 0, 0);
		gbc_jLabelSearch.gridx = 0;
		gbc_jLabelSearch.gridy = 2;
		add(getJLabelSearch(), gbc_jLabelSearch);
		GridBagConstraints gbc_JTextFieldSearch = new GridBagConstraints();
		gbc_JTextFieldSearch.gridwidth = 2;
		gbc_JTextFieldSearch.fill = GridBagConstraints.HORIZONTAL;
		gbc_JTextFieldSearch.insets = new Insets(5, 5, 0, 0);
		gbc_JTextFieldSearch.gridx = 1;
		gbc_JTextFieldSearch.gridy = 2;
		add(getJTextFieldSearch(), gbc_JTextFieldSearch);
		GridBagConstraints gbc_jButtonSearchReset = new GridBagConstraints();
		gbc_jButtonSearchReset.insets = new Insets(5, 5, 0, 0);
		gbc_jButtonSearchReset.gridx = 3;
		gbc_jButtonSearchReset.gridy = 2;
		add(getJButtonSearchReset(), gbc_jButtonSearchReset);
	}
	private JLabel getJLableColumnSelection() {
		if (jLableColumnSelection == null) {
			jLableColumnSelection = new JLabel("Column:");
			jLableColumnSelection.setFont(new Font("Dialog", Font.BOLD, 12));
			jLableColumnSelection.setPreferredSize(new Dimension(150, 26));
		}
		return jLableColumnSelection;
	}
	/**
	 * Sets the header text.
	 * @param newHeaderText the new header
	 */
	public void setHeader(String newHeaderText) {
		this.getJLableColumnSelection().setText(newHeaderText==null ? "" : newHeaderText);
	}
	
	private JButton getJButtonSelectAll() {
		if (jButtonSelectAll == null) {
			jButtonSelectAll = new JButton();
			jButtonSelectAll.setToolTipText("Select all");
			jButtonSelectAll.setIcon(BundleHelper.getThemedIcon("MBselectAll.png"));
			jButtonSelectAll.setPreferredSize(new Dimension(26, 26));
			jButtonSelectAll.setFont(new Font("Dialog", Font.BOLD, 12));
			jButtonSelectAll.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent ae) {
					JPanelColumnSelection.this.adjustSelectionForAllVisibleElements(true);
				}
			});
		}
		return jButtonSelectAll;
	}
	private JButton getJButtonClearSelection() {
		if (jButtonClearSelection == null) {
			jButtonClearSelection = new JButton();
			jButtonClearSelection.setToolTipText("Clear selection");
			jButtonClearSelection.setIcon(BundleHelper.getThemedIcon("MBselectNone.png"));
			jButtonClearSelection.setPreferredSize(new Dimension(26, 26));
			jButtonClearSelection.setFont(new Font("Dialog", Font.BOLD, 12));
			jButtonClearSelection.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent ae) {
					JPanelColumnSelection.this.adjustSelectionForAllVisibleElements(false);
				}
			});
		}
		return jButtonClearSelection;
	}
	private void adjustSelectionForAllVisibleElements(boolean add) {
		
		ListModel<ColumnDescription> listModel = this.getJCheckBoxList().getModel();
		for (int i = 0; i < listModel.getSize(); i++) {
			ColumnDescription cd = listModel.getElementAt(i);
			if (add==true) {
				if (this.getInternalSelectedColumnDescriptions().contains(cd)==false) {
					this.getInternalSelectedColumnDescriptions().add(cd);
				}
			} else {
				this.getInternalSelectedColumnDescriptions().remove(cd);
			}
		}
		this.getJCheckBoxList().setSelectedItems(this.getInternalSelectedColumnDescriptions());
		
	}
	
	
	private JScrollPane getJScrollPaneColumnSelection() {
		if (jScrollPaneColumnSelection == null) {
			jScrollPaneColumnSelection = new JScrollPane();
			jScrollPaneColumnSelection.setViewportView(this.getJCheckBoxList());
		}
		return jScrollPaneColumnSelection;
	}
	/**
	 * Sets the selection mode.
	 * @param selectionMode the new selection mode
	 */
	public void setSelectionMode(SelectionMode selectionMode) {

		Component vComp = this.getJScrollPaneColumnSelection().getViewport().getView();
		switch (selectionMode) {
		case MultipleSelection:
			if (vComp!=this.getJCheckBoxList()) {
				this.getJScrollPaneColumnSelection().setViewportView(this.getJCheckBoxList());
				this.getJButtonSelectAll().setVisible(true);
				this.getJButtonClearSelection().setVisible(true);
				this.validate();
				this.repaint();
			}
			break;

		case SingleSelection:
			if (vComp!=this.getJRadioButtonList()) {
				this.getJScrollPaneColumnSelection().setViewportView(this.getJRadioButtonList());
				this.getJButtonSelectAll().setVisible(false);
				this.getJButtonClearSelection().setVisible(false);
				this.validate();
				this.repaint();
			}
			break;
		}
		this.selectionMode = selectionMode;		
	}
	
	/**
	 * Sets the column description list.
	 * @param cdList the new column description list
	 */
	public void setColumnDescriptionList(List<ColumnDescription> cdList) {
		this.getListModel().clear();
		if (cdList!=null) {
			cdList.forEach(cd -> this.getListModel().addElement(cd));
		}
	}
	/**
	 * Returns the list model.
	 * @return the list model
	 */
	private DefaultListModel<ColumnDescription> getListModel() {
		if (listModel==null) {
			listModel = new DefaultListModel<>();
		}
		return listModel; 
	}
	/**
	 * Returns the filtered list model.
	 *
	 * @param searchPhrase the search phrase
	 * @return the list model filtered
	 */
	private DefaultListModel<ColumnDescription> getListModelFiltered(String searchPhrase) {
		
		 DefaultListModel<ColumnDescription> listModelFiltered = new DefaultListModel<>();
		 for (int i = 0; i < this.getListModel().size(); i++) {
			 ColumnDescription cd = this.getListModel().get(i);
			 if (cd.getDescriptionForColumnSelection().toLowerCase().contains(searchPhrase)) {
				 listModelFiltered.addElement(cd);
			 }
		 }
		 return listModelFiltered;
	}
	/**
	 * Filter.
	 */
	private void filter() {
		
		DefaultListModel<ColumnDescription> listModelToUse = null;
		String searchPrahse = this.getJTextFieldSearch().getText().trim().toLowerCase();
		if (searchPrahse==null || searchPrahse.isBlank()==true) {
			listModelToUse = this.getListModel();
		} else {
			listModelToUse = this.getListModelFiltered(searchPrahse);
		}
		
		switch (this.selectionMode) {
		case MultipleSelection:
			this.getJCheckBoxList().setModel(listModelToUse);
			this.getJCheckBoxList().setSelectedItems(this.getInternalSelectedColumnDescriptions());
			break;
		case SingleSelection:
			this.getJRadioButtonList().setModel(listModelToUse);
			this.getJRadioButtonList().setSelectedItem(this.getInternalSelectedColumnDescriptions().get(0));
			break;
		}
	}
	
	
	/**
	 * Returns the CheckBoxList with the available ColumnDescriptions.
	 * @return the CheckBoxList for the Column description
	 */
	private CheckBoxList<ColumnDescription> getJCheckBoxList() {
		if (jCheckBoxList == null) {
			jCheckBoxList = new CheckBoxList<>(this.getListModel(), new Function<ColumnDescription, String>() {
				@Override
				public String apply(ColumnDescription cd) {
					return cd.getDescriptionForColumnSelection();
				}
			});
			jCheckBoxList.setFont(new Font("Dialog", Font.PLAIN, 12));
			jCheckBoxList.addCheckBoxListSelectionListener(new CheckBoxListSelectionListener<ColumnDescription>() {
				@Override
				public void selectionChanged(CheckBoxListSelectionEvent<ColumnDescription> cblse) {
					
					if (cblse.isBulkChange()==false) {
						// --- Single element event -----------------
						ColumnDescription cd = cblse.getItem();
						if (cblse.isSelected()==true) {
							JPanelColumnSelection.this.getInternalSelectedColumnDescriptions().add(cd);
						} else {
							JPanelColumnSelection.this.getInternalSelectedColumnDescriptions().remove(cd);
						}
						JPanelColumnSelection.this.fireColumnSelectionChangeEvent(new ColumnSelectionChangeEvent(SelectionSourceType.CheckBoxList, cd, cblse.isSelected()));
						
					} else {
						// --- Mass element event -------------------
						JPanelColumnSelection.this.fireColumnSelectionChangeEvent(new ColumnSelectionChangeEvent(SelectionSourceType.CheckBoxList, null, cblse.isSelected()));
					}
				}
			});
			
		}
		return jCheckBoxList;
	}
	/**
	 * Returns the RadioButtonList with the available ColumnDescriptions.
	 * @return theRadioButtonList for the ColumnDescriptions
	 */
	private RadioButtonList<ColumnDescription> getJRadioButtonList() {
		if (jRadioButtonList==null) {
			jRadioButtonList = new RadioButtonList<>(this.getListModel(), new Function<ColumnDescription, String>() {
				@Override
				public String apply(ColumnDescription cd) {
					return cd.getDescriptionForColumnSelection();
				}
			});
			jRadioButtonList.setFont(new Font("Dialog", Font.PLAIN, 12));
			jRadioButtonList.addSelectionListener(new RadioButtonListSelectionListener<ColumnDescription>() {
				@Override
				public void selectionChanged(RadioButtonListSelectionEvent<ColumnDescription> rblse) {
					ColumnDescription cd = rblse.getItem();
					JPanelColumnSelection.this.getInternalSelectedColumnDescriptions().clear();
					JPanelColumnSelection.this.getInternalSelectedColumnDescriptions().add(cd);
					JPanelColumnSelection.this.fireColumnSelectionChangeEvent(new ColumnSelectionChangeEvent(SelectionSourceType.RadioButtonList, cd, true));
				}
			});
		}
		return jRadioButtonList;
	}
	
	// ------------------------------------------------------------------------
	// --- Selection area -----------------------------------------------------
	// ------------------------------------------------------------------------
	/**
	 * Sets the selected columns according to the list of column names.
	 * @param selColumnNames the new selected columns
	 */
	public void setSelectedColumns(List<String> selColumnNames) {
		
		if (selColumnNames==null) return;

		// --- Convert all to lower case ----------------------------
		List<String> selColumnNamesToLower = selColumnNames.stream().map(String::toLowerCase).toList(); ;
		HashSet<String> quickCheckHash = new HashSet<>(selColumnNamesToLower);

		// --- Define result list -----------------------------------
		List<ColumnDescription> listOfColumnDescriptions = new ArrayList<>(); 
		// --- Run through model data -------------------------------
		for (int i = 0; i < this.getListModel().size(); i++) {
			ColumnDescription cd = this.getListModel().get(i);
			if (quickCheckHash.contains(cd.getColumnName().toLowerCase())==true) {
				listOfColumnDescriptions.add(cd);
			}
		}
		this.setSelectedColumnDescriptions(listOfColumnDescriptions);
	}
	/**
	 * Returns the selected column names as list.
	 * @return the selected columns
	 */
	public List<String> getSelectedColumns() {
		List<String> selColumns = new ArrayList<>();
		this.getSelectedColumnDescriptions().forEach(cd -> selColumns.add(cd.getColumnName()));
		return selColumns;
	}
	
	
	/**
	 * Sets the selected ColumnDescription.
	 * @param selColumnDescriptions the new selected column descriptions
	 */
	public void setSelectedColumnDescriptions(List<ColumnDescription> selColumnDescriptions) {
		this.getJTextFieldSearch().setText("");
		this.setInternalSelectedColumnDescriptions(selColumnDescriptions);
		switch (this.selectionMode) {
		case MultipleSelection:
			this.getJCheckBoxList().setSelectedItems(selColumnDescriptions);
			break;
		case SingleSelection:
			if (selColumnDescriptions.size()>0) {
				this.getJRadioButtonList().setSelectedItem(selColumnDescriptions.get(0));
			}
			break;
		}
	}
	/**
	 * Returns the selected ColumnDescription.
	 * @return the selected ColumnDescription
	 */
	public List<ColumnDescription> getSelectedColumnDescriptions() {
		return this.getInternalSelectedColumnDescriptions();
	}
	
	/**
	 * Sets the internal selected column descriptions.
	 * @param selectedElements the new internal selected column descriptions
	 */
	private void setInternalSelectedColumnDescriptions(List<ColumnDescription> selectedElements) {
		this.selectedColumnDescriptions = selectedElements;
	}
	/**
	 * Returns the internal selected column descriptions.
	 * @return the internal selected column descriptions
	 */
	private List<ColumnDescription> getInternalSelectedColumnDescriptions() {
		if (this.selectedColumnDescriptions==null) {
			this.selectedColumnDescriptions = new ArrayList<>();
		}
		return this.selectedColumnDescriptions;
	}
	
	
	// ------------------------------------------------------------------------
	// --- Search area --------------------------------------------------------
	// ------------------------------------------------------------------------
	private JLabel getJLabelSearch() {
		if (jLabelSearch == null) {
			jLabelSearch = new JLabel("Search:");
			jLabelSearch.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelSearch;
	}
	private JTextField getJTextFieldSearch() {
		if (JTextFieldSearch == null) {
			JTextFieldSearch = new JTextField();
			JTextFieldSearch.setFont(new Font("Dialog", Font.PLAIN, 12));
			JTextFieldSearch.setPreferredSize(new Dimension(100, 26));
			JTextFieldSearch.getDocument().addDocumentListener(new DocumentListener() {
				@Override
				public void removeUpdate(DocumentEvent de) {
					JPanelColumnSelection.this.filter();
				}
				@Override
				public void insertUpdate(DocumentEvent e) {
					JPanelColumnSelection.this.filter();
				}
				@Override
				public void changedUpdate(DocumentEvent e) {
					JPanelColumnSelection.this.filter();
				}
			});
		}
		return JTextFieldSearch;
	}
	private JButton getJButtonSearchReset() {
		if (jButtonSearchReset == null) {
			jButtonSearchReset = new JButton();
			jButtonSearchReset.setFont(new Font("Dialog", Font.BOLD, 12));
			jButtonSearchReset.setIcon(BundleHelper.getThemedIcon("revert_black.png", "revert_grey.png"));
			jButtonSearchReset.setPreferredSize(new Dimension(26, 26));
			jButtonSearchReset.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent ae) {
					JPanelColumnSelection.this.getJTextFieldSearch().setText("");
				}
			});
		}
		return jButtonSearchReset;
	}

	
	// ------------------------------------------------------------------------
	// --- From here, listener handling ---------------------------------------
	// ------------------------------------------------------------------------	
	private List<ColumnSelectionChangeListener> columnSelectionChangeListeners;
	
	/**
	 * Returns the list of ColumnSelectionChangeListener.
	 * @return the column selection change listeners
	 */
	private List<ColumnSelectionChangeListener> getColumnSelectionChangeListeners() {
		if (columnSelectionChangeListeners==null) {
			columnSelectionChangeListeners = new ArrayList<>();
		}
		return columnSelectionChangeListeners;
	}
	/**
	 * Adds the column selection change listener.
	 * @param listener the listener
	 */
	public void addColumnSelectionChangeListener(ColumnSelectionChangeListener listener) {
		if (listener!=null && this.getColumnSelectionChangeListeners().contains(listener)==false) {
			this.getColumnSelectionChangeListeners().add(listener);
		}
	}
	/**
	 * Removes the column selection change listener.
	 * @param listener the listener
	 */
	public void removeColumnSelectionChangeListener(ColumnSelectionChangeListener listener) {
		this.getColumnSelectionChangeListeners().remove(listener);
	}
	
	/**
	 * Forwards the specified ColumnSelectionChangeEvent to the registered listener.
	 * @param csce the ColumnSelectionChangeEvent
	 */
	private void fireColumnSelectionChangeEvent(ColumnSelectionChangeEvent csce) {
		for (ColumnSelectionChangeListener listener : this.getColumnSelectionChangeListeners()) {
			try {
				listener.onColumnSelectionChange(csce);
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
	}
	
	
	/**
	 * The listener interface for receiving columnSelectionChange events.
	 * The class that is interested in processing a columnSelectionChange
	 * event implements this interface, and the object created
	 * with that class is registered with a component using the
	 * component's <code>addColumnSelectionChangeListener<code> method. When
	 * the columnSelectionChange event occurs, that object's appropriate
	 * method is invoked.
	 *
	 * @see ColumnSelectionChangeEvent
	 */
	public interface ColumnSelectionChangeListener {
		/**
		 * The method to get informed about a ColumnSelectionChangeEvent.
		 * @param sce the ColumnSelectionChangeEvent
		 */
		public void onColumnSelectionChange(ColumnSelectionChangeEvent sce);
	}
	
	/**
	 * The Class ColumnSelectionChangeEvent.
	 *
	 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
	 */
	public class ColumnSelectionChangeEvent {
		
		public enum SelectionSourceType {
			CheckBoxList,
			RadioButtonList
		}
		
		private SelectionSourceType selectionSourceType;
		private ColumnDescription columnDescription;
		private boolean isSelected;
		
		/**
		 * Instantiates a new column selection change event.
		 *
		 * @param selectionSourceType the selection source type
		 * @param cd the ColumnDescription on which the event occurred
		 * @param isSelected the is selected
		 */
		public ColumnSelectionChangeEvent(SelectionSourceType selectionSourceType, ColumnDescription cd, boolean isSelected) {
			this.selectionSourceType = selectionSourceType;
			this.columnDescription = cd;
			this.isSelected = isSelected;
		}
		/**
		 * Returns the selection source.
		 * @return the selection source
		 */
		public SelectionSourceType getSelectionSourceType() {
			return selectionSourceType;
		}
		/**
		 * Returns the column description.
		 * @return the column description
		 */
		public ColumnDescription getColumnDescription() {
			return columnDescription;
		}
		/**
		 * Checks if is selected.
		 * @return true, if is selected
		 */
		public boolean isSelected() {
			return isSelected;
		}
	}
	
}
