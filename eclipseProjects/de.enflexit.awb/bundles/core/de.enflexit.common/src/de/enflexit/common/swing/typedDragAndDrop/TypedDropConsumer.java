package de.enflexit.common.swing.typedDragAndDrop;

import javax.swing.TransferHandler;

public interface TypedDropConsumer<T> {
	
	/**
	 * Checks if the drop target component can use the dragged object.
	 * @param data the data
	 * @param support the support
	 * @return true, if successful
	 */
	boolean accepts(T data, TransferHandler.TransferSupport support);
	
	/**
	 * This method actually processes the dragged object.
	 * @param data the data
	 * @param support the support
	 */
	void consume(T data, TransferHandler.TransferSupport support);
}
