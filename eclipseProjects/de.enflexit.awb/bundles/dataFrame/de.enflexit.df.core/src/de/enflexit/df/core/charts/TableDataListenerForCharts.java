package de.enflexit.df.core.charts;

import java.util.List;

import org.jfree.data.general.Series;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.xy.XYSeries;

import de.enflexit.df.core.TableHelper;
import de.enflexit.df.core.dataSources.integration.DataSourceEvent;
import de.enflexit.df.core.dataSources.integration.DataSourceListener;
import de.enflexit.df.core.expression.ExpressionAnalyzer;
import tech.tablesaw.api.Table;

/**
 * The Class TableDataListenerForCharts.
 *
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class TableDataListenerForCharts implements DataSourceListener {

	private String tableExpression; 
	private ExpressionAnalyzer expressionAnalyzer;
	
	private String xColumnName;
	private String yColumnName;
	
	
	private ChartProcessor chartProcessor;
	private Series<String> series;

	/**
	 * Instantiates a new table data listener for charts.
	 *
	 * @param chartProcessor the chart processor
	 * @param series the series to work on
	 */
	public TableDataListenerForCharts(String tableExpression, ChartProcessor chartProcessor, TimeSeries<String> series) {
		this(tableExpression, chartProcessor, (Series<String>)series);
	}
	/**
	 * Instantiates a new table data listener for charts.
	 *
	 * @param chartProcessor the chart processor
	 * @param series the series to work on
	 */
	public TableDataListenerForCharts(String tableExpression, ChartProcessor chartProcessor, XYSeries<String> series) {
		this(tableExpression, chartProcessor, (Series<String>)series);
	}
	/**
	 * Instantiates a new table data listener for charts.
	 *
	 * @param chartProcessor the chart processor
	 * @param series the series to work on
	 * @param xColumnName the x column name
	 * @param yColumnName the y column name
	 */
	private TableDataListenerForCharts(String tableExpression, ChartProcessor chartProcessor, Series<String> series) {
		
		this.tableExpression = tableExpression;
		if (this.tableExpression==null) throw new NullPointerException("The data reference string is not allowed to be null.");
		
		this.chartProcessor = chartProcessor;
		if (this.chartProcessor==null) throw new NullPointerException("The ChartProcessor is not allowed to be null.");
		
		this.series = series;
		if (this.series==null) throw new NullPointerException("The Series to work on is not allowed to be null.");
		
		this.initialize();
	}
	/**
	 * Initialize.
	 */
	private void initialize() {

		this.expressionAnalyzer = ExpressionAnalyzer.ofDataSeries(this.tableExpression);
		
		List<String> columnNameList = this.expressionAnalyzer.getColumnReferences();
		this.xColumnName = columnNameList.size()>=1 ? columnNameList.get(0) : null;
		this.yColumnName = columnNameList.size()>=2 ? columnNameList.get(1) : null;
	}
	
	/* (non-Javadoc)
	 * @see de.enflexit.df.core.dataSources.integration.DataSourceListener#onDataSourceEvent(de.enflexit.df.core.dataSources.integration.DataSourceEvent)
	 */
	@Override
	public void onDataSourceEvent(DataSourceEvent dsEvent) {
		
		// --- Get the raw data from the DTNO -----------------------
		// --- => These are more columns than required! -------------
		Table data = dsEvent.getAffectedDataObjects().getTable();
		if (data==null) return;
		
		// --- Check for the correct column names -------------------
		List<String> columnNames = data.columnNames();
		if (columnNames.contains(this.xColumnName)==false) return;
		if (columnNames.contains(this.yColumnName)==false) return;
		
		// --- Depending on the series fill it ---------------------- 
		if (this.series instanceof TimeSeries<String> tsSeries) {
			// --- Reduce as required by the table expression ------- 
			Table tsData = TableHelper.selectTableColumnsByName(data, this.expressionAnalyzer.getColumnReferences());
			this.chartProcessor.fillTimeSeries(tsSeries, tsData);
			dsEvent.setFinalizeListener(true);
			
		} else if (this.series instanceof XYSeries<String> xySeries) {
			// --- Selection will be considered in this case --------
			this.chartProcessor.fillXYSeries(xySeries, data, this.xColumnName, this.yColumnName);
			dsEvent.setFinalizeListener(true);
			
		}
		
	}
}
