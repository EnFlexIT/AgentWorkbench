package de.enflexit.df.core.charts;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;

import de.enflexit.awb.core.ui.AwbMessageDialog;
import de.enflexit.charts.model.AbstractChart;
import de.enflexit.charts.model.DataSeries;
import de.enflexit.charts.model.DataSeriesWithReference;
import de.enflexit.charts.model.TimeSeriesChart;
import de.enflexit.common.StringHelper;
import de.enflexit.common.swing.OwnerDetection;
import de.enflexit.df.core.BundleHelper;
import de.enflexit.df.core.dataSources.integration.AbstractDataSourceDTNO;
import de.enflexit.df.core.expression.ExpressionAnalyzer;
import de.enflexit.df.core.extension.ColumnDescription;
import de.enflexit.df.core.model.AffectedDataObjects;
import de.enflexit.df.core.model.DataController;
import de.enflexit.df.core.ui.selection.JPanelColumnSelection;
import de.enflexit.df.core.ui.selection.JPanelColumnSelection.ColumnSelectionChangeEvent;
import de.enflexit.df.core.ui.selection.JPanelColumnSelection.ColumnSelectionChangeEvent.SelectionSourceType;
import de.enflexit.df.core.ui.selection.JPanelColumnSelection.ColumnSelectionChangeListener;
import de.enflexit.df.core.ui.selection.JPanelColumnSelection.SelectionMode;
import de.enflexit.df.core.ui.selection.JTextFieldNodeSelection;
import de.enflexit.common.swing.TimeFormatSelection;

/**
 * The Class JPanelChartConfigurationDataSeries.
 * 
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class JPanelChartConfigurationDataSeries extends JPanel implements ActionListener, DocumentListener {

	private static final long serialVersionUID = -9203558305257293840L;

	private DataController dataController;
	//private DefaultMutableTreeNode dataTreeNode;
	
	private AbstractChart chart;
	private DataSeriesWithReference dataSeries;
	private String referenceTable;
	private List<String> referenceXColumns;
	private List<String> referenceYColumns;
	
	private List<ColumnDescription> columnDescriptionList;
	
	private JPanelChartConfiguration jPanelChartConfiguration;
	private boolean isPauseDocumentListener;
	
	private JLabel jLabelHeaderDataSerieses;
	private JScrollPane jScrollPaneDataSeries;
	private DefaultListModel<DataSeries> dataSeriesListModel;
	private JList<DataSeries> jListDataSerieses;
	private boolean isPauseDataSeriesListListener;
	
	private JLabel jLabelDataSeriesLabel;
	private JTextField jTextFieldLabel;
	private JCheckBox jCheckBoxSecondaryYAxis;
	
	private JButton jButtonMoveUp;
	private JButton jButtonMoveDown;
	private JButton jButtonDelete;
	private JButton jButtonAddSeries;
	private JLabel jLabelTable;
	private JTextFieldNodeSelection jTextFieldNodeSelection;

	private JPanel jPanelColumnSelection;
	private JPanelColumnSelection jPanelColumnSelectionY;
	private JPanelColumnSelection jPanelColumnSelectionX;
	private boolean isPauseColumnSelectionChangeListener;
	private JToggleButton jToggleButtonSmartInsert;
	private TimeFormatSelection timeFormatSelection;
	private JLabel jLabelTimeFormat;
	
	
	/**
	 * Instantiates a new j panel chart configuration base.
	 * @param jPanelChartConfiguration the parent JPanelChartConfiguration
	 */
	public JPanelChartConfigurationDataSeries(JPanelChartConfiguration jPanelChartConfiguration) {
		this.jPanelChartConfiguration = jPanelChartConfiguration;
		this.initialize();
		this.setChart(null);
	}
	/**
	 * Initialize.
	 */
	private void initialize() {
		
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[]{0, 0, 0, 0, 0};
		gridBagLayout.rowHeights = new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
		gridBagLayout.columnWeights = new double[]{0.0, 1.0, 0.0, 0.0, Double.MIN_VALUE};
		gridBagLayout.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE};
		this.setLayout(gridBagLayout);
		
		GridBagConstraints gbc_jLabelHeaderDataSerieses = new GridBagConstraints();
		gbc_jLabelHeaderDataSerieses.insets = new Insets(5, 5, 0, 0);
		gbc_jLabelHeaderDataSerieses.gridwidth = 2;
		gbc_jLabelHeaderDataSerieses.anchor = GridBagConstraints.WEST;
		gbc_jLabelHeaderDataSerieses.gridx = 0;
		gbc_jLabelHeaderDataSerieses.gridy = 0;
		add(getJLabelHeaderDataSerieses(), gbc_jLabelHeaderDataSerieses);
		GridBagConstraints gbc_jScrollPaneDataSeries = new GridBagConstraints();
		gbc_jScrollPaneDataSeries.insets = new Insets(5, 5, 0, 0);
		gbc_jScrollPaneDataSeries.gridheight = 4;
		gbc_jScrollPaneDataSeries.gridwidth = 3;
		gbc_jScrollPaneDataSeries.fill = GridBagConstraints.BOTH;
		gbc_jScrollPaneDataSeries.gridx = 0;
		gbc_jScrollPaneDataSeries.gridy = 1;
		add(getJScrollPaneDataSeries(), gbc_jScrollPaneDataSeries);
		
		GridBagConstraints gbc_jButtonAddSeries = new GridBagConstraints();
		gbc_jButtonAddSeries.insets = new Insets(5, 5, 0, 5);
		gbc_jButtonAddSeries.gridx = 3;
		gbc_jButtonAddSeries.gridy = 1;
		add(getJButtonAddSeries(), gbc_jButtonAddSeries);
		GridBagConstraints gbc_jButtonMoveUp = new GridBagConstraints();
		gbc_jButtonMoveUp.insets = new Insets(15, 5, 0, 5);
		gbc_jButtonMoveUp.gridx = 3;
		gbc_jButtonMoveUp.gridy = 2;
		this.add(this.getJButtonMoveUp(), gbc_jButtonMoveUp);
		GridBagConstraints gbc_jButtonMoveDown = new GridBagConstraints();
		gbc_jButtonMoveDown.insets = new Insets(5, 5, 0, 5);
		gbc_jButtonMoveDown.gridx = 3;
		gbc_jButtonMoveDown.gridy = 3;
		this.add(this.getJButtonMoveDown(), gbc_jButtonMoveDown);
		GridBagConstraints gbc_jButtonDelete = new GridBagConstraints();
		gbc_jButtonDelete.insets = new Insets(15, 5, 0, 5);
		gbc_jButtonDelete.anchor = GridBagConstraints.SOUTH;
		gbc_jButtonDelete.gridx = 3;
		gbc_jButtonDelete.gridy = 4;
		this.add(this.getJButtonDelete(), gbc_jButtonDelete);
		
		GridBagConstraints gbc_jLabelDataSeriesLabel = new GridBagConstraints();
		gbc_jLabelDataSeriesLabel.insets = new Insets(5, 5, 0, 0);
		gbc_jLabelDataSeriesLabel.anchor = GridBagConstraints.WEST;
		gbc_jLabelDataSeriesLabel.gridx = 0;
		gbc_jLabelDataSeriesLabel.gridy = 5;
		add(getJLabelDataSeriesLabel(), gbc_jLabelDataSeriesLabel);
		GridBagConstraints gbc_jTextFieldLabel = new GridBagConstraints();
		gbc_jTextFieldLabel.insets = new Insets(5, 5, 0, 0);
		gbc_jTextFieldLabel.fill = GridBagConstraints.HORIZONTAL;
		gbc_jTextFieldLabel.gridx = 1;
		gbc_jTextFieldLabel.gridy = 5;
		add(getJTextFieldLabel(), gbc_jTextFieldLabel);
		
		GridBagConstraints gbc_jCheckBoxSecondaryYAxis = new GridBagConstraints();
		gbc_jCheckBoxSecondaryYAxis.insets = new Insets(5, 5, 0, 0);
		gbc_jCheckBoxSecondaryYAxis.anchor = GridBagConstraints.WEST;
		gbc_jCheckBoxSecondaryYAxis.gridx = 2;
		gbc_jCheckBoxSecondaryYAxis.gridy = 5;
		add(getJCheckBoxSecondaryYAxis(), gbc_jCheckBoxSecondaryYAxis);
		GridBagConstraints gbc_jLabelTable = new GridBagConstraints();
		gbc_jLabelTable.anchor = GridBagConstraints.WEST;
		gbc_jLabelTable.insets = new Insets(5, 5, 0, 0);
		gbc_jLabelTable.gridx = 0;
		gbc_jLabelTable.gridy = 6;
		add(getJLabelTable(), gbc_jLabelTable);
		GridBagConstraints gbc_textFieldNodeSelection = new GridBagConstraints();
		gbc_textFieldNodeSelection.gridwidth = 2;
		gbc_textFieldNodeSelection.insets = new Insets(5, 5, 0, 0);
		gbc_textFieldNodeSelection.fill = GridBagConstraints.HORIZONTAL;
		gbc_textFieldNodeSelection.gridx = 1;
		gbc_textFieldNodeSelection.gridy = 6;
		add(getJTextFieldNodeSelection(), gbc_textFieldNodeSelection);
		GridBagConstraints gbc_jButtonSmartInsert = new GridBagConstraints();
		gbc_jButtonSmartInsert.insets = new Insets(5, 5, 0, 5);
		gbc_jButtonSmartInsert.gridx = 3;
		gbc_jButtonSmartInsert.gridy = 6;
		add(getJToggleButtonSmartInsert(), gbc_jButtonSmartInsert);
		GridBagConstraints gbc_jPanelColumnSelection = new GridBagConstraints();
		gbc_jPanelColumnSelection.insets = new Insets(5, 5, 5, 5);
		gbc_jPanelColumnSelection.gridwidth = 4;
		gbc_jPanelColumnSelection.fill = GridBagConstraints.BOTH;
		gbc_jPanelColumnSelection.gridx = 0;
		gbc_jPanelColumnSelection.gridy = 7;
		add(getJPanelColumnSelection(), gbc_jPanelColumnSelection);
		GridBagConstraints gbc_jLabelTimeFormat = new GridBagConstraints();
		gbc_jLabelTimeFormat.anchor = GridBagConstraints.NORTH;
		gbc_jLabelTimeFormat.insets = new Insets(5, 5, 0, 0);
		gbc_jLabelTimeFormat.gridx = 0;
		gbc_jLabelTimeFormat.gridy = 8;
		add(getJLabelTimeFormat(), gbc_jLabelTimeFormat);
		GridBagConstraints gbc_timeFormatSelection = new GridBagConstraints();
		gbc_timeFormatSelection.insets = new Insets(5, 5, 5, 0);
		gbc_timeFormatSelection.gridwidth = 3;
		gbc_timeFormatSelection.fill = GridBagConstraints.BOTH;
		gbc_timeFormatSelection.gridx = 1;
		gbc_timeFormatSelection.gridy = 8;
		add(getTimeFormatSelection(), gbc_timeFormatSelection);
	}
	
	private JLabel getJLabelHeaderDataSerieses() {
		if (jLabelHeaderDataSerieses == null) {
			jLabelHeaderDataSerieses = new JLabel("Data Series's");
			jLabelHeaderDataSerieses.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelHeaderDataSerieses;
	}
	private JScrollPane getJScrollPaneDataSeries() {
		if (jScrollPaneDataSeries == null) {
			jScrollPaneDataSeries = new JScrollPane();
			jScrollPaneDataSeries.setPreferredSize(new Dimension(100, 130));
			jScrollPaneDataSeries.setViewportView(this.getJListDataSerieses());
		}
		return jScrollPaneDataSeries;
	}
	
	private DefaultListModel<DataSeries> getDataSeriesListModel() {
		if (dataSeriesListModel==null) {
			dataSeriesListModel = new DefaultListModel<>();
		}
		return dataSeriesListModel;
	}
	/**
	 * Fill data series data model.
	 * @param dsList the list of DataSeries
	 */
	private void fillDataSeriesDataModel(List<DataSeries> dsList) {
		this.isPauseDataSeriesListListener = true;
		this.getDataSeriesListModel().clear();
		if (dsList==null) return;
		for (DataSeries ds : dsList) {
			this.getDataSeriesListModel().addElement(ds);
		}
		this.isPauseDataSeriesListListener = false;
	}
	
	private JList<DataSeries> getJListDataSerieses() {
		if (jListDataSerieses == null) {
			jListDataSerieses = new JList<>(this.getDataSeriesListModel());
			jListDataSerieses.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
			jListDataSerieses.setFont(new Font("Dialog", Font.PLAIN, 12));
			jListDataSerieses.setCellRenderer(new DefaultListCellRenderer() {
				@Override
				public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
					JLabel label = (JLabel)super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
					DataSeries dataSeries = (DataSeries) value;
					label.setText(dataSeries.getLabel() + (dataSeries.getSecondaryYAxis()==false ? "" : "(2nd)"));
					return label;
				}
			});
			jListDataSerieses.addListSelectionListener(new ListSelectionListener() {
				@Override
				public void valueChanged(ListSelectionEvent lse) {
					if (lse.getValueIsAdjusting()==true || isPauseDataSeriesListListener==true) return;
					JPanelChartConfigurationDataSeries.this.setDataSeries(JPanelChartConfigurationDataSeries.this.getJListDataSerieses().getSelectedValue());
				}
			});
		}
		return jListDataSerieses;
	}
	
	private JLabel getJLabelDataSeriesLabel() {
		if (jLabelDataSeriesLabel == null) {
			jLabelDataSeriesLabel = new JLabel("Label:");
			jLabelDataSeriesLabel.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelDataSeriesLabel;
	}
	private JTextField getJTextFieldLabel() {
		if (jTextFieldLabel == null) {
			jTextFieldLabel = new JTextField();
			jTextFieldLabel.setFont(new Font("Dialog", Font.PLAIN, 12));
			jTextFieldLabel.getDocument().addDocumentListener(this);
		}
		return jTextFieldLabel;
	}
	private JCheckBox getJCheckBoxSecondaryYAxis() {
		if (jCheckBoxSecondaryYAxis == null) {
			jCheckBoxSecondaryYAxis = new JCheckBox("2.  y-Axis");
			jCheckBoxSecondaryYAxis.setFont(new Font("Dialog", Font.BOLD, 12));
			jCheckBoxSecondaryYAxis.addActionListener(this);
		}
		return jCheckBoxSecondaryYAxis;
	}
	
	private JButton getJButtonAddSeries() {
		if (jButtonAddSeries == null) {
			jButtonAddSeries = new JButton();
			jButtonAddSeries.setIcon(BundleHelper.getImageIcon("ListPlus.png"));
			jButtonAddSeries.setPreferredSize(new Dimension(26, 26));
			jButtonAddSeries.setToolTipText("Add Data Series");
			jButtonAddSeries.addActionListener(this);
		}
		return jButtonAddSeries;
	}
	private JButton getJButtonMoveUp() {
		if (jButtonMoveUp == null) {
			jButtonMoveUp = new JButton();
			jButtonMoveUp.setIcon(BundleHelper.getImageIcon("ArrowUp.png"));
			jButtonMoveUp.setPreferredSize(new Dimension(26, 26));
			jButtonMoveUp.setToolTipText("Move Up");
			jButtonMoveUp.addActionListener(this);
		}
		return jButtonMoveUp;
	}
	private JButton getJButtonMoveDown() {
		if (jButtonMoveDown == null) {
			jButtonMoveDown = new JButton();
			jButtonMoveDown.setIcon(BundleHelper.getImageIcon("ArrowDown.png"));
			jButtonMoveDown.setPreferredSize(new Dimension(26, 26));
			jButtonMoveDown.setToolTipText("Move Down");
			jButtonMoveDown.addActionListener(this);
		}
		return jButtonMoveDown;
	}
	private JButton getJButtonDelete() {
		if (jButtonDelete == null) {
			jButtonDelete = new JButton();
			jButtonDelete.setIcon(BundleHelper.getImageIcon("Delete.png"));
			jButtonDelete.setPreferredSize(new Dimension(26, 26));
			jButtonDelete.setToolTipText("Delete Chart");
			jButtonDelete.addActionListener(this);
		}
		return jButtonDelete;
	}
	
	private JLabel getJLabelTable() {
		if (jLabelTable == null) {
			jLabelTable = new JLabel("Table:");
			jLabelTable.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelTable;
	}
	private JTextFieldNodeSelection getJTextFieldNodeSelection() {
		if (jTextFieldNodeSelection == null) {
			jTextFieldNodeSelection = new JTextFieldNodeSelection(this.dataController, false);
			jTextFieldNodeSelection.setFont(new Font("Dialog", Font.PLAIN, 12));
			jTextFieldNodeSelection.addActionListener(this);
		}
		return jTextFieldNodeSelection;
	}
	
	private JToggleButton getJToggleButtonSmartInsert() {
		if (jToggleButtonSmartInsert == null) {
			jToggleButtonSmartInsert = new JToggleButton();
			jToggleButtonSmartInsert.setToolTipText("Smart Selection");
			jToggleButtonSmartInsert.setIcon(BundleHelper.getThemedIcon("MB_Wizard_black.png", "MB_Wizard_grey.png"));
			jToggleButtonSmartInsert.setPreferredSize(new Dimension(26, 26));
			jToggleButtonSmartInsert.addActionListener(this);
		}
		return jToggleButtonSmartInsert;
	}
	
	/**
	 * Checks if is smart insert.
	 * @return true, if is smart insert
	 */
	private boolean isSmartInsertActivated() {
		return this.getJToggleButtonSmartInsert().isSelected();
	}
	/**
	 * Sets the smart insert activated.
	 * @param isSmartInstert the new smart insert activated
	 */
	private void setSmartInsertActivated(boolean isSmartInstert) {
		
		if (isSmartInstert==true) {
			this.getJPanelColumnSelectionY().setHeader("y-Axis [Smart Selection]:");
			this.getJPanelColumnSelectionY().setSelectionMode(SelectionMode.MultipleSelection);
			this.getJTextFieldLabel().setEditable(false);
		} else {
			this.getJPanelColumnSelectionY().setHeader("y-Axis:");
			this.getJPanelColumnSelectionY().setSelectionMode(SelectionMode.SingleSelection);
			this.getJTextFieldLabel().setEditable(true);
		}
		this.setDataSeries(this.dataSeries);
	}
	
	private JPanel getJPanelColumnSelection() {
		if (jPanelColumnSelection == null) {
			jPanelColumnSelection = new JPanel();
			GridBagLayout gbl_jPanelColumnSelection = new GridBagLayout();
			gbl_jPanelColumnSelection.columnWidths = new int[]{0, 0, 0};
			gbl_jPanelColumnSelection.rowHeights = new int[]{0, 0};
			gbl_jPanelColumnSelection.columnWeights = new double[]{1.0, 1.0, Double.MIN_VALUE};
			gbl_jPanelColumnSelection.rowWeights = new double[]{1.0, Double.MIN_VALUE};
			jPanelColumnSelection.setLayout(gbl_jPanelColumnSelection);
			GridBagConstraints gbc_jPanelColumnSelectionX = new GridBagConstraints();
			gbc_jPanelColumnSelectionX.fill = GridBagConstraints.BOTH;
			gbc_jPanelColumnSelectionX.gridx = 0;
			gbc_jPanelColumnSelectionX.gridy = 0;
			gbc_jPanelColumnSelectionX.weightx = 0.5;
			jPanelColumnSelection.add(getJPanelColumnSelectionX(), gbc_jPanelColumnSelectionX);
			GridBagConstraints gbc_jPanelColumnSelectionY = new GridBagConstraints();
			gbc_jPanelColumnSelectionY.insets = new Insets(0, 5, 0, 0);
			gbc_jPanelColumnSelectionY.fill = GridBagConstraints.BOTH;
			gbc_jPanelColumnSelectionY.gridx = 1;
			gbc_jPanelColumnSelectionY.gridy = 0;
			gbc_jPanelColumnSelectionY.weightx = 0.5;
			jPanelColumnSelection.add(getJPanelColumnSelectionY(), gbc_jPanelColumnSelectionY);
		}
		return jPanelColumnSelection;
	}
	private JPanelColumnSelection getJPanelColumnSelectionX() {
		if (jPanelColumnSelectionX == null) {
			jPanelColumnSelectionX = new JPanelColumnSelection("x-Axis", SelectionMode.SingleSelection);
			jPanelColumnSelectionX.setPreferredSize(new Dimension(100, 150));
			jPanelColumnSelectionX.addColumnSelectionChangeListener(new ColumnSelectionChangeListener() {
				@Override
				public void onColumnSelectionChange(ColumnSelectionChangeEvent sce) {
					if (isPauseColumnSelectionChangeListener==true) return;
					JPanelChartConfigurationDataSeries.this.updateDataSeriesReference();
				}
			});
		}
		return jPanelColumnSelectionX;
	}
	private JPanelColumnSelection getJPanelColumnSelectionY() {
		if (jPanelColumnSelectionY == null) {
			jPanelColumnSelectionY = new JPanelColumnSelection("y-Axis", this.isSmartInsertActivated()==false ? SelectionMode.SingleSelection : SelectionMode.MultipleSelection);
			jPanelColumnSelectionY.setPreferredSize(new Dimension(100, 150));
			jPanelColumnSelectionY.addColumnSelectionChangeListener(new ColumnSelectionChangeListener() {
				@Override
				public void onColumnSelectionChange(ColumnSelectionChangeEvent sce) {
					if (isPauseColumnSelectionChangeListener==true) return;
					
					if (isSmartInsertActivated()==true && sce.getSelectionSourceType()==SelectionSourceType.CheckBoxList && sce.isSelected()==false) {
						// --- Remove data series with that name ----
						ColumnDescription cd = sce.getColumnDescription();
						if (cd!=null) {
							// --- Derive series name from column --- 
							JPanelChartConfigurationDataSeries.this.removeColumnDescriptionSelectionFromY(cd);
						} else {
							// --- if no 'cd', we have a bulk event -
							if (columnDescriptionList!=null) {
								columnDescriptionList.forEach(cdFromList -> JPanelChartConfigurationDataSeries.this.removeColumnDescriptionSelectionFromY(cdFromList));
							}
						}
					}
					JPanelChartConfigurationDataSeries.this.updateDataSeriesReference();
				}
			});
		}
		return jPanelColumnSelectionY;
	}
	/**
	 * Removes the column description selection from Y.
	 * @param cd the ColumnDescription to remove
	 */
	private void removeColumnDescriptionSelectionFromY(ColumnDescription cd) {
		
		String seriesName = getSeriesNameFromColumnName(cd.getColumnName());
		DataSeries ds2Remove = getDataSeriesBySeriesLabel(seriesName);
		if (ds2Remove!=null) {
			this.isPauseDataSeriesListListener = true;
			this.chart.getDataSeries().remove(ds2Remove);
			this.getDataSeriesListModel().removeElement(ds2Remove);
			this.jPanelChartConfiguration.informAboutChartEdit(DataController.DC_CHART_DATA_SERIES_REMOVED, AffectedDataObjects.create(this.chart, ds2Remove), null);
			this.isPauseDataSeriesListListener = false;
		}
	}
	
	private JLabel getJLabelTimeFormat() {
		if (jLabelTimeFormat == null) {
			jLabelTimeFormat = new JLabel("<html>Time <br>Format:</html>");
			jLabelTimeFormat.setFont(new Font("Dialog", Font.BOLD, 12));
		}
		return jLabelTimeFormat;
	}
	private TimeFormatSelection getTimeFormatSelection() {
		if (timeFormatSelection == null) {
			timeFormatSelection = new TimeFormatSelection(false, 5, new Font("Dialog", Font.PLAIN, 12));
			timeFormatSelection.getJButtonTimeFormatDefault().setIcon(BundleHelper.getThemedIcon("revert_black.png", "revert_grey.png"));
			timeFormatSelection.getJButtonTimeFormatDefault().setPreferredSize(new Dimension(26, 26));
			timeFormatSelection.addActionListener(this);
		}
		return timeFormatSelection;
	}
	
	/**
	 * Sets the current tree node selection.
	 *
	 * @param dataController the data controller
	 * @param dataTreeNode the data tree node
	 */
	public void setTreeNodeSelection(DataController dataController, DefaultMutableTreeNode dataTreeNode) {
		this.dataController = dataController;
		//this.dataTreeNode = dataTreeNode; // --- Not used here ---
		this.getJTextFieldNodeSelection().setDataController(this.dataController);
	}
	
	/**
	 * Sets the chart to the UI.
	 * @param chart the new chart
	 */
	public void setChart(AbstractChart chart) {
		
		this.chart = chart;
		if (this.chart==null) {
			this.fillDataSeriesDataModel(null);
			this.setDataSeries(null);
			this.getJLabelTimeFormat().setVisible(false);
			this.getTimeFormatSelection().setVisible(false);
			
		} else {
			List<DataSeries> dsList = this.chart.getDataSeries();
			this.fillDataSeriesDataModel(dsList);
			
			boolean isTimeSeriesChart = false;
			if (this.chart instanceof TimeSeriesChart ts) {
				isTimeSeriesChart = true;
				if (ts.getTimeFormat()==null || ts.getTimeFormat().isBlank()==true) {
					ts.setTimeFormat(this.getTimeFormatSelection().getDefaultTimeFormat());
				}
				this.getTimeFormatSelection().setTimeFormat(ts.getTimeFormat());
			}
			this.getJLabelTimeFormat().setVisible(isTimeSeriesChart);
			this.getTimeFormatSelection().setVisible(isTimeSeriesChart);
			
			if (dsList.size()>0) {
				this.isPauseDataSeriesListListener=true;
				this.getJListDataSerieses().setSelectedValue(dsList.get(0), true);
				this.isPauseDataSeriesListListener=false;
				this.setDataSeries(dsList.get(0));
			} else {
				this.setDataSeries(null);
			}
			
		}
	}
	/**
	 * Sets the current DataSeries.
	 * @param dataSeries the new data series
	 */
	private void setDataSeries(DataSeries dataSeries) {
		
		this.dataSeries = (DataSeriesWithReference) dataSeries;
		
		this.isPauseDocumentListener = true;
		this.referenceXColumns = new ArrayList<>();
		this.referenceYColumns = new ArrayList<>();
		
		if (this.dataSeries==null) {
			// --- No data series selected ------------------------------------
			this.getJTextFieldLabel().setText("");
			this.getJCheckBoxSecondaryYAxis().setSelected(false);
			this.getJTextFieldNodeSelection().setSelectedTreeNode(null);
			this.getJPanelColumnSelectionX().setColumnDescriptionList(null);
			this.getJPanelColumnSelectionY().setColumnDescriptionList(null);
			
		} else {
			// --- Set Data series information to UI --------------------------
			this.getJTextFieldLabel().setText(this.dataSeries.getLabel());
			this.getJCheckBoxSecondaryYAxis().setSelected(this.dataSeries.getSecondaryYAxis());
			
			if (this.dataSeries instanceof DataSeriesWithReference dsWRef) {
				// --- For DataSeriesWithReference ----------------------------
				String jointReference = dsWRef.getReference();
				if (jointReference!=null && jointReference.isBlank()==false) {
					// --------------------------------------------------------
					// --- Extract the relevant parts of the reference -------- 
					// --------------------------------------------------------
					ExpressionAnalyzer dsRef = new ExpressionAnalyzer(jointReference);
					
					this.referenceTable = dsRef.getTableReference();
					List<String> columnList = dsRef.getColumnReferences();
					if (columnList.size()>0) {
						this.referenceXColumns.add(columnList.get(0));
						
						this.referenceYColumns.addAll(columnList);
						this.referenceYColumns.remove(0);
					}
					
					// --------------------------------------------------------
					// --- Smart-Insert activated ? ---------------------------
					// --------------------------------------------------------
					if (this.isSmartInsertActivated()==true) {
						// --- Check all data series defined ------------------
						for (DataSeries dsCheck : this.chart.getDataSeries()) {
							if (dsCheck instanceof DataSeriesWithReference dsWRefCheck) {
								if (dsWRefCheck.getReference().startsWith(this.referenceTable)) {
									// --- Found reference to same table ------
									ExpressionAnalyzer dsRefCheck = new ExpressionAnalyzer(dsWRefCheck.getReference());
									if (dsRefCheck.getColumnReferences().size()>=2) {
										// --- Get 2. column ------------------
										String yColumn = dsRefCheck.getColumnReferences().get(1);
										if (yColumn!=null && yColumn.isBlank()==false && this.referenceYColumns.contains(yColumn)==false) {
											// --- Add to selected columns ----
											this.referenceYColumns.add(yColumn);
										}
									}
								}
							}
						}
					}
					
					// --------------------------------------------------------
					// --- Get the node of 'referenceTable' -------------------
					// --------------------------------------------------------
					DefaultMutableTreeNode treeNodeToSelect = this.dataController.getDataTreeModel().getTreeNodeOfExpression(this.referenceTable);
					this.getJTextFieldNodeSelection().setSelectedTreeNode(treeNodeToSelect);
					this.fillColumnDescriptionSelectionLists(treeNodeToSelect);
					
				} else {
					this.getJTextFieldNodeSelection().setSelectedTreeNode(null);
					this.fillColumnDescriptionSelectionLists(null);
					
				}
			}
		}
		this.isPauseDocumentListener = false;
	}
	
	/**
	 * Returns the column description list filtered.
	 *
	 * @param srcList the source list
	 * @param columnNameFilter the column name filter
	 * @param dataTypeFilter the data type filter
	 * @return the column description list filtered
	 */
	private List<ColumnDescription> getColumnDescriptionListFiltered(List<ColumnDescription> srcList, String[] columnNameFilter, String[] dataTypeFilter) {
		return this.getColumnDescriptionListFiltered(srcList, columnNameFilter, dataTypeFilter, true);
	}
	/**
	 * Returns the column description list filtered.
	 *
	 * @param srcList the source list
	 * @param columnNameFilter the column name filter
	 * @param dataTypeFilter the data type filter
	 * @param isExcludeFilteredElement the is exclude filtered element
	 * @return the column description list filtered
	 */
	private List<ColumnDescription> getColumnDescriptionListFiltered(List<ColumnDescription> srcList, String[] columnNameFilter, String[] dataTypeFilter, boolean isExcludeFilteredElement) {
		
		if (srcList==null || srcList.size()==0) return new ArrayList<>();
		
		HashSet<String> columnNameFilterHash = columnNameFilter!=null ? new HashSet<>(Arrays.asList(columnNameFilter)) : null;
		HashSet<String> dataTypeFilterHash = dataTypeFilter!=null ? new HashSet<>(Arrays.asList(dataTypeFilter)) : null;
		
		List<ColumnDescription> destList = new ArrayList<>();
		for (ColumnDescription cd : srcList) {
			
			// --- Check if the current ColumnDescription is in the filter scope --------
			boolean isInFilterScope = false;
			if (columnNameFilterHash!=null && columnNameFilterHash.contains(cd.getColumnName())==true) {
				isInFilterScope = true;
			}
			if (dataTypeFilterHash!=null && dataTypeFilterHash.contains(cd.getColumnType())==true) {
				isInFilterScope = true;
			}
			
			// --- positive or negative filtering ? -------------------------------------
			if (isExcludeFilteredElement==true) {
				if (isInFilterScope==false) {
					destList.add(cd);
				}
				
			} else {
				if (isInFilterScope==true) {
					destList.add(cd);
				}
			}
		}
		return destList;
	}
	
	/**
	 * Updates the data series reference.
	 */
	private void updateDataSeriesReference() {
		
		this.referenceXColumns = this.getJPanelColumnSelectionX().getSelectedColumns();
		this.referenceYColumns = this.getJPanelColumnSelectionY().getSelectedColumns();
		
		if (this.isSmartInsertActivated()==true) {
			// --- The Smart-Insert action --------------------------
			this.isPauseDataSeriesListListener=true;

			String xColumn = referenceXColumns!=null && referenceXColumns.size()>0 ? referenceXColumns.get(0) : "";
			for (String yColumn : this.referenceYColumns) {
				// --- Get the data series reference ----------------
				String seriesColumnString = xColumn + "," + yColumn;
				String seriesReference = this.referenceTable + ".COL(" + seriesColumnString + ")";
				
				// --- Get the default name of the series -----------
				boolean newDataSeries = false;
				String seriesLabel = this.getSeriesNameFromColumnName(yColumn);
				DataSeriesWithReference dsWork = this.getDataSeriesBySeriesLabel(seriesLabel);
				if (dsWork==null) {
					DataSeriesWithReference dsNew = new DataSeriesWithReference();
					dsNew.setLabel(seriesLabel);
					this.chart.addDataSeriesItem(dsNew);
					this.getDataSeriesListModel().addElement(dsNew);
					newDataSeries = true;
					dsWork = dsNew;
				}
				if (dsWork.getReference()!=null && dsWork.getReference().equals(seriesReference)==true) continue;
				dsWork.setReference(seriesReference);
				if (newDataSeries==true) {
					this.jPanelChartConfiguration.informAboutChartEdit(DataController.DC_CHART_DATA_SERIES_ADDED, null, AffectedDataObjects.create(this.chart, dsWork));
				} else {
					this.jPanelChartConfiguration.informAboutChartEdit(DataController.DC_CHART_DATA_SERIES_EDITED, null, AffectedDataObjects.create(this.chart, dsWork));
				}
			}
			this.isPauseDataSeriesListListener=false;
			
		} else {
			// --- The none smart-Insert action ---------------------
			if (this.dataSeries!=null) {
				String xColumn = referenceXColumns!=null && referenceXColumns.size()>0 ? referenceXColumns.get(0) : "";
				String yColumn = referenceYColumns!=null && referenceYColumns.size()>0 ? referenceYColumns.get(0) : "";
				String seriesReference = this.referenceTable + ".COL(" + xColumn + "," + yColumn + ")";
				this.dataSeries.setReference(seriesReference); 
				this.jPanelChartConfiguration.informAboutChartEdit(DataController.DC_CHART_DATA_SERIES_EDITED, null, AffectedDataObjects.create(this.chart, this.dataSeries));
			}
			
		}

	}
	
	/**
	 * Returns the series name from column name.
	 *
	 * @param columnName the column name
	 * @return the series name from column name
	 */
	private String getSeriesNameFromColumnName(String columnName) {

		if (this.columnDescriptionList==null || this.columnDescriptionList.size()==0) return columnName;
		
		for (ColumnDescription cd : this.columnDescriptionList) {
			if (cd.getColumnName().equalsIgnoreCase(columnName)==true || cd.getDescriptionForColumnSelection().equalsIgnoreCase(columnName)) {
				String seriesName = cd.getDescriptionForColumnSelection();
				int idx_braketOpen  = seriesName.indexOf("(");
				int idx_braketClose = seriesName.indexOf(")");
				if (idx_braketOpen!=-1 && idx_braketClose!=-1 && idx_braketOpen<idx_braketClose) {
					String deleteTerm = seriesName.substring(idx_braketOpen, idx_braketClose+1);
					seriesName = seriesName.replace(deleteTerm, "");
					seriesName = seriesName.replace("  ", "");
					seriesName = seriesName.trim();
				}
				return seriesName;
			}
		}
		return columnName;
	}
	/**
	 * Returns the DataSeries instance from series name or label.
	 *
	 * @param seriesName the series name
	 * @return the data series from series name
	 */
	private DataSeriesWithReference getDataSeriesBySeriesLabel(String seriesName) {
		
		for (DataSeries ds : this.chart.getDataSeries()) {
			if (ds.getLabel().equals(seriesName)==true) {
				return (DataSeriesWithReference) ds;
			}
		}
		return null;
	}
	
	
	/* (non-Javadoc)
	 * @see java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
	 */
	@Override
	public void actionPerformed(ActionEvent ae) {
		
		if (this.chart==null) return;
		
		if (ae.getSource()==this.getJButtonAddSeries()) {
			// --- Add new DataSeries -------------------------------
			DataSeriesWithReference dsNew = new DataSeriesWithReference();
			dsNew.setLabel("New Series " + (this.chart.getDataSeries().size() + 1));
			if (this.referenceTable!=null) {
				dsNew.setReference(this.referenceTable);	
			}
			this.chart.addDataSeriesItem(dsNew);
			this.getDataSeriesListModel().addElement(dsNew);
			this.getJListDataSerieses().setSelectedValue(dsNew, true);
			this.setDataSeries(dsNew);
			this.jPanelChartConfiguration.informAboutChartEdit(DataController.DC_CHART_DATA_SERIES_ADDED, null, AffectedDataObjects.create(this.chart, dsNew));
			
		} else if (ae.getSource()==this.getJButtonMoveUp()) {
			
			
		} else if (ae.getSource()==this.getJButtonMoveDown()) {
			
			
		} else if (ae.getSource()==this.getJButtonDelete()) {
			// --- Delete selected dDataSeries ----------------------
			DataSeries dsDelete = this.getJListDataSerieses().getSelectedValue();
			if (dsDelete==null) return;
			
			Window owner = OwnerDetection.getOwnerWindowForComponent(this); 
			String question = "Are you sure that you want to delete data series '" + dsDelete.getLabel() + "'?";
			int answer = AwbMessageDialog.showConfirmDialog(owner, question, "Delete Chart?", AwbMessageDialog.YES_NO_OPTION, AwbMessageDialog.QUESTION_MESSAGE);
			if (answer==AwbMessageDialog.YES_OPTION) {
				this.getDataSeriesListModel().removeElement(dsDelete);
				this.chart.getDataSeries().remove(dsDelete);
				this.setDataSeries(null);
				this.jPanelChartConfiguration.informAboutChartEdit(DataController.DC_CHART_DATA_SERIES_REMOVED, AffectedDataObjects.create(this.chart, dsDelete), null);
			}
		
		} else if (ae.getSource()==this.getJToggleButtonSmartInsert()) {
			// --- Activate / Deactivate 'Smart Insert' -------------
			this.setSmartInsertActivated(this.getJToggleButtonSmartInsert().isSelected());
			
		} else if (ae.getSource()==this.getJCheckBoxSecondaryYAxis()) {
			if (this.dataSeries!=null) {
				this.dataSeries.setSecondaryYAxis(this.getJCheckBoxSecondaryYAxis().isSelected());
			}
			
		} else if (ae.getSource()==this.getJTextFieldNodeSelection()) {
			// --- Table was chosen - update column list ------------
			DefaultMutableTreeNode treeNodeSelected = this.getJTextFieldNodeSelection().getSelectedTreeNode();

			String newReferenceTable = this.dataController.getDataTreeModel().getExpressionPathByUUID(treeNodeSelected);
			boolean isChangedColumnStructure = (StringHelper.isEqualString(newReferenceTable, this.referenceTable)==false);
			this.referenceTable = newReferenceTable;
			if (isChangedColumnStructure==true) {
				this.referenceXColumns = new ArrayList<String>();
				this.referenceYColumns = new ArrayList<String>();
			}
			this.fillColumnDescriptionSelectionLists(treeNodeSelected);
		
		} else if (ae.getSource()==this.getTimeFormatSelection()) {
			// --- Time format was changed --------------------------
			if (this.chart instanceof TimeSeriesChart ts) {
				ts.setTimeFormat(this.getTimeFormatSelection().getTimeFormat());
				this.jPanelChartConfiguration.informAboutChartEdit(DataController.DC_CHART_EDITED_TITLE_OR_LABEL, null, AffectedDataObjects.create(this.chart));
			}
			
		}
	}
	
	
	/**
	 * Sets the column description lists.
	 * @param treeNode the current tree node 
	 */
	private void fillColumnDescriptionSelectionLists(DefaultMutableTreeNode treeNode) {
		
		// --- Fill the list of columns -----------------------------
		if (treeNode!=null && treeNode.getUserObject() instanceof AbstractDataSourceDTNO<?> dsDTNO) {
			// --- Get the current column description list ----------
			this.columnDescriptionList = dsDTNO.getColumnDescriptionList();
			
			List<ColumnDescription> xColumns = this.columnDescriptionList;
			List<ColumnDescription> yColumns = this.columnDescriptionList;
			
			if (this.chart instanceof TimeSeriesChart) {
				String[] dateOrTimeDataTypes = {"Date", "Time", "DateTime", "Instant"};
				xColumns = this.getColumnDescriptionListFiltered(this.columnDescriptionList, null, dateOrTimeDataTypes, false);
				yColumns = this.getColumnDescriptionListFiltered(this.columnDescriptionList, null, dateOrTimeDataTypes);
				if (xColumns.size()==1) {
					this.referenceXColumns.clear();
					this.referenceXColumns.add(xColumns.get(0).getColumnName());
				}
			}
			
			this.getJPanelColumnSelectionX().setColumnDescriptionList(xColumns);
			this.getJPanelColumnSelectionY().setColumnDescriptionList(yColumns);
			// --- Set the selected columns -------------------------
			this.isPauseColumnSelectionChangeListener = true;
			this.getJPanelColumnSelectionX().setSelectedColumns(this.referenceXColumns);
			this.getJPanelColumnSelectionY().setSelectedColumns(this.referenceYColumns);
			this.isPauseColumnSelectionChangeListener = false;
			
		} else {
			this.getJPanelColumnSelectionX().setColumnDescriptionList(null);
			this.getJPanelColumnSelectionY().setColumnDescriptionList(null);
		}
		
	}
	
	
	
	
	/* (non-Javadoc)
	 * @see javax.swing.event.DocumentListener#insertUpdate(javax.swing.event.DocumentEvent)
	 */
	@Override
	public void insertUpdate(DocumentEvent de) {
		this.onDocumentEvent(de);		
	}
	/* (non-Javadoc)
	 * @see javax.swing.event.DocumentListener#removeUpdate(javax.swing.event.DocumentEvent)
	 */
	@Override
	public void removeUpdate(DocumentEvent de) {
		this.onDocumentEvent(de);		
	}
	/* (non-Javadoc)
	 * @see javax.swing.event.DocumentListener#changedUpdate(javax.swing.event.DocumentEvent)
	 */
	@Override
	public void changedUpdate(DocumentEvent de) {
		this.onDocumentEvent(de);
	}
	/**
	 * On document event.
	 * @param de the DocumentEvent
	 */
	private void onDocumentEvent(DocumentEvent de) {
		
		if (this.isPauseDocumentListener==true) return;
		
		if (de.getDocument()==this.getJTextFieldLabel().getDocument()) {
			this.dataSeries.setLabel(this.getJTextFieldLabel().getText().trim());
			this.getJListDataSerieses().repaint();
			this.jPanelChartConfiguration.informAboutChartEdit(DataController.DC_CHART_DATA_SERIES_EDITED, null, AffectedDataObjects.create(this.chart, this.dataSeries));
			
		}
		
	}
	
}
