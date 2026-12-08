package de.enflexit.df.core.expression;

/**
 * The Class DataFrameExpressionConstants.
 *
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class DataFrameExpressionConstants {

	public static final String DF_EXPRESSION_MARKER = "DF";
	public static final String DF_EXPRESSION_PREFIX = DF_EXPRESSION_MARKER + "!";
	
	public static final String DF_EXPRESSION_DATA_WORKBOOK_PREFIX = "DW";
	public static final String DF_EXPRESSION_DATA_SOURCE_PREFIX = "DS";
	public static final String DF_EXPRESSION_SUB_CONFIGURATION_PREFIX = "SUB";
	
	public static final String DF_EXPRESSION_SHORT_UUID_PREFIX = "sUUID";

	public static final String DF_EXPRESSION_COLUMN_PREFIX = "COL";
	
	
	
	/**
	 * Returns an expression using the specified sUUID.
	 *
	 * @param sUUID the short UUID to use
	 * @return the UUI D expression
	 */
	public static String getExpressionOfUUID(String sUUID) {
		 return DF_EXPRESSION_SHORT_UUID_PREFIX + "('" + sUUID + "')";
	}
	
	
}
