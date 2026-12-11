package de.enflexit.df.core.charts;

import java.awt.BasicStroke;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.plot.pie.PiePlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.swing.ChartPanel;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.general.PieDataset;
import org.jfree.data.time.Day;
import org.jfree.data.time.Millisecond;
import org.jfree.data.time.Month;
import org.jfree.data.time.RegularTimePeriod;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import de.enflexit.charts.model.AbstractChart;
import de.enflexit.charts.model.BarChart;
import de.enflexit.charts.model.DataSeries;
import de.enflexit.charts.model.DataSeriesWithReference;
import de.enflexit.charts.model.LineChart;
import de.enflexit.charts.model.PieChart;
import de.enflexit.charts.model.ScatterPlot;
import de.enflexit.charts.model.TimeSeriesChart;
import de.enflexit.common.swing.AwbThemeColor;
import de.enflexit.df.core.expression.ExpressionAnalyzer;
import de.enflexit.df.core.extension.DetailViewPanelService.DetailViewTabComponent;
import de.enflexit.df.core.model.DataController;
import de.enflexit.df.core.workbook.DataWorkbook;
import tech.tablesaw.api.DateColumn;
import tech.tablesaw.api.DateTimeColumn;
import tech.tablesaw.api.InstantColumn;
import tech.tablesaw.api.NumericColumn;
import tech.tablesaw.api.Table;
import tech.tablesaw.columns.Column;

/**
 * The Class ChartProcessor.
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class ChartProcessor {

	private boolean fillWithTestData = false;

	private HashMap<DataController, HashMap<DataWorkbook, List<ChartDefinition>>> dataControllerToWorkbookToChartDefinitionHashMap;

	
	/**
	 * Returns the data controller to workbook to chart panel hash map.
	 * @return the data controller to workbook to chart panel hash map
	 */
	private HashMap<DataController, HashMap<DataWorkbook, List<ChartDefinition>>> getDataControllerToWorkbookToChartDefinitionHashMap() {
		if (dataControllerToWorkbookToChartDefinitionHashMap==null) {
			dataControllerToWorkbookToChartDefinitionHashMap = new HashMap<>();
		}
		return dataControllerToWorkbookToChartDefinitionHashMap;
	}
	/**
	 * Returns the chart in workbook hash map.
	 *
	 * @param dataController the data controller
	 * @return the chart in workbook hash map
	 */
	private HashMap<DataWorkbook, List<ChartDefinition>> getChartDefinitionInWorkbookHashMap(DataController dataController) {
		HashMap<DataWorkbook, List<ChartDefinition>> chartsInWorkbookHashMap = this.getDataControllerToWorkbookToChartDefinitionHashMap().get(dataController);
		if (chartsInWorkbookHashMap==null) {
			chartsInWorkbookHashMap = new HashMap<>();
			this.getDataControllerToWorkbookToChartDefinitionHashMap().put(dataController, chartsInWorkbookHashMap);
		}
		return chartsInWorkbookHashMap;
	}
	/**
	 * Returns the chart definition list.
	 *
	 * @param dataController the data controller
	 * @param dataWorkbook the data workbook
	 * @return the chart panel list
	 */
	public List<ChartDefinition> getChartDefinitionList(DataController dataController, DataWorkbook dataWorkbook) {
		
		HashMap<DataWorkbook, List<ChartDefinition>> chartInWorkbookHashMap = this.getChartDefinitionInWorkbookHashMap(dataController);
		List<ChartDefinition> chartDefinitionList = chartInWorkbookHashMap.get(dataWorkbook);
		if (chartDefinitionList==null) {
			chartDefinitionList = new ArrayList<>();
			chartInWorkbookHashMap.put(dataWorkbook, chartDefinitionList);
		}
		return chartDefinitionList;
	}
	/**
	 * Removes the chart definition list of the specified workbook.
	 *
	 * @param dataController the data controller
	 * @param dataWorkbook the data workbook
	 */
	public void removeChartDefinitionList(DataController dataController, DataWorkbook dataWorkbook) {
		HashMap<DataWorkbook, List<ChartDefinition>> chartInWorkbookHashMap = this.getChartDefinitionInWorkbookHashMap(dataController);
		if (chartInWorkbookHashMap!=null) {
			chartInWorkbookHashMap.remove(dataWorkbook);
		}
	}
	
	/**
	 * Returns the detail view panels.
	 *
	 * @param dataController the data controller
	 * @param dataWorkbook the data workbook
	 * @return the detail view panels
	 */
	public List<DetailViewTabComponent> getDetailViewPanels(DataController dataController, DataWorkbook dataWorkbook) {
		
		// --- First some maintenance ---------------------
		List<AbstractChart> chartsInWorkbook = dataWorkbook.getChartList();
		List<ChartDefinition> cdList = this.getChartDefinitionList(dataController, dataWorkbook);
		this.synchronizeChartDefinitionList(dataController, chartsInWorkbook, cdList);
		
		// --- Prepare return value -----------------------
		List<DetailViewTabComponent> dvCompList = new ArrayList<>();
		for (ChartDefinition cd : cdList) {
			dvCompList.add(new DetailViewTabComponent(cd.getChart().getTitle(), cd.getChartPanel()));
		}
		return dvCompList;
	}
	
	/**
	 * Synchronize chart definition list.
	 *
	 * @param dataController the data controller
	 * @param chartsInWorkbook the charts in workbook
	 * @param chartDefinitionList the chart definition list
	 */
	private void synchronizeChartDefinitionList(DataController dataController, List<AbstractChart> chartsInWorkbook, List<ChartDefinition> chartDefinitionList) {

		List<ChartDefinition> cdList = new ArrayList<>(chartDefinitionList);
		chartDefinitionList.clear();
		
		for (AbstractChart chart : chartsInWorkbook) {
			ChartDefinition cd = this.findChartDefinition(cdList, chart);
			if (cd==null) {
				cd = new ChartDefinition(chart, new ChartPanel(this.createChart(dataController, chart)));
			}
			chartDefinitionList.add(cd);
		}
	}
	/**
	 * Tries to find the ChartDefinition for the specified chart instance.
	 *
	 * @param chartDefinitionList the chart definition list
	 * @param chart the chart
	 * @return the chart definition
	 */
	private ChartDefinition findChartDefinition(List<ChartDefinition> chartDefinitionList, AbstractChart chart) {
		for (ChartDefinition cd : chartDefinitionList) {
			if (cd.getChart()==chart) return cd;
		}
		return null;
	}

	/**
	 * Updates the labels of the specified chart.
	 *
	 * @param dataController the data controller
	 * @param dataWorkbook the data workbook
	 * @param absChart the chart
	 */
	public void updateLabel(DataController dataController, DataWorkbook dataWorkbook, AbstractChart absChart) {

		if (absChart==null) return;
		
		// --- Get ChartDefinition and JFreeChart chart panel ------- 
		ChartDefinition chartDefinition = this.findChartDefinition(this.getChartDefinitionList(dataController, dataWorkbook), absChart);
		ChartPanel chartPanel = chartDefinition.getChartPanel();
		
		JFreeChart jfChart = chartPanel.getChart();
		jfChart.setTitle(absChart.getTitle());
		
		if (jfChart.getPlot() instanceof CategoryPlot<?, ?> catPlot) {
			
			boolean horizontal = catPlot.getOrientation() == PlotOrientation.HORIZONTAL;
			catPlot.getDomainAxis().setLabel(horizontal ? absChart.getyAxisLabel() : absChart.getxAxisLabel());
			catPlot.getRangeAxis().setLabel(horizontal ? absChart.getxAxisLabel() : absChart.getyAxisLabel());
			if (catPlot.getRangeAxis(1)!=null) {
				catPlot.getRangeAxis(1).setLabel(this.getSecondaryYAxisLabel(absChart));
			}
			
		} else if (jfChart.getPlot() instanceof XYPlot<?> xyPlot) {
			boolean horizontal = xyPlot.getOrientation() == PlotOrientation.HORIZONTAL;
			xyPlot.getDomainAxis().setLabel(horizontal ? absChart.getyAxisLabel() : absChart.getxAxisLabel());
			xyPlot.getRangeAxis().setLabel(horizontal ? absChart.getxAxisLabel() : absChart.getyAxisLabel());
			if (xyPlot.getRangeAxis(1)!=null) {
				xyPlot.getRangeAxis(1).setLabel(this.getSecondaryYAxisLabel(absChart));
			}
			
			// --- Time series: apply date format -------------------
			if (absChart instanceof TimeSeriesChart tsChart && xyPlot.getDomainAxis() instanceof DateAxis dateAxis) {
				this.updateDateTimeFormat(dateAxis, tsChart.getTimeFormat());
			}
			
		}
	}
	
	/**
	 * Returns the secondary Y axis label.
	 *
	 * @param absChart the chart
	 * @return the secondary Y axis label
	 */
	private String getSecondaryYAxisLabel(AbstractChart absChart) {
		
		String secYAxisLabel = null;
		
		if (absChart instanceof BarChart barChart) {
			secYAxisLabel = barChart.getSecondaryYAxisLabel();
		} else if (absChart instanceof @SuppressWarnings("unused") PieChart pieChart) {
			
		} else if (absChart instanceof ScatterPlot scatterPlot) {
			secYAxisLabel = scatterPlot.getSecondaryYAxisLabel();
		} else if (absChart instanceof TimeSeriesChart tsChart) {
			secYAxisLabel = tsChart.getSecondaryYAxisLabel();
		} else if (absChart instanceof LineChart lineChart) {
			secYAxisLabel = lineChart.getSecondaryYAxisLabel();
		}
		return secYAxisLabel;
	}
	
	/**
	 * Adds the edit or remove chart.
	 *
	 * @param dataController the data controller
	 * @param dataWorkbook the data workbook
	 * @param absChart the actual instance of a chart that extends an {@link AbstractChart}
	 * @param dataSeries the data series
	 * @param action the actual action to be executed
	 */
	@SuppressWarnings("unchecked")
	public void executeActionForDataSeriesOfChart(DataController dataController, DataWorkbook dataWorkbook, AbstractChart absChart, DataSeries dataSeries, String action) {
		
		ChartDefinition chartDefinition = this.findChartDefinition(this.getChartDefinitionList(dataController, dataWorkbook), absChart);
		ChartPanel chartPanel = chartDefinition.getChartPanel();
		
		JFreeChart jfChart = chartPanel.getChart();
		Plot plot = jfChart.getPlot();
		if (plot instanceof CategoryPlot<?, ?> cPlot) {
			if (cPlot.getDataset() instanceof DefaultCategoryDataset<?, ?> catData) {
				// catData.getRowKeys()    -> series (e.g. "Limosine", "Kombi")
				// catData.getColumnKeys() -> categories (e.g. "VW", "BMW")
				// catData.getValue(rowKey, columnKey)
			}
			
		} else if (plot instanceof PiePlot<?> pPlot) {
			if (pPlot.getDataset() instanceof DefaultPieDataset<?> pieData) {
				// pieData.getKeys()
				// pieData.getValue(key)
			}
			
		} else if (plot instanceof XYPlot xyPlot) {
			XYDataset<?> xyDataset = xyPlot.getDataset();
			if (xyDataset instanceof TimeSeriesCollection tsColl) {
				this.updateTimeSeries(dataController, tsColl, absChart, (DataSeriesWithReference) dataSeries, action);
			} else if (xyDataset instanceof XYSeriesCollection xyColl) {
				this.updateXYSeries(dataController, xyColl, absChart, (DataSeriesWithReference) dataSeries, action);
			}
		}
	}
	
	/**
	 * Factory to create a chart.
	 *
	 * @param dataController the DataController
	 * @param chart the chart
	 * @return the chart
	 */
	private JFreeChart createChart(DataController dataController, AbstractChart chart) {
		
		JFreeChart jfChart = null;
		if (chart instanceof BarChart barChart) {
			CategoryDataset<String, ?> categoryDataset = this.createCategoryDataset();
			
			jfChart = ChartFactory.createBarChart(chart.getTitle(), chart.getxAxisLabel(), chart.getyAxisLabel(), categoryDataset, PlotOrientation.VERTICAL, chart.getShowLegend(), true, false);
			this.configureCategoryPlot(jfChart);
			
		} else if (chart instanceof PieChart pieChart) {
			PieDataset<String> pieDataset = this.createPieDataset();
			
			jfChart = ChartFactory.createPieChart(chart.getTitle(), pieDataset, chart.getShowLegend(), true, false);
			this.configurePiePlot(jfChart);
			
		} else if (chart instanceof ScatterPlot scatterPlot) {
			XYSeriesCollection<String> xyCollection = this.createXYLineDataset();
			this.addAllXYSeries(dataController, xyCollection, scatterPlot);
			jfChart = ChartFactory.createScatterPlot(chart.getTitle(), chart.getxAxisLabel(), chart.getyAxisLabel(), xyCollection, PlotOrientation.HORIZONTAL, chart.getShowLegend(), true, false);
			this.configureXYPlot(jfChart, chart);
			
		} else if (chart instanceof TimeSeriesChart tsChart) {
			TimeSeriesCollection<String> tsCollection = this.createTimeSeriesDataset();
			this.addAllTimeSeries(dataController, tsCollection, tsChart);
			jfChart = ChartFactory.createTimeSeriesChart(chart.getTitle(), chart.getxAxisLabel(), chart.getyAxisLabel(), tsCollection, chart.getShowLegend(), true, false);
			this.configureXYPlot(jfChart, chart);
			
		} else if (chart instanceof LineChart lineChart) {
			XYSeriesCollection<String> xyCollection = this.createXYLineDataset();
			this.addAllXYSeries(dataController, xyCollection, lineChart);
			jfChart = ChartFactory.createXYLineChart(chart.getTitle(), chart.getxAxisLabel(), chart.getyAxisLabel(), xyCollection, PlotOrientation.VERTICAL, chart.getShowLegend(), true, false);
			this.configureXYPlot(jfChart, chart);
			
		}

		// --- Some base configuration --------------------
		if (jfChart!=null) {
			jfChart.getTitle().setPaint(AwbThemeColor.RegularText.getColor());
			
			jfChart.setBackgroundPaint(AwbThemeColor.Chart_Background.getColor());
			jfChart.setBorderPaint(AwbThemeColor.Chart_GridLine.getColor());
			
			jfChart.getLegend().setBackgroundPaint(AwbThemeColor.Chart_Background.getColor());
			jfChart.getLegend().setItemPaint(AwbThemeColor.Chart_GridLine.getColor());
		}
		return jfChart;
	}
	
	/**
	 * Creates the category dataset.
	 * @return the default category dataset
	 */
	private DefaultCategoryDataset<String, ?> createCategoryDataset() {
		
		DefaultCategoryDataset<String, String> catData = new DefaultCategoryDataset<>();
		// --- Fill with test data ? ----------------------
		if (this.fillWithTestData==true) {
			catData.addValue(10, "Limosine", "VW");
			catData.addValue(50, "Kombi", "VW");
			catData.addValue(15, "Limosine", "BMW");
			catData.addValue(35, "Kombi", "BMW");
			catData.addValue(43, "Limosine", "Mercedes");
			catData.addValue(28, "Kombi", "Mercedes");
		}
		return catData;
	}
	/**
	 * Configure category plot.
	 * @param chart the chart
	 */
	private void configureCategoryPlot(JFreeChart chart) {
		
        CategoryPlot<?, ?> catPlot = (CategoryPlot<?, ?>) chart.getPlot();

        catPlot.setBackgroundPaint(AwbThemeColor.Chart_Background.getColor());  
        catPlot.setDomainGridlinePaint(AwbThemeColor.Chart_GridLine.getColor());
        catPlot.setRangeGridlinePaint(AwbThemeColor.Chart_GridLine.getColor());
        catPlot.setDrawingSupplier(ChartHelper.createDrawingSupplier());

        if (catPlot.getRenderer() instanceof BarRenderer barRenderer) {
            barRenderer.setBarPainter(new StandardBarPainter());
            barRenderer.setShadowVisible(false);
        }
        
        ValueAxis rangeAxis = catPlot.getRangeAxis();
		rangeAxis.setLabelPaint(AwbThemeColor.Chart_Text.getColor());
		rangeAxis.setAxisLinePaint(AwbThemeColor.Chart_GridLine.getColor());
		rangeAxis.setTickMarkPaint(AwbThemeColor.Chart_GridLine.getColor());
		rangeAxis.setTickLabelPaint(AwbThemeColor.Chart_Text.getColor());
		
		CategoryAxis domainAxis = catPlot.getDomainAxis();
		domainAxis.setLabelPaint(AwbThemeColor.Chart_Text.getColor());
		domainAxis.setAxisLinePaint(AwbThemeColor.Chart_GridLine.getColor());
		domainAxis.setTickMarkPaint(AwbThemeColor.Chart_GridLine.getColor());
		domainAxis.setTickLabelPaint(AwbThemeColor.Chart_Text.getColor());
	}
	
	
	/**
	 * Creates the pie dataset.
	 *
	 * @param pieChart the pie chart
	 * @return the pie dataset
	 */
	private PieDataset<String> createPieDataset() {
		
		DefaultPieDataset<String> pieData = new DefaultPieDataset<>();
		if (this.fillWithTestData==true) {
			pieData.setValue("VW", 38);
			pieData.setValue("BMW", 22);
			pieData.setValue("Mercedes", 25);
			pieData.setValue("Audi", 15);
		}
		return pieData;
	}
	/**
	 * Configure pie plot.
	 * @param chart the chart
	 */
	private void configurePiePlot(JFreeChart chart) {

	    PiePlot<?> piePlot = (PiePlot<?>) chart.getPlot();

	    // --- Background / Outline -----------------------
	    piePlot.setBackgroundPaint(AwbThemeColor.Chart_Background.getColor());
	    piePlot.setOutlineVisible(false);
	    piePlot.setShadowPaint(null);              // no drop shadow under the pie

	    // --- Section colors (same palette as the bar charts) ---
	    piePlot.setDrawingSupplier(ChartHelper.createDrawingSupplier());

	    // --- Separator lines between the sections ---------------
	    piePlot.setSectionOutlinesVisible(true);
	    piePlot.setDefaultSectionOutlinePaint(AwbThemeColor.Chart_Background.getColor());
	    piePlot.setDefaultSectionOutlineStroke(new BasicStroke(1.5f));

	    // --- Labels -------------------------------------
	    piePlot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0} ({2})"));  // Name (Prozent)
	    piePlot.setLabelPaint(AwbThemeColor.Chart_Text.getColor());
	    piePlot.setLabelBackgroundPaint(AwbThemeColor.Chart_Background.getColor());
	    piePlot.setLabelOutlinePaint(AwbThemeColor.Chart_GridLine.getColor());
	    piePlot.setLabelShadowPaint(null);
	    piePlot.setLabelBackgroundPaint(null);
	    piePlot.setLabelLinkPaint(AwbThemeColor.Chart_GridLine.getColor());
	    piePlot.setLabelOutlinePaint(null);
	    
	    // --- Legend (located in the chart, not in the plot) ---
	    if (chart.getLegend()!=null) {
	        chart.getLegend().setBackgroundPaint(AwbThemeColor.Chart_Background.getColor());
	        chart.getLegend().setItemPaint(AwbThemeColor.Chart_Text.getColor());
	    }
	}
	
	
	// ------------------------------------------------------------------------
	// --- From here XY chart handling ----------------------------------------
	// ------------------------------------------------------------------------	
	/**
	 * Creates the XY line dataset.
	 * @return the XY series collection
	 */
	private XYSeriesCollection<String> createXYLineDataset() {

		XYSeriesCollection<String> xyData = new XYSeriesCollection<>();
		// --- Fill with test data ? ----------------------
		if (this.fillWithTestData==true) {
			XYSeries<String> limo = new XYSeries<>("Limosine");   // x = km/h, y = l/100km
			XYSeries<String> kombi = new XYSeries<>("Kombi");
			for (int speed = 50; speed <= 200; speed += 25) {
				limo.add(speed, 3.5 + speed * speed / 6000.0);
				kombi.add(speed, 4.0 + speed * speed / 5500.0);
			}
			xyData.addSeries(limo);
			xyData.addSeries(kombi);
		}
		return xyData;
	}
	/**
	 * Adds all time series from the TimeSereiesChart to the to the .
	 *
	 * @param dataController the data controller
	 * @param xyCollection the xy collection
	 * @param chart the chart
	 */
	private void addAllXYSeries(DataController dataController, XYSeriesCollection<String> xyCollection,  AbstractChart chart) {
		
		if (dataController==null || xyCollection==null || chart==null) return;
		
		for (DataSeries series : chart.getDataSeries()) {
			DataSeriesWithReference dsWRef = (DataSeriesWithReference) series;
			this.updateXYSeries(dataController, xyCollection, chart, dsWRef, DataController.DC_CHART_DATA_SERIES_ADDED);
		}
	}
	/**
	 * Updates time series.
	 *
	 * @param dataController the data controller
	 * @param xyCollection the xy collection
	 * @param chart the chart
	 * @param dsWRef the ds W ref
	 * @param action the action
	 */
	private void updateXYSeries(DataController dataController, XYSeriesCollection<String> xyCollection, AbstractChart chart, DataSeriesWithReference dsWRef, String action) {

		// --- Get the column names from the reference --------------
		List<String> columnNameList = ExpressionAnalyzer.ofDataSeries(dsWRef).getColumnReferences();
		String xColumnName = columnNameList.size()>=1 ? columnNameList.get(0) : null;
		String yColumnName = columnNameList.size()>=2 ? columnNameList.get(1) : null;
		
		// --- Try getting the current TimeSeries -------------------
		XYSeries<String> xySeries = null;
		int seriesIndex = xyCollection.getSeriesIndex(dsWRef.getLabel());
		if (seriesIndex!=-1) {
			xySeries = xyCollection.getSeries(seriesIndex);
		} else {
			// --- Get index from chart data model ------------------
			seriesIndex = chart.getDataSeries().indexOf(dsWRef);
			if (seriesIndex!=-1 && seriesIndex <= (xyCollection.getSeriesCount()-1)) {
				xySeries = xyCollection.getSeries(seriesIndex);
			}
		}

		switch (action) {
		case DataController.DC_CHART_DATA_SERIES_REMOVED:
			if (seriesIndex!=-1) {
				xyCollection.removeSeries(seriesIndex);
			}
			break;

		case DataController.DC_CHART_DATA_SERIES_EDITED:
			if (xySeries!=null) {
				if (xySeries.getKey().equals(dsWRef.getLabel())==true) {
					xySeries.clear();
				} else {
					// --- Label changed: replace series at the same position --
					XYSeries<String> newSeries = new XYSeries<>(dsWRef.getLabel());
					this.replaceXYSeries(xyCollection, xySeries, newSeries);
					xySeries = newSeries;
				}
				// --- Try getting the data -----------------------------------
				Table data = dataController.getData(dsWRef.getReference(), new TableDataListenerForCharts(dsWRef.getReference(), this, xySeries));
				this.fillXYSeries(xySeries, data, xColumnName, yColumnName);
				break;
			}

		case DataController.DC_CHART_DATA_SERIES_ADDED:
			XYSeries<String> newSeries = new XYSeries<>(dsWRef.getLabel());
			xyCollection.addSeries(newSeries);
			xySeries = newSeries;
			// --- Try getting the data ---------------------------------------
			Table data = dataController.getData(dsWRef.getReference(), new TableDataListenerForCharts(dsWRef.getReference(), this, newSeries));
			this.fillXYSeries(newSeries, data, xColumnName, yColumnName);
			break;
		}
	}
	/**
	 * Fills the specified XYSeries with the data of the table.
	 * 
	 * @param xySeries the time series to fill
	 * @param data the Tablesaw table
	 */
	public void fillXYSeries(XYSeries<String> xySeries, Table data, String xColumnName, String yColumnName) {

		if (xySeries==null || data==null) return;
		
		try {
			
			NumericColumn<?> xColumn = (NumericColumn<?>) data.column(xColumnName);
			NumericColumn<?> yColumn = (NumericColumn<?>) data.column(yColumnName);
			
			xySeries.setNotify(false);
			for (int row = 0; row < data.rowCount(); row++) {
				if (xColumn.isMissing(row) || yColumn.isMissing(row)) continue;
				xySeries.addOrUpdate(xColumn.getDouble(row), yColumn.getDouble(row));
			}
			
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			xySeries.setNotify(true);
		}
	}
	/**
	 * Replaces a series in the collection while keeping its position (and therefore its color).
	 * @param xyCollection the time series collection
	 * @param oldSeries the series to replace
	 * @param newSeries the new series
	 */
	private void replaceXYSeries(XYSeriesCollection<String> xyCollection, XYSeries<String> oldSeries, XYSeries<String> newSeries) {

		List<XYSeries<String>> seriesList = new ArrayList<>(xyCollection.getSeries());
		int index = seriesList.indexOf(oldSeries);
		if (index==-1) {
			xyCollection.addSeries(newSeries);
			return;
		}
		seriesList.set(index, newSeries);

		xyCollection.setNotify(false);   // only one chart update at the end
		xyCollection.removeAllSeries();
		seriesList.forEach(xyCollection::addSeries);
		xyCollection.setNotify(true);
	}
	
	// ------------------------------------------------------------------------
	// --- From here, Time Series chart handling ------------------------------
	// ------------------------------------------------------------------------	
	/**
	 * Creates the time series dataset.
	 * @return the time series collection
	 */
	private TimeSeriesCollection<String> createTimeSeriesDataset() {

		TimeSeriesCollection<String> tsData = new TimeSeriesCollection<>();
		// --- Fill with test data ? ----------------------
		if (this.fillWithTestData==true) {
			TimeSeries<String> vw = new TimeSeries<>("VW");
			TimeSeries<String> bmw = new TimeSeries<>("BMW");
			int[] vwValues  = { 120, 135, 128, 150, 162, 158 };
			int[] bmwValues = {  80,  85,  95,  90, 102, 110 };
			for (int month = 1; month <= 6; month++) {
				vw.add(new Month(month, 2026), vwValues[month-1]);
				bmw.add(new Month(month, 2026), bmwValues[month-1]);
			}
			tsData.addSeries(vw);
			tsData.addSeries(bmw);
		}
		return tsData;
	}
	/**
	 * Adds all time series from the TimeSereiesChart to the to the .
	 *
	 * @param dataController the data controller
	 * @param tsCollection the ts collection
	 * @param tsChart the TimeSeriesChart to work on
	 */
	private void addAllTimeSeries(DataController dataController, TimeSeriesCollection<String> tsCollection, TimeSeriesChart tsChart) {
		
		if (dataController==null || tsCollection==null || tsChart==null) return;
		
		for (DataSeries series : tsChart.getDataSeries()) {
			DataSeriesWithReference dsWRef = (DataSeriesWithReference) series;
			this.updateTimeSeries(dataController, tsCollection, tsChart, dsWRef, DataController.DC_CHART_DATA_SERIES_ADDED);
		}
	}
	/**
	 * Updates time series.
	 *
	 * @param dataController the data controller
	 * @param tsCollection the TimeSeriesCollection to work on
	 * @param chart the actual chart
	 * @param dsWRef the DataSeriesWithReference
	 * @param action the action
	 */
	private void updateTimeSeries(DataController dataController, TimeSeriesCollection<String> tsCollection, AbstractChart chart, DataSeriesWithReference dsWRef, String action) {

		// --- Try getting the current TimeSeries -------------------
		TimeSeries<String> tSeries = null;
		int seriesIndex = tsCollection.getSeriesIndex(dsWRef.getLabel());
		if (seriesIndex!=-1) {
			tSeries = tsCollection.getSeries(seriesIndex);
		} else {
			// --- Get index from chart data model ------------------
			seriesIndex = chart.getDataSeries().indexOf(dsWRef);
			if (seriesIndex!=-1 && seriesIndex <= (tsCollection.getSeriesCount()-1)) {
				tSeries = tsCollection.getSeries(seriesIndex);
			}
		}

		switch (action) {
		case DataController.DC_CHART_DATA_SERIES_REMOVED:
			if (seriesIndex!=-1) {
				tsCollection.removeSeries(seriesIndex);
			}
			break;

		case DataController.DC_CHART_DATA_SERIES_EDITED:
			if (tSeries!=null) {
				if (tSeries.getKey().equals(dsWRef.getLabel())==true) {
					tSeries.clear();
				} else {
					// --- Label changed: replace series at the same position -
					TimeSeries<String> newSeries = new TimeSeries<>(dsWRef.getLabel());
					this.replaceTimeSeries(tsCollection, tSeries, newSeries);
					tSeries = newSeries;
				}
				// --- Try getting the data -----------------------------------
				Table data = dataController.getData(dsWRef.getReference(), new TableDataListenerForCharts(dsWRef.getReference(), this, tSeries));
				this.fillTimeSeries(tSeries, data);
				
				break;
			}

		case DataController.DC_CHART_DATA_SERIES_ADDED:
			TimeSeries<String> newSeries = new TimeSeries<>(dsWRef.getLabel());
			tsCollection.addSeries(newSeries);
			tSeries = newSeries;
			// --- Try getting the data ---------------------------------------
			Table data = dataController.getData(dsWRef.getReference(), new TableDataListenerForCharts(dsWRef.getReference(), this, tSeries));
			this.fillTimeSeries(tSeries, data);
			break;
		}
	}
	/**
	 * Fills the specified TimeSeries with the data of the table.
	 * 
	 * @param tSeries the time series to fill
	 * @param data the Tablesaw table
	 */
	public void fillTimeSeries(TimeSeries<String> tSeries, Table data) {

		if (tSeries==null || data==null) return;
		
		try {
			Column<?> timeColumn = data.column(0);
			NumericColumn<?> valueColumn = (NumericColumn<?>) data.column(1);
			
			tSeries.setNotify(false);
			for (int row = 0; row < data.rowCount(); row++) {
				if (timeColumn.isMissing(row) || valueColumn.isMissing(row)) continue;
				tSeries.addOrUpdate(this.getTimePeriod(timeColumn, row), valueColumn.getDouble(row));
			}
			
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			tSeries.setNotify(true);
		}
	}
	/**
	 * Returns the JFreeChart time period for the specified row of a Tablesaw time column.
	 * @param timeColumn the time column (DateColumn, DateTimeColumn or InstantColumn)
	 * @param row the row index
	 * @return the regular time period
	 */
	private RegularTimePeriod getTimePeriod(Column<?> timeColumn, int row) {

		if (timeColumn instanceof DateColumn dateColumn) {
			// --- LocalDate -> Day ---------------------------
			LocalDate date = dateColumn.get(row);
			return new Day(date.getDayOfMonth(), date.getMonthValue(), date.getYear());

		} else if (timeColumn instanceof DateTimeColumn dateTimeColumn) {
			// --- LocalDateTime -> Millisecond ---------------
			LocalDateTime ldt = dateTimeColumn.get(row);
			return new Millisecond(Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant()));

		} else if (timeColumn instanceof InstantColumn instantColumn) {
			// --- Instant -> Millisecond ---------------------
			return new Millisecond(Date.from(instantColumn.get(row)));
		}
		throw new IllegalArgumentException("Column '" + timeColumn.name() + "' of type " + timeColumn.type() + " can not be used as time axis!");
	}
	/**
	 * Replaces a series in the collection while keeping its position (and therefore its color).
	 * @param tsCollection the time series collection
	 * @param oldSeries the series to replace
	 * @param newSeries the new series
	 */
	private void replaceTimeSeries(TimeSeriesCollection<String> tsCollection, TimeSeries<String> oldSeries, TimeSeries<String> newSeries) {

		List<TimeSeries<String>> seriesList = new ArrayList<>(tsCollection.getSeries());
		int index = seriesList.indexOf(oldSeries);
		if (index==-1) {
			tsCollection.addSeries(newSeries);
			return;
		}
		seriesList.set(index, newSeries);

		tsCollection.setNotify(false);   // only one chart update at the end
		tsCollection.removeAllSeries();
		seriesList.forEach(tsCollection::addSeries);
		tsCollection.setNotify(true);
	}
	
	
	/**
	 * Configure XY plot (scatter, time series and XY line chart).
	 *
	 * @param chart the JFreeChart to configure
	 * @param absChart the chart to be used
	 */
	private void configureXYPlot(JFreeChart chart, AbstractChart absChart) {

		XYPlot<?> xyPlot = (XYPlot<?>) chart.getPlot();
		
		xyPlot.setBackgroundPaint(AwbThemeColor.Chart_Background.getColor());
		xyPlot.setDomainGridlinePaint(AwbThemeColor.Chart_GridLine.getColor());
		xyPlot.setRangeGridlinePaint(AwbThemeColor.Chart_GridLine.getColor());
		xyPlot.setOutlineVisible(false);

		xyPlot.setDrawingSupplier(ChartHelper.createDrawingSupplier());

		// --- Renderer: all three factory methods use an XYLineAndShapeRenderer ---
		if (xyPlot.getRenderer() instanceof XYLineAndShapeRenderer xyRenderer) {
			xyRenderer.setDefaultShapesFilled(true);
			// xyRenderer.setDefaultShapesVisible(true);   // e.g. additional points on the lines
		}

		// --- Axes (domain = x, range = y) ---------------
		ValueAxis domainAxis = xyPlot.getDomainAxis();   // NumberAxis or DateAxis
		domainAxis.setLabelPaint(AwbThemeColor.Chart_Text.getColor());
		domainAxis.setAxisLinePaint(AwbThemeColor.Chart_GridLine.getColor());
		domainAxis.setTickMarkPaint(AwbThemeColor.Chart_GridLine.getColor());
		domainAxis.setTickLabelPaint(AwbThemeColor.Chart_Text.getColor());

		if (domainAxis instanceof DateAxis dateAxis) {
			dateAxis.setDateFormatOverride(new SimpleDateFormat("MM.yyyy"));
		}

		ValueAxis rangeAxis = xyPlot.getRangeAxis();
		rangeAxis.setLabelPaint(AwbThemeColor.Chart_Text.getColor());
		rangeAxis.setAxisLinePaint(AwbThemeColor.Chart_GridLine.getColor());
		rangeAxis.setTickMarkPaint(AwbThemeColor.Chart_GridLine.getColor());
		rangeAxis.setTickLabelPaint(AwbThemeColor.Chart_Text.getColor());

		// --- Legend -------------------------------------
		if (chart.getLegend()!=null) {
			chart.getLegend().setBackgroundPaint(AwbThemeColor.Chart_Background.getColor());
			chart.getLegend().setItemPaint(AwbThemeColor.Chart_Text.getColor());
		}
		
		// --- Time series: apply date format -------------------
		if (absChart instanceof TimeSeriesChart tsChart && xyPlot.getDomainAxis() instanceof DateAxis dateAxis) {
			this.updateDateTimeFormat(dateAxis, tsChart.getTimeFormat());
		}
		
	}
	/**
	 * Sets the date format of the specified DateAxis.
	 * @param dateAxis the date axis
	 * @param dateFormatPattern the SimpleDateFormat pattern (null or empty = automatic format)
	 */
	private void updateDateTimeFormat(DateAxis dateAxis, String dateFormatPattern) {

		if (dateFormatPattern==null || dateFormatPattern.isBlank()==true) {
			dateAxis.setDateFormatOverride(null);
			return;
		}

		try {
			dateAxis.setDateFormatOverride(new SimpleDateFormat(dateFormatPattern));
		} catch (IllegalArgumentException iaEx) {
			System.err.println("[" + this.getClass().getSimpleName() + "] Invalid date format '" + dateFormatPattern + "': " + iaEx.getMessage());
			dateAxis.setDateFormatOverride(null);
		}
	}
	
	
	/**
	 * The Class ChartDefinition.
	 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
	 */
	public class ChartDefinition {
		
		private AbstractChart chart;
		private ChartPanel chartPanel;
		
		/**
		 * Instantiates a new chart definition.
		 *
		 * @param chart the chart
		 * @param chartPanel the chart panel
		 */
		public ChartDefinition(AbstractChart chart, ChartPanel chartPanel) {
			this.setChart(chart);
			this.setChartPanel(chartPanel);
		}

		public AbstractChart getChart() {
			return chart;
		}
		public void setChart(AbstractChart chart) {
			this.chart = chart;
		}

		public ChartPanel getChartPanel() {
			return chartPanel;
		}
		public void setChartPanel(ChartPanel chartPanel) {
			this.chartPanel = chartPanel;
		}
	}

}
