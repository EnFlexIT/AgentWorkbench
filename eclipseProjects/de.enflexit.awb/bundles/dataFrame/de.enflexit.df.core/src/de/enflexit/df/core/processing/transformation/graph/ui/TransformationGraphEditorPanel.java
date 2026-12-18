package de.enflexit.df.core.processing.transformation.graph.ui;

import javax.swing.JPanel;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.TransferHandler.TransferSupport;
import javax.swing.tree.DefaultMutableTreeNode;

import javax.swing.JButton;
import javax.swing.JOptionPane;

import de.enflexit.awb.core.ui.AwbMessageDialog;
import de.enflexit.common.swing.AwbThemeColor;
import de.enflexit.common.swing.OwnerDetection;
import de.enflexit.common.swing.typedDragAndDrop.TypedDropConsumer;
import de.enflexit.common.swing.typedDragAndDrop.TypedTransferHandler;
import de.enflexit.df.core.BundleHelper;
import de.enflexit.df.core.dataSources.integration.AbstractDataSourceDTNO;
import de.enflexit.df.core.model.DataController;
import de.enflexit.df.core.model.TablesawTableModel;
import de.enflexit.df.core.processing.ProcessingDataSourceIntegration;
import de.enflexit.df.core.processing.transformation.AbstractDataTransformation;
import de.enflexit.df.core.processing.transformation.AbstractDataTransformation.InputType;
import de.enflexit.df.core.processing.transformation.DataTransformationProcessor;
import de.enflexit.df.core.processing.transformation.DataTransformationService;
import de.enflexit.df.core.processing.transformation.graph.DataTableNode;
import de.enflexit.df.core.processing.transformation.graph.DataTableNodeDataSource;
import de.enflexit.df.core.processing.transformation.graph.DataTableNodeTransformationResult;
import de.enflexit.df.core.processing.transformation.graph.DataTransformationEdge;
import de.enflexit.df.core.processing.transformation.graph.TransformationGraphController;
import de.enflexit.df.core.processing.transformation.graph.persistence.PersistentTransformationGraph;
import de.enflexit.df.core.processing.transformation.ui.DataTransformationConfigurationPanel;
import de.enflexit.df.core.ui.JPanelDataTableView;
import edu.uci.ics.jung.graph.Graph;
import edu.uci.ics.jung.graph.ObservableGraph;
import edu.uci.ics.jung.graph.event.GraphEvent;
import edu.uci.ics.jung.graph.event.GraphEventListener;
import edu.uci.ics.jung.visualization.GraphZoomScrollPane;
import edu.uci.ics.jung.visualization.Layer;
import edu.uci.ics.jung.visualization.VisualizationViewer;
import edu.uci.ics.jung.visualization.control.CrossoverScalingControl;
import edu.uci.ics.jung.visualization.control.PluggableGraphMouse;
import edu.uci.ics.jung.visualization.control.ScalingGraphMousePlugin;
import edu.uci.ics.jung.visualization.decorators.EdgeShape;
import edu.uci.ics.jung.visualization.picking.LayoutLensShapePickSupport;
import edu.uci.ics.jung.visualization.picking.PickedState;
import edu.uci.ics.jung.visualization.picking.ShapePickSupport;
import edu.uci.ics.jung.visualization.renderers.DefaultEdgeLabelRenderer;
import edu.uci.ics.jung.visualization.renderers.DefaultVertexLabelRenderer;
import edu.uci.ics.jung.visualization.renderers.Renderer.VertexLabel.Position;
import tech.tablesaw.api.Table;

import javax.swing.JSplitPane;

/**
 * The Class JPanelTransformationGraphEditor.
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class TransformationGraphEditorPanel extends JPanel implements ActionListener, GraphEventListener<DataTableNode, DataTransformationEdge>, PropertyChangeListener {
	
	private static final long serialVersionUID = 3869719655631231629L;
	
	private static final int NODE_RECTANGLE_WIDTH = 140;
	private static final int NODE_RECTANGLE_HEIGHT = 50;
	private static final int NODE_RECTANGLE_ARC = 15;
	
	private static final int NODE_LABEL_MAX_WIDTH = 130;
	
	private static final Color COLOR_NODE_NORMAL = new Color(14, 87, 114); 
	private static final Color COLOR_NODE_PICKED = new Color(112, 161, 192);
	
	private static final Color COLOR_NODE_LABEL_NORMAL = Color.WHITE;
	private static final Color COLOR_NODE_LABEL_PICKED = Color.BLACK;
	
	private static final String ICON_TABLE_LIGHT_MODE = "table_black.png";
	private static final String ICON_TABLE_DARK_MODE = "table_grey.png";
	private static final String ICON_TRANSFORMATION_LIGHT_MODE = "hierarchy_black.png";
	private static final String ICON_TRANSFORMATION_DARK_MODE = "hierarchy_grey.png";
	private static final String ICON_VERIFY = "MBcheckGreen.png";
	private static final String ICON_DELETE = "Delete.png";
	private static final String ICON_SAVE = "MBsave.png";
	private static final String ICON_REVERT_LIGHT_MODE = "revert_black.png";
	private static final String ICON_REVERT_DARK_MODE = "revert_grey.png";
	
	private JToolBar jToolBarMain;
	private JButton jButtonAddDataSource;
	private JButton jButtonAddDataTransformation;
	private JButton jButtonRemove;
	private JButton jButtonVerify;
	private JButton jButtonApplyChanges;
	private JButton jButtonRevertChanges;
	
	private DataController dataController;
	private TransformationGraphController graphController;
	
	private DataTransformationConfigurationPanel transformationPanel;
	
	private JSplitPane jSplitPaneMainView;
	private JSplitPane jSplitPaneGraphView;
	
	private GraphZoomScrollPane graphZoomScrollPane;
	private VisualizationViewer<DataTableNode, DataTransformationEdge> visualizationViewer;
	private TransformationGraphSelectionController selectionController;
	private SelectionRectanglePainter selectionRectanglePainter;
	
	private Object focusedGraphElement;
	
	private DataTransformationProcessor transformationVisitor;
	
	private ProcessingDataSourceIntegration dataSourceIntegration;
	
	private Graph<DataTableNode, DataTransformationEdge> transformationGraph;
	
	private TypedDropConsumer<DefaultMutableTreeNode> dropConsumer;
	
	private boolean graphChanged;
	
	/**
	 * Instantiates a new j panel transformation graph editor.
	 * @param graphController the graph controller
	 */
	public TransformationGraphEditorPanel(DataController dataController) {
		this.dataController = dataController;
		this.initialize();
	}
	
	/**
	 * Initializes the UI elements.
	 */
	private void initialize() {
		this.setLayout(new BorderLayout(0, 0));
		this.add(this.getJToolBarMain(), BorderLayout.NORTH);
		this.add(getJSplitPaneMainView(), BorderLayout.CENTER);
		
		this.setTransferHandler(TypedTransferHandler.target(DefaultMutableTreeNode.class, this.getDropConsumer()));
		
		// --- Initial SPlitPane settings ---------------------------
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				// --- Table preview initially not visible ----------
				TransformationGraphEditorPanel.this.getJSplitPaneMainView().setDividerLocation(1.0);
				// --- Transformation panel at 20% width ------------ 
				TransformationGraphEditorPanel.this.getJSplitPaneGraphView().setDividerLocation(0.8);
			}
		});
	}

	private JToolBar getJToolBarMain() {
		if (jToolBarMain == null) {
			jToolBarMain = new JToolBar();
			jToolBarMain.add(getJButtonAddDataSource());
			jToolBarMain.add(this.getjButtonAddDataTransformation());
			jToolBarMain.add(getJButtonRemove());
			jToolBarMain.add(getJButtonVerify());
			jToolBarMain.addSeparator();
			jToolBarMain.add(getJButtonApplyChanges());
			jToolBarMain.add(getJButtonRevertChanges());
		}
		return jToolBarMain;
	}
	private JButton getJButtonAddDataSource() {
		if (jButtonAddDataSource == null) {
			jButtonAddDataSource = new JButton(BundleHelper.getThemedIcon(ICON_TABLE_LIGHT_MODE, ICON_TABLE_DARK_MODE));
			jButtonAddDataSource.setToolTipText("Select data sources");
			jButtonAddDataSource.addActionListener(this);
		}
		return jButtonAddDataSource;
	}
	private JButton getjButtonAddDataTransformation() {
		if (jButtonAddDataTransformation==null) {
			jButtonAddDataTransformation = new JButton(BundleHelper.getThemedIcon(ICON_TRANSFORMATION_LIGHT_MODE, ICON_TRANSFORMATION_DARK_MODE));
			jButtonAddDataTransformation.setToolTipText("Add a data transformation");
			jButtonAddDataTransformation.addActionListener(this);
			jButtonAddDataTransformation.setEnabled(false);
		}
		return jButtonAddDataTransformation;
	}
	private JButton getJButtonRemove() {
		if (jButtonRemove == null) {
			jButtonRemove = new JButton(BundleHelper.getImageIcon(ICON_DELETE));
			jButtonRemove.setToolTipText("Remove the selected item");
			jButtonRemove.addActionListener(this);
			jButtonRemove.setEnabled(false);
		}
		return jButtonRemove;
	}
	private JButton getJButtonVerify() {
		if (jButtonVerify == null) {
			jButtonVerify = new JButton(BundleHelper.getImageIcon(ICON_VERIFY));
			jButtonVerify.setToolTipText("Verify the transformation graph - not implemented yet!");
			jButtonVerify.addActionListener(this);
			jButtonVerify.setEnabled(false);
		}
		return jButtonVerify;
	}
	private JButton getJButtonApplyChanges() {
		if (jButtonApplyChanges == null) {
			jButtonApplyChanges = new JButton(BundleHelper.getImageIcon(ICON_SAVE));
			jButtonApplyChanges.setToolTipText("Save the changes, save or update the transformation result data source.");
			jButtonApplyChanges.setEnabled(false);
			jButtonApplyChanges.addActionListener(this);
		}
		return jButtonApplyChanges;
	}

	private JButton getJButtonRevertChanges() {
		if (jButtonRevertChanges == null) {
			jButtonRevertChanges = new JButton(BundleHelper.getThemedIcon(ICON_REVERT_LIGHT_MODE, ICON_REVERT_DARK_MODE));
			jButtonRevertChanges.setToolTipText("Revert all changes, reset the transformation graph to the stored version.");
			jButtonRevertChanges.setEnabled(false);
			jButtonRevertChanges.addActionListener(this);
		}
		return jButtonRevertChanges;
	}
	private JSplitPane getJSplitPaneMainView() {
		if (jSplitPaneMainView == null) {
			jSplitPaneMainView = new JSplitPane();
			jSplitPaneMainView.setOrientation(JSplitPane.VERTICAL_SPLIT);
			
			jSplitPaneMainView.setTopComponent(this.getJSplitPaneGraphView());
			jSplitPaneMainView.setBottomComponent(null);
		}
		return jSplitPaneMainView;
	}
	private JSplitPane getJSplitPaneGraphView() {
		if (jSplitPaneGraphView==null) {
			jSplitPaneGraphView = new JSplitPane();
			jSplitPaneGraphView.setLeftComponent(this.getGraphZoomScrollPane());
			jSplitPaneGraphView.setRightComponent(this.getTransformationPanel());
			jSplitPaneGraphView.setDividerLocation(0.8);
			jSplitPaneGraphView.setResizeWeight(0.8);
		}
		return jSplitPaneGraphView;
	}
	
	private GraphZoomScrollPane getGraphZoomScrollPane() {
		if (graphZoomScrollPane == null) {
			graphZoomScrollPane = new GraphZoomScrollPane(this.getVisualizationViewer());
		}
		return graphZoomScrollPane;
	}
	
	/**
	 * Creates a table details view panel for the provided table node.
	 * @param tableNode the table node
	 * @return the table view panel
	 */
	private JPanelDataTableView getTableDetailsViewPanel(DataTableNode tableNode) {
		Table tableSawTable = tableNode.getDataTable();
		JPanelDataTableView tableViewPanel = new JPanelDataTableView();
		tableViewPanel.setTableModel(new TablesawTableModel(tableSawTable));
		tableViewPanel.setColumnDescriptionList(tableNode.getColumnDescriptionsList());
		return tableViewPanel;
	}
	
	/**
	 * Gets the transformation configuration panel.
	 * @return the transformation panel
	 */
	private DataTransformationConfigurationPanel getTransformationPanel() {
		if (transformationPanel==null) {
			transformationPanel = new DataTransformationConfigurationPanel(this);
			transformationPanel.addChangeListener(this);
		}
		return transformationPanel;
	}
	
	/**
	 * Gets the graph controller.
	 * @return the graph controller
	 */
	public TransformationGraphController getGraphController() {
		if (graphController==null) {
			graphController = new TransformationGraphController(this.getDataController());
			if (this.transformationGraph!=null) {
				graphController.setTransformationGraph(transformationGraph);
			}
			graphController.addChangeListener(this);
		}
		return graphController;
	}
	/**
	 * Gets the data controller.
	 * @return the data controller
	 */
	public DataController getDataController() {
		return dataController;
	}
	
	/**
	 * Gets the data source integration.
	 * @return the data source integration
	 */
	private ProcessingDataSourceIntegration getDataSourceIntegration() {
		if (dataSourceIntegration==null) {
			dataSourceIntegration = (ProcessingDataSourceIntegration) this.getDataController().getSelectionModel().getSelectedDataTreeNodeDataSource().getDataSourceIntegration();
		}
		return dataSourceIntegration;
	}
	
	/**
	 * Sets the transformation graph.
	 *
	 * @param transformationGraph the transformation graph
	 */
	public void setTransformationGraph(Graph<DataTableNode, DataTransformationEdge> transformationGraph) {
		this.getGraphController().setTransformationGraph(transformationGraph);
		this.getVisualizationViewer().setGraphLayout(this.getGraphController().getGraphLayout());
		this.getVisualizationViewer().repaint();
	}
	
	/**
	 * Gets the transformation processor.
	 * @return the transformation processor
	 */
	public DataTransformationProcessor getTransformationProcessor() {
		if (transformationVisitor==null) {
			transformationVisitor = new DataTransformationProcessor(this.getGraphController());
		}
		return transformationVisitor;
	}

	/**
	 * Checks if the graph has pending changes.
	 * @return true, if is graph changed
	 */
	public boolean isGraphChanged() {
		return graphChanged;
	}
	/**
	 * Sets the graph changed status of the graph, adjusts button states accordingly.
	 * @param graphChanged the new graph changed
	 */
	protected void setGraphChanged(boolean graphChanged) {
		if (graphChanged!=this.isGraphChanged()) {
			this.graphChanged = graphChanged;
			this.getJButtonApplyChanges().setEnabled(graphChanged);
//			this.getJButtonRevertChanges().setEnabled(graphChanged);
		}
	}
	
	
	// ----------------------------------------------------
	// --- Methods related to the visualization viewer ----
	
	/**
	 * Gets the visualization viewer.
	 * @return the visualization viewer
	 */
	VisualizationViewer<DataTableNode, DataTransformationEdge> getVisualizationViewer() {
		if (visualizationViewer==null) {
			
			visualizationViewer = new VisualizationViewer<DataTableNode, DataTransformationEdge>(this.getGraphController().getGraphLayout());
			visualizationViewer.setBackground(AwbThemeColor.Canvas_Background.getColor());
			
			// --- Customize node rendering ---------------
			// --- Round rectangle nodes 
			double xPos = -(NODE_RECTANGLE_WIDTH/2);	// JUNG coordinates refer to the center
			double yPos = -(NODE_RECTANGLE_HEIGHT/2);
			visualizationViewer.getRenderContext().setVertexShapeTransformer(node -> new RoundRectangle2D.Double(xPos, yPos, NODE_RECTANGLE_WIDTH, NODE_RECTANGLE_HEIGHT, NODE_RECTANGLE_ARC, NODE_RECTANGLE_ARC));
			visualizationViewer.getRenderContext().setEdgeShapeTransformer(new EdgeShape<DataTableNode, DataTransformationEdge>(this.getGraphController().getTransformationGraph()).new Line());

			// --- Fonts and colors -----------------------
			PickedState<DataTableNode> pickedNodesState = this.getVisualizationViewer().getPickedVertexState();
			visualizationViewer.getRenderContext().setVertexFontTransformer(node -> new Font("SansSerif", Font.BOLD, 12));
			visualizationViewer.setForeground(COLOR_NODE_LABEL_NORMAL);
			visualizationViewer.getRenderContext().setVertexLabelRenderer(new DefaultVertexLabelRenderer(COLOR_NODE_LABEL_PICKED));
			visualizationViewer.getRenderContext().setVertexStrokeTransformer(node -> pickedNodesState.isPicked(node) ? new BasicStroke(3.0f) : new BasicStroke(1.0f));
			visualizationViewer.getRenderContext().setVertexFillPaintTransformer(node -> pickedNodesState.isPicked(node) ? COLOR_NODE_PICKED : COLOR_NODE_NORMAL);
			visualizationViewer.getRenderContext().setVertexLabelTransformer(node -> this.getNodeDisplayLabel(node));
			visualizationViewer.getRenderer().getVertexLabelRenderer().setPosition(Position.CNTR);
			visualizationViewer.setVertexToolTipTransformer(node -> node.getLabelText());
			
			// --- Visualization of edges ---------------------------
			PickedState<DataTransformationEdge> pickedEdgesState = visualizationViewer.getPickedEdgeState();
			visualizationViewer.getRenderContext().setEdgeStrokeTransformer(edge -> pickedEdgesState.isPicked(edge) ? new BasicStroke(3.0f) : new BasicStroke(1.0f));
			visualizationViewer.getRenderContext().setEdgeArrowStrokeTransformer(edge -> pickedEdgesState.isPicked(edge) ? new BasicStroke(3.0f) : new BasicStroke(1.0f));
			
			// --- Visualization of edge labels ---------------------
			visualizationViewer.getRenderContext().setEdgeLabelTransformer(edge -> edge.getDataTransformation().getLabelText());
			visualizationViewer.getRenderContext().setEdgeFontTransformer(edge -> new Font("SansSerif", Font.PLAIN, 12));
			visualizationViewer.getRenderContext().setEdgeDrawPaintTransformer(edge -> Color.BLACK);
			visualizationViewer.getRenderContext().setEdgeLabelClosenessTransformer(context -> 0.5f);
			visualizationViewer.getRenderContext().setEdgeLabelRenderer(new DefaultEdgeLabelRenderer(Color.BLACK, false));
			visualizationViewer.getRenderContext().setLabelOffset(50);

			// --- Configure mouse interactions ---------------------
			visualizationViewer.setPickSupport(new ShapePickSupport<DataTableNode, DataTransformationEdge>(visualizationViewer));
			visualizationViewer.setGraphMouse(this.getZoomOnlyGraphMouse());
			TransformationGraphMouseAdapter mouseAdapter = new TransformationGraphMouseAdapter(this);
			visualizationViewer.addMouseListener(mouseAdapter);
			visualizationViewer.addMouseMotionListener(mouseAdapter);
			
			// --- Require less exact clicks for element selection --
			visualizationViewer.setPickSupport(new LayoutLensShapePickSupport<>(visualizationViewer, 6.0f));
			
			visualizationViewer.addKeyListener(new KeyAdapter() {
				
				@Override
				public void keyPressed(KeyEvent ke) {
					if (ke.getKeyCode()==KeyEvent.VK_DELETE) {
						TransformationGraphEditorPanel.this.removeSelectedElements();
					}
				}
				
			});
			
			visualizationViewer.addPostRenderPaintable(this.getSelectionRectanglePainter());
			
			// --- Register as graph event listener -----------------
			ObservableGraph<DataTableNode, DataTransformationEdge> graph = (ObservableGraph<DataTableNode, DataTransformationEdge>) this.getGraphController().getTransformationGraph();
			graph.addGraphEventListener(this);
			
		}
		return visualizationViewer;
	}
	
	/**
	 * Gets the selection controller.
	 * @return the selection controller
	 */
	protected TransformationGraphSelectionController getSelectionController() {
		if (selectionController==null) {
			selectionController = new TransformationGraphSelectionController(this.getVisualizationViewer());
		}
		return selectionController;
	}
	
	/**
	 * Gets the selection rectangle painter.
	 * @return the selection rectangle painter
	 */
	protected SelectionRectanglePainter getSelectionRectanglePainter() {
		if (selectionRectanglePainter==null) {
			selectionRectanglePainter = new SelectionRectanglePainter();
		}
		return selectionRectanglePainter;
	}
	
	/**
	 * Gets a {@link PluggableGraphMouse} that only uses the zoom plug-in ----- 
	 * @return the zoom only graph mouse
	 */
	private PluggableGraphMouse getZoomOnlyGraphMouse() {
		PluggableGraphMouse graphMouse = new PluggableGraphMouse();
		graphMouse.add(new ScalingGraphMousePlugin(new CrossoverScalingControl(), 0, 0.9f, 1.1f));
		return graphMouse;
	}
	
	// --------------------------------------------------------------
	// --- Methods related to node label handling -------------------
	
	
	private String getNodeDisplayLabel(DataTableNode node) {
		String labelText = node.getLabelText();
		Font font = new Font("SansSerif", Font.BOLD, 14);
		FontMetrics fontMetrics = getVisualizationViewer().getFontMetrics(font);
		return truncateLabelString(labelText, fontMetrics, NODE_LABEL_MAX_WIDTH);
	}
	
	/**
	 * Truncates the label string to the specified max width.
	 * @param labelString the label string
	 * @param fontMetrics the font metrics
	 * @param maxWidth the max width
	 * @return the string
	 */
	private String truncateLabelString(String labelString, FontMetrics fontMetrics, int maxWidth) {

		if (labelString == null || labelString.isEmpty()) {
			return "";
		}

		if (fontMetrics.stringWidth(labelString) <= maxWidth) {
			return labelString;
		}

		String ellipsis = "...";
		int ellipsisWidth = fontMetrics.stringWidth(ellipsis);

		int end = labelString.length();

		while (end > 0) {
			end = labelString.offsetByCodePoints(end, -1);

			String shortened = labelString.substring(0, end);

			if (fontMetrics.stringWidth(shortened) + ellipsisWidth <= maxWidth) {
				return shortened + ellipsis;
			}
		}

		return ellipsis;
	}
	
	// --------------------------------------------------------------
	// --- Methods related to positioning new nodes -----------------
	
	/**
	 * Gets the next free node position.
	 * @return the next free node position
	 */
	protected Point2D getNextFreeNodePosition() {
		return this.getNextFreeNodePosition(null);
	}
	
	/**
	 * Gets the next free node position, starting from the provided position.
	 * @param startingFrom the starting position.
	 * @return the next free node position
	 */
	protected Point2D getNextFreeNodePosition(Point2D startingFrom) {
		double startX, startY;
		Dimension viewerSize = this.getVisualizationViewer().getSize();

		// --- Intended gap between two node positions --------------
		double horizontalGap = NODE_RECTANGLE_WIDTH / 2;
		double verticalGap = NODE_RECTANGLE_HEIGHT;

		// --- Determine position to start from ---------------------
		if (startingFrom != null) {
//			startX = startingFrom.getX() + NODE_RECTANGLE_WIDTH + horizontalGap;
			startX = startingFrom.getX();
			startY = startingFrom.getY();
		} else {
			startX = horizontalGap * 2 + NODE_RECTANGLE_WIDTH;
			startY = verticalGap + NODE_RECTANGLE_HEIGHT;
		}

		double x = startX;
		double y = startY;

		while (true) {

			// --- Check if a node at this position would be inside the visible area ----
			if (x + NODE_RECTANGLE_WIDTH / 2 > viewerSize.getWidth()
					|| y + NODE_RECTANGLE_HEIGHT / 2 > viewerSize.getHeight()) {

				// --- If not, start a new row ---------------------
				x = startX;
				y += NODE_RECTANGLE_HEIGHT + verticalGap;

			}

			// --- Next possible node position (center of rectangle) --------------------
			Point2D pointInView = new Point2D.Double(x, y);

			// --- Check for conflicts with existing nodes ------------------------------
			DataTableNode existingNode = this.getVisualizationViewer().getPickSupport().getVertex(this.getGraphController().getGraphLayout(), pointInView.getX(), pointInView.getY());

			if (existingNode == null) {
				// --- No conflict -> return position -----------------------------------
				return this.getVisualizationViewer().getRenderContext().getMultiLayerTransformer().inverseTransform(pointInView);
			} else {
				// --- Conflict -> try the next possible position -----------------------
				x += NODE_RECTANGLE_WIDTH + horizontalGap;
			}
		}
	}
	
	/**
	 * Determines the position for the output node of a data transformation in relation to the input nodes.
	 * @param dataTransformation the data transformation
	 * @return the position
	 */
	private Point2D determineOutputNodePosition(AbstractDataTransformation dataTransformation) {
		
		// --- Distance from the calculated reference coordinate ----
		double defaultDistanceX = 0;
		double defaultDistanceY = 150;
		
		double meanX = 0;
		double maxY = 0;

		// --- Calculate reference coordinate: Mean of X values, max of Y values
		for (DataTableNode inputNode : dataTransformation.getInputNodes()) {
			meanX += this.getGraphController().getGraphLayout().getX(inputNode);
			
			double nodeY = this.getGraphController().getGraphLayout().getY(inputNode);
			maxY = (maxY<nodeY ? nodeY : maxY);
		}
		meanX /= dataTransformation.getInputNodes().size();
		
		return new Point2D.Double(meanX+defaultDistanceX, maxY+defaultDistanceY);
	}

	/**
	 * Shows the data source selection panel.
	 */
	private void showDataSourceSelectionWindow() {
		
		Window owner = OwnerDetection.getOwnerWindowForComponent(this.getJButtonAddDataSource());
		DataSourceSelectionWindow selectionWindow = new DataSourceSelectionWindow(owner, this, this.dataController);
		Point buttonLocation = this.getJButtonAddDataSource().getLocationOnScreen();
		
		// --- Align the left border of the window to the left border of the button
		Double windowPositionX = buttonLocation.getX();
		Double windowPositionY = buttonLocation.getY() + this.getJButtonAddDataSource().getHeight();
		
		selectionWindow.setLocation(windowPositionX.intValue(), windowPositionY.intValue());
		selectionWindow.setVisible(true);
	}
	
	

	/**
	 * Update buttons state.
	 */
	private void updateButtonsState() {
		this.getjButtonAddDataTransformation().setEnabled(this.getGraphController().getTransformationGraph().getVertexCount()>0);
	}
	
	// --------------------------------------------------------------
	// --- Methods related to adding new elements to the graph ------
	
	/**
	 * Adds a new graph node for the provided data source at the specified position.
	 * @param dataSourceDTNO the data source DTNO
	 */
	public void addDataSourceGraphNode(AbstractDataSourceDTNO<?> dataSourceDTNO) {
		this.addDataSourceGraphNode(dataSourceDTNO, this.getNextFreeNodePosition());
	}
	
	/**
	 * Adds a new graph node for the provided data source. The position will be determined automatically.
	 * @param dataSourceDTNO the data source DTNO
	 * @param position the position
	 */
	public void addDataSourceGraphNode(AbstractDataSourceDTNO<?> dataSourceDTNO, Point2D position) {
		DataTableNode graphNode = this.getGraphController().addDataTableNodeForDTNO(dataSourceDTNO, position);
		this.setGraphChanged(true);
		this.showGraphElementDetails(graphNode);
	}
	
	/**
	 * Removes the graph node for the provided data source from the graph.
	 * @param dataSourceDTNO the data source DTNO
	 * @return true, if the node could be removed
	 */
	public boolean removeDataSourceGraphNode(AbstractDataSourceDTNO<?> dataSourceDTNO) {
		boolean couldBeRemoved = this.getGraphController().removeDataTableNode(dataSourceDTNO)==true;
		if (couldBeRemoved) {
			this.setGraphChanged(true);
		}
		return couldBeRemoved;
	}

	/**
	 * Adds a new data transformation to the graph.
	 * @param newTransformation the new transformation
	 */
	public void addNewDataTransformation(AbstractDataTransformation newTransformation) {
		
		DataTableNodeTransformationResult outputNode = new DataTableNodeTransformationResult();
		newTransformation.setOutputNode(outputNode);
		outputNode.setDataTransformation(newTransformation);
		// --- Determine a node position in relation to the input nodes -------
		Point2D intendedNodePosition = this.determineOutputNodePosition(newTransformation);
		// --- If already occupied, find a free spot --------------------------
		Point2D finalNodePosition = this.getNextFreeNodePosition(intendedNodePosition);
		outputNode.setPosition(finalNodePosition);
		
		this.getGraphController().addDataTableNode(outputNode);
		
		for (DataTableNode inputNode : newTransformation.getInputNodes()) {
			DataTransformationEdge transformationEdge = new DataTransformationEdge();
			transformationEdge.setDataTransformation(newTransformation);
			
			this.getGraphController().getTransformationGraph().addEdge(transformationEdge, inputNode, outputNode);
		}
		this.showGraphElementDetails(outputNode);
		this.setGraphChanged(true);
	}
	
	// --------------------------------------------------------------
	// --- Methods related to removing elements from the graph ------
	
	/**
	 * Removes the currently selected elements from the graph.
	 */
	protected void removeSelectedElements() {
		
		int userResponse = AwbMessageDialog.showConfirmDialog(this, "All selected elements will be deleted! Are you sure?", "Confirm Delete", AwbMessageDialog.YES_NO_OPTION);
		if (userResponse==AwbMessageDialog.NO_OPTION) return;

	    Set<DataTransformationEdge> selectedEdges = this.getSelectionController().getSelectedEdges();
	    Set<DataTableNode> selectedNodes = this.getSelectionController().getSelectedNodes();

	    if (selectedEdges.isEmpty() && selectedNodes.isEmpty()) {
	        return;
	    }
	    
	    if (this.canDeleteSelection(selectedNodes)==true) {
	    	HashSet<AbstractDataTransformation> transformationsToRemove = new HashSet<AbstractDataTransformation>();
	    	HashSet<DataTableNodeDataSource> dataSourcesToRemove = new HashSet<DataTableNodeDataSource>();
	    	for (DataTransformationEdge edge : selectedEdges) {
	    		transformationsToRemove.add(edge.getDataTransformation());
	    	}
	    	
	    	for (DataTableNode node : selectedNodes) {
	    		if (node instanceof DataTableNodeTransformationResult resultNode) {
	    			transformationsToRemove.add(resultNode.getDataTransformation());
	    		} else if (node instanceof DataTableNodeDataSource sourceNode) {
	    			dataSourcesToRemove.add(sourceNode);
	    		}
	    	}
	    	
	    	for (AbstractDataTransformation transformation : transformationsToRemove) {
	    		this.getGraphController().removeDataTransformation(transformation.getOutputNode());
	    	}
	    	for (DataTableNodeDataSource sourceNode : dataSourcesToRemove) {
	    		this.getGraphController().removeDataTableNode(sourceNode);
	    	}
	    	
	    	this.getSelectionController().clearSelection();
	    	this.setGraphChanged(true);
	    } else {
	    	AwbMessageDialog.showMessageDialog(this, "One or more selected elements are required as input for subsequent transformations, that are not selected for removal!\nIf you want to remove them, remove or reconfigure the transformation first.", "Currently not possible", JOptionPane.WARNING_MESSAGE);
	    }

	}
	
	/**
	 * Checks if the current selection can be deleted, i.e. all subsequent transformations (if any) are also part of the selection.
	 * @param selectedNodes the selected nodes
	 * @return true, if successful
	 */
	private boolean canDeleteSelection(Set<DataTableNode> selectedNodes) {
		
		for (DataTableNode node : selectedNodes) {
			for (DataTransformationEdge edge : this.getGraphController().getTransformationGraph().getOutEdges(node)) {
				DataTableNode successor = edge.getDataTransformation().getOutputNode();
				if (!selectedNodes.contains(successor)) {
					return false;
				}
			}
		}
	    return true;
	}
	
	/**
	 * Show graph element details.
	 * @param graphElement the graph element
	 */
	public void showGraphElementDetails(Object graphElement) {

		if (graphElement == null) {
			this.focusedGraphElement = null;
			this.hideDetailsPanel();

		} else if (graphElement instanceof DataTableNode node) {
			this.focusedGraphElement = node;
			this.showNodeDetails(node);

		} else if (graphElement instanceof DataTransformationEdge edge) {
			this.focusedGraphElement = edge;
			this.showEdgeDetails(edge);

		} else {
			throw new IllegalArgumentException("Unsupported graph element type: " + graphElement.getClass().getName());
		}
	}
	
	/**
	 * Clear graph element details.
	 */
	public void clearGraphElementDetails() {
	    this.focusedGraphElement = null;
	    this.hideDetailsPanel();
	}
	
	/**
	 * Gets the selected graph element.
	 * @return the selected graph element
	 */
	public Object getFocusedGraphElement() {
		return this.focusedGraphElement;
	}
	
	/**
	 * Hides the details view.
	 */
	private void hideDetailsPanel() {
		this.getJSplitPaneMainView().setDividerLocation(1.0);
		this.getJButtonRemove().setEnabled(false);
	}
	
	/**
	 * Shows the details view for the provided node.
	 * @param node the node
	 */
	protected void showNodeDetails(DataTableNode node) {
		if (this.getTableForNode(node)!=null) {
			JSplitPane splitPane = TransformationGraphEditorPanel.this.getJSplitPaneMainView();
			splitPane.setRightComponent(TransformationGraphEditorPanel.this.getTableDetailsViewPanel(node));
			
			// --- If the bottom component was not visible, show it -----------
			if (splitPane.getDividerLocation()>=splitPane.getMaximumDividerLocation()) {
				splitPane.setDividerLocation(0.75);
			}
			
		} else {
			System.err.println("[" + this.getClass().getSimpleName() + "] No table to visualize!");
			TransformationGraphEditorPanel.this.getJSplitPaneMainView().setDividerLocation(1.0);
		}
		
		// --- For transformation result nodes, also show the corresponding transformation
		if (node instanceof DataTableNodeTransformationResult resultNode) {
			this.getTransformationPanel().setDataTransformation(resultNode.getDataTransformation());
		}
		
		TransformationGraphEditorPanel.this.getJButtonRemove().setEnabled(true);
	}
	
	/**
	 * Shows the details view for the provided edge.
	 * @param edge the edge
	 */
	private void showEdgeDetails(DataTransformationEdge edge) {
		if (edge!=null) {
			AbstractDataTransformation transformationToShow = edge.getDataTransformation();
			if (transformationToShow!=null) {
				TransformationGraphEditorPanel.this.getTransformationPanel().setDataTransformation(transformationToShow);
				TransformationGraphEditorPanel.this.getJButtonRemove().setEnabled(true);
			}
		}
	}
	
	/**
	 * Creates a new data transformation for the provided service with one input table.
	 * @param inputNode the input node
	 * @param transformationService the transformation service
	 */
	protected void createNewDataTransformation(DataTableNode inputNode, DataTransformationService transformationService) {
		if (transformationService.getInputType()==InputType.MULTI_TABLE) {
			throw new IllegalArgumentException("The transformation \"" + transformationService.getName() + "\" requires more than one input table!");
		} else {
			ArrayList<DataTableNode> inputList = new ArrayList<>();
			inputList.add(inputNode);
			this.createNewDataTransformation(inputList, transformationService);
		}
	}
	
	/**
	 * Creates a new data transformation for the provided service with a list of input tables.
	 * @param inputNodes the input nodes
	 * @param transformationService the transformation service
	 */
	protected void createNewDataTransformation(List<DataTableNode> inputNodes, DataTransformationService transformationService) {
		this.getTransformationPanel().setSelectedTransformationService(transformationService);
		this.getTransformationPanel().setSelectedInputNodes(inputNodes);
	}
	
	// --------------------------------------------------------------
	// --- Helper methods for accessing graph elements --------------
	
	/**
	 * Finds the corresponding table node for the provided table.
	 * @param dataTable the data table
	 * @return the data table node, null if not found
	 */
	public DataTableNode findCorrespondingTableNode(Table dataTable) {
		for (DataTableNode tableNode : this.getGraphController().getTransformationGraph().getVertices()) {
			if (tableNode.getDataTable() == dataTable) {
				return tableNode;
			}
		}
		return null;
	}
	
	/**
	 * Find corresponding table node for the provided data source UUID..
	 * @param dataSourceUUID the data source UUID
	 * @return the data table node
	 */
	public DataTableNode findCorrespondingTableNode(String dataSourceUUID) {
		for (DataTableNode tableNode : this.getGraphController().getTransformationGraph().getVertices()) {
			if (tableNode.getDataSourceUUID().equals(dataSourceUUID)) {
				return tableNode;
			}
		}
		return null;
	}
	
	/**
	 * Gets the data table for the provided node.
	 * @param tableNode the table node
	 * @return the table for node
	 */
	private Table getTableForNode(DataTableNode tableNode) {
		Table table = tableNode.getDataTable();
		if (table==null && tableNode instanceof DataTableNodeTransformationResult transformationNode) {
			this.getTransformationProcessor().performTransformation(transformationNode.getDataTransformation());
			table = tableNode.getDataTable();
		}
		return table;
	}
	
	// ----------------------------------------------------
	// --- Handler methods for listeners ------------------ 
	

	/* (non-Javadoc)
	 * @see java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
	 */
	@Override
	public void actionPerformed(ActionEvent ae) {
		if (ae.getSource()==this.getJButtonAddDataSource()) {
			this.showDataSourceSelectionWindow();
		} else if (ae.getSource()==this.getjButtonAddDataTransformation()) {
			this.transformationPanel = null;
			this.showEdgeDetails(null);
		} else if (ae.getSource()==this.getJButtonRemove()) {
			this.removeSelectedElements();
		} else if (ae.getSource()==this.getJButtonVerify()) {
			JOptionPane.showMessageDialog(this, "Not implemented yet");
		} else if (ae.getSource()==this.getJButtonApplyChanges()) {
			PersistentTransformationGraph persistentGraph = PersistentTransformationGraph.fromJungGraph(this.getGraphController().getTransformationGraph());
			this.getDataSourceIntegration().setTransformationGraph(persistentGraph);
			this.setGraphChanged(false);
		} else if (ae.getSource()==this.getJButtonRevertChanges()) {
			//TODO implement graph reset
		}
	}

	/* (non-Javadoc)
	 * @see java.beans.PropertyChangeListener#propertyChange(java.beans.PropertyChangeEvent)
	 */
	@Override
	public void propertyChange(PropertyChangeEvent pce) {
		if (pce.getPropertyName().equals(DataTransformationConfigurationPanel.EVENT_ID_TRANSFORMATION_CREATED)) {
			// --- Add the new transformation to the graph ----------
			AbstractDataTransformation transformation = (AbstractDataTransformation) pce.getNewValue();
			this.addNewDataTransformation(transformation);
			this.showGraphElementDetails(transformation.getOutputNode());
			this.setGraphChanged(true);
			
		} else if (pce.getPropertyName().equals(DataTransformationConfigurationPanel.EVENT_ID_TRANSFORMATION_MODIFIED)) {
			// --- Select the output node to show the result --------
			AbstractDataTransformation transformation = (AbstractDataTransformation) pce.getNewValue();
			this.getGraphController().transformationModified(transformation);
			this.showGraphElementDetails(transformation.getOutputNode());
			this.setGraphChanged(true);
			
		} else if (pce.getPropertyName().equals(DataTransformationConfigurationPanel.EVENT_ID_TRANSFORMATION_CANCELED)) {
			this.hideDetailsPanel();
		} else if (pce.getPropertyName().equals(TransformationGraphController.PROPERTY_CHANGE_GRAPH_LOADED)) {
			this.getTransformationPanel().updateTableNodesListModel();
		}
	}
	
	/* (non-Javadoc)
	 * @see edu.uci.ics.jung.graph.event.GraphEventListener#handleGraphEvent(edu.uci.ics.jung.graph.event.GraphEvent)
	 */
	@Override
	public void handleGraphEvent(GraphEvent<DataTableNode, DataTransformationEdge> arg0) {
		this.getVisualizationViewer().repaint();
		this.updateButtonsState();
	}
	
	/**
	 * Gets the drop consumer.
	 * @return the drop consumer
	 */
	private TypedDropConsumer<DefaultMutableTreeNode> getDropConsumer() {
		if (dropConsumer==null) {
			dropConsumer = new TypedDropConsumer<DefaultMutableTreeNode>() {
				
				/* (non-Javadoc)
				 * @see de.enflexit.common.swing.typedDragAndDrop.TypedDropConsumer#accepts(java.lang.Object, javax.swing.TransferHandler.TransferSupport)
				 */
				@Override
				public boolean accepts(DefaultMutableTreeNode data, TransferSupport support) {
					// --- Only accept data source DTNOs ----------------------
					if (data.getUserObject() instanceof AbstractDataSourceDTNO<?> dsDtno) {
						
						// --- Check if the DTNO actually contains a table ----
						Table table = dsDtno.getTable();
						if (table!=null) {
							// --- Check if there is already a node for this table
							return TransformationGraphEditorPanel.this.findCorrespondingTableNode(table)==null;
						}
					}
					return false;
				}
				
				/* (non-Javadoc)
				 * @see de.enflexit.common.swing.typedDragAndDrop.TypedDropConsumer#consume(java.lang.Object, javax.swing.TransferHandler.TransferSupport)
				 */
				@Override
				public void consume(DefaultMutableTreeNode data, TransferSupport support) {
					if (data.getUserObject() instanceof AbstractDataSourceDTNO<?> dsDtno) {
						// --- Determine target position ------------
						Point dropPoint = support.getDropLocation().getDropPoint();
						Point viewPoint = SwingUtilities.convertPoint(support.getComponent(), dropPoint, TransformationGraphEditorPanel.this.getVisualizationViewer());
						Point2D layoutPoint = TransformationGraphEditorPanel.this.getVisualizationViewer().getRenderContext().getMultiLayerTransformer().inverseTransform(Layer.LAYOUT, viewPoint);
						// --- Add node -----------------------------
						TransformationGraphEditorPanel.this.addDataSourceGraphNode(dsDtno, layoutPoint);
					}
				}
				
			};
		}
		return dropConsumer;
	}

}
