package de.enflexit.df.core.ui;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableModel;

import de.enflexit.df.core.extension.ColumnDescription;
import de.enflexit.df.core.model.TablesawTableModel;

/**
 * This panel provides a {@link JTable} for displaying table saw data.
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class JPanelDataTableView extends JPanel {
	
	private static final long serialVersionUID = -5230506747815596646L;
	
	public static final String COLUMN_HEADER_CLICKED = "ColumnHeaderClicked";
	public static final String DAtASET_SELECTION_CHANGED = "DatasetSelectionChanged";
	
	private JScrollPane jScrollPaneTableView;
	private JTable jTableData;
	private JTableHeaderWithToolTips jTableHeaderWithToolTips;
	
	private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);
	
	public record IntegerRange(int min, int max) {}
	
	/**
	 * Instantiates a new j panel data table view.
	 */
	public JPanelDataTableView() {
		initialize();
	}
	
	/**
	 * Initializes the UI.
	 */
	private void initialize() {
		setLayout(new BorderLayout(0, 0));
		add(getJScrollPaneTableView(), BorderLayout.CENTER);
	}
	
	/**
	 * Gets the j scroll pane table view.
	 * @return the j scroll pane table view
	 */
	protected JScrollPane getJScrollPaneTableView() {
		if (jScrollPaneTableView == null) {
			jScrollPaneTableView = new JScrollPane();
			jScrollPaneTableView.setViewportView(this.getJTableData());
		}
		return jScrollPaneTableView;
	}
	/**
	 * Gets the j table data.
	 * @return the j table data
	 */
	private JTable getJTableData() {
		if (jTableData == null) {
			jTableData = new JTable();
			jTableData.setFillsViewportHeight(true);
			jTableData.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

			jTableData.setDefaultRenderer(Object.class, new DateTimeTableCellRenderer("dd.MM.yyyy HH:mm:ss"));
			jTableData.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
				@Override
				public void valueChanged(ListSelectionEvent lse) {
					if (lse.getValueIsAdjusting()==true) return;
//					JPanelTreeNodeView.this.setDatasetSelection(lse.getFirstIndex(), lse.getLastIndex(), false);
					IntegerRange selectionRange = new IntegerRange(lse.getFirstIndex(), lse.getLastIndex());
					JPanelDataTableView.this.getPropertyChangeSupport().firePropertyChange(DAtASET_SELECTION_CHANGED, null, selectionRange);
				}
			});
			
			jTableData.setTableHeader(this.getJTableHeaderWithTooltips());
			jTableData.getTableHeader().setReorderingAllowed(false);
		}
		return jTableData;
	}
	
	/**
	 * Returns the j table header with tool tips.
	 * @return the j table header with tool tips
	 */
	private JTableHeaderWithToolTips  getJTableHeaderWithTooltips() {
		if (jTableHeaderWithToolTips==null) {
			jTableHeaderWithToolTips = new JTableHeaderWithToolTips(this.getJTableData().getColumnModel());
			
			// --- Show a column description on the side panel when clicking on the header.
			jTableHeaderWithToolTips.addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent me) {
					int viewColumn = jTableHeaderWithToolTips.columnAtPoint(me.getPoint());

			        if (viewColumn < 0) {
			            return;
			        }

			        int columnIndex = JPanelDataTableView.this.getJTableData().convertColumnIndexToModel(viewColumn);
			        String columnName = JPanelDataTableView.this.getJTableData().getColumnName(columnIndex);
			        JPanelDataTableView.this.getPropertyChangeSupport().firePropertyChange(COLUMN_HEADER_CLICKED, null, columnName);
				}
			});
		}
		return jTableHeaderWithToolTips;
	}
	
	/**
	 * Gets the property change support.
	 * @return the property change support
	 */
	private PropertyChangeSupport getPropertyChangeSupport() {
		return propertyChangeSupport;
	}
	
	/**
	 * Add a property change listener.
	 * @param changeListener the change listener
	 */
	public void addChangeListener(PropertyChangeListener changeListener) {
		this.getPropertyChangeSupport().addPropertyChangeListener(changeListener);
	}
	
	/**
	 * Removes a property change listener.
	 * @param changeListener the change listener
	 */
	public void removeChangeListener(PropertyChangeListener changeListener) {
		this.getPropertyChangeSupport().removePropertyChangeListener(changeListener);
	}
	
	/**
	 * Sets the table model to display.
	 * @param tableModel the new table model
	 */
	public void setTableModel(AbstractTableModel tableModel) {
		this.getJTableData().setModel(tableModel);
	}
	
	/**
	 * Sets the column descriptions for this tablet.
	 * @param columnDescriptionList the new column description list
	 */
	public void setColumnDescriptionList(List<ColumnDescription> columnDescriptionList) {
		this.getJTableHeaderWithTooltips().setColumnDescriptionList(columnDescriptionList);
	}
	
	/**
	 * Gets the data table.
	 * @return the data table
	 */
	protected JTable getDataTable() {
		return this.getJTableData();
	}

}
