package de.enflexit.df.core.processing.transformation.join.ui;

import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.stream.Collectors;

import de.enflexit.common.properties.Properties;
import de.enflexit.df.core.processing.transformation.DataTransformationService;
import de.enflexit.df.core.processing.transformation.graph.DataTableNode;
import de.enflexit.df.core.processing.transformation.join.DataTransformationJoinTables;
import de.enflexit.df.core.processing.transformation.join.DataTransformationJoinTables.InterpolationMode;
import de.enflexit.df.core.processing.transformation.ui.AbstractTransformationParameterConfigurationPanel;
import de.enflexit.df.core.processing.transformation.ui.DataTransformationConfigurationPanel;
import tech.tablesaw.columns.Column;
import tech.tablesaw.joining.JoinType;

import java.awt.Component;

import javax.swing.JLabel;
import javax.swing.JList;

import java.awt.Font;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellEditor;

import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.AbstractCellEditor;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;

/**
 * This panel allows to select one column from each involved table.
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class JoinTablesConfigurationPanel extends AbstractTransformationParameterConfigurationPanel {

	private static final long serialVersionUID = 9163445036477367442L;
	
	private JLabel jLabelHeader;
	private JScrollPane jScrollPaneSelectionTable;
	private JButton jButtonVerify;
	
	private JTable jTableSelectColumns;
	private JoinConfigurationTableModel tableSelectionModel;
	private JLabel jLabelJoinType;
	private JComboBox<JoinType> jComboBoxJoinType;
	private JLabel jLabelInterpolationMode;
	private JComboBox<InterpolationMode> jComboBoxInterpolationMode;

	/**
	 * Instantiates a new j panel join columns selection.
	 * @param transformation the transformation
	 */
	public JoinTablesConfigurationPanel(DataTransformationService transformation) {
		super(transformation);
		initialize();
	}
	private void initialize() {
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[]{0, 0, 0, 0};
		gridBagLayout.rowHeights = new int[]{0, 0, 0, 0, 0};
		gridBagLayout.columnWeights = new double[]{0.0, 1.0, 1.0, Double.MIN_VALUE};
		gridBagLayout.rowWeights = new double[]{0.0, 0.0, 0.0, 1.0, Double.MIN_VALUE};
		setLayout(gridBagLayout);
		GridBagConstraints gbc_jLabelJoinType = new GridBagConstraints();
		gbc_jLabelJoinType.anchor = GridBagConstraints.WEST;
		gbc_jLabelJoinType.insets = new Insets(0, 0, 5, 5);
		gbc_jLabelJoinType.gridx = 0;
		gbc_jLabelJoinType.gridy = 0;
		add(getJLabelJoinType(), gbc_jLabelJoinType);
		GridBagConstraints gbc_jComboBoxJoinType = new GridBagConstraints();
		gbc_jComboBoxJoinType.insets = new Insets(0, 0, 5, 5);
		gbc_jComboBoxJoinType.fill = GridBagConstraints.HORIZONTAL;
		gbc_jComboBoxJoinType.gridx = 1;
		gbc_jComboBoxJoinType.gridy = 0;
		add(getJComboBoxJoinType(), gbc_jComboBoxJoinType);
		GridBagConstraints gbc_jLabelInterpolationMode = new GridBagConstraints();
		gbc_jLabelInterpolationMode.anchor = GridBagConstraints.EAST;
		gbc_jLabelInterpolationMode.insets = new Insets(0, 0, 5, 5);
		gbc_jLabelInterpolationMode.gridx = 0;
		gbc_jLabelInterpolationMode.gridy = 1;
		add(getJLabelInterpolationMode(), gbc_jLabelInterpolationMode);
		GridBagConstraints gbc_jComboBoxInterpolationMode = new GridBagConstraints();
		gbc_jComboBoxInterpolationMode.insets = new Insets(0, 0, 5, 5);
		gbc_jComboBoxInterpolationMode.fill = GridBagConstraints.HORIZONTAL;
		gbc_jComboBoxInterpolationMode.gridx = 1;
		gbc_jComboBoxInterpolationMode.gridy = 1;
		add(getJComboBoxInterpolationMode(), gbc_jComboBoxInterpolationMode);
		GridBagConstraints gbc_jLabelHeader = new GridBagConstraints();
		gbc_jLabelHeader.anchor = GridBagConstraints.WEST;
		gbc_jLabelHeader.gridwidth = 2;
		gbc_jLabelHeader.insets = new Insets(0, 0, 5, 5);
		gbc_jLabelHeader.gridx = 0;
		gbc_jLabelHeader.gridy = 2;
		add(getJLabelHeader(), gbc_jLabelHeader);
		GridBagConstraints gbc_jButtonVerify = new GridBagConstraints();
		gbc_jButtonVerify.anchor = GridBagConstraints.EAST;
		gbc_jButtonVerify.insets = new Insets(0, 0, 5, 0);
		gbc_jButtonVerify.gridx = 2;
		gbc_jButtonVerify.gridy = 2;
		add(getJButtonVerify(), gbc_jButtonVerify);
		GridBagConstraints gbc_jScrollPaneSelectionTable = new GridBagConstraints();
		gbc_jScrollPaneSelectionTable.gridwidth = 3;
		gbc_jScrollPaneSelectionTable.fill = GridBagConstraints.BOTH;
		gbc_jScrollPaneSelectionTable.gridx = 0;
		gbc_jScrollPaneSelectionTable.gridy = 3;
		add(getJScrollPaneSelectionTable(), gbc_jScrollPaneSelectionTable);
	}
	
	private JLabel getJLabelJoinType() {
		if (jLabelJoinType == null) {
			jLabelJoinType = new JLabel("Join Type");
			jLabelJoinType.setFont(new Font("Dialog", Font.PLAIN, 12));
		}
		return jLabelJoinType;
	}
	private JComboBox<JoinType> getJComboBoxJoinType() {
		if (jComboBoxJoinType == null) {
			jComboBoxJoinType = new JComboBox<>();
			jComboBoxJoinType.setFont(new Font("Dialog", Font.PLAIN, 12));
			jComboBoxJoinType.setModel(new DefaultComboBoxModel<JoinType>(JoinType.values()));
		}
		return jComboBoxJoinType;
	}
	private JLabel getJLabelInterpolationMode() {
		if (jLabelInterpolationMode == null) {
			jLabelInterpolationMode = new JLabel("Interpolation Mode");
			jLabelInterpolationMode.setFont(new Font("Dialog", Font.PLAIN, 12));
		}
		return jLabelInterpolationMode;
	}
	private JComboBox<InterpolationMode> getJComboBoxInterpolationMode() {
		if (jComboBoxInterpolationMode == null) {
			jComboBoxInterpolationMode = new JComboBox<>();
			jComboBoxInterpolationMode.setFont(new Font("Dialog", Font.PLAIN, 12));
			jComboBoxInterpolationMode.setModel(new DefaultComboBoxModel<InterpolationMode>(InterpolationMode.values()));
		}
		return jComboBoxInterpolationMode;
	}
	private JLabel getJLabelHeader() {
		if (jLabelHeader == null) {
			jLabelHeader = new JLabel("Select table columns for joining");
			jLabelHeader.setFont(new Font("Dialog", Font.PLAIN, 12));
		}
		return jLabelHeader;
	}
	private JScrollPane getJScrollPaneSelectionTable() {
		if (jScrollPaneSelectionTable == null) {
			jScrollPaneSelectionTable = new JScrollPane();
			jScrollPaneSelectionTable.setViewportView(getJTableSelectColumns());
		}
		return jScrollPaneSelectionTable;
	}
	private JButton getJButtonVerify() {
		if (jButtonVerify == null) {
			jButtonVerify = new JButton("Verify");
			jButtonVerify.setFont(new Font("Dialog", Font.PLAIN, 12));
		}
		return jButtonVerify;
	}
	private JTable getJTableSelectColumns() {
		if (jTableSelectColumns == null) {
			jTableSelectColumns = new JTable();
			jTableSelectColumns.setModel(this.getTableSelectionModel());
			jTableSelectColumns.getColumnModel().getColumn(1).setCellEditor(new JoinConfigurationTableCellEditor(this.getTableSelectionModel()));
			jTableSelectColumns.getColumnModel().getColumn(0).setCellRenderer(new JoinConfigurationTableCellRenderer());
			jTableSelectColumns.getColumnModel().getColumn(1).setCellRenderer(new JoinConfigurationTableCellRenderer());
			
		}
		return jTableSelectColumns;
	}
	
	/**
	 * Gets the table selection model.
	 * @return the table selection model
	 */
	private JoinConfigurationTableModel getTableSelectionModel() {
		if (tableSelectionModel==null) {
			tableSelectionModel = new JoinConfigurationTableModel();
		}
		return tableSelectionModel;
	}

	/* (non-Javadoc)
	 * @see java.beans.PropertyChangeListener#propertyChange(java.beans.PropertyChangeEvent)
	 */
	@Override
	public void propertyChange(PropertyChangeEvent pce) {
		if (pce.getPropertyName().equals(DataTransformationConfigurationPanel.EVENT_ID_TABLE_ADDED)) {
			this.getTableSelectionModel().addTable((DataTableNode) pce.getNewValue());
		} else if (pce.getPropertyName().equals(DataTransformationConfigurationPanel.EVENT_ID_TABLE_REMOVED)) {
			this.getTableSelectionModel().removeTable((DataTableNode) pce.getOldValue());
		}
	}

	/* (non-Javadoc)
	 * @see de.enflexit.df.core.processing.transformation.ui.AbstractTransformationParameterConfigurationPanel#getConfiguredParameters()
	 */
	@Override
	public Properties getConfiguredParameters() {
		Properties parameters = new Properties();
		parameters.setStringValue(DataTransformationJoinTables.PARAM_NAME_JOIN_COLUMNS, this.joinColumnsToString());
		JoinType joinType = (JoinType) this.getJComboBoxJoinType().getSelectedItem();
		parameters.setStringValue(DataTransformationJoinTables.PARAM_NAME_JOIN_TYPE, joinType.toString());
		return parameters;
	}
	
	/**
	 * Creates a String representation of the configured join columns.
	 * @return the string
	 */
	private String joinColumnsToString() {
		ArrayList<String> joinColumnStringsList = new ArrayList<String>();
		for (int i=0; i<this.getTableSelectionModel().getRowCount(); i++) {
			DataTableNode joinTable = (DataTableNode) this.getTableSelectionModel().getValueAt(i, 0);
			Column<?> joinColumn = (Column<?>) this.getTableSelectionModel().getValueAt(i, 1);
			String joinColumnForTable = "[" + joinTable.getDataSourceUUID() + ":" + joinColumn.name() + "]";
			joinColumnStringsList.add(joinColumnForTable);
		}
		return joinColumnStringsList.stream().collect(Collectors.joining(","));
	}
	
	private void setJoinColumnsFromString(String joinColumnsString) {
		String[] joinColumnsArray = joinColumnsString.split(",");
		for (String joinColumnDefinition : joinColumnsArray) {
			int startIndex = joinColumnDefinition.startsWith("[") ? 1 : 0;
			int endIndex = joinColumnDefinition.endsWith("]") ? joinColumnDefinition.length()-1 : joinColumnDefinition.length();
			String[] tableUuidAndColumnName = joinColumnDefinition.substring(startIndex, endIndex).split(":");
			
			DataTableNode tableNode = this.getGraphController().getTableNodeByUUID(tableUuidAndColumnName[0]);
			if (tableNode==null) {
				System.err.println("No table node found for UUID " + tableUuidAndColumnName[0]);
			} else {
				Column<?> joinColumn = tableNode.getDataTable().column(tableUuidAndColumnName[1]);
				if (joinColumn==null) {
					System.err.println("Column " + tableUuidAndColumnName[1] + " not found for table " + tableNode.getLabelText());
				} else {
					this.getTableSelectionModel().addTable(tableNode, joinColumn);
				}
			}
			
		}
	}
	
	/* (non-Javadoc)
	 * @see de.enflexit.df.core.processing.transformation.ui.AbstractTransformationParameterConfigurationPanel#setConfiguredParameters(java.util.Map)
	 */
	@Override
	public void setConfiguredParameters(Properties parameters) {
		if (parameters!=null) {
			
			// --- Set the join columns to the table ----------------
			String joinColumnsString = parameters.getStringValue(DataTransformationJoinTables.PARAM_NAME_JOIN_COLUMNS);
			this.setJoinColumnsFromString(joinColumnsString);
			
			// --- Set the join type
			String joinTypeString = parameters.getStringValue(DataTransformationJoinTables.PARAM_NAME_JOIN_TYPE);
			JoinType joinType = joinTypeString!=null ? JoinType.valueOf(parameters.getStringValue(DataTransformationJoinTables.PARAM_NAME_JOIN_TYPE)) : JoinType.INNER;
			this.getJComboBoxJoinType().setSelectedItem(joinType);
		}
	}
	
	
	
	/**
	 * Wrapper class for the handling of table column selections.
	 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
	 */
	private class JoinConfigurationTableEntry {
		private final DataTableNode tableNode;
		private Column<?> selectedColumn;

		public JoinConfigurationTableEntry(DataTableNode table) {
			this.tableNode = table;
			if (table.getDataTable().columnCount() > 0) {
				this.selectedColumn = table.getDataTable().column(0);
			}
		}
		public DataTableNode getTableNode() {
			return tableNode;
		}
		
		public void setSelectedColumn(Column<?> selectedColumn) {
			this.selectedColumn = selectedColumn;
		}
		public Column<?> getSelectedColumn() {
			return selectedColumn;
		}
	}
	
	/**
	 * Custom table model for handling the selection of one column per table.
	 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
	 */
	private class JoinConfigurationTableModel extends AbstractTableModel {
		
		private static final long serialVersionUID = 9002990473734098303L;
		private ArrayList<JoinConfigurationTableEntry> selections;
		
		private ArrayList<JoinConfigurationTableEntry> getSelections() {
			if (selections==null) {
				selections = new ArrayList<JoinTablesConfigurationPanel.JoinConfigurationTableEntry>();
			}
			return selections;
		}

		/* (non-Javadoc)
		 * @see javax.swing.table.TableModel#getRowCount()
		 */
		@Override
		public int getRowCount() {
			return this.getSelections().size();
		}

		/* (non-Javadoc)
		 * @see javax.swing.table.TableModel#getColumnCount()
		 */
		@Override
		public int getColumnCount() {
			return 2;
		}
		
		/* (non-Javadoc)
		 * @see javax.swing.table.AbstractTableModel#getColumnName(int)
		 */
		@Override
		public String getColumnName(int column) {
			return switch(column) {
				case 0 -> "Table";
				case 1 -> "Column";
				default -> throw new IllegalArgumentException();
			};
		}
		
		/* (non-Javadoc)
		 * @see javax.swing.table.AbstractTableModel#isCellEditable(int, int)
		 */
		@Override
		public boolean isCellEditable(int rowIndex, int columnIndex) {
			return columnIndex==1;
		}

		/* (non-Javadoc)
		 * @see javax.swing.table.TableModel#getValueAt(int, int)
		 */
		@Override
		public Object getValueAt(int rowIndex, int columnIndex) {
			JoinConfigurationTableEntry selection = this.getSelections().get(rowIndex);
			
			return switch(columnIndex) {
				case 0 -> selection.getTableNode();
				case 1 -> selection.getSelectedColumn();
				default -> throw new IllegalArgumentException();
			};
		}
		
		/* (non-Javadoc)
		 * @see javax.swing.table.AbstractTableModel#setValueAt(java.lang.Object, int, int)
		 */
		@Override
		public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
			if (columnIndex==1) {
				JoinConfigurationTableEntry selection = selections.get(rowIndex);
				selection.setSelectedColumn((Column<?>) aValue);
				this.fireTableCellUpdated(rowIndex, columnIndex);
			}
		}
		
		/**
		 * Adds the table.
		 * @param tableNode the table
		 */
		public void addTable(DataTableNode tableNode) {
			this.addTable(tableNode, null);
		}
		
		/**
		 * Adds a table node to the table model, setting the provided column as selected.
		 * @param tableNode the table node
		 * @param selectedColumn the selected column
		 */
		public void addTable(DataTableNode tableNode, Column<?> selectedColumn) {
			
			// --- Make sure the same table node is not added twice -
			if (this.findSelectionForTableNode(tableNode)==null) {
				int row = this.getSelections().size();
				
				JoinConfigurationTableEntry tableSelection = new JoinConfigurationTableEntry(tableNode);
				if (selectedColumn!=null) {
					tableSelection.setSelectedColumn(selectedColumn);
				}
				this.getSelections().add(tableSelection);
				this.fireTableRowsInserted(row, row);
			}
		}
		
		
		/**
		 * Removes the table.
		 * @param tableNode the table
		 */
		public void removeTable(DataTableNode tableNode) {
			JoinConfigurationTableEntry selection = this.findSelectionForTableNode(tableNode);
			if (selection!=null) {
				int rowIndex = this.getSelections().indexOf(selection); 
				this.getSelections().remove(rowIndex);
				this.fireTableRowsDeleted(rowIndex, rowIndex);
			}
		}
		
		/**
		 * Finds the table selection object for the provided table.
		 * @param tableNode the table
		 * @return the table selection
		 */
		private JoinConfigurationTableEntry findSelectionForTableNode(DataTableNode tableNode) {
			for (JoinConfigurationTableEntry selection : this.getSelections()) {
				if (selection.getTableNode()==tableNode) {
					return selection;
				}
			}
			return null;
		}
		
		public JoinConfigurationTableEntry getSelection(int row) {
	        return selections.get(row);
	    }
	}
	
	/**
	 * ComboBox-based cell editor for column selection.
	 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
	 */
	private class JoinConfigurationTableCellEditor extends AbstractCellEditor implements TableCellEditor {
		
		private static final long serialVersionUID = 9023251161016795128L;
		private JComboBox<Column<?>> comboBox;
		private JoinConfigurationTableModel model;

		public JoinConfigurationTableCellEditor(JoinConfigurationTableModel model) {
			super();
			this.model = model;
		}

		/* (non-Javadoc)
		 * @see javax.swing.CellEditor#getCellEditorValue()
		 */
		@Override
		public Object getCellEditorValue() {
			return this.getComboBox().getSelectedItem();
		}

		/* (non-Javadoc)
		 * @see javax.swing.table.TableCellEditor#getTableCellEditorComponent(javax.swing.JTable, java.lang.Object, boolean, int, int)
		 */
		@Override
		public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
			
			JoinConfigurationTableEntry selection = model.getSelection(table.convertRowIndexToModel(row));

			this.getComboBox().removeAllItems();
			
			for (Column<?> col : selection.getTableNode().getDataTable().columns()) {
	            this.getComboBox().addItem(col);
	        }

	        this.getComboBox().setSelectedItem(selection.getSelectedColumn());

	        return comboBox;
		}
		
		/**
		 * Gets the combo box.
		 * @return the combo box
		 */
		private JComboBox<Column<?>> getComboBox() {
			if (comboBox==null) {
				comboBox = new JComboBox<Column<?>>();
				comboBox.addActionListener(new ActionListener() {
					
					@Override
					public void actionPerformed(ActionEvent e) {
						if (comboBox.getSelectedItem()!=null) {
							JoinConfigurationTableCellEditor.this.stopCellEditing();
						}
					}
				});
				
				comboBox.setRenderer(new DefaultListCellRenderer() {
					@Override
					public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
						super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
						if (value instanceof Column<?> column) {
							this.setText(column.name());
						}
						return this;
					}
				});
			}
			return comboBox;
		}
		
	}
	
	/**
	 * Simple table cell renderer, showing the name of the provided table or column
	 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
	 */
	private class JoinConfigurationTableCellRenderer extends DefaultTableCellRenderer {
		private static final long serialVersionUID = -7939348078905414343L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
			super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			
			if (value instanceof DataTableNode) {
				this.setText(((DataTableNode)value).getLabelText());
			} else if (value instanceof Column<?>) {
				this.setText(((Column<?>)value).name());
			}
			
			return this;
		}
	}
}
