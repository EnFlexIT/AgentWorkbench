package de.enflexit.df.core.processing.transformation.graph;

import java.util.ArrayList;
import java.util.List;

import de.enflexit.common.UUID_Handler;
import de.enflexit.df.core.extension.ColumnDescription;
import de.enflexit.df.core.processing.transformation.AbstractDataTransformation;
import tech.tablesaw.api.Table;

/**
 * This data table node represents the result of a data transformation.
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class DataTableNodeTransformationResult extends DataTableNode {
	
	private AbstractDataTransformation dataTransformation;
	private Table dataTable;
	private String dataSourceUUID;
	
	private List<ColumnDescription> columnDescriptionsList;
	
	/**
	 * Gets the data transformation.
	 * @return the data transformation
	 */
	public AbstractDataTransformation getDataTransformation() {
		return dataTransformation;
	}

	/**
	 * Sets the data transformation.
	 * @param dataTransformation the new data transformation
	 */
	public void setDataTransformation(AbstractDataTransformation dataTransformation) {
		this.dataTransformation = dataTransformation;
	}

	/**
	 * Gets the data table.
	 * @return the data table
	 */
	@Override
	public Table getDataTable() {
		return dataTable;
	}
	
	/**
	 * Sets the data table.
	 * @param dataTable the new data table
	 */
	public void setDataTable(Table dataTable) {
		this.dataTable = dataTable;
	}
	
	/**
	 * Resets the data table, e.g. after changing transformation parameters.
	 */
	public void resetResultTable() {
		this.dataTable = null;
	}

	/* (non-Javadoc)
	 * @see de.enflexit.df.core.processing.transformationGraph.DataTableNode#getLabelText()
	 */
	@Override
	public String getLabelText() {
		String outputTableName = this.getDataTransformation().getOutputTableName();
		
		if (outputTableName!=null && outputTableName.isBlank()==false) {
			// --- If a name was specified for the output table, use that -----
			return outputTableName;  
		} else {
			// --- If not, use the transformation name as default -------------
			return this.getDataTransformation().getTransformationName();
		}
	}

	/* (non-Javadoc)
	 * @see de.enflexit.df.core.processing.transformationGraph.DataTableNode#getLongText()
	 */
	@Override
	public String getLongText() {
		
		String outputTableName = this.getDataTransformation().getOutputTableName();
		
		if (outputTableName!=null && outputTableName.isBlank()==false) {
			// --- If a name was specified for the output table, use that -----
			return outputTableName;  
		} else {
			// --- If not, use the transformation name with appended input tables 
			ArrayList<String> inputTables = new ArrayList<>();
			for (DataTableNode inputNode : this.getDataTransformation().getInputNodes()) {
				inputTables.add(inputNode.getLabelText());
			}
			return this.getLabelText() + " [" + String.join(", ", inputTables) + "]";
		}
	}
	
	/**
	 * Sets the data source UUID.
	 * @param dataSourceUUID the new data source UUID
	 */
	public void setDataSourceUUID(String dataSourceUUID) {
		this.dataSourceUUID = dataSourceUUID;
	}

	/* (non-Javadoc)
	 * @see de.enflexit.df.core.processing.transformationGraph.DataTableNode#getDataSourceUUID()
	 */
	@Override
	public String getDataSourceUUID() {
		if (this.dataSourceUUID==null) {
			this.dataSourceUUID = UUID_Handler.generateShortUUID();
		}
		return this.dataSourceUUID;
	}
	
	/* (non-Javadoc)
	 * @see de.enflexit.df.core.processing.transformation.graph.DataTableNode#getColumnDescriptionsList()
	 */
	public List<ColumnDescription> getColumnDescriptionsList() {
		if (columnDescriptionsList==null) {
			columnDescriptionsList = new  ArrayList<ColumnDescription>();
		}
		return columnDescriptionsList;
	}
	
}
