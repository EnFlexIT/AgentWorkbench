package de.enflexit.df.core.model;

import java.awt.Window;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.tree.DefaultMutableTreeNode;

import de.enflexit.awb.core.project.Project;
import de.enflexit.awb.core.ui.AwbMessageDialog;
import de.enflexit.charts.model.AbstractChart;
import de.enflexit.common.crypto.SecuredProperties;
import de.enflexit.df.core.dataSources.DataSource;
import de.enflexit.df.core.dataSources.DefaultDataSource;
import de.enflexit.df.core.dataSources.integration.AbstractDataSourceDTNO;
import de.enflexit.df.core.dataSources.integration.DataSourceListener;
import de.enflexit.df.core.expression.DataFrameExpressionParser;
import de.enflexit.df.core.workbook.DataWorkbook;
import de.enflexit.df.core.workbook.DataWorkbook4DB;
import de.enflexit.df.core.workbook.DataWorkbookLocation;
import de.enflexit.df.core.workbook.DataWorkbookReminder;
import tech.tablesaw.api.Table;

/**
 * The Class DataController.
 *
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class DataController {

	/**
	 * Instantiates a new data controller that uses the Applications {@link SecuredProperties}.
	 */
	public DataController() {
		this(null);
	}
	/**
	 * Instantiates a new data controller.
	 * @param project the project
	 */
	public DataController(Project project) {
		this.setProject(project);
		this.getDataTreeModel();
		this.getDataWorkbookReminder();
	}
	
	// ------------------------------------------------------------------------
	// --- From here, PropertyChangeSupport -----------------------------------
	// ------------------------------------------------------------------------	
	public static final String DC_HOST_INTEGRATING_PROJECT_CHANGED = "DC_HOST_INTEGRATING_PROJECT_CHANGED";
	
	public static final String DC_ADDED_DATA_WORKBOOK = "DC_ADDED_DATA_WORKBOOK";
	public static final String DC_OPENED_DATA_WORKBOOK = "DC_OPENED_DATA_WORKBOOK";
	public static final String DC_CLOSED_DATA_WORKBOOK = "DC_CLOSED_DATA_WORKBOOK";
	public static final String DC_REMOVED_DATA_WORKBOOK = "DC_REMOVED_DATA_WORKBOOK";
	
	public static final String DC_DATA_WORKBOOK_CONFIGURATION_CHANGED = "DC_DATA_WORKBOOK_CONFIGURATION_CHANGED";
	public static final String DC_PREPARE_FOR_SAVING_DATA_WORKBOOK = "DC_PREPARE_FOR_SAVING_DATA_WORKBOOK";
	public static final String DC_SAVED_DATA_WORKBOOK = "DC_SAVED_DATA_WORKBOOK";
	
	public static final String DC_DATA_WORKBOOK_EXTENSION_LOADED = "DC_DATA_WORKBOOK_EXTENSION_LOADED";
	public static final String DC_DATA_WORKBOOK_EXTENSION_REMOVED = "DC_DATA_WORKBOOK_EXTENSION_REMOVED";
	
	public static final String DC_ADDED_DATA_SOURCE = "DC_ADDED_DATA_SOURCE";
	public static final String DC_OPENED_DATA_SOURCE = "DC_OPENED_DATA_SOURCE";
	public static final String DC_CLOSED_DATA_SOURCE = "DC_CLOSED_DATA_SOURCE";
	public static final String DC_REMOVED_DATA_SOURCE = "DC_REMOVED_DATA_SOURCE";

	public static final String DC_CHART_SELECTED = "DC_CHART_SELECTED";
	public static final String DC_CHART_ADDED = "DC_CHART_ADDED";
	public static final String DC_CHART_MOVED = "DC_CHART_MOVED";
	public static final String DC_CHART_REMOVED = "DC_CHART_REMOVED";
	
	public static final String DC_CHART_EDITED_TITLE_OR_LABEL = "DC_CHART_EDITED_TITLE_OR_LABEL";
	public static final String DC_CHART_DATA_SERIES_ADDED = "DC_CHART_DATA_SERIES_ADDED";
	public static final String DC_CHART_DATA_SERIES_EDITED = "DC_CHART_DATA_SERIES_EDITED";
	public static final String DC_CHART_DATA_SERIES_REMOVED = "DC_CHART_DATA_SERIES_REMOVED";
	
	public static final String DC_NEW_TREE_PATH_SELECTED = "DC_NEW_TREE_PATH_SELECTED";
	public static final String DC_DATA_SOURCE_CONFIGURATION_SHOW = "DC_DATA_SOURCE_CONFIGURATION_SHOW";
	public static final String DC_DATA_SOURCE_CONFIGURATION_CHANGED = "DC_DATA_SOURCE_CONFIGURATION_CHANGED";
	
	public static final String DC_PROPERTIES_CONFIGURATION_SHOW = "DC_PROPERTIES_CONFIGURATION_SHOW";
	
	public static final String DC_DATA_LOADED = "DC_DATA_LOADED";
	
	
	private PropertyChangeSupport pcs;
	
	/**
	 * Returns the property change support.
	 * @return the property change support
	 */
	private PropertyChangeSupport getPropertyChangeSupport() {
		if (pcs == null) {
			pcs = new PropertyChangeSupport(this);
		}
		return pcs;
	}
	/**
	 * Adds the property change listener.
	 * @param listener the listener
	 */
	public void addPropertyChangeListener(PropertyChangeListener listener) {
		this.getPropertyChangeSupport().addPropertyChangeListener(listener);
	}
	/**
	 * Removes the property change listener.
	 * @param listener the listener
	 */
	public void removePropertyChangeListener(PropertyChangeListener listener) {
		this.getPropertyChangeSupport().removePropertyChangeListener(listener);
	}
	
	/**
	 * Fires a property change event.
	 *
	 * @param propertyName the property name
	 * @param oldValue the old value
	 * @param newValue the new value
	 */
	public void firePropertyChange(String propertyName, Object oldValue, Object newValue) {
		this.getPropertyChangeSupport().firePropertyChange(propertyName, oldValue, newValue);
	}
	/**
	 * Fires a property change event based on the specified attributes.
	 *
	 * @param source the source instance of the event (e.g. the {@link DataSource} to consider
	 * @param propertyName the property name
	 * @param oldValue the old value
	 * @param newValue the new value
	 */
	public void firePropertyChange(Object source, String propertyName, Object oldValue, Object newValue) {
		PropertyChangeEvent pce = new PropertyChangeEvent(source, propertyName, oldValue, newValue);
		this.getPropertyChangeSupport().firePropertyChange(pce);
	}


	// ------------------------------------------------------------------------
	// --- From here, workbook reminder ---------------------------------------
	// ------------------------------------------------------------------------	
	private DataWorkbookReminder dataWorkbookReminder;
	
	/**
	 * Returns the DataWorkbookReminder.
	 * @return the data workbook reminder
	 */
	public DataWorkbookReminder getDataWorkbookReminder() {
		if (dataWorkbookReminder==null) {
			dataWorkbookReminder = new DataWorkbookReminder(this);
		}
		return dataWorkbookReminder;
	}

	// ------------------------------------------------------------------------
	// --- From here, workbook reminder ---------------------------------------
	// ------------------------------------------------------------------------	
	private Project project;
	
	/**
	 * Sets the project.
	 * @param projectNew the new project
	 */
	public void setProject(Project projectNew) {
		
		if (projectNew==this.project) return;
		
		Project projectOld = this.project;
		this.project = projectNew;

		this.firePropertyChange(DC_HOST_INTEGRATING_PROJECT_CHANGED, projectOld, projectNew);
	}
	/**
	 * Returns the project.
	 * @return the project
	 */
	public Project getProject() {
		return project;
	}
	/**
	 * Checks if is host integrated.
	 * @return true, if is host integrated
	 */
	public boolean isHostIntegrated() {
		return (this.getProject()!=null);
	}
	
	// ------------------------------------------------------------------------
	// --- From here, runtime objects -----------------------------------------
	// ------------------------------------------------------------------------	
	private DataControllerSelectionModel selectionModel;
	
	private List<DataWorkbook> dataWorkbooks;
	private DataTreeModel dataTreeModel; 

	
	/**
	 * Returns the {@link DataControllerSelectionModel}.
	 * @return the selection model
	 */
	public DataControllerSelectionModel getSelectionModel() {
		if (selectionModel==null) {
			selectionModel = new DataControllerSelectionModel(this);
		}
		return selectionModel;
	}
	
	// ------------------------------------------------------------------------
	// --- From here, Data Workbook handling ----------------------------------
	// ------------------------------------------------------------------------
	/**
	 * Returns the list of data workbooks.
	 * @return the data workbooks
	 */
	public List<DataWorkbook> getDataWorkbooks() {
		if (dataWorkbooks==null) {
			dataWorkbooks = new ArrayList<>();
		}
		return dataWorkbooks;
	}
	/**
	 * Checks for an equal or duplicate DataWorkbook in the list of DataWorkbooks.
	 *
	 * @param dwSearch the DataWorkbook to search for
	 * @return the data workbook
	 */
	public DataWorkbook getDataWorkbook(DataWorkbook dwSearch) {
		for (DataWorkbook dw : this.getDataWorkbooks()) {
			if (dw.equals(dwSearch)==true || dw==dwSearch) {
				return dw;
			}
		}
		return null;
	}
	/**
	 * Returns the DataWorkbook that matches the specified {@link DataWorkbookLocation}.
	 *
	 * @param dwLocation the DataWorkbookLocation to search with
	 * @return the data workbook
	 */
	public DataWorkbook getDataWorkbook(DataWorkbookLocation dwLocation) {
		for (DataWorkbook dw : this.getDataWorkbooks()) {
			if (dw.getDataWorkbookLocation().equals(dwLocation)==true) {
				return dw;
			}
		}
		return null;
	}
	
	/**
	 * Adds the specified {@link DataWorkbook}.
	 * @param dataWorkbook the data workbook
	 */
	public boolean addDataWorkbook(DataWorkbook dataWorkbook) {
		if (dataWorkbook!=null && this.getDataWorkbooks().contains(dataWorkbook)==false) {
			boolean success = this.getDataWorkbooks().add(dataWorkbook);
			this.getPropertyChangeSupport().firePropertyChange(DC_ADDED_DATA_WORKBOOK, null, AffectedDataObjects.create(dataWorkbook));
			return success;
		}
		return false;
	}
	/**
	 * Open data workbook.
	 * @param dataWorkbook the data workbook
	 */
	public void openDataWorkbook(DataWorkbook dataWorkbook) {

		if (dataWorkbook==null) return;
		
		// --- Check if we have a workbook with this settings -------
		DataWorkbook dataWorkbookLocal = this.getDataWorkbook(dataWorkbook); 
		DataWorkbook dataWorkbookWork  = dataWorkbookLocal==null ? dataWorkbook : dataWorkbookLocal;  
		
		// --- If not loaded yet, load the data workbook first ------
		if (dataWorkbookLocal==null) {
			this.addDataWorkbook(dataWorkbookWork);
		}

		// --- Set this DataController to the ExtensionCache -------- 
		dataWorkbookWork.getExtensionCache().setDataController(this);
		// --- Load the workbook extensions -------------------------
		dataWorkbookWork.getExtensionCache().loadExtensions();
		
		// --- Open the data sources --------------------------------
		List<DefaultDataSource> dsList = dataWorkbookWork.getDataSources();
		if (dsList!=null) {
			for (DefaultDataSource ds : dsList) {
				this.openDataSource(dataWorkbookWork, ds);
			}	
		}
		// --- Mark workbook as 'open' ------------------------------
		dataWorkbookWork.setOpen(true);
		
		this.getPropertyChangeSupport().firePropertyChange(DC_OPENED_DATA_WORKBOOK, null, AffectedDataObjects.create(dataWorkbookWork));
	}
	/**
	 * Saves the specified DataWorkbook.
	 * @param dataWorkbook the data workbook
	 */
	public void saveDataWorkBook(DataWorkbook dataWorkbook) {
		
		if (dataWorkbook==null) return;
		// --- Inform that we're about to save the workbook ---------
		this.getPropertyChangeSupport().firePropertyChange(DC_PREPARE_FOR_SAVING_DATA_WORKBOOK, null, AffectedDataObjects.create(dataWorkbook));
		try {
			// --- Call to save the workbook ------------------------
			int noOfDsBefore = dataWorkbook.getDataSourcesAllowNull()!=null ? dataWorkbook.getDataSourcesAllowNull().size() : 0; 
			if (dataWorkbook.isOpen()==true && dataWorkbook.getDataSourcesAllowNull()!=null) {
				dataWorkbook.getDataSources().forEach(ds -> ds.updateSubConfigurations());
			}
			dataWorkbook.save();
			// --- Check if data sources were loaded ----------------
			int noOfDsAfter  = dataWorkbook.getDataSourcesAllowNull()!=null ? dataWorkbook.getDataSourcesAllowNull().size() : 0;
			if (noOfDsAfter!=noOfDsBefore) {
				this.openDataWorkbook(dataWorkbook);
			}
			// --- Updated the workbook extensions ------------------
			dataWorkbook.getExtensionCache().updateLoadedExtensions();
			
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		// --- Inform that the workbook was saved -------------------
		this.getPropertyChangeSupport().firePropertyChange(DC_SAVED_DATA_WORKBOOK, null, AffectedDataObjects.create(dataWorkbook));
	}
	/**
	 * Will close the specified DataWorkbook.
	 * @param dataWorkbook the data workbook
	 */
	public void closeDataWorkbook(DataWorkbook dataWorkbook) {
		
		if (dataWorkbook==null) return;

		if (this.getDataWorkbooks().contains(dataWorkbook)==true) {
			try {
				// --- Close the data sources -----------------------
				if (dataWorkbook.getDataSourcesAllowNull()!=null) {
					for (DefaultDataSource ds : dataWorkbook.getDataSources()) {
						this.closeDataSource(dataWorkbook, ds);
					}
				}
				// --- Remove the workbook extensions ---------------
				dataWorkbook.getExtensionCache().removeExtensions();
				// --- Call to close the DataWorkbook ---------------
				dataWorkbook.close();
				dataWorkbook.setOpen(false);
				
				// --- Inform listener ------------------------------
				this.getPropertyChangeSupport().firePropertyChange(DC_CLOSED_DATA_WORKBOOK, null, AffectedDataObjects.create(dataWorkbook));
				
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
	}
	/**
	 * Closes all DataWorkbooks.
	 */
	public void closeAllDataWorkbooks() {
		for (DataWorkbook dw : this.getDataWorkbooks()) {
			try {
				this.closeDataWorkbook(dw);
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
	}
	/**
	 * Removes the {@link DataWorkbook}.
	 *
	 * @param dataWorkbook the data workbook
	 * @return true, if successful
	 */
	public boolean removeDataWorkbook(DataWorkbook dataWorkbook) {
		if (dataWorkbook!=null) {
			boolean success = this.getDataWorkbooks().remove(dataWorkbook);
			// --- Inform property change listener ------------------
			this.getPropertyChangeSupport().firePropertyChange(DC_REMOVED_DATA_WORKBOOK, AffectedDataObjects.create(dataWorkbook), null);
			return success;
		}
		return false;
	}

	// ------------------------------------------------------------------------
	// --- From here, Data Source handling ------------------------------------
	// ------------------------------------------------------------------------
	/**
	 * Adds the specified data source.
	 *
	 * @param dw the DataWorkbook to work on
	 * @param dataSource the data source
	 * @return true, if successfully added
	 */
	public boolean addDataSource(DataWorkbook dw, DefaultDataSource dataSource) {
		if (dw!=null && dataSource!=null && dw.getDataSources()!=null && dw.getDataSources().contains(dataSource)==false) {
			boolean success = dw.addDataSource(dataSource);
			if (success==true) {
				this.getPropertyChangeSupport().firePropertyChange(DC_ADDED_DATA_SOURCE, null, AffectedDataObjects.create(dw, dataSource));
			}
			return success;
		}
		return false;
	}
	/**
	 * Opens the specified data source.
	 *
	 * @param dw the DataWorkbook to work on
	 * @param dataSource the data source
	 * @return true, if successfully opened
	 */
	public boolean openDataSource(DataWorkbook dw, DefaultDataSource dataSource) {
		
		if (dw==null || dataSource==null || dw.getDataSources()==null) return false;
		
		// --- Check if already added to the list of data sources ---
		boolean wasAdded = true;
		if (dw.getDataSources().contains(dataSource)==false) {
			wasAdded = this.addDataSource(dw, dataSource);
		}
		if (wasAdded==false) return false;

		// --- Try to 'open' the data source ------------------------
		try {
 			boolean successfulOpened = dataSource.open(this, dw); 
			this.getPropertyChangeSupport().firePropertyChange(DC_OPENED_DATA_SOURCE, null, AffectedDataObjects.create(dw, dataSource));
			return successfulOpened;
			
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return false;
	}
	/**
	 * Closes the specified data source.
	 *
	 * @param dw the DataWorkbook to work on
	 * @param dataSource the data source
	 * @return true, if successfully opened
	 */
	public boolean closeDataSource(DataWorkbook dw, DefaultDataSource dataSource) {
		
		if (dw==null || dataSource==null || dw.getDataSources()==null) return false;
		
		try {
			dataSource.close(); 
			this.getPropertyChangeSupport().firePropertyChange(DC_CLOSED_DATA_SOURCE, AffectedDataObjects.create(dw, dataSource), null);
			
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return true;
	}
	/**
	 * Removes the specified data source.
	 *
	 * @param dw the DataWorkbook to work on
	 * @param dataSource the data source
	 * @return true, if successfully removed
	 */
	public boolean removeDataSource(DataWorkbook dw, DefaultDataSource dataSource) {
		if (dw!=null && dataSource!=null && dw.getDataSources()!=null) {
			boolean success = false;
			if (dw.getDataSources().indexOf(dataSource)>-1) {
				// --- data source is direct data source in workbook ----------
				success = this.closeDataSource(dw, dataSource) && dw.removeDataSource(dataSource);
			} else {
				// --- Possibly, a sub data source ----------------------------
				DefaultMutableTreeNode tnDataSource = this.getDataTreeModel().getTreeNodeOfDataSource(dataSource);
				if (tnDataSource!=null) {
					DefaultMutableTreeNode tnParent = (DefaultMutableTreeNode) tnDataSource.getParent();
					AbstractDataSourceDTNO<?> dtnoParent = (AbstractDataSourceDTNO<?>) tnParent.getUserObject();
					success = dtnoParent.getDataSource().getDataSourceIntegration(this, dw).removeDataTreeSubNode(tnDataSource);
				}
			}
			
			// --- Inform property change listener ------------------
			if (success==true) {
				this.getPropertyChangeSupport().firePropertyChange(DC_REMOVED_DATA_SOURCE, AffectedDataObjects.create(dw, dataSource), null);
			}
			return success;
		}
		return false;
	}
	
	/**
	 * Removes the data source ask user.
	 *
	 * @param owner the owner
	 * @param dw the DataWorkbook to work on
	 * @param dSource the data source to delete
	 * @param dataSourceCaption the data source caption
	 * @return true, if successful
	 */
	public boolean removeDataSourceAskUser(Window owner, DataWorkbook dw, DefaultDataSource dSource, String dataSourceCaption) {
		
		String message = "Would you like to delete the selected data source '" + dataSourceCaption + "'?";
		int userAnswer = AwbMessageDialog.showConfirmDialog(owner, message, "Delete Data Source?", JOptionPane.YES_OPTION, JOptionPane.QUESTION_MESSAGE);
		if (userAnswer==JOptionPane.NO_OPTION) return false;
		// --- Delete data source -------------------------
		return this.removeDataSource(dw, dSource);
	}
	
	/**
	 * Returns the data source by search phrase.
	 *
	 * @param dw the DataWorkbook to work on
	 * @param searchPhrase the search phrase
	 * @return the data source by search phrase
	 */
	public List<DefaultDataSource> getDataSourceBySearchPhrase(DataWorkbook dw, String searchPhrase) {
		
		String praseToUse = searchPhrase.toLowerCase();
		List<DefaultDataSource> dsFound = new ArrayList<>();
		List<DefaultDataSource> dsAvailable = dw.getDataSources();
		if (dsAvailable!=null) {
			for (DefaultDataSource ds : dsAvailable) {
				if (ds.getName().toLowerCase().contains(praseToUse)==true) {
					dsFound.add(ds);
				}
			}
		}
		return dsFound;
	}
	
	// ------------------------------------------------------------------------
	// --- From here, DataStructure structure handling ------------------------
	// ------------------------------------------------------------------------
	/**
	 * Returns the current DataTreeModel.
	 * @return the data tree model
	 */
	public DataTreeModel getDataTreeModel() {
		if (dataTreeModel==null) {
			dataTreeModel = new DataTreeModel(this);
		}
		return dataTreeModel;
	}
	
	/**
	 * Returns the data for the specified resourceLink.
	 *
	 * @param resourceLink the resource link
	 * @param dataSourceListener the data source listener
	 * @return the data
	 */
	public Table getData(String resourceLink) {
		return this.getData(resourceLink, null);
	}
	/**
	 * Returns the data for the specified resourceLink.
	 *
	 * @param resourceLink the resource link
	 * @param dataSourceListener the data source listener if currently no data is available
	 * @return the data
	 */
	public Table getData(String resourceLink, DataSourceListener dataSourceListener) {
		
		if (resourceLink==null || resourceLink.isBlank()==true) return null;
		
		try {
			return new DataFrameExpressionParser(this, resourceLink).getData(dataSourceListener);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return null;
	}
	
	
	// ------------------------------------------------------------------------
	// --- From here, chart handling ------------------------------------------
	// ------------------------------------------------------------------------
	/**
	 * Returns a new chart ID for the specified {@link DataWorkbook}.
	 *
	 * @param dw the actual DataWorkbook
	 * @return the new chart ID
	 */
	public Integer getNewChartID(DataWorkbook dw) {
		
		if (dw instanceof DataWorkbook4DB) return null;
		
		int maxID = 0;
		for (AbstractChart chart : dw.getChartList()) {
			maxID = Math.max(chart.getChartId(), maxID);
		}
		return maxID+1;
	}
	/**
	 * Adds the specified chart to the workbook.
	 *
	 * @param dw the DataWorkbook to which the chart should be added
	 * @param newChart the new chart to add
	 * @return true, if successful
	 */
	public boolean addChart(DataWorkbook dw, AbstractChart newChart) {
		boolean success = dw.addChart(newChart);
		if (success==true) {
			this.firePropertyChange(DC_CHART_ADDED, null, AffectedDataObjects.create(dw, newChart));
		}
		return success;
	}
	/**
	 * Removes the specified chart from the workbook.
	 *
	 * @param dw the DataWorkbook from which the chart should be remove
	 * @param chart the chart to delete
	 */
	public boolean removeChart(DataWorkbook dw, AbstractChart chart) {
		boolean success = dw.removeChart(chart);
		if (success==true) {
			this.firePropertyChange(DC_CHART_REMOVED, AffectedDataObjects.create(dw, chart), null);
		}
		return success;
	}
	
}
