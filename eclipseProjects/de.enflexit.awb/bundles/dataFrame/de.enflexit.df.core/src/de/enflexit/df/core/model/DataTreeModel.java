package de.enflexit.df.core.model;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;

import de.enflexit.df.core.dataSources.DefaultDataSource;
import de.enflexit.df.core.dataSources.integration.AbstractDataSourceDTNO;
import de.enflexit.df.core.dataSources.integration.AbstractDataSourceIntegration;
import de.enflexit.df.core.dataSources.integration.DataSourceEvent;
import de.enflexit.df.core.dataSources.integration.DataSourceEvent.DataSourceEventType;
import de.enflexit.df.core.dataSources.integration.DataSourceListener;
import de.enflexit.df.core.expression.DataFrameExpressionConstants;
import de.enflexit.df.core.model.treeNode.DTNO_Base;
import de.enflexit.df.core.model.treeNode.DTNO_DataWorkbook;
import de.enflexit.df.core.workbook.DataWorkbook;
import tech.tablesaw.api.Table;

/**
 * The Class DataTreeModel.
 *
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class DataTreeModel extends DefaultTreeModel implements PropertyChangeListener {

	private static final long serialVersionUID = 3017762238004711124L;

	private DataController dataController;
	
	private HashMap<String, List<DataSourceListener>> dataSourceListenerHashMap;
	
	/**
	 * Instantiates a new data tree node model.
	 * @param root the root
	 */
	public DataTreeModel() {
		this(null);
	}
	/**
	 * Instantiates a new data tree node model.
	 * @param root the root
	 */
	public DataTreeModel(DataController dataController) {
		super(new DefaultMutableTreeNode(new DTNO_Base("RootNode")));
		this.setDataController(dataController);
	}
	
	/**
	 * Returns the root node.
	 * @return the root node
	 */
	public DefaultMutableTreeNode getRootNode() {
		return (DefaultMutableTreeNode) this.getRoot();
	}
	
	/**
	 * Returns the data controller.
	 * @return the data controller
	 */
	public DataController getDataController() {
		return dataController;
	}
	/**
	 * Sets the data controller.
	 * @param dataController the new data controller
	 */
	public void setDataController(DataController dataController) {
		if (this.dataController!=null) {
			this.dataController.removePropertyChangeListener(this);
		}
		this.dataController = dataController;
		if (this.dataController!=null) this.dataController.addPropertyChangeListener(this);
	}
	
	
	/**
	 * Inform within the model that a tree node was added.
	 *
	 * @param parentNode the parent node
	 * @param treeNodeAdded the tree node added
	 */
	public void informTreeNodeAdded(DefaultMutableTreeNode parentNode, DefaultMutableTreeNode treeNodeAdded) {
		Object[] pathToParent = parentNode.getPath();
		int[] newIndicies = {parentNode.getIndex(treeNodeAdded)};
		Object[] newChildren = {treeNodeAdded}; 
		this.fireTreeNodesInserted(this, pathToParent, newIndicies, newChildren);
	}
	/**
	 * Inform within the model that a node was removed.
	 *
	 * @param parentNode the parent node
	 * @param treeNodeRemoved the tree node to remove
	 * @param indexOfRemovedNode the index of the removed node
	 */
	public void informTreeNodeRemoved(DefaultMutableTreeNode parentNode, DefaultMutableTreeNode treeNodeRemoved, int indexOfRemovedNode) {
		Object[] pathToParent = parentNode.getPath();
		int[] removedIndicies = {indexOfRemovedNode};
		Object[] removedChildren = {treeNodeRemoved}; 
		this.fireTreeNodesRemoved(this, pathToParent, removedIndicies, removedChildren);
	}
	
	
	/**
	 * Returns the tree node of data workbook.
	 *
	 * @param dw the DataWorkbook to search for
	 * @return the tree node of data workbook
	 */
	public DefaultMutableTreeNode getTreeNodeOfDataWorkbook(DataWorkbook dw) {
		List<DefaultMutableTreeNode> nodesFound = this.searchTreeNode(this.getSearchFilter4DataWorkbook(dw));
		if (nodesFound!=null && nodesFound.size()==1) {
			return nodesFound.get(0);
		}
		return null;
	}
	/**
	 * Returns the tree node of data source.
	 *
	 * @param ds the DataSource to search for
	 * @return the tree node of data source
	 */
	public DefaultMutableTreeNode getTreeNodeOfDataSource(DefaultDataSource ds) {
		List<DefaultMutableTreeNode> nodesFound = this.searchTreeNode(this.getSearchFilter4DataSource(ds));
		if (nodesFound!=null && nodesFound.size()==1) {
			return nodesFound.get(0);
		}
		return null;
	}
	/**
	 * Returns the tree node of the specified user object.
	 *
	 * @param userObject the user object
	 * @return the tree node of the specified user object
	 */
	public DefaultMutableTreeNode getTreeNodeOfUserObject(Object userObject) {
		List<DefaultMutableTreeNode> nodesFound = this.searchTreeNode(this.getSearchFilter4UserObject(userObject));
		if (nodesFound!=null && nodesFound.size()==1) {
			return nodesFound.get(0);
		}
		return null;
	}
	
	
	/**
	 * Searches for tree nodes that matches the specified search filter.
	 *
	 * @param searchFilter the search filter
	 * @return the default mutable tree node
	 */
	public List<DefaultMutableTreeNode> searchTreeNode(DataTreeModelSearchFilter searchFilter) {
		return this.searchTreeNode(this.getRootNode(), searchFilter);
	}
	/**
	 * Searches for tree nodes that matches the specified search filter.
	 *
	 * @param treeNode the tree node
	 * @param searchFilter the search filter
	 * @return the default mutable tree node
	 */
	public List<DefaultMutableTreeNode> searchTreeNode(DefaultMutableTreeNode treeNode, DataTreeModelSearchFilter searchFilter) {
		
		// --- Define result list -----------------------------------
		List<DefaultMutableTreeNode> resultList = new ArrayList<>();
		
		// --- Check the specified node -----------------------------
		if (searchFilter.matchesFilterCriteria(treeNode)==true) {
			resultList.add(treeNode);
		}
		
		// --- Check for child nodes --------------------------------
		if (treeNode.getChildCount()>0) {
			for (int i = 0; i < treeNode.getChildCount(); i++) {
				// --- Get the child nodes of the current node ------
				DefaultMutableTreeNode childNode = (DefaultMutableTreeNode) treeNode.getChildAt(i);
				List<DefaultMutableTreeNode> resultListChild = this.searchTreeNode(childNode, searchFilter);
				if (resultListChild!=null && resultListChild.size()>0) {
					resultList.addAll(resultListChild);
				}
			}
		}

		// --- Prepare result value ---------------------------------
		if (resultList.size()==0) {
			return null;
		}
		return resultList;
	}
	/**
	 * Returns a DataTreeModelSearchFilter for the specified {@link DataWorkbook}.
	 *
	 * @param dataWorkbook the data workbook
	 * @return the search filter 4 data workbook
	 */
	private DataTreeModelSearchFilter getSearchFilter4DataWorkbook(final DataWorkbook dataWorkbook) {
	
		return new DataTreeModelSearchFilter() {
			@Override
			public boolean matchesFilterCriteria(DefaultMutableTreeNode treeNode) {
				DTNO_Base dtno = (DTNO_Base) treeNode.getUserObject();
				if (dtno instanceof DTNO_DataWorkbook) {
					DTNO_DataWorkbook dtnoDW = (DTNO_DataWorkbook) dtno;
					if (dtnoDW.getDataWorkbook() == dataWorkbook) {
						return true;
					}
				}
				return false;
			}
		};
	}
	/**
	 * Returns a DataTreeModelSearchFilter for the specified {@link DefaultDataSource}.
	 *
	 * @param dataSource the data source
	 * @return the search filter 4 data source
	 */
	private DataTreeModelSearchFilter getSearchFilter4DataSource(final DefaultDataSource dataSource) {
		
		return new DataTreeModelSearchFilter() {
			@Override
			public boolean matchesFilterCriteria(DefaultMutableTreeNode treeNode) {
				DTNO_Base dtno = (DTNO_Base) treeNode.getUserObject();
				if (dtno instanceof AbstractDataSourceDTNO<?>) {
					AbstractDataSourceDTNO<?> dtnoDataSource = (AbstractDataSourceDTNO<?>) dtno;
					if (dtnoDataSource.getDataSource() == dataSource) {
						return true;
					}
				}
				return false;
			}
		};
	}
	/**
	 * Returns a DataTreeModelSearchFilter for the specified user Object of a tree node.
	 *
	 * @param userObject the user object
	 * @return the search filter 4 data source
	 */
	private DataTreeModelSearchFilter getSearchFilter4UserObject(final Object userObject) {
		return new DataTreeModelSearchFilter() {
			@Override
			public boolean matchesFilterCriteria(DefaultMutableTreeNode treeNode) {
				return treeNode.getUserObject()==userObject;
			}
		};
	}
	
	/**
	 * Removes the specified list of tree nodes and fires events accordingly.
	 * @param treeNodeResultList the tree node result list
	 */
	private void removeTreeNodes(List<DefaultMutableTreeNode> treeNodeResultList) {
		if (treeNodeResultList==null) return;
		treeNodeResultList.forEach(tn -> this.removeTreeNode(tn));
	}
	/**
	 * Removes the specified tree node from the tree and fires events accordingly.
	 * @param treeNodeToRemove the tree node to remove
	 */
	private void removeTreeNode(DefaultMutableTreeNode treeNodeToRemove) {
		
		if (treeNodeToRemove==null) return;
		DefaultMutableTreeNode parentNode =  (DefaultMutableTreeNode) treeNodeToRemove.getParent();
		
		Object[] pathToParent = parentNode.getPath();
		int[] removedIndicies = {parentNode.getIndex(treeNodeToRemove)};
		Object[] removedChildren = {treeNodeToRemove}; 

		parentNode.remove(treeNodeToRemove);

		this.fireTreeNodesRemoved(this, pathToParent, removedIndicies, removedChildren);
	}
	
		
	/**
	 * Add the specified DataWorkbook as a tree node.
	 * @param dataWorkbook the data workbook
	 */
	private void addedDataWorkbook(DataWorkbook dataWorkbook) {

		DTNO_DataWorkbook dtnoDW = new DTNO_DataWorkbook(this.getDataController(), dataWorkbook);
		
		DefaultMutableTreeNode newNode = new DefaultMutableTreeNode(dtnoDW);
		this.insertNodeInto(newNode, this.getRootNode(), this.getRootNode().getChildCount());
	}
	
	/**
	 * React on an opened data workbook.
	 * @param dataWorkbook the data workbook
	 */
	private void openedDataWorkbook(DataWorkbook dataWorkbook) {
		
		List<DefaultMutableTreeNode> treeNodesFound = this.searchTreeNode(this.getSearchFilter4DataWorkbook(dataWorkbook));
		if (treeNodesFound==null) return;
		
		DefaultMutableTreeNode treeNodeWB = treeNodesFound.get(0);
		DTNO_DataWorkbook dtnoWB =  (DTNO_DataWorkbook) treeNodeWB.getUserObject();
		
		dtnoWB.setDataSourcesLoaded(true);
	}
	/**
	 * React on a closed data workbook.
	 * @param dataWorkbook the data workbook
	 */
	private void closedDataWorkbook(DataWorkbook dataWorkbook) {
		
		List<DefaultMutableTreeNode> treeNodesFound = this.searchTreeNode(this.getSearchFilter4DataWorkbook(dataWorkbook));
		if (treeNodesFound==null) return;
		
		DefaultMutableTreeNode treeNodeWB = treeNodesFound.get(0);
		DTNO_DataWorkbook dtnoWB =  (DTNO_DataWorkbook) treeNodeWB.getUserObject();
		
		dtnoWB.setDataSourcesLoaded(false);
	}
	/**
	 * Removes the specified DataWorkbook.
	 * @param dataWorkbook the data workbook
	 */
	private void removedDataWorkbook(DataWorkbook dataWorkbook) {
		
		// --- Define a search filter for the search traversal ----------------
		DataTreeModelSearchFilter searchFilter = this.getSearchFilter4DataWorkbook(dataWorkbook);
		
		// --- Search the tree and remove the corresponding nodes -------------
		this.removeTreeNodes(this.searchTreeNode(searchFilter));
	}
	
	
	/**
	 * Adds the specified data source as a tree node.
	 *
	 * @param dw the corresponding {@link DataWorkbook}
	 * @param dataSource the data source
	 */
	private void addedDataSource(DataWorkbook dw, DefaultDataSource dataSource) {

		// -- Check if the data source node is already there --------
		List<DefaultMutableTreeNode> treeNodesFound = this.searchTreeNode(this.getSearchFilter4DataSource(dataSource));
		if (treeNodesFound!=null) return;
		
		// --- Get TreeNode of DataWorkbook -------------------------
		treeNodesFound = this.searchTreeNode(this.getSearchFilter4DataWorkbook(dw));
		if (treeNodesFound==null || treeNodesFound.size()>1) return;
		DefaultMutableTreeNode dwNode = treeNodesFound.getFirst();

		
		// --- Create new node according to data source -------------
		AbstractDataSourceDTNO<?> ds = null;
		AbstractDataSourceIntegration<?> dsIntegration = dataSource.getDataSourceIntegration(this.getDataController(), dw);
		if (dsIntegration!=null) {
			ds = dsIntegration.getDTNO();
		} else {
			System.err.println("[" + this.getClass().getSimpleName() + "] Could not find DataSourceIntegration of class '" + dataSource.getClass().getSimpleName() + "'!");
		}
		
		// --- Check pending data source listener -------------------
		this.checkPendingDataSourceListener(ds);
		
		// --- Create new node and add to parent --------------------
		DefaultMutableTreeNode newNode = new DefaultMutableTreeNode(ds);
		this.insertNodeInto(newNode, dwNode, dwNode.getChildCount());
		
		// --- Set the node to the data source integration ----------
		dsIntegration.setDataTreeNode(newNode);
		dsIntegration.addDataTreeSubNodes();
	}
	/**
	 * Removes the specified data source as tree node.
	 * 
	 * @param dw the corresponding {@link DataWorkbook}
	 * @param dataSource the data source
	 */
	private void removedDataSource(DataWorkbook dw, DefaultDataSource dataSource) {
		
		// --- Define a search filter for the search traversal ----------------
		DataTreeModelSearchFilter searchFilter = this.getSearchFilter4DataSource(dataSource);
		
		// --- Search the tree and remove the corresponding nodes -------------
		this.removeTreeNodes(this.searchTreeNode(searchFilter));
	}
	
	
	/* (non-Javadoc)
	 * @see java.beans.PropertyChangeListener#propertyChange(java.beans.PropertyChangeEvent)
	 */
	@Override
	public void propertyChange(PropertyChangeEvent evt) {

		if (SwingUtilities.isEventDispatchThread()==false) {
			SwingUtilities.invokeLater(() -> this.propertyChange(evt));
			return;
		}
		
		AffectedDataObjects ado = null;
		switch (evt.getPropertyName()) {
		case DataController.DC_ADDED_DATA_WORKBOOK:
			ado = (AffectedDataObjects) evt.getNewValue();
			this.addedDataWorkbook(ado.getDataWorkbook());
			break;
		case DataController.DC_OPENED_DATA_WORKBOOK:
			ado = (AffectedDataObjects) evt.getNewValue();
			this.openedDataWorkbook(ado.getDataWorkbook());
			break;
		case DataController.DC_CLOSED_DATA_WORKBOOK:
			ado = (AffectedDataObjects) evt.getNewValue();
			this.closedDataWorkbook(ado.getDataWorkbook());
			break;
		case DataController.DC_REMOVED_DATA_WORKBOOK:
			ado = (AffectedDataObjects) evt.getOldValue();
			this.removedDataWorkbook(ado.getDataWorkbook());
			break;

		case DataController.DC_ADDED_DATA_SOURCE:
		case DataController.DC_OPENED_DATA_SOURCE:
			ado = (AffectedDataObjects) evt.getNewValue();
			this.addedDataSource(ado.getDataWorkbook(), ado.getDataSource());
			break;
		case DataController.DC_CLOSED_DATA_SOURCE:
		case DataController.DC_REMOVED_DATA_SOURCE:
			ado = (AffectedDataObjects) evt.getOldValue();
			this.removedDataSource(ado.getDataWorkbook(), ado.getDataSource());
			break;
		}
		
	}
	
	
	/**
	 * Returns the expression path for the specified node by name.
	 *
	 * @param dtmNode the tree node to specify
	 * @return the expression path by name
	 */
	public String getExpressionPathByName(DefaultMutableTreeNode dtmNode) {
		
		if (dtmNode==null) return null;
		
		TreeNode[] nodePath =  dtmNode.getPath();
		String expression = "";
		boolean isSubDataSources = false;
		
		for (TreeNode tn : nodePath) {
			DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) tn;
			if (treeNode==this.getRootNode()) continue;
			
			// --- Get the data tree node object --------------------
			DTNO_Base baseDTNO = (DTNO_Base) treeNode.getUserObject();
			if (baseDTNO instanceof DTNO_DataWorkbook wbDTNO) {
				expression += "DW('" + wbDTNO.getCaption() + "')";
				
			} else if (baseDTNO instanceof AbstractDataSourceDTNO<?> dsDTNO) {
				String dsPrefix = isSubDataSources==false ? "DS" : "SUB";
				expression += "." + dsPrefix + "('" + dsDTNO.getCaption() + "')";
				isSubDataSources = isSubDataSources==false ? dsDTNO.getDataSource().requiresSubConfiguration() : isSubDataSources;
				
			}
		}
		return expression;
	}
	
	/**
	 * Returns the expression path for the specified node by short UUID's.
	 *
	 * @param dtmNode the tree node to specify 
	 * @return the expression path by short UUID
	 */
	public String getExpressionPathByUUID(DefaultMutableTreeNode dtmNode) {
		
		if (dtmNode==null || dtmNode==this.getRootNode()) return null;
		
		// --- Get the data tree node object --------------------
		DTNO_Base baseDTNO = (DTNO_Base) dtmNode.getUserObject();
		return DataFrameExpressionConstants.getExpressionOfUUID(baseDTNO.getShortUUID());
	}
	
	/**
	 * Returns the tree node of the specified expression.
	 * @param expression the expression
	 * @return the tree node found for the specified expression
	 */
	public DefaultMutableTreeNode getTreeNodeOfExpression(String expression){
		
		if (expression==null || expression.isBlank()==true) return null;
		
		final String tbExpWork = expression.trim().toLowerCase();
		
		// --- Search by name or short UUID -----------------------------------
		boolean isShortUUID = tbExpWork.contains(DataFrameExpressionConstants.DF_EXPRESSION_SHORT_UUID_PREFIX.toLowerCase());
		List<DefaultMutableTreeNode> matchingNodes = this.searchTreeNode(new DataTreeModelSearchFilter() {
			@Override
			public boolean matchesFilterCriteria(DefaultMutableTreeNode treeNode) {
				String compExpression = null;
				if (isShortUUID==true) {
					compExpression = DataTreeModel.this.getExpressionPathByUUID(treeNode);
				} else {
					compExpression = DataTreeModel.this.getExpressionPathByName(treeNode);
				}
				return tbExpWork.equalsIgnoreCase(compExpression);
			}
		});
	
		// --- Return table, if possible --------------------------------------
		if (matchingNodes!=null && matchingNodes.size()==1) {
			return matchingNodes.get(0);
		}
		return null;
	}
	/**
	 * Returns the data source DTNO that matches the provided expression.
	 * @param dtnoExpression the DTNO expression
	 * @return the data source DTNO by expression
	 */
	public AbstractDataSourceDTNO<?> getDataSourceDtnoByExpression(String dtnoExpression){
		
		if (dtnoExpression==null || dtnoExpression.isBlank()==true) return null;
	
		// --- Return table, if possible --------------------------------------
		DefaultMutableTreeNode matchingNode = this.getTreeNodeOfExpression(dtnoExpression);
		if (matchingNode!=null) {
			DTNO_Base baseDTNO = (DTNO_Base) matchingNode.getUserObject();
			if (baseDTNO instanceof AbstractDataSourceDTNO<?> dsDTNO) {
				return dsDTNO;
			}
		}
		return null;
	}

	/**
	 * Returns the data table by ID.
	 *
	 * @param tableExpression the table expression
	 * @return the data table by ID
	 */
	public Table getDataTableByExpression(String tableExpression) {
		return this.getDataTableByExpression(tableExpression, null);
	}
	/**
	 * Returns the data table by ID.
	 *
	 * @param tableExpression the table expression
	 * @param dataSourceListener the data source listener
	 * @return the data table by ID
	 */
	public Table getDataTableByExpression(String tableExpression, DataSourceListener dataSourceListener) {
		
		AbstractDataSourceDTNO<?> dataSourceDTNO = this.getDataSourceDtnoByExpression(tableExpression);
		if (dataSourceDTNO!=null) {
			Table table = dataSourceDTNO.getTable();
			// --- Add a DataSourceListener to the DTNO? ------------
			if (table==null && dataSourceListener!=null) {
				dataSourceDTNO.addDataSourceListener(dataSourceListener);
				return null;
			}
			// --- Return what we have ------------------------------
			return table;
			
		} else {
			// --- No such node/table could be found yet ------------ 
			this.remindDataSourceListener(tableExpression, dataSourceListener);
		}
		return null;
	}
	
	
	// --------------------------------------------------------------
	// --- From here handling of pending DataSourceListener ---------
	// --------------------------------------------------------------	
	/**
	 * Returns the data source listener hash map.
	 * @return the data source listener hash map
	 */
	private HashMap<String, List<DataSourceListener>> getDataSourceListenerHashMap() {
		if (dataSourceListenerHashMap==null) {
			dataSourceListenerHashMap = new HashMap<>();
		}
		return dataSourceListenerHashMap;
	}
	/**
	 * Returns the data source listener.
	 *
	 * @param tableExpression the table expression
	 * @return the data source listener
	 */
	private List<DataSourceListener> getDataSourceListener(String tableExpression) {
		List<DataSourceListener> dataSourceListeners = this.getDataSourceListenerHashMap().get(tableExpression);
		if (dataSourceListeners==null) {
			dataSourceListeners = new ArrayList<>();
			this.getDataSourceListenerHashMap().put(tableExpression, dataSourceListeners);
		}
		return dataSourceListeners;
	}
	/**
	 * Adds the data source listener.
	 *
	 * @param tableExpression the table expression
	 * @param listener the listener
	 */
	private void remindDataSourceListener(String tableExpression, DataSourceListener listener) {
		List<DataSourceListener> listenerList = this.getDataSourceListener(tableExpression);
		if (listenerList.contains(listener)==false) {
			listenerList.add(listener);
		}
	}
	/**
	 * Forget the data source listener.
	 * @param tableExpression the table expression
	 */
	private void forgetDataSourceListener(String tableExpression) {
		this.getDataSourceListenerHashMap().remove(tableExpression);
	}
	
	/**
	 * Check pending data source listener.
	 * @param treeNode the tree node
	 */
	public void checkPendingDataSourceListener(DefaultMutableTreeNode treeNode) {
		if (treeNode!=null && treeNode.getUserObject() instanceof AbstractDataSourceDTNO<?> ds) {
			this.checkPendingDataSourceListener(ds);
		}
	}
	/**
	 * Check pending data source listener.
	 * @param ds the data source DTNO
	 */
	public void checkPendingDataSourceListener(AbstractDataSourceDTNO<?> ds ) {
		
		if (ds==null) return;
		
		// --- Do we need to react on this node for listeners? ------ 
		String tableExpression = DataFrameExpressionConstants.getExpressionOfUUID(ds.getShortUUID()).toLowerCase();
		List<DataSourceListener> dsListenerList = this.getDataSourceListenerHashMap().get(tableExpression);
		if (dsListenerList!=null && dsListenerList.size()>=0) {
			if (ds.getTable()==null) {
				ds.addDataSourceListener(dsListenerList);
			} else {
				DataSourceEvent dsEvent = new DataSourceEvent(DataSourceEventType.TableLoadingFinalized, ds.getAffectedDataObjects());
				for (DataSourceListener dsListener : dsListenerList) {
					ds.fireDataSourceEvent(dsListener, dsEvent);
				}	
			}
			// --- Remove the DataSourceListener --------------------
			this.forgetDataSourceListener(tableExpression);
		}
	}
	
}
