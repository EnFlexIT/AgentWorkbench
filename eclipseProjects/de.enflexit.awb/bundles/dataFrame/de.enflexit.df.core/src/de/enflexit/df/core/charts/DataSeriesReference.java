package de.enflexit.df.core.charts;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The Class DataSeriesReference.
 *
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class DataSeriesReference {

	private String reference;
	private String tableReference;
	private List<String> columnReferences;
	
	/**
	 * Instantiates a new data series reference.
	 * @param reference the data series string reference
	 */
	public DataSeriesReference(String reference) {
		this.setReference(reference);
		this.analyze();
	}
	
	/**
	 * Analyze.
	 */
	private void analyze() {
		
		if (this.reference==null || this.reference.isBlank()==true) return;
		
		String[] jointReferenceArray = this.reference.split(".COL");
		this.setTableReference(jointReferenceArray[0]);
		
		String colString = jointReferenceArray.length>=2 ? jointReferenceArray[1] : null;
		if (colString!=null) {
			colString = colString.substring(1, colString.length()-1);
			this.setColumnReferences(Arrays.asList(colString.split(",")));
		}
	}

	private void setReference(String reference) {
		this.reference = reference;
	}
	public String getReference() {
		return reference;
	}

	private void setTableReference(String tableReference) {
		this.tableReference = tableReference;
	}
	public String getTableReference() {
		return tableReference;
	}

	private void setColumnReferences(List<String> columnReferences) {
		this.columnReferences = columnReferences;
	}
	public List<String> getColumnReferences() {
		if (columnReferences==null) {
			columnReferences = new ArrayList<>();
		}
		return columnReferences;
	}
}
