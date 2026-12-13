package de.enflexit.df.core.plugin;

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
public class DataFramePlugin extends PlugIn {

	private JPanelDataViewer jPanelDataViewer;
	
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
}
