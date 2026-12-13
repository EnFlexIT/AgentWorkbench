package de.enflexit.df.core.plugin;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.HashSet;

import de.enflexit.awb.core.project.Project;
import de.enflexit.awb.core.project.plugins.PlugIn;
import de.enflexit.awb.core.ui.AwbProjectWindowTab;
import de.enflexit.awb.desktop.project.ProjectWindowTab;
import de.enflexit.df.core.model.DataController;
import de.enflexit.df.core.ui.JPanelDataViewer;
import de.enflexit.df.core.workbook.DataWorkbook;

/**
 * The Class DataFramePlugin.
 * 
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class DataFramePlugin extends PlugIn implements PropertyChangeListener {

	private JPanelDataViewer jPanelDataViewer;
	private HashSet<String> eventHashSetThatChangesProject;
	
	
	/**
	 * Instantiates a new data frame plugin.
	 * @param currProject the curr project
	 */
	public DataFramePlugin(Project currProject) {
		super(currProject);
	}
	/* (non-Javadoc)
	 * @see de.enflexit.awb.core.project.plugins.AbstractPlugIn#getName()
	 */
	@Override
	public String getName() {
		return "Project-PlugIn of the Data Framework";
	}

	/* (non-Javadoc)
	 * @see de.enflexit.awb.core.project.plugins.AbstractPlugIn#onPlugIn()
	 */
	@Override
	public void onPlugIn() {
		
		this.project.addProjectRuntimeInstance(this.getDataController());

		this.getDataController().addPropertyChangeListener(this);
		
		ProjectWindowTab pwt = new ProjectWindowTab(this.project, AwbProjectWindowTab.DISPLAY_4_END_USER, "Data Framework", null, null, this.getJPanelDataViewer(), null);
		this.addProjectWindowTab(pwt, 1);
		
		super.onPlugIn();
	}
	
	/* (non-Javadoc)
	 * @see de.enflexit.awb.core.project.plugins.AbstractPlugIn#onPlugOut()
	 */
	@Override
	public void onPlugOut() {

		DataController dc = this.getDataController(); 
		dc.closeAllDataWorkbooks();

		this.project.removeProjectRuntimeInstance(dc);
		this.jPanelDataViewer = null;

		super.onPlugOut();
	}
	
	/**
	 * Returns the JPanelDataViewer.
	 * @return the j panel data viewer
	 */
	private JPanelDataViewer getJPanelDataViewer() {
		if (jPanelDataViewer==null) {
			jPanelDataViewer = new JPanelDataViewer(new DataController(this.project));
		}
		return jPanelDataViewer;
	}
	/**
	 * Returns the current DataController.
	 * @return the data controller
	 */
	private DataController getDataController() {
		return this.getJPanelDataViewer().getDataController();
	}
	
	/* (non-Javadoc)
	 * @see de.enflexit.awb.core.project.plugins.AbstractPlugIn#onPrepareForSaving()
	 */
	@Override
	protected void onPrepareForSaving() {
		
		for (DataWorkbook workbook : this.getDataController().getDataWorkbooks()) {
			try {
				if (workbook.isOpen()==true) {
					workbook.save();
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
	}
	
	/* (non-Javadoc)
	 * @see java.beans.PropertyChangeListener#propertyChange(java.beans.PropertyChangeEvent)
	 */
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		
		String propEvent = evt.getPropertyName();
		if (this.getEventHashSetThatChangesProject().contains(propEvent)==false) return;
		this.project.setChangedAndNotify(propEvent);
	}
	/**
	 * Returns the hash set of events that changes project.
	 * @return the event hash set that changes project
	 */
	private HashSet<String> getEventHashSetThatChangesProject() {
		if (eventHashSetThatChangesProject==null) {
			eventHashSetThatChangesProject = new HashSet<>();
			
			eventHashSetThatChangesProject.add(DataController.DC_ADDED_DATA_WORKBOOK);
			eventHashSetThatChangesProject.add(DataController.DC_REMOVED_DATA_WORKBOOK);
			eventHashSetThatChangesProject.add(DataController.DC_DATA_WORKBOOK_CONFIGURATION_CHANGED);

			eventHashSetThatChangesProject.add(DataController.DC_ADDED_DATA_SOURCE);
			eventHashSetThatChangesProject.add(DataController.DC_REMOVED_DATA_SOURCE);
			
			eventHashSetThatChangesProject.add(DataController.DC_CHART_ADDED);
			eventHashSetThatChangesProject.add(DataController.DC_CHART_MOVED);
			eventHashSetThatChangesProject.add(DataController.DC_CHART_REMOVED);

			eventHashSetThatChangesProject.add(DataController.DC_CHART_EDITED_TITLE_OR_LABEL);
			eventHashSetThatChangesProject.add(DataController.DC_CHART_DATA_SERIES_ADDED);
			eventHashSetThatChangesProject.add(DataController.DC_CHART_DATA_SERIES_EDITED);
			eventHashSetThatChangesProject.add(DataController.DC_CHART_DATA_SERIES_REMOVED);

			eventHashSetThatChangesProject.add(DataController.DC_DATA_SOURCE_CONFIGURATION_CHANGED);
			
		}
		return eventHashSetThatChangesProject;
	}
	
}
