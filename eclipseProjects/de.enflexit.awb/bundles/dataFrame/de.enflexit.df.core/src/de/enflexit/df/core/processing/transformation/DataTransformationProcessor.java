package de.enflexit.df.core.processing.transformation;

import java.util.HashMap;
import java.util.List;

import de.enflexit.df.core.extension.ColumnDescription;
import de.enflexit.df.core.processing.transformation.graph.DataTableNode;
import de.enflexit.df.core.processing.transformation.graph.DataTableNodeTransformationResult;
import de.enflexit.df.core.processing.transformation.graph.TransformationGraphController;
import tech.tablesaw.api.Table;

/**
 * This visitor does the actuall processing of {@link AbstractDataTransformation}s, including upstream transformaitons if necessary. 
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class DataTransformationProcessor {
	
	private TransformationGraphController graphController;
	
	/**
	 * Instantiates a new data transformation processor.
	 * @param graphController the graph controller
	 */
	public DataTransformationProcessor(TransformationGraphController graphController) {
		this.graphController = graphController;
	}


	/**
	 * Perform transformation.
	 * @param transformation the transformation
	 */
	public void performTransformation(AbstractDataTransformation transformation) {
		
		// --- Check if all input nodes are ready. Perform upstream transformations if necessary.
		//TODO Implement concurrent processing of multiple input transformations.
		for (DataTableNode inputNode : transformation.getInputNodes()) {
			if (inputNode.getDataTable()==null && inputNode instanceof DataTableNodeTransformationResult transNode) {
				this.performTransformation(transNode.getDataTransformation());
			}
		}
		
		Table resultTable = transformation.performTransformation(this.graphController);
		transformation.getOutputNode().setDataTable(resultTable);
		this.setColumnDescriptionsForOutput(transformation);
	}
	
	/**
	 * Tries to set the column descriptions for the output table.
	 * @param transformation the data transformation to be processed
	 */
	private void setColumnDescriptionsForOutput(AbstractDataTransformation transformation) {
		// --- Use a HashMap to prevent duplicates --------
		HashMap<String, ColumnDescription> outputDescriptions = new HashMap<String, ColumnDescription>();
		// --- Check all input tables ---------------------
		for (DataTableNode dtn : transformation.getInputNodes()) {
			List<ColumnDescription> inputDescriptions = dtn.getColumnDescriptionsList();
			
			// --- If a column name from the input table occurs in the output table,add the corresponding description 
			for (ColumnDescription colDesc : inputDescriptions) {
				if (transformation.getOutputNode().getDataTable().containsColumn(colDesc.getColumnName())==true) {
					outputDescriptions.put(colDesc.getColumnName(), colDesc);
				}
			}
		}
		transformation.getOutputNode().getColumnDescriptionsList().addAll(outputDescriptions.values());
	}
}
