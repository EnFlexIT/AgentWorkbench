package de.enflexit.df.impl.db;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.List;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;

import de.enflexit.awb.core.ui.AwbMessageDialog;
import de.enflexit.common.NumberHelper;
import de.enflexit.common.swing.AwbThemeImageIcon;
import de.enflexit.common.swing.KeyAdapter4Numbers;
import de.enflexit.common.swing.OwnerDetection;
import de.enflexit.df.core.BundleHelper;
import de.enflexit.df.core.TableHelper;
import de.enflexit.df.core.dataSources.integration.AbstractDataSourceDTNO;
import de.enflexit.df.core.dataSources.integration.AbstractPaginationDataLoader;
import de.enflexit.df.core.model.DataController;
import tech.tablesaw.api.Table;

/**
 * The Class JPanelQueryConfiguration.
 *
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class JPanelQueryConfiguration extends JPanel implements ActionListener, PropertyChangeListener {

	private static final long serialVersionUID = 1582587866051687200L;
	
	private static final int USER_REPLY_MODIFY_QUERY = 0;
	private static final int USER_REPLY_CREATE_NEW_QUERY = 1;
	
	private DatabaseDataSourceIntegration databaseDataSourceIntegration;
	
	private enum EditState {
		NoEditing,
		EditNewEntryUnsaved,
		EditKnownEntry,
		EditKnownEntryUnsaved,
	}
	
	private EditState editState;
	private DatabaseQuery databaseQueryEdit;
	private boolean isPauserEditStateDocumentListener;
	
	private JLabel jLabelHeader;
	private JScrollPane jScrollPaneSqlSatement;
	private JTextArea jTextAreaSqlStatement;
	private JLabel jLabelSQLHeader;
	private JLabel jLabelNo;
	private JTextField jTextFieldNo;
	private JLabel jLabelName;
	private JTextField jTextFieldName;
	
	private JScrollPane jScrollPaneSQLList;
	private JTable jTableDatabaseQueries;
	private DefaultTableModel tablModelDatabaseQuery;
	
	private JToolBar jToolBarDatabaseQuery;
	private JButton jButtonQueryAdd;
	private JButton jButtonQuerySave;
	private JButton jButtonQueryRemove;
	private JButton jButtonQueryUp;
	private JButton jButtonQueryDown;
	private JButton jButtonQueryCheck;
	private JButton jButtonShowTable;
	private JLabel jLabelRowsPerPage;
	private JTextField jTextFieldRowsPerPage;
	private JToggleButton jToggleButtonEnabledPagination;
	private JLabel jLabelSQLCheck;

	private JScrollPane jScrollPaneSqlCheckResult;
	private JTextArea jTextAreaSqlCheckResult;
	
	private JSeparator separator;
	private JPanelTableDictionary jPanelTableDictionary;
	
	private DatabaseConnection databaseConnection;
	
	
	/**
	 * Instantiates a new JPanel that enables to configure queries.
	 * @param databaseDataSourceIntegration the database data source integration
	 */
	public JPanelQueryConfiguration(DatabaseDataSourceIntegration databaseDataSourceIntegration) {
		this.databaseDataSourceIntegration = databaseDataSourceIntegration;
		this.initialize();
		this.fillTableModel();
		this.setEditState(EditState.NoEditing);
		this.updateTableDictionary();
		this.getDataController().addPropertyChangeListener(this);
	}
	
	/**
	 * Returns the data controller.
	 * @return the data controller
	 */
	public DataController getDataController() {
		return this.databaseDataSourceIntegration.getDataController();
	}
	
	/**
	 * Returns the current list of DatabaseQuery that belong to the {@link DatabaseDataSource}.
	 * @return the database query list
	 */
	private List<DatabaseQuery> getDatabaseQueryList() {
		return this.databaseDataSourceIntegration.getDataSource().getDatabaseQueryList();
	}
	/**
	 * Saves the current database query list.
	 */
	private void saveDatabaseQueryList() {
		this.databaseDataSourceIntegration.getDataSource().updateSubConfigurations();
	}
	/**
	 * Add the specified DatabaseQuery to the {@link DatabaseDataSource}.
	 *
	 * @param dbQueryToSave the DatabaseQuery to add
	 * @return the database query to data source
	 */
	private void addDatabaseQueryToDataSource(DatabaseQuery dbQueryToSave) {
		this.getDatabaseQueryList().add(dbQueryToSave);
		this.saveDatabaseQueryList();
	}
	/**
	 * Removes the database query to data source.
	 * @param dbQueryToRemove the DatabaseQuery to remove
	 */
	private void removeDatabaseQueryFromDataSource(DatabaseQuery dbQueryToRemove) {
		this.getDatabaseQueryList().remove(dbQueryToRemove);
		this.saveDatabaseQueryList();
	}
	
	/**
	 * Adds the specified DatabaseQuery as sub node.
	 * @param dbQueryToSave the DatabaseQuery to add
	 */
	private void addDatabaseQueryAsSubNode(DatabaseQuery dbQueryToSave) {
		this.databaseDataSourceIntegration.addDataTreeSubNode(dbQueryToSave);
	}
	/**
	 * Removes the specified DatabaseQuery as sub node.
	 * @param dbQueryToSave the DatabaseQuery to remove
	 */
	private void removeDatabaseQueryAsSubNode(DatabaseQuery dbQueryToSave) {
		this.databaseDataSourceIntegration.removeDataTreeSubNode(dbQueryToSave);
	}
	/**
	 * Updates the appearance of the DatabaseQuery-sub node in model tree.
	 * @param dbQueryToUpdate the DatabaseQuery to update
	 */
	private void updateDatabaseQuerySubNodeInModelTree(DatabaseQuery dbQueryToUpdate) {
		DefaultMutableTreeNode treeNodeDbQuery = this.databaseDataSourceIntegration.getDataTreeSubNode(dbQueryToUpdate);
		if (treeNodeDbQuery!=null) {
			this.getDataController().getDataTreeModel().nodeChanged(treeNodeDbQuery);
		}
	}
	
	/**
	 * Returns the currently selected data tree node data source.
	 * @return the selected data tree node data source
	 */
	private DatabaseDataSourceDTNO4SQL getDatabaseDataSourceDTNO4SQL() {
		return this.databaseDataSourceIntegration.getDataTreeSubNodeDTNO(this.getDatabaseQuery());
	}
	/**
	 * Reload table asynchronous.
	 */
	private void reloadDataTableAsynchronous() {
		DatabaseDataSourceDTNO4SQL dtno = this.getDatabaseDataSourceDTNO4SQL();
		if (dtno!=null) dtno.reloadDataTableAsynchronous();
	}
	/**
	 * Returns the current AbstractPaginationDataLoader or <code>null</code>, if no data tree node can be found.
	 * @return the pagination data loader
	 */
	private AbstractPaginationDataLoader<?> getPaginationDataLoader() {
		AbstractDataSourceDTNO<?> dtnoDS = getDatabaseDataSourceDTNO4SQL();
		return (dtnoDS==null ? null : dtnoDS.getPaginationDataLoader());
	}
	
	
	/**
	 * Initialize.
	 */
	private void initialize() {
		
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[]{0, 0, 0, 0};
		gridBagLayout.rowHeights = new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
		gridBagLayout.columnWeights = new double[]{0.0, 0.0, 0.0, 1.0};
		gridBagLayout.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, Double.MIN_VALUE};
		this.setLayout(gridBagLayout);
		
		GridBagConstraints gbc_jLabelHeader = new GridBagConstraints();
		gbc_jLabelHeader.gridwidth = 4;
		gbc_jLabelHeader.anchor = GridBagConstraints.WEST;
		gbc_jLabelHeader.insets = new Insets(10, 10, 0, 0);
		gbc_jLabelHeader.gridx = 0;
		gbc_jLabelHeader.gridy = 0;
		this.add(this.getJLabelHeader(), gbc_jLabelHeader);
		GridBagConstraints gbc_jScrollPaneSQLList = new GridBagConstraints();
		gbc_jScrollPaneSQLList.insets = new Insets(10, 10, 0, 10);
		gbc_jScrollPaneSQLList.gridwidth = 4;
		gbc_jScrollPaneSQLList.fill = GridBagConstraints.BOTH;
		gbc_jScrollPaneSQLList.gridx = 0;
		gbc_jScrollPaneSQLList.gridy = 1;
		this.add(this.getJScrollPaneSQLList(), gbc_jScrollPaneSQLList);
		GridBagConstraints gbc_jToolBarDatabaseQuery = new GridBagConstraints();
		gbc_jToolBarDatabaseQuery.anchor = GridBagConstraints.WEST;
		gbc_jToolBarDatabaseQuery.insets = new Insets(10, 10, 0, 10);
		gbc_jToolBarDatabaseQuery.gridwidth = 4;
		gbc_jToolBarDatabaseQuery.gridx = 0;
		gbc_jToolBarDatabaseQuery.gridy = 2;
		this.add(this.getJToolBarDatabaseQuery(), gbc_jToolBarDatabaseQuery);
		GridBagConstraints gbc_jLabelNo = new GridBagConstraints();
		gbc_jLabelNo.insets = new Insets(10, 10, 0, 0);
		gbc_jLabelNo.anchor = GridBagConstraints.WEST;
		gbc_jLabelNo.gridx = 0;
		gbc_jLabelNo.gridy = 3;
		this.add(this.getJLabelNo(), gbc_jLabelNo);
		GridBagConstraints gbc_jTextFieldNo = new GridBagConstraints();
		gbc_jTextFieldNo.anchor = GridBagConstraints.WEST;
		gbc_jTextFieldNo.insets = new Insets(10, 5, 0, 0);
		gbc_jTextFieldNo.gridx = 1;
		gbc_jTextFieldNo.gridy = 3;
		this.add(this.getJTextFieldNo(), gbc_jTextFieldNo);
		GridBagConstraints gbc_jLabelName = new GridBagConstraints();
		gbc_jLabelName.anchor = GridBagConstraints.WEST;
		gbc_jLabelName.insets = new Insets(10, 10, 0, 0);
		gbc_jLabelName.gridx = 0;
		gbc_jLabelName.gridy = 4;
		this.add(this.getJLabelName(), gbc_jLabelName);
		GridBagConstraints gbc_jTextFieldName = new GridBagConstraints();
		gbc_jTextFieldName.gridwidth = 2;
		gbc_jTextFieldName.anchor = GridBagConstraints.WEST;
		gbc_jTextFieldName.insets = new Insets(10, 5, 0, 0);
		gbc_jTextFieldName.gridx = 1;
		gbc_jTextFieldName.gridy = 4;
		this.add(this.getJTextFieldName(), gbc_jTextFieldName);
		GridBagConstraints gbc_jLabelSQLHeader = new GridBagConstraints();
		gbc_jLabelSQLHeader.insets = new Insets(12, 10, 0, 0);
		gbc_jLabelSQLHeader.anchor = GridBagConstraints.NORTHWEST;
		gbc_jLabelSQLHeader.gridx = 0;
		gbc_jLabelSQLHeader.gridy = 5;
		this.add(this.getJLabelSQLHeader(), gbc_jLabelSQLHeader);
		GridBagConstraints gbc_scrollPaneSqlStatement = new GridBagConstraints();
		gbc_scrollPaneSqlStatement.gridwidth = 3;
		gbc_scrollPaneSqlStatement.insets = new Insets(10, 5, 0, 10);
		gbc_scrollPaneSqlStatement.fill = GridBagConstraints.BOTH;
		gbc_scrollPaneSqlStatement.gridx = 1;
		gbc_scrollPaneSqlStatement.gridy = 5;
		this.add(this.getJScrollPaneSqlSatement(), gbc_scrollPaneSqlStatement);
		GridBagConstraints gbc_jLabelSQLCheck = new GridBagConstraints();
		gbc_jLabelSQLCheck.anchor = GridBagConstraints.NORTH;
		gbc_jLabelSQLCheck.insets = new Insets(12, 10, 0, 0);
		gbc_jLabelSQLCheck.gridx = 0;
		gbc_jLabelSQLCheck.gridy = 6;
		add(getJLabelSQLCheck(), gbc_jLabelSQLCheck);
		GridBagConstraints gbc_jScrollPaneSqlCheckResult = new GridBagConstraints();
		gbc_jScrollPaneSqlCheckResult.insets = new Insets(10, 5, 0, 10);
		gbc_jScrollPaneSqlCheckResult.gridwidth = 3;
		gbc_jScrollPaneSqlCheckResult.fill = GridBagConstraints.BOTH;
		gbc_jScrollPaneSqlCheckResult.gridx = 1;
		gbc_jScrollPaneSqlCheckResult.gridy = 6;
		add(getJScrollPaneSqlCheckResult(), gbc_jScrollPaneSqlCheckResult);
		GridBagConstraints gbc_separator = new GridBagConstraints();
		gbc_separator.fill = GridBagConstraints.HORIZONTAL;
		gbc_separator.insets = new Insets(10, 10, 0, 10);
		gbc_separator.gridwidth = 4;
		gbc_separator.gridx = 0;
		gbc_separator.gridy = 7;
		add(getSeparator(), gbc_separator);
		GridBagConstraints gbc_panelTableDictionary = new GridBagConstraints();
		gbc_panelTableDictionary.insets = new Insets(10, 10, 10, 10);
		gbc_panelTableDictionary.gridwidth = 4;
		gbc_panelTableDictionary.fill = GridBagConstraints.BOTH;
		gbc_panelTableDictionary.gridx = 0;
		gbc_panelTableDictionary.gridy = 8;
		add(getJPanelTableDictionary(), gbc_panelTableDictionary);
		
	}
	
	private JLabel getJLabelHeader() {
		if (jLabelHeader == null) {
			jLabelHeader = new JLabel("Tables, Views or Queries used with the Database-Connection");
			jLabelHeader.setFont(new Font("Dialog", Font.BOLD, 14));
		}
		return jLabelHeader;
	}
	
	private JScrollPane getJScrollPaneSQLList() {
		if (jScrollPaneSQLList == null) {
			jScrollPaneSQLList = new JScrollPane(this.getJTableDatabaseQueries());
			jScrollPaneSQLList.setPreferredSize(new Dimension(300, 180));
		}
		return jScrollPaneSQLList;
	}
	private JTable getJTableDatabaseQueries() {
		if (jTableDatabaseQueries==null) {
			jTableDatabaseQueries = new JTable(this.getTableModelDatabaseQuery());
			jTableDatabaseQueries.setFillsViewportHeight(true);
			jTableDatabaseQueries.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
			jTableDatabaseQueries.getTableHeader().setReorderingAllowed(false);
			jTableDatabaseQueries.setFont(new Font("Dialog", Font.PLAIN, 12));
			
			// --- Define the column widths -------------------------
			TableColumnModel colModel = jTableDatabaseQueries.getColumnModel();
			colModel.getColumn(0).setPreferredWidth(0);
			colModel.getColumn(0).setMinWidth(0);
			colModel.getColumn(0).setMaxWidth(0);
			
			colModel.getColumn(1).setPreferredWidth(60);
			colModel.getColumn(1).setMinWidth(40);
			colModel.getColumn(1).setMaxWidth(80);
					
			colModel.getColumn(2).setPreferredWidth(240);
			colModel.getColumn(2).setMinWidth(100);
			colModel.getColumn(2).setMaxWidth(300);
			
			
			jTableDatabaseQueries.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
				@Override
				public void valueChanged(ListSelectionEvent lsEv) {
					
					if (lsEv.getValueIsAdjusting()==true) return;
					
					int rowSelected = JPanelQueryConfiguration.this.getJTableDatabaseQueries().getSelectedRow();
					if (rowSelected==-1) return;
					
					if (JPanelQueryConfiguration.this.isContinueFocusChangeOfDatabaseQuery()==true) {
						DatabaseQuery dbQuery = (DatabaseQuery) JPanelQueryConfiguration.this.getJTableDatabaseQueries().getValueAt(rowSelected, 0);
						JPanelQueryConfiguration.this.setDatabaseQuery(dbQuery);
						JPanelQueryConfiguration.this.setEditState(EditState.EditKnownEntry);
						JPanelQueryConfiguration.this.updateDictionaryPanelSelections();
					} else {
						JPanelQueryConfiguration.this.selectDataBaseQueryInTable(JPanelQueryConfiguration.this.getDatabaseQuery());
						JPanelQueryConfiguration.this.updateDictionaryPanelSelections();
					}
				}
			});
			
		}
		return jTableDatabaseQueries;
	}
	private DefaultTableModel getTableModelDatabaseQuery() {
		if (tablModelDatabaseQuery==null) {
			
			Vector<String> headerVector = new Vector<>();
			headerVector.add("DatabaseQuery");
			headerVector.add("No.");
			headerVector.add("Name");
			headerVector.add("SQL-Statement");
			
			tablModelDatabaseQuery = new DefaultTableModel(null, headerVector) {
				@Override
				public boolean isCellEditable(int row, int column) {
					return false;
				}
				@Override
				public Class<?> getColumnClass(int columnIndex) {
					
					Class<?> clazz = super.getColumnClass(columnIndex); 
					switch (columnIndex) {
					case 0:
						break;
					case 1:
						clazz = Integer.class;
						break;
					case 2:
						clazz = String.class;
						break;
					case 3:
						clazz = String.class;
						break;
					}
					return clazz;
				}
			};
		}
		return tablModelDatabaseQuery;
	}
	/**
	 * Returns the row index of specified {@link DatabaseQuery}.
	 *
	 * @param dbQuery the DatabaseQuery to search for
	 * @return the table model row
	 */
	private int getTableModelRowIndex(DatabaseQuery dbQuery) {
		
		int modelRowToRemove = -1;
		for (int row = 0; row < this.getTableModelDatabaseQuery().getRowCount(); row++) {
			DatabaseQuery dbQueryCheck = (DatabaseQuery) this.getTableModelDatabaseQuery().getValueAt(row, 0);
			if (dbQueryCheck.equals(dbQuery)==true) {
				modelRowToRemove = row;
			}
		}
		return modelRowToRemove;
	}
	
	/**
	 * Fills the table model with the already defined DatabaseQueries.
	 */
	private void fillTableModel() {
		this.getDatabaseQueryList().forEach(dbQuery -> this.addDatabaseQueryToTable(dbQuery) );
	}
	
	/**
	 * Adds a DatabaseQuery to the table model.
	 *
	 * @param dbQuery the DatabaseQuery
	 */
	private void addDatabaseQueryToTable(DatabaseQuery dbQuery) {
		this.addDatabaseQueryToTable(dbQuery, null);
	}
	/**
	 * Adds a DatabaseQuery to the table model.
	 *
	 * @param dbQuery the DatabaseQuery
	 * @param atRowIndex the at row index
	 */
	private void addDatabaseQueryToTable(DatabaseQuery dbQuery, Integer atRowIndex) {
		Vector<Object> row = new Vector<>();
		row.add(dbQuery);
		row.add(dbQuery.getNumber());
		row.add(dbQuery.getName());
		row.add(dbQuery.getSqlStatement());
		if (atRowIndex==null) {
			this.getTableModelDatabaseQuery().addRow(row);
		} else {
			this.getTableModelDatabaseQuery().insertRow(atRowIndex, row);
		}
	}
	/**
	 * Updates the table row of the specified DatabaseQuery.
	 * @param dbQuery the db query
	 */
	private void updateDatabaseQueryInTable(DatabaseQuery dbQuery) {
		
		int modelRowToUpdate = this.getTableModelRowIndex(dbQuery);
		if (modelRowToUpdate==-1) return;
		
		this.getTableModelDatabaseQuery().setValueAt(dbQuery.getNumber(), modelRowToUpdate, 1);
		this.getTableModelDatabaseQuery().setValueAt(dbQuery.getName(), modelRowToUpdate, 2);
		this.getTableModelDatabaseQuery().setValueAt(dbQuery.getSqlStatement(), modelRowToUpdate, 3);
	}
	
	/**
	 * Removes the DatabaseQuery from the table.
	 *
	 * @param dbQuery the DatabaseQuery to delete 
	 * @return the index position at which the query was located 
	 */
	private int removeDatabaseQueryFromTable(DatabaseQuery dbQuery) {
		
		if (dbQuery==null) return -1;
		
		int modelRowToRemove = this.getTableModelRowIndex(dbQuery);
		if (modelRowToRemove==-1) return -1;
		
		// --- Remove the element -----------------------------------
		this.getTableModelDatabaseQuery().removeRow(modelRowToRemove);
		
		// --- Re-number the remaining DatabaseQuery's --------------
		for (int row = 0; row < this.getTableModelDatabaseQuery().getRowCount(); row++) {
			DatabaseQuery dbQueryCheck = (DatabaseQuery) this.getTableModelDatabaseQuery().getValueAt(row, 0);
			dbQueryCheck.setNumber(row + 1);
			this.getTableModelDatabaseQuery().setValueAt(row + 1, row, 1);
		}
		return modelRowToRemove;
	}
	/**
	 * Selects the specified Database query in the table.
	 * @param dbQuery the DatabaseQuery to focus
	 */
	private void selectDataBaseQueryInTable(DatabaseQuery dbQuery) {
		
		if (dbQuery==null) return;
		
		int prevSelModel = this.getTableModelRowIndex(dbQuery);
		int prevSelTable = this.getJTableDatabaseQueries().convertRowIndexToView(prevSelModel);
		if (prevSelModel==-1) {
			this.getJTableDatabaseQueries().clearSelection();	
		} else {
			this.getJTableDatabaseQueries().getSelectionModel().setSelectionInterval(prevSelTable, prevSelTable);
		}
	}

	
	private JToolBar getJToolBarDatabaseQuery() {
		if (jToolBarDatabaseQuery == null) {
			jToolBarDatabaseQuery = new JToolBar();
			jToolBarDatabaseQuery.setFont(new Font("Dialog", Font.PLAIN, 12));
			jToolBarDatabaseQuery.setFloatable(false);
			
			jToolBarDatabaseQuery.add(this.getJButtonQueryAdd());
			jToolBarDatabaseQuery.add(this.getJButtonQuerySave());
			jToolBarDatabaseQuery.add(this.getJButtonQueryRemove());
			jToolBarDatabaseQuery.addSeparator();
			jToolBarDatabaseQuery.add(this.getJButtonQueryUp());
			jToolBarDatabaseQuery.add(this.getJButtonQueryDown());
			jToolBarDatabaseQuery.addSeparator();
			jToolBarDatabaseQuery.add(getJButtonQueryCheck());
			jToolBarDatabaseQuery.add(getJButtonShowTable());
			jToolBarDatabaseQuery.addSeparator();
			jToolBarDatabaseQuery.add(this.getJToggleButtonEnabledPagination());
			jToolBarDatabaseQuery.add(this.getJLabelRowsPerPage());
			jToolBarDatabaseQuery.add(this.getJTextFieldRowsPerPage());
			
		}
		return jToolBarDatabaseQuery;
	}
	
	private JButton getJButtonQueryAdd() {
		if (jButtonQueryAdd == null) {
			jButtonQueryAdd = new JButton();
			jButtonQueryAdd.setIcon(BundleHelper.getImageIcon("ListPlus.png"));
			jButtonQueryAdd.setToolTipText("Add new query");
			jButtonQueryAdd.setPreferredSize(new Dimension(26, 26));
			jButtonQueryAdd.addActionListener(this);
		}
		return jButtonQueryAdd;
	}
	private JButton getJButtonQuerySave() {
		if (jButtonQuerySave == null) {
			jButtonQuerySave = new JButton();
			jButtonQuerySave.setIcon(BundleHelper.getImageIcon("MBsave.png"));
			jButtonQuerySave.setToolTipText("Save selected query");
			jButtonQuerySave.setPreferredSize(new Dimension(26, 26));
			jButtonQuerySave.addActionListener(this);
		}
		return jButtonQuerySave;
	}
	private JButton getJButtonQueryRemove() {
		if (jButtonQueryRemove == null) {
			jButtonQueryRemove = new JButton();
			jButtonQueryRemove.setIcon(BundleHelper.getImageIcon("ListMinus.png"));
			jButtonQueryRemove.setToolTipText("Remove selected query");
			jButtonQueryRemove.setPreferredSize(new Dimension(26, 26));
			jButtonQueryRemove.addActionListener(this);
		}
		return jButtonQueryRemove;
	}
	
	
	private JButton getJButtonQueryUp() {
		if (jButtonQueryUp == null) {
			jButtonQueryUp = new JButton();
			jButtonQueryUp.setIcon(BundleHelper.getImageIcon("ArrowUp.png"));
			jButtonQueryUp.setToolTipText("Move selected query up");
			jButtonQueryUp.setPreferredSize(new Dimension(26, 26));
			jButtonQueryUp.addActionListener(this);
		}
		return jButtonQueryUp;
	}
	private JButton getJButtonQueryDown() {
		if (jButtonQueryDown == null) {
			jButtonQueryDown = new JButton();
			jButtonQueryDown.setIcon(BundleHelper.getImageIcon("ArrowDown.png"));
			jButtonQueryDown.setToolTipText("Move selected query down");
			jButtonQueryDown.setPreferredSize(new Dimension(26, 26));
			jButtonQueryDown.addActionListener(this);
		}
		return jButtonQueryDown;
	}
	
	
	private JButton getJButtonQueryCheck() {
		if (jButtonQueryCheck == null) {
			jButtonQueryCheck = new JButton();
			jButtonQueryCheck.setIcon(BundleHelper.getImageIcon("MBcheckRed.png"));
			jButtonQueryCheck.setToolTipText("Check current SQL statement");
			jButtonQueryCheck.setPreferredSize(new Dimension(26, 26));
			jButtonQueryCheck.addActionListener(this);
		}
		return jButtonQueryCheck;
	}
	private void setJButtonQueryCheck(boolean isValidSqlStatement) {
		if (isValidSqlStatement==true) {
			this.getJButtonQueryCheck().setIcon(BundleHelper.getImageIcon("MBcheckGreen.png"));
		} else {
			this.getJButtonQueryCheck().setIcon(BundleHelper.getImageIcon("MBcheckRed.png"));
		}
	}
	
	private JButton getJButtonShowTable() {
		if (jButtonShowTable == null) {
			jButtonShowTable = new JButton();
			jButtonShowTable.setIcon(BundleHelper.getImageIcon("MBtable.png"));
			jButtonShowTable.setToolTipText("Show data table");
			jButtonShowTable.setPreferredSize(new Dimension(26, 26));
			jButtonShowTable.addActionListener(this);
		}
		return jButtonShowTable;
	}
	

	private JToggleButton getJToggleButtonEnabledPagination() {
		if (jToggleButtonEnabledPagination==null) {
			jToggleButtonEnabledPagination = new JToggleButton();
			jToggleButtonEnabledPagination.setToolTipText("Pagination On / Off");
			jToggleButtonEnabledPagination.setPreferredSize(new Dimension(26, 26));
			jToggleButtonEnabledPagination.setMinimumSize(new Dimension(26, 26));
			jToggleButtonEnabledPagination.addActionListener(this);
			this.setJToggleButtonEnabledPaginationIcon();
		}
		return jToggleButtonEnabledPagination;
	}
	private void setJToggleButtonEnabledPaginationIcon() {
		if (this.getJToggleButtonEnabledPagination().isSelected()==true) {
			this.getJToggleButtonEnabledPagination().setIcon(new AwbThemeImageIcon(BundleHelper.getImageIcon("Pagination-On.png")));
			this.getJToggleButtonEnabledPagination().setToolTipText("Pagination enabled");
			this.getJLabelRowsPerPage().setEnabled(true);
			this.getJTextFieldRowsPerPage().setEnabled(true);
			this.getJTextFieldRowsPerPage().setEditable(true);
		} else {
			this.getJToggleButtonEnabledPagination().setIcon(new AwbThemeImageIcon(BundleHelper.getImageIcon("Pagination-Off.png")));
			this.getJToggleButtonEnabledPagination().setToolTipText("Pagination disbaled");
			this.getJLabelRowsPerPage().setEnabled(false);
			this.getJTextFieldRowsPerPage().setEnabled(false);
			this.getJTextFieldRowsPerPage().setEditable(false);
		}
	}
	private JLabel getJLabelRowsPerPage() {
		if (jLabelRowsPerPage == null) {
			jLabelRowsPerPage = new JLabel("Rows / Page:  ");
			jLabelRowsPerPage.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelRowsPerPage;
	}
	private JTextField getJTextFieldRowsPerPage() {
		if (jTextFieldRowsPerPage == null) {
			jTextFieldRowsPerPage = new JTextField();
			jTextFieldRowsPerPage.setFont(new Font("Dialog", Font.PLAIN, 12));
			jTextFieldRowsPerPage.setHorizontalAlignment(JTextField.CENTER);
			jTextFieldRowsPerPage.setPreferredSize(new Dimension(60, 24));
			jTextFieldRowsPerPage.addKeyListener(new KeyAdapter4Numbers(false));
			jTextFieldRowsPerPage.getDocument().addDocumentListener(this.getDocumentListenerForEditState());
		}
		return jTextFieldRowsPerPage;
	}
	
	/**
	 * Sets the rows per page and (de-)activates the corresponding components.
	 * @param noOfRows the new rows per page
	 */
	private void setRowsPerPage(int noOfRows) {
		
		boolean pagnationEnabled = (noOfRows>0); 
		
		this.getJToggleButtonEnabledPagination().setSelected(pagnationEnabled);
		this.setJToggleButtonEnabledPaginationIcon();
		this.getJTextFieldRowsPerPage().setText(Math.abs(noOfRows) + ""); 
	}
	/**
	 * Gets the rows per page.
	 * @return the rows per page
	 */
	private int getRowsPerPage() {
		
		Integer rowsPerPage = NumberHelper.parseInteger(this.getJTextFieldRowsPerPage().getText());
		if (rowsPerPage==null) {
			rowsPerPage = 1000;
		}
		
		if (this.getJToggleButtonEnabledPagination().isSelected()==false) {
			rowsPerPage = rowsPerPage * (-1);
		}
		return rowsPerPage;
	}
	
	
	private JLabel getJLabelNo() {
		if (jLabelNo == null) {
			jLabelNo = new JLabel("Number:");
			jLabelNo.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelNo;
	}
	private JTextField getJTextFieldNo() {
		if (jTextFieldNo == null) {
			jTextFieldNo = new JTextField();
			jTextFieldNo.setFont(new Font("Dialog", Font.PLAIN, 12));
			jTextFieldNo.setPreferredSize(new Dimension(60, 26));
			jTextFieldNo.setEditable(false);
		}
		return jTextFieldNo;
	}
	private JLabel getJLabelName() {
		if (jLabelName == null) {
			jLabelName = new JLabel("Name:");
			jLabelName.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelName;
	}
	private JTextField getJTextFieldName() {
		if (jTextFieldName == null) {
			jTextFieldName = new JTextField();
			jTextFieldName.setFont(new Font("Dialog", Font.PLAIN, 12));
			jTextFieldName.setPreferredSize(new Dimension(240, 26) );
			jTextFieldName.getDocument().addDocumentListener(this.getDocumentListenerForEditState());
		}
		return jTextFieldName;
	}
	private JLabel getJLabelSQLHeader() {
		if (jLabelSQLHeader == null) {
			jLabelSQLHeader = new JLabel("SQL-Statement:");
			jLabelSQLHeader.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelSQLHeader;
	}

	private JScrollPane getJScrollPaneSqlSatement() {
		if (jScrollPaneSqlSatement == null) {
			jScrollPaneSqlSatement = new JScrollPane();
			jScrollPaneSqlSatement.setPreferredSize(new Dimension(200, 78));
			jScrollPaneSqlSatement.setViewportView(this.getJTextAreaSqlStatement());
		}
		return jScrollPaneSqlSatement;
	}
	private JTextArea getJTextAreaSqlStatement() {
		if (jTextAreaSqlStatement == null) {
			jTextAreaSqlStatement = new JTextArea();
			jTextAreaSqlStatement.setFont(new Font("Monospaced", Font.PLAIN, 12));
			jTextAreaSqlStatement.getDocument().addDocumentListener(this.getDocumentListenerForEditState());
			jTextAreaSqlStatement.setLineWrap(true);
			jTextAreaSqlStatement.setWrapStyleWord(true);
		}
		return jTextAreaSqlStatement;
	}
	private JLabel getJLabelSQLCheck() {
		if (jLabelSQLCheck == null) {
			jLabelSQLCheck = new JLabel("SQL Validity-Check:");
			jLabelSQLCheck.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelSQLCheck;
	}
	private JScrollPane getJScrollPaneSqlCheckResult() {
		if (jScrollPaneSqlCheckResult == null) {
			jScrollPaneSqlCheckResult = new JScrollPane();
			jScrollPaneSqlCheckResult.setPreferredSize(new Dimension(200, 78));
			jScrollPaneSqlCheckResult.setViewportView(this.getJTextAreaSqlCheckResult());
		}
		return jScrollPaneSqlCheckResult;
	}
	private JTextArea getJTextAreaSqlCheckResult() {
		if (jTextAreaSqlCheckResult == null) {
			jTextAreaSqlCheckResult = new JTextArea();
			jTextAreaSqlCheckResult.setEditable(false);
			jTextAreaSqlCheckResult.setFont(new Font("Monospaced", Font.PLAIN, 12));
			jTextAreaSqlCheckResult.setLineWrap(true);
			jTextAreaSqlCheckResult.setWrapStyleWord(true);
		}
		return jTextAreaSqlCheckResult;
	}

	
	/**
	 * Sets the pagination data loader activated.
	 * @param activate the new pagination data loader activated
	 */
	private void setPaginationDataLoaderActivated(boolean activate) {
		if (this.getPaginationDataLoader()!=null) {
			this.getPaginationDataLoader().setPaginationActivated(activate);
		}
	}
	
	/**
	 * Returns a DocumentListener that reacts on changes by setting a new current EditState
	 * @return the document listener for edit state
	 */
	private DocumentListener getDocumentListenerForEditState() {
		
		return new DocumentListener() {
			@Override
			public void removeUpdate(DocumentEvent e) {
				this.updateEditState();
			}
			@Override
			public void insertUpdate(DocumentEvent e) {
				this.updateEditState();
			}
			@Override
			public void changedUpdate(DocumentEvent e) {
				this.updateEditState();
			}
			private void updateEditState() {
				if (JPanelQueryConfiguration.this.isPauserEditStateDocumentListener==true) return;
				if (JPanelQueryConfiguration.this.getEditState()!=EditState.EditNewEntryUnsaved) {
					JPanelQueryConfiguration.this.setEditState(EditState.EditKnownEntryUnsaved);
				}
			}
		};
	}
	
	private JSeparator getSeparator() {
		if (separator == null) {
			separator = new JSeparator();
		}
		return separator;
	}
	/**
	 * Returns the panel table dictionary.
	 * @return the panel table dictionary
	 */
	private JPanelTableDictionary getJPanelTableDictionary() {
		if (jPanelTableDictionary == null) {
			jPanelTableDictionary = new JPanelTableDictionary(null);
			jPanelTableDictionary.setPreferredSize(new Dimension(200, 300));
			jPanelTableDictionary.addPropertyChangeListener(this);
		}
		return jPanelTableDictionary;
	}
	
	/**
	 * Sets the database query, currently edited.
	 * @param dbQuery the new database query
	 */
	private void setDatabaseQuery(DatabaseQuery dbQuery) {
		
		boolean isEnabledEditing = (dbQuery!=null);

		this.isPauserEditStateDocumentListener = true;
		if (isEnabledEditing==false) {
			this.getJTextFieldNo().setText("");
			this.getJTextFieldName().setText("");
			this.getJTextAreaSqlStatement().setText("");
			this.setRowsPerPage(1000);
		} else {
			this.getJTextFieldNo().setText(dbQuery.getNumber() + "");
			this.getJTextFieldName().setText(dbQuery.getName());
			this.getJTextAreaSqlStatement().setText(dbQuery.getSqlStatement());	
			this.setRowsPerPage(dbQuery.getRowsPerPage());
		}
		this.isPauserEditStateDocumentListener = false;
		
		this.getJTextFieldName().setEditable(isEnabledEditing);
		this.getJTextAreaSqlStatement().setEditable(isEnabledEditing);
		
		this.databaseQueryEdit = dbQuery;
		this.checkCurrentSqlStatement();
	}
	/**
	 * Returns the DatabaseQuery currently edited.
	 * @return the database query
	 */
	private DatabaseQuery getDatabaseQuery() {
		if (this.databaseQueryEdit!=null) {
			this.databaseQueryEdit.setNumber(NumberHelper.parseInteger(this.getJTextFieldNo().getText()));
			this.databaseQueryEdit.setName(this.getJTextFieldName().getText());
			this.databaseQueryEdit.setSqlStatement(this.getJTextAreaSqlStatement().getText());
			this.databaseQueryEdit.setRowsPerPage(this.getRowsPerPage());
		}
		return databaseQueryEdit;
	}
	
	/**
	 * Sets the edits the state.
	 * @param editState the new edits the state
	 */
	private void setEditState(EditState editState) {
		
		if (editState!=null && editState==this.editState) return;
		
		this.editState = editState;
		switch (this.editState) {
		case NoEditing:
			this.getJButtonQueryAdd().setEnabled(true);
			this.getJButtonQuerySave().setEnabled(false);
			this.getJButtonQueryRemove().setEnabled(false);
			this.getJButtonQueryUp().setEnabled(false);
			this.getJButtonQueryDown().setEnabled(false);
			this.getJButtonQueryCheck().setEnabled(false);
			this.getJButtonShowTable().setEnabled(false);
			this.getJToggleButtonEnabledPagination().setEnabled(false);
			this.getJLabelRowsPerPage().setEnabled(false);
			this.getJTextFieldRowsPerPage().setEnabled(false);
			break;
			
		case EditNewEntryUnsaved:
			this.getJButtonQueryAdd().setEnabled(false);
			this.getJButtonQuerySave().setEnabled(true);
			this.getJButtonQueryRemove().setEnabled(true);
			this.getJButtonQueryUp().setEnabled(false);
			this.getJButtonQueryDown().setEnabled(false);
			this.getJButtonQueryCheck().setEnabled(true);
			this.getJButtonShowTable().setEnabled(true);
			this.getJToggleButtonEnabledPagination().setEnabled(false);
			this.getJLabelRowsPerPage().setEnabled(false);
			this.getJTextFieldRowsPerPage().setEnabled(false);
			break;
			
		case EditKnownEntry:
			this.getJButtonQueryAdd().setEnabled(true);
			this.getJButtonQuerySave().setEnabled(false);
			this.getJButtonQueryRemove().setEnabled(true);
			this.getJButtonQueryUp().setEnabled(true);
			this.getJButtonQueryDown().setEnabled(true);
			this.getJButtonQueryCheck().setEnabled(true);
			this.getJButtonShowTable().setEnabled(true);
			this.getJToggleButtonEnabledPagination().setEnabled(true);
			this.getJLabelRowsPerPage().setEnabled(true);
			this.getJTextFieldRowsPerPage().setEnabled(true);
			break;
			
		case EditKnownEntryUnsaved:
			this.getJButtonQueryAdd().setEnabled(true);
			this.getJButtonQuerySave().setEnabled(true);
			this.getJButtonQueryRemove().setEnabled(true);
			this.getJButtonQueryUp().setEnabled(true);
			this.getJButtonQueryDown().setEnabled(true);
			this.getJButtonQueryCheck().setEnabled(true);
			this.getJButtonShowTable().setEnabled(true);
			this.getJToggleButtonEnabledPagination().setEnabled(true);
			this.getJLabelRowsPerPage().setEnabled(true);
			this.getJTextFieldRowsPerPage().setEnabled(true);
			break;
		}
	}
	/**
	 * Returns the current {@link EditState}.
	 * @return the edits the state
	 */
	private EditState getEditState() {
		return editState;
	}
	/**
	 * Checks if the {@link EditState} is in an unsaved state.
	 * @return true, if is in unsaved state
	 */
	private boolean isInUnsavedState() {
		return this.getEditState()==EditState.EditKnownEntryUnsaved || this.getEditState()==EditState.EditNewEntryUnsaved;
	}
	
	/**
	 * Checks if a focus change to another DatabaseQuery may continue 
	 * by considering unsaved states and asking the user what to do.
	 * @return true, if is continue focus change of database query
	 */
	private boolean isContinueFocusChangeOfDatabaseQuery() {
		
		boolean isContinue = true;
		if (this.isInUnsavedState()==true) {
			Window owner = OwnerDetection.getOwnerWindowForComponent(this);
			String message = "The database query " + this.getDatabaseQuery().getNumber() + ": '" + this.getDatabaseQuery().getName() + "' has unsaved changes.\n";
			message += "Would you like to save this changes?"; 
			int answer = AwbMessageDialog.showConfirmDialog(owner, message, "Save current Query?", AwbMessageDialog.YES_NO_CANCEL_OPTION);
			if (answer==AwbMessageDialog.YES_OPTION) {
				this.saveDatabaseQuery(false);
				isContinue = true;
			} else if (answer==AwbMessageDialog.NO_OPTION) {
				isContinue = true;
			} else if (answer==AwbMessageDialog.CANCEL_OPTION) {
				isContinue = false;
			}
		}
		return isContinue;
	}
	
	/**
	 * Creates a new DatabaseQuery.
	 * @return the DatabaseQuery
	 */
	private DatabaseQuery createNewDatabaseQuery() {
		DatabaseQuery dbq = new DatabaseQuery();
		// --- If a table is selected in the sub panel, use that --------------
		dbq.setNumber(this.getTableModelDatabaseQuery().getRowCount() + 1);
		dbq.setName("New database query");
		dbq.setSqlStatement(this.createNewSelectQueryString());
		return dbq;
	}
	
	/**
	 * Creates a new select query string. Uses the table and columns selected at the table dictionary panel if possible.  
	 * @return the query string
	 */
	private String createNewSelectQueryString() {
		String tableName = this.getTableNameForQuery();
		String sortColumn = this.getSortColumnForQuery(tableName);
		return "SELECT " + this.getJPanelTableDictionary().getColumnSelectionString() + " FROM " + tableName + " ORDER BY " + sortColumn + ";";
	}
	
	/**
	 * Gets the table name to use for the query.
	 * @return the table name for query
	 */
	private String getTableNameForQuery() {
		return this.getJPanelTableDictionary().getSelectedTable()!=null ? this.getJPanelTableDictionary().getSelectedTable() : "MyTable";
	}
	
	/**
	 * Gets the sort column for query. Will use the first temporal column, or return a placeholder name if none found.
	 * @param tableName the table name
	 * @return the sort column for query
	 */
	private String getSortColumnForQuery(String tableName) {
		String temporalColumnName = null;
		if (tableName!=null && tableName.isBlank()==false) {
			List<TableColumn> columnsList = this.getJPanelTableDictionary().getTableDictionary().get(tableName);
			temporalColumnName = TableHelper.getTemporalColumnName(columnsList);
		}
		return temporalColumnName!=null ? temporalColumnName : "date_time";
	}
	
	/**
	 * Saves the current DatabaseQuery.
	 * @param isChangeTableFocus the indicator to change the table focus or not
	 */
	private void saveDatabaseQuery(boolean isChangeTableFocus) {
		
		// --- Save the current query settings ----------------------
		DatabaseQuery dbQueryToSave = this.getDatabaseQuery();
		switch (this.getEditState()) {
		case EditNewEntryUnsaved:
			this.addDatabaseQueryToTable(dbQueryToSave);
			this.addDatabaseQueryToDataSource(dbQueryToSave);
			this.addDatabaseQueryAsSubNode(dbQueryToSave);
			this.setEditState(EditState.EditKnownEntry);
			if (isChangeTableFocus==true) {
				this.selectDataBaseQueryInTable(dbQueryToSave);
			}
			break;
		default:
			this.updateDatabaseQueryInTable(dbQueryToSave);
			this.saveDatabaseQueryList();
			this.setEditState(EditState.EditKnownEntry);
			this.updateDatabaseQuerySubNodeInModelTree(dbQueryToSave);
			break;
		}
		
	}
	
	
	/**
	 * Moves the currently selected DatabaseQuery in the specified direction.
	 * @param direction the direction
	 */
	private void moveDatabaseQuery(int direction) {
		
		DatabaseQuery dbQueryToMove = this.getDatabaseQuery();
		int prevNumber = dbQueryToMove.getNumber();
		int newNumber = prevNumber + direction;
		
		if (newNumber<1 || newNumber>this.getDatabaseQueryList().size()) return;
		
		DatabaseQuery dbQueryToExchange = (DatabaseQuery) this.getTableModelDatabaseQuery().getValueAt(newNumber-1, 0);
		
		// --- Assign new numbers -----------------------------------
		dbQueryToMove.setNumber(newNumber);
		dbQueryToExchange.setNumber(prevNumber);

		this.updateDatabaseQueryInTable(dbQueryToMove);
		this.updateDatabaseQueryInTable(dbQueryToExchange);
		
		// --- Change position in table model -----------------------
		this.getTableModelDatabaseQuery().removeRow(prevNumber-1);
		this.addDatabaseQueryToTable(dbQueryToMove, newNumber-1);
		
		// --- Set new selected row ---------------------------------
		int newSelection = this.getJTableDatabaseQueries().convertRowIndexToView(newNumber-1);
		this.getJTableDatabaseQueries().getSelectionModel().setSelectionInterval(newSelection, newSelection);
		
		// --- Update position of tree node -------------------------
		this.databaseDataSourceIntegration.moveDataTreeSubNode(dbQueryToMove, direction);
		
		// --- Reorder the list of DatabaseQueries in the model -----
		Collections.sort(this.getDatabaseQueryList());
		this.saveDatabaseQueryList();
		
	}
	
	/**
	 * Updates the TableDictionary.
	 */
	private void updateTableDictionary() {
		
		new Thread(new Runnable() {
			@Override
			public void run() {
				DatabaseConnection dbConnection = JPanelQueryConfiguration.this.databaseDataSourceIntegration.getDatabaseConnection();
				if (dbConnection!=null) {
					final TableDictionary tbDictionary = dbConnection.getTableDictionary();
					
					SwingUtilities.invokeLater(new Runnable() {
						@Override
						public void run() {
							JPanelQueryConfiguration.this.getJPanelTableDictionary().setTableDictionary(tbDictionary, JPanelQueryConfiguration.this.databaseDataSourceIntegration);
						}
					}); 
				}
			}
		}, "FillTableDictionary").start();;
	}
	
	
	
	/* (non-Javadoc)
	 * @see java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
	 */
	@Override
	public void actionPerformed(ActionEvent ae) {

		if (ae.getSource()==this.getJButtonQueryAdd()) {
			// --- Create a new, unsaved DatabaseQuery --------------
			this.createAndSetNewDatabaseQuery();
			
		} else if (ae.getSource()==this.getJButtonQuerySave()) {
			// --- Save the current query settings ------------------
			this.checkCurrentSqlStatement();
			this.saveDatabaseQuery(true);
			
		} else if (ae.getSource()==this.getJButtonQueryRemove()) {
			// --- Remove the currently shown Query -----------------
			if (this.getEditState()!=EditState.EditNewEntryUnsaved) {
				Window owner = OwnerDetection.getOwnerWindowForComponent(this);
				String message = "Delete database query '" + this.getDatabaseQuery().getName() + "'?";
				int answer = AwbMessageDialog.showConfirmDialog(owner, message, "Delete Query?", AwbMessageDialog.OK_CANCEL_OPTION);
				if (answer==AwbMessageDialog.CANCEL_OPTION) return;
			}
			// --- Now, remove --------------------------------------
			DatabaseQuery dbQueryToRemove = this.getDatabaseQuery();
			int newIdxSelection = this.removeDatabaseQueryFromTable(dbQueryToRemove) - 1;
			this.removeDatabaseQueryFromDataSource(dbQueryToRemove);
			this.removeDatabaseQueryAsSubNode(dbQueryToRemove);
			// --- Update view --------------------------------------
			this.setDatabaseQuery(null);
			this.setEditState(EditState.NoEditing);
			if (this.getTableModelDatabaseQuery().getRowCount()>0) {
				// --- Set focus on next dataset --------------------
				newIdxSelection = newIdxSelection<0 ? newIdxSelection=0 : newIdxSelection;
				int newIdxSelectionTable = this.getJTableDatabaseQueries().convertColumnIndexToView(newIdxSelection);
				this.getJTableDatabaseQueries().getSelectionModel().setSelectionInterval(newIdxSelectionTable, newIdxSelectionTable);
			}
			
		} else if (ae.getSource()==this.getJButtonQueryUp()) {
			// --- Move DatabaseQuery up ----------------------------
			this.moveDatabaseQuery(-1);
		} else if (ae.getSource()==this.getJButtonQueryDown()) {
			// --- Move DatabaseQuery down --------------------------
			this.moveDatabaseQuery(+1);
			
		} else if (ae.getSource()==this.getJToggleButtonEnabledPagination()) {
			// --- React on pagination toggle ----------------------- 
			this.setJToggleButtonEnabledPaginationIcon();
			this.setPaginationDataLoaderActivated(this.getJToggleButtonEnabledPagination().isSelected());
			this.reloadDataTableAsynchronous();
			
		} else if (ae.getSource()==this.getJButtonQueryCheck()) {
			// --- Check if the SQL statement is valid --------------
			this.checkCurrentSqlStatement();
			
		} else if (ae.getSource()==this.getJButtonShowTable()) {
			// --- Will set the focus to the selected table --------- 
			DefaultMutableTreeNode treeNode = this.databaseDataSourceIntegration.getDataTreeSubNode(this.getDatabaseQuery());
			if (treeNode!=null) {
				this.getDataController().getSelectionModel().setSelectedTreePath(new TreePath(treeNode.getPath()));
			}
			
		}
	}

	// -------------------------------------------------------------------------
	// --- From here some methods to handle SQL statements ---------------------
	// -------------------------------------------------------------------------
	
	private DatabaseConnection getDatabaseConnection() {
		if (databaseConnection==null) {
			databaseConnection = new DatabaseConnection(this.databaseDataSourceIntegration.getDataSource());
		}
		return databaseConnection;
	}
	/**
	 * Checks the current SQL statement.
	 */
	private void checkCurrentSqlStatement() {
	
		boolean isValidSQL = false;
		String checkMessage = null;
		String sqlStatement = this.getJTextAreaSqlStatement().getText();
		
		PreparedStatement ps = null;
		try {
			
			// --- Create a prepared statement as a first check ---------------
			ps = this.getDatabaseConnection().getConnection().prepareStatement(sqlStatement);
			
			// --- Till here no error => execute with minimum of data ---------
			this.readFromDatabase(sqlStatement, 0, 3);
			
			checkMessage = "No SQL errors were found.";
			isValidSQL = true;
			
		} catch (SQLException sqlEx) {
			//sqlEx.printStackTrace();
			checkMessage = sqlEx.getMessage();
		} catch (IllegalArgumentException iArgEx) {
			//iArgEx.printStackTrace();
			checkMessage = iArgEx.getMessage();
		} catch (Exception ex) {
			ex.printStackTrace();
			checkMessage = ex.getMessage();
		} finally {
			try {
				if (ps!=null && ps.isClosed()==false) {
					ps.close();
				}
				this.getDatabaseConnection().close();;
				this.databaseConnection = null;
				
			} catch (SQLException sqlEx) {
				sqlEx.printStackTrace();
			}
		}
		
		this.getJTextAreaSqlCheckResult().setText(checkMessage);
		this.setJButtonQueryCheck(isValidSQL);
	}
	/**
	 * Reads the specified SQL statement from the database by using the current {@link Connection} .
	 *
	 * @param sqlStatement the SQL statement
	 * @param offset the offset
	 * @param limit the limit
	 * @return the table
	 * @see #getConnection()
	 */
	private Table readFromDatabase(String sqlStatement, int offset, int limit) throws SQLException, IllegalArgumentException {
		
		// --- Apply offset and limit to SQL statement? ---------
		if (offset >= 0 && limit > 0) {
			sqlStatement = this.getDatabaseConnection().applyOffsetAndLimitToSqlStatement(sqlStatement, offset, limit);
		}
		
		// --- Execute Query ------------------------------------
		Statement statem = this.getDatabaseConnection().getConnection().createStatement();
		ResultSet resSet = statem.executeQuery(sqlStatement);
		return Table.read().db(resSet);
	}

	/* (non-Javadoc)
	 * @see java.beans.PropertyChangeListener#propertyChange(java.beans.PropertyChangeEvent)
	 */
	@Override
	public void propertyChange(PropertyChangeEvent evt) {

		if (evt.getPropertyName()==DatabaseDataSource.KEY_DATABASE_QUERY_LIST) {
			if (evt.getNewValue()==this.databaseDataSourceIntegration.getDataSource()) {
				// --- Renew data view --------------------
				this.getTableModelDatabaseQuery().setRowCount(0);
				this.fillTableModel();
				if (this.getTableModelDatabaseQuery().getRowCount()>0) {
					this.getJTableDatabaseQueries().setRowSelectionInterval(0, 0);
				}
			}
		} else if (evt.getPropertyName().equals(JPanelTableDictionary.REBUILD_STATEMENT_CLICKED)) {
			
			if (this.getEditState()==EditState.NoEditing) {
				this.createAndSetNewDatabaseQuery();
			} else {
				int userReply = this.showNewOrChangeDialog();
				switch (userReply) {
				case USER_REPLY_MODIFY_QUERY: 
					// --- User chose to change the existing query
					this.updateDatabaseQuery();
					break;
				case USER_REPLY_CREATE_NEW_QUERY:
					// --- User chose to create a new statement. If there are unsaved changes, ask for confirmation.
					if (this.isContinueFocusChangeOfDatabaseQuery()==true) {
						this.createAndSetNewDatabaseQuery();
					}
				}
			}
		}
	}
	
	/**
	 * Displays a dialog to ask the user if he wants to change an existing query or create a new one.
	 * @return the return value (0: Update Existing Query, 1: Create New Query, 2: Canceled (button), -1: Canceled (x top right))
	 */
	private int showNewOrChangeDialog() {
		String[] options = {"Modify existing", "Create new", "Cancel"};
		String title = "Modify existing query?";
		String message ="Do you want to modify the existing database query, or create a new one from the selection?";
		Window owner = OwnerDetection.getOwnerWindowForComponent(this);
		return AwbMessageDialog.showOptionDialog(owner, message, title, AwbMessageDialog.DEFAULT_OPTION, AwbMessageDialog.QUESTION_MESSAGE, null, options, options[0]);
	}
	
	/**
	 * Creates a new database query and sets it to the UI elements.
	 */
	private void createAndSetNewDatabaseQuery() {
		this.getJTableDatabaseQueries().clearSelection();
		this.getJTextFieldName().requestFocusInWindow();
		this.setDatabaseQuery(this.createNewDatabaseQuery());
		this.setEditState(EditState.EditNewEntryUnsaved);
	}
	
	/**
	 * Updates an existing database query.
	 */
	private void updateDatabaseQuery( ) {
		String selectStatement = this.createNewSelectQueryString();
		this.getDatabaseQuery().setSqlStatement(selectStatement);
		this.getJTextAreaSqlStatement().setText(selectStatement);
		if (this.isInUnsavedState()==false) {
			// --- Only this would be wrong, since we already could stay in a new, unsaved entry ---
			this.setEditState(EditState.EditKnownEntryUnsaved); 
		}
	}
	
	/**
	 * Updates the selections in the DictionaryPanl (JList and JTable) according to the currently selected statements.
	 */
	private void updateDictionaryPanelSelections() {
	
		String currenttStatement = this.getDatabaseQuery().getSqlStatement();
		int columnPartsStart = "SELECT ".length();
		int columnPartsEnd = currenttStatement.indexOf(" FROM");
		
		int tablePartStart = currenttStatement.indexOf(" FROM ") + " FROM ".length();
		int tablePartsEnd = currenttStatement.indexOf(" ORDER BY ");
		if (tablePartsEnd==-1)  tablePartsEnd = currenttStatement.indexOf(currenttStatement.indexOf(";"));
		
		String columnsToSelect = currenttStatement.substring(columnPartsStart, columnPartsEnd);
		String tableToSelect = currenttStatement.substring(tablePartStart, tablePartsEnd);
		
		this.getJPanelTableDictionary().setSelectedTable(tableToSelect);
		this.getJPanelTableDictionary().setSelectedColumns(columnsToSelect);
		
	}
	
}
