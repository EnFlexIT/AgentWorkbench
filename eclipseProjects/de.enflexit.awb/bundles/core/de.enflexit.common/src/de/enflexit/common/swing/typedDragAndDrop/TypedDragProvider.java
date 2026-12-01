package de.enflexit.common.swing.typedDragAndDrop;

import java.awt.Image;

import javax.swing.JComponent;

public interface TypedDragProvider<T> {
	
	/**
	 * This method has to return the dragable object (null if there is nothing to drag)
	 * @param source the source
	 * @return the drag data
	 */
	public T getDragData(JComponent source);
	
	/**
	 * Implement this method to provide an image during drag.
	 * @param data the data
	 * @return the drag image
	 */
	public default Image getDragImage(T data) {
		return null;
	}
	
	/**
	 * Implement this method if you want to perform something on drag start.
	 * @param draggedObject the dragged object
	 */
	default void dragStarted(T draggedObject) {}

	/**
	 * Implement this method if you want to perform something on drag end.
	 * @param draggedObject the dragged object
	 * @param success the success
	 */
	default void dragFinished(T draggedObject, boolean success) {}
}
