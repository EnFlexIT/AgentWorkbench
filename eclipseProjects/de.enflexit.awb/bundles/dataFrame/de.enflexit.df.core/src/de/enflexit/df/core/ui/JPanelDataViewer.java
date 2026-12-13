package de.enflexit.df.core.ui;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JToolBar;
import javax.swing.Timer;
import de.enflexit.awb.core.project.Project;
import de.enflexit.df.core.DataFramePreferences;
import de.enflexit.df.core.model.DataController;

/**
 * The Class JPanelDataViewer.
 *
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class JPanelDataViewer extends JPanel {
	
	private static final String DIVIDER_POSITION = "JPANEL_DATA_VIEWER_DIVIDER_POSITION"; 
	
	private static final long serialVersionUID = 112966832470901946L;

	private DataController dataController;
	
	private JToolBarData jToolBarData;
	
	private JSplitPane jSplitPaneData;
	private Timer seperatorPositionTimer;
	
	private JPanelNavigation jPanelNavigation;
	private JPanelTreeNodeView jPanelTreeNodeView;
	
	
	/**
	 * Instantiates a new JPanelDataViewer.
	 */
	public JPanelDataViewer() {
		this(null);
	}
	/**
	 * Instantiates a new JPanelDataViewer.
	 *
	 * @param dataController the data controller
	 */
	public JPanelDataViewer(DataController dataController) {
		this.setDataController(dataController);
		this.initialize();
	}
	
	/**
	 * Sets the DataController.
	 * @param dataController the new data controller
	 */
	public void setDataController(DataController dataController) {
		this.dataController = dataController;
	}
	/**
	 * Returns the data controller.
	 * @return the data controller
	 */
	public DataController getDataController() {
		if (dataController==null) {
			dataController = new DataController();
		}
		return dataController;
	}
	
	/**
	 * Sets this panel to be host integrated or not.
	 * @param isHostIntegrated the new host integrated
	 */
	public void setHostIntegratingProject(Project project) {
		this.getDataController().setProject(project);
	}
	
	
	/**
	 * Initialize.
	 */
	private void initialize() {
		this.setLayout(new BorderLayout(0, 0));
		this.add(this.getJToolBarData(), BorderLayout.NORTH);
		this.add(this.getJSplitPaneData(), BorderLayout.CENTER);
	}
	private JToolBar getJToolBarData() {
		if (jToolBarData == null) {
			jToolBarData = new JToolBarData(this.getDataController());
		}
		return jToolBarData;
	}
	private JSplitPane getJSplitPaneData() {
		if (jSplitPaneData==null) {
			jSplitPaneData = new JSplitPane();
			jSplitPaneData.setOneTouchExpandable(true);
			jSplitPaneData.setDividerSize(5);
			jSplitPaneData.setResizeWeight(0.15);
			jSplitPaneData.setDividerLocation(DataFramePreferences.getInstance().getInt(DIVIDER_POSITION, 350));
			jSplitPaneData.setLeftComponent(this.getJPanelNavigation());
			jSplitPaneData.setRightComponent(this.getJPanelTreeNodeView());
			jSplitPaneData.addPropertyChangeListener(new PropertyChangeListener() {
				@Override
				public void propertyChange(PropertyChangeEvent evt) {
					if (evt.getPropertyName().equals(JSplitPane.DIVIDER_LOCATION_PROPERTY)==true) {
						JPanelDataViewer.this.getSeperatorPositionTimer().restart();
					}
				}
			});
			
		}
		return jSplitPaneData;
	}
	
	private Timer getSeperatorPositionTimer() {
		if (seperatorPositionTimer==null) {
			seperatorPositionTimer = new Timer(500, new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent ae) {
					int dPos = JPanelDataViewer.this.getJSplitPaneData().getDividerLocation();
					DataFramePreferences.getInstance().putInt(DIVIDER_POSITION, dPos);
				}
			});
		}
		return seperatorPositionTimer;
	}
	
	private JPanelNavigation getJPanelNavigation() {
		if (jPanelNavigation == null) {
			jPanelNavigation = new JPanelNavigation(this.getDataController());
		}
		return jPanelNavigation;
	}
	private JPanelTreeNodeView getJPanelTreeNodeView() {
		if (jPanelTreeNodeView==null) {
			jPanelTreeNodeView = new JPanelTreeNodeView(this.getDataController());
		}
		return jPanelTreeNodeView;
	}
	
}
