package de.enflexit.df.core.model;

import java.util.List;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;

import de.enflexit.df.core.model.treeNode.DTNO_DataWorkbook;
import de.enflexit.charts.model.AbstractChart;
import de.enflexit.df.core.dataSources.integration.AbstractDataSourceDTNO;
import de.enflexit.df.core.model.treeNode.DTNO_Base;
import de.enflexit.df.core.ui.DataSourceConfigurationPanel;
import de.enflexit.df.core.workbook.DataWorkbook;

/**
 * The Class DataControllerSelectionModel.
 *
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class DataControllerSelectionModel {

	private DataController dataController;
	
	private TreePath selectedTreePath;
	private List<AbstractChart> selectedCharts;
	
	/**
	 * Instantiates a new data controller selection model.
	 * @param dataController the data controller
	 */
	public DataControllerSelectionModel(DataController dataController) {
		this.setDataController(dataController);
	}
	
	/**
	 * Returns the data controller.
	 * @return the data controller
	 */
	private DataController getDataController() {
		return dataController;
	}
	/**
	 * Sets the data controller.
	 * @param dataController the new data controller
	 */
	private void setDataController(DataController dataController) {
		this.dataController = dataController;
	}

	
	/**
	 * Returns the currently selected tree path.
	 * @return the tree path selected
	 */
	public TreePath getSelectedTreePath() {
		return selectedTreePath;
	}
	/**
	 * Sets the currently selected tree path.
	 * @param newSelectedTreePath the new tree path selected
	 */
	public void setSelectedTreePath(TreePath newSelectedTreePath) {

		TreePath oldSelectedTreePath = null;
		if (this.selectedTreePath!=null) {
			oldSelectedTreePath = this.selectedTreePath;
		}
		this.selectedTreePath = newSelectedTreePath;
		this.getDataController().firePropertyChange(DataController.DC_NEW_TREE_PATH_SELECTED, oldSelectedTreePath, newSelectedTreePath);
	}

	
	/**
	 * Returns the currently selected charts.
	 * @return the selected charts
	 */
	public List<AbstractChart> getSelectedCharts() {
		return selectedCharts;
	}
	/**
	 * Sets the selected charts.
	 * @param selectedCharts the list of newly selected charts
	 */
	public void setSelectedCharts(List<AbstractChart> newSelectedCharts) {
		
		List<AbstractChart> oldSelectedCharts = null;
		if (this.selectedCharts!=null) {
			oldSelectedCharts = this.selectedCharts;
		}
		this.selectedCharts = newSelectedCharts;
		
		boolean isSameSelection = oldSelectedCharts!=null && newSelectedCharts!=null && oldSelectedCharts.equals(newSelectedCharts)==true;
		this.getDataController().firePropertyChange(DataController.DC_CHART_SELECTED, isSameSelection==true ? null : oldSelectedCharts, newSelectedCharts);
	}
	
	
	/**
	 * Returns the currently selected tree node (a {@link DefaultMutableTreeNode}.
	 * @return the selected data tree node
	 */
	public DefaultMutableTreeNode getSelectedDataTreeNode() {
		
		TreePath treePath = this.getSelectedTreePath();
		if (treePath!=null) {
			return (DefaultMutableTreeNode)treePath.getLastPathComponent();
		}
		return null;
	}
	/**
	 * Returns the currently selected DTNO_Base.
	 * @return the selected data tree node base
	 */
	public DTNO_Base getSelectedDataTreeNodeObjectBase() {
		DefaultMutableTreeNode treeNode = this.getSelectedDataTreeNode();
		if (treeNode!=null && treeNode.getUserObject() instanceof DTNO_Base) {
			return (DTNO_Base) treeNode.getUserObject();
		}
		return null;
	}

	/**
	 * Returns the corresponding DataWorkbook tree node of the currently selected path.
	 * @return the selected data tree node data source
	 */
	public DefaultMutableTreeNode getSelectedDataWorkbookTreeNode() {
		
		TreePath tpSelected = this.getSelectedTreePath();
		if (tpSelected==null) return null;
		
		Object[] pathNodes = tpSelected.getPath();
		for (int i = pathNodes.length-1; i >=0 ; i--) {
			DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) pathNodes[i];
			if (treeNode.getUserObject() instanceof DTNO_DataWorkbook) {
				return treeNode;
			}
		}
		return null;
	}
	/**
	 * Returns the currently selected {@link DTNO_DataWorkbook} if available.
	 * @return the selected data tree node data source
	 */
	public DTNO_DataWorkbook getSelectedDataTreeNodeDataWorkbook() {
		
		DefaultMutableTreeNode dwTreeNode = this.getSelectedDataWorkbookTreeNode();
		if (dwTreeNode!=null) {
			return (DTNO_DataWorkbook)dwTreeNode.getUserObject();
		}
		return null;
	}
	/**
	 * Returns the currently selected DataWorkbook.
	 * @return the selected DataWorkbook
	 */
	public DataWorkbook getSelectedDataWorkbook() {
		
		DTNO_DataWorkbook dtnoDW = this.getSelectedDataTreeNodeDataWorkbook();
		if (dtnoDW!=null) {
			return dtnoDW.getDataWorkbook();
		}
		return null;
	}
	
	/**
	 * Returns the currently selected {@link AbstractDataSourceDTNO} if available.
	 * @return the selected data tree node data source
	 */
	public AbstractDataSourceDTNO<?> getSelectedDataTreeNodeDataSource() {
		
		TreePath tpSelected = this.getSelectedTreePath();
		if (tpSelected==null) return null;
		
		Object[] pathNodes = tpSelected.getPath();
		for (int i = pathNodes.length-1; i >=0 ; i--) {
			DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) pathNodes[i];
			Object userObject = treeNode.getUserObject();
			if (userObject instanceof AbstractDataSourceDTNO<?>) {
				return (AbstractDataSourceDTNO<?>) userObject;
			}
		}
		return null;
	}
	
	/**
	 * Returns the first instance of a DataSourceConfigurationPanel out of the current path selection.
	 * @return the selected data tree node data source
	 */
	public DataSourceConfigurationPanel getSelectedFirstConfigurationPanel() {
		
		TreePath tpSelected = this.getSelectedTreePath();
		if (tpSelected==null) return null;
		
		Object[] pathNodes = tpSelected.getPath();
		for (int i = pathNodes.length-1; i >=0 ; i--) {
			DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) pathNodes[i];
			Object userObject = treeNode.getUserObject();
			if (userObject instanceof DataSourceConfigurationPanel dsConfigPanel) {
				return dsConfigPanel;
			} else if (userObject instanceof AbstractDataSourceDTNO<?> dsDTNO) {
				return dsDTNO.getDataSourceIntegration();
			}
		}
		return null;
	}

}
