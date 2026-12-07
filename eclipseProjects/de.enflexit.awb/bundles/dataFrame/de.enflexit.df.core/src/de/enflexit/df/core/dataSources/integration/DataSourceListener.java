package de.enflexit.df.core.dataSources.integration;

/**
 * The listener interface for receiving dataSource events.
 * The class that is interested in processing a dataSource
 * event implements this interface, and the object created
 * with that class is registered with a component using the
 * component's <code>addDataSourceListener<code> method. When
 * the dataSource event occurs, that object's appropriate
 * method is invoked.
 *
 * @see DataSourceEvent
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public interface DataSourceListener {

	/**
	 * On data source event.
	 * @param dsEvent the actual DataSourceEvent  event to react on
	 */
	public void onDataSourceEvent(DataSourceEvent dsEvent);
	
}
