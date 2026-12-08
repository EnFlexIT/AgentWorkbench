package de.enflexit.df.core.dataSources.integration;

import de.enflexit.df.core.model.AffectedDataObjects;

/**
 * The Class DataSourceEvent.
 *
 * @author Christian Derksen - SOFTEC - ICB - University of Duisburg-Essen
 */
public class DataSourceEvent {

	public enum DataSourceEventType {
		TableReset,
		TableLoadingStarted,
		TableLoadingFinalized,
	}
	
	private DataSourceEventType eventType;
	private AffectedDataObjects ado;

	private boolean isFinalizeListener;
	
	/**
	 * Instantiates a new data source event.
	 * @param eventType the event type
	 */
	public DataSourceEvent(DataSourceEventType eventType, AffectedDataObjects ado) {
		this.eventType = eventType;
		this.ado = ado;
	}
	/**
	 * Returns the event type.
	 * @return the event type
	 */
	public DataSourceEventType getEventType() {
		return eventType;
	}
	/**
	 * Returns the affected data objects.
	 * @return the affected data objects
	 */
	public AffectedDataObjects getAffectedDataObjects() {
		return ado;
	}

	/**
	 * If true, sets to finalize (remove) the current listener.
	 * @param isFinalizeListener the new finalize listener
	 */
	public void setFinalizeListener(boolean isFinalizeListener) {
		this.isFinalizeListener = isFinalizeListener;
	}
	/**
	 * Enables to check if the listener is to be finalized and thus to be removed.
	 * @return true, if is finalize listener
	 */
	public boolean isFinalizeListener() {
		return this.isFinalizeListener;
	}
	
}
