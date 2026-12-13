package de.enflexit.df.core.ui;

import java.awt.AWTEvent;
import java.awt.EventQueue;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPopupMenu;
import javax.swing.JTree;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.TreeModelEvent;
import javax.swing.event.TreeModelListener;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;

import de.enflexit.common.swing.OwnerDetection;
import de.enflexit.common.swing.typedDragAndDrop.TypedDragProvider;
import de.enflexit.common.swing.typedDragAndDrop.TypedTransferHandler;
import de.enflexit.df.core.dataSources.integration.AbstractDataSourceDTNO;
import de.enflexit.df.core.model.DataController;
import de.enflexit.df.core.model.DataTreeModel;
import de.enflexit.df.core.model.treeNode.DTNO_DataWorkbook;
import de.enflexit.df.core.model.treeNode.DTNO_Base;
import de.enflexit.df.core.workbook.DataWorkbook;

/**
 * The Class JTreeData.
 * 
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class JTreeData extends JTree {

	private static final long serialVersionUID = 4514690381659493450L;

	private DataController dataController; 
	
	private JPopupMenu jPopupMenuDataTree;
	
	private TypedDragProvider<DefaultMutableTreeNode> dragProvider;
	private SelectionActionGuard selectActionGuard;
	
	/**
	 * Instantiates a new j tree data.
	 * @param dataController the data controller
	 */
	public JTreeData(DataController dataController) {
		
		this.setDataController(dataController);
		this.setRootVisible(false);
		this.setShowsRootHandles(true);
		this.setScrollsOnExpand(true);
		
		this.setModel(this.getDataTreeModel());
		this.getDataTreeModel().addTreeModelListener(this.getTreeModelListener());
		
		this.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
		this.addKeyListener(this.getKeyListener());
		this.addMouseListener(this.getMouseAdapter());
		this.addMouseListener(this.getSelectActionGuard());
		this.addTreeSelectionListener(this.getSelectActionGuard());
		
		this.setDragEnabled(true);
		this.setTransferHandler(TypedTransferHandler.source(DefaultMutableTreeNode.class, this.getDragProvider()));
		
		this.setCellRenderer(new DataTreeCellRenderer());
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
		this.dataController = dataController;
	}
	
	/**
	 * Returns the data tree model.
	 * @return the data tree model
	 */
	private DataTreeModel getDataTreeModel() {
		return this.getDataController()==null ? null : this.getDataController().getDataTreeModel();
	}
	
	/**
	 * Returns the JPopupMenu for the data tree.
	 * @return the JPopupMenu data tree
	 */
	private JPopupMenu getJPopupMenuDataTree() {
		if (jPopupMenuDataTree==null) {
			jPopupMenuDataTree = new JPopupMenu();
		}
		return jPopupMenuDataTree;
	}
	
	/**
	 * Expands the view to the level specified.
	 *
	 * @param node the node
	 * @param childLevels the child levels
	 */
	public void expand(DefaultMutableTreeNode node, int childLevels) {
	    
	    if (node==null) return;
	    
	    TreePath path = new TreePath(node.getPath());
	    if (node.isLeaf()==true) {
	        // --- Leaf: just ensure that all parents are expanded -----
	        this.makeVisible(path);
	        return;
	    }
	    
	    // --- Expands the node and all its parents, incl. hidden root -
	    this.expandPath(path);
	    
	    if (childLevels == 0) return;
	    if (childLevels!= -1) childLevels--;
	    for (int i = 0; i < node.getChildCount(); i++) {
	        this.expand((DefaultMutableTreeNode) node.getChildAt(i), childLevels);
	    }
	}
	
	/**
	 * Return the local KeyListener.
	 * @return the key listener
	 */
	private KeyListener getKeyListener() {
		
		KeyListener kl = new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent ke) {

				if (ke.getKeyCode()==KeyEvent.VK_DELETE) {
					// --- Delete currently selected data source --------------
					DataController dc = JTreeData.this.getDataController();
					DataWorkbook dw = dc.getSelectionModel().getSelectedDataWorkbook();
					AbstractDataSourceDTNO<?> dtnoDataSource = dc.getSelectionModel().getSelectedDataTreeNodeDataSource();
					if (dw!=null && dtnoDataSource!=null) {
						// --- Ask the user to delete the data source ---------
						dc.removeDataSourceAskUser(OwnerDetection.getOwnerWindowForComponent(JTreeData.this), dw, dtnoDataSource.getDataSource(), dtnoDataSource.getCaption());
					}
					
				} else if (ke.getKeyCode()==KeyEvent.VK_CONTEXT_MENU ) {
					// --- Show context menu ----------------------------------
					Rectangle pathBounds = JTreeData.this.getPathBounds(JTreeData.this.getSelectionPath());
					JTreeData.this.getJPopupMenuDataTree().show (JTreeData.this, pathBounds.x, pathBounds.y + pathBounds.height);
				}
			}
		};
		return kl;
	}
	
	/**
	 * Returns the local TreeModelListener.
	 * @return the tree model listener
	 */
	private TreeModelListener getTreeModelListener() {
		
		TreeModelListener tml = new TreeModelListener() {
			
			/* (non-Javadoc)
			 * @see javax.swing.event.TreeModelListener#treeNodesChanged(javax.swing.event.TreeModelEvent)
			 */
			@Override
			public void treeNodesChanged(TreeModelEvent tme) {
			}

			/* (non-Javadoc)
			 * @see javax.swing.event.TreeModelListener#treeNodesInserted(javax.swing.event.TreeModelEvent)
			 */
			@Override
			public void treeNodesInserted(TreeModelEvent tme) {
				
				Object[] children = tme.getChildren();
				if (children == null || children.length == 0) return;
				
				final DefaultMutableTreeNode newNode = (DefaultMutableTreeNode) children[0];
				SwingUtilities.invokeLater(() -> {
					if (newNode.getRoot() != JTreeData.this.getModel().getRoot()) return;
					JTreeData.this.expand(newNode, 2);
					// --- Removed, since it slow down DataWorkbook opening ---
					//JTreeData.this.setSelectionPath(new TreePath(newNode.getPath()));
				});
			}

			/* (non-Javadoc)
			 * @see javax.swing.event.TreeModelListener#treeNodesRemoved(javax.swing.event.TreeModelEvent)
			 */
			@Override
			public void treeNodesRemoved(TreeModelEvent tme) {
				
				final TreePath parentTreePath = tme.getTreePath();
				final int removedIndex = tme.getChildIndices()[0];

				SwingUtilities.invokeLater(() -> {
					DefaultMutableTreeNode parentNode = (DefaultMutableTreeNode) parentTreePath.getLastPathComponent();
					int childCount = parentNode.getChildCount();
					if (childCount > 0) {
						int childIndex = Math.min(removedIndex, childCount - 1);
						DefaultMutableTreeNode childNodeToSelect = (DefaultMutableTreeNode) parentNode.getChildAt(childIndex);
						JTreeData.this.setSelectionPath(new TreePath(childNodeToSelect.getPath()));
					} else {
						JTreeData.this.setSelectionPath(parentTreePath);
					}
				});				
				
			}

			/* (non-Javadoc)
			 * @see javax.swing.event.TreeModelListener#treeStructureChanged(javax.swing.event.TreeModelEvent)
			 */
			@Override
			public void treeStructureChanged(TreeModelEvent tme) {
			}
		};
		return tml;
	}
	
	
	/**
	 * Returns the mouse adapter for this JTree.
	 * @return the mouse adapter
	 */
	private MouseAdapter getMouseAdapter() {
		
		MouseAdapter ma = new MouseAdapter() {
			
			/* (non-Javadoc)
			 * @see java.awt.event.MouseAdapter#mousePressed(java.awt.event.MouseEvent)
			 */
			@Override
			public void mousePressed(MouseEvent me) {
				
				if (me.getClickCount()==2 && SwingUtilities.isLeftMouseButton(me)==true) {
					
					DTNO_Base dtno = getDataController().getSelectionModel().getSelectedDataTreeNodeObjectBase();
					if (dtno instanceof DTNO_DataWorkbook) {
						DTNO_DataWorkbook dtnoDW = (DTNO_DataWorkbook) dtno;
						if (dtnoDW.isDataSourcesLoaded()==false) {
							// --- Load the data sources of the DataWorkbook ------------
							JTreeData.this.getDataController().openDataWorkbook(dtnoDW.getDataWorkbook());
							me.consume();
						}
					}
					return;
				}
				
				if (SwingUtilities.isRightMouseButton(me)) {
					// --- Display the context menu -------------------------------------
					JTree myTree = (JTree) me.getSource();
					TreePath path = myTree.getPathForLocation(me.getX(), me.getY());
					Rectangle pathBounds = myTree.getUI().getPathBounds(myTree, path);
					if (pathBounds!=null && pathBounds.contains(me.getX(), me.getY())) {
						myTree.setSelectionPath(path);
						myTree.scrollPathToVisible(path);
						JTreeData.this.getJPopupMenuDataTree().show (myTree, pathBounds.x, pathBounds.y + pathBounds.height);
						me.consume();
					}
					return;
				}
				
			} // end mousePressed
			
		};
		return ma;
	}
	
	/* (non-Javadoc)
	 * @see javax.swing.JTree#updateUI()
	 */
	@Override
	public void updateUI() {
		super.updateUI();
		
		// --- Call reset UI for each hidden configuration panel in the tree --
		DefaultTreeModel treeModel = this.getDataTreeModel();
		if (treeModel==null) return;
		
		DefaultMutableTreeNode rootNode = (DefaultMutableTreeNode) treeModel.getRoot();
		DefaultMutableTreeNode selTreeNode = null;
		TreePath selTreePath = this.getLeadSelectionPath();
		if (selTreePath!=null) {
			selTreeNode = (DefaultMutableTreeNode) selTreePath.getLastPathComponent();
		}
		this.resetTreeNodeConfigurationUI(rootNode, selTreeNode);
	}
	
	/**
	 * Updates the configuration UI of the specified tree node.
	 *
	 * @param treeNode the tree node
	 * @param selTreeNode the currently selected tree node
	 */
	private void resetTreeNodeConfigurationUI(DefaultMutableTreeNode treeNode, DefaultMutableTreeNode selTreeNode) {
		
		if (treeNode==null || treeNode==selTreeNode) return;
		
		Object userObject = treeNode.getUserObject();
		if (userObject instanceof AbstractDataSourceDTNO<?> dsDTNO) {
			dsDTNO.getDataSourceIntegration().resetConfigurationPanel();
		}
		
		// --- Work on sub tree nodes
		for (int i = 0; i < treeNode.getChildCount(); i++) {
			DefaultMutableTreeNode subTreeNode = (DefaultMutableTreeNode) treeNode.getChildAt(i);
			this.resetTreeNodeConfigurationUI(subTreeNode, selTreeNode);
		}
		
	}
	
	// ----------------------------------------------------
	// --- Code for drag and drop handling ----------------
	
	/**
	 * Gets the drag provider.
	 * @return the drag provider
	 */
	private TypedDragProvider<DefaultMutableTreeNode> getDragProvider() {
		if (dragProvider==null) {
			dragProvider = new TypedDragProvider<DefaultMutableTreeNode>() {
				
				@Override
				public DefaultMutableTreeNode getDragData(JComponent source) {
					TreePath treePath = ((JTree)source).getSelectionPath();
					if (treePath==null) return null;
					DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) treePath.getLastPathComponent(); 
					return treeNode.isLeaf() ? treeNode :  null;
				}
				
				@Override
				public Image getDragImage(DefaultMutableTreeNode treeNode) {
					DTNO_Base dtno = (DTNO_Base) treeNode.getUserObject();
					Icon icon = dtno!=null ? dtno.getImageIcon() : UIManager.getIcon("Tree.leafIcon");
					JLabel label = new JLabel(treeNode.toString(), icon, SwingConstants.LEFT);
					label.setSize(label.getPreferredSize());
					BufferedImage img = new BufferedImage(label.getWidth(), label.getHeight(), BufferedImage.TYPE_INT_ARGB);
					Graphics2D g = img.createGraphics();
					label.paint(g);
					g.dispose();
					return img;
				}
				
				@Override
				public void dragStarted(DefaultMutableTreeNode draggedObject) {
					JTreeData.this.getSelectActionGuard().dragStarted();
				}
				
				@Override
				public void dragFinished(DefaultMutableTreeNode draggedObject, boolean success) {
					JTreeData.this.getSelectActionGuard().dragFinished();
				}
			};
		}
		return dragProvider;
	}
	
	/**
	 * Gets the select action guard.
	 * @return the select action guard
	 */
	private SelectionActionGuard getSelectActionGuard() {
		if (selectActionGuard==null) {
			selectActionGuard = new SelectionActionGuard();
		}
		return selectActionGuard;
	}
	
	/**
	 * This class prevents {@link TreeSelectionEvent}s from interfering with drag actions.
	 * If triggered by mousePressed, the events is delayed till mouseReleased, and possibly 
	 * canceled if a a drag happened in between. 
	 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
	 */
	private class SelectionActionGuard extends MouseAdapter implements TreeSelectionListener {
		private boolean dragInProgress;
		private TreePath pendingSelection;

	    /* (non-Javadoc)
    	 * @see java.awt.event.MouseAdapter#mousePressed(java.awt.event.MouseEvent)
    	 */
    	@Override
	    public void mousePressed(MouseEvent e) {
	    	this.dragInProgress = false;
	    }

	    /* (non-Javadoc)
    	 * @see javax.swing.event.TreeSelectionListener#valueChanged(javax.swing.event.TreeSelectionEvent)
    	 */
    	@Override
	    public void valueChanged(TreeSelectionEvent tse) {
	    	TreePath path = tse.getNewLeadSelectionPath();
	        AWTEvent current = EventQueue.getCurrentEvent();
	        // --- Was the event triggered by mousePressed?
	        boolean byMousePressed = current instanceof MouseEvent && current.getID() == MouseEvent.MOUSE_PRESSED;
	        if (byMousePressed==true) {
	        	// --- Might become a drag -> delay execution -------
	        	this.pendingSelection = path;
	        } else {
	        	// --- No drag, execute immediately -----------------
	        	this.pendingSelection = null;
	        	JTreeData.this.getDataController().getSelectionModel().setSelectedTreePath(path);
	        }
	    }

	    /* (non-Javadoc)
    	 * @see java.awt.event.MouseAdapter#mouseReleased(java.awt.event.MouseEvent)
    	 */
    	@Override
	    public void mouseReleased(MouseEvent e) {
    		// --- If there is a pending selection, apply it now ----
	    	TreePath p = this.pendingSelection;
	    	this.pendingSelection = null;
	        if (this.dragInProgress==false && p != null) {
	        	JTreeData.this.getDataController().getSelectionModel().setSelectedTreePath(p);
	        }
	    }

	    /**
    	 * Drag started.
    	 */
    	protected void dragStarted()  {
	    	this.dragInProgress = true; 
	    }
	    
    	/**
    	 * Drag finished.
    	 */
    	protected void dragFinished() {
    		// --- Clear pending selection, since it was a drag event 
    		this.pendingSelection = null; 
	    	this.dragInProgress = false;
	    }
	}
	
}
