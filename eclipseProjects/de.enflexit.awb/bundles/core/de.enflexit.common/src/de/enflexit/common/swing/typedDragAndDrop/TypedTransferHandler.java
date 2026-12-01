package de.enflexit.common.swing.typedDragAndDrop;

import java.awt.Image;
import java.awt.Point;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;

import javax.swing.JComponent;
import javax.swing.TransferHandler;

public class TypedTransferHandler<T> extends TransferHandler {
	
	private static final long serialVersionUID = -7115166992120293698L;
	
	private final Class<T> type;
    private final DataFlavor flavor;
    private final TypedDragProvider<T> provider;	// null -> no drag provider
    private final TypedDropConsumer<T> consumer;	// null -> no drop consumer

	/**
	 * Instantiates a new typed transfer handler.
	 * @param type the type
	 * @param provider the provider
	 * @param consumer the consumer
	 */
	private TypedTransferHandler(Class<T> type, TypedDragProvider<T> provider, TypedDropConsumer<T> consumer) {
		this.type = type;
		this.provider = provider;
		this.consumer = consumer;
		try {
			this.flavor = new DataFlavor(DataFlavor.javaJVMLocalObjectMimeType + ";class=" + type.getName(), type.getSimpleName(), type.getClassLoader());
		} catch (ClassNotFoundException e) {
			throw new IllegalStateException(e);
		}
	}
	
	/**
	 * Creates a new {@link TypedTransferHandler} for a component that acts as drag source.
	 * @param <T> the generic type
	 * @param type the type
	 * @param provider the provider
	 * @return the typed transfer handler
	 */
	public static <T> TypedTransferHandler<T> source(Class<T> type, TypedDragProvider<T> provider) {
		return new TypedTransferHandler<>(type, provider, null);
	}

	/**
	 * Creates a new {@link TypedTransferHandler} for a component that acts as drop target.
	 * @param <T> the generic type
	 * @param type the type
	 * @param consumer the consumer
	 * @return the typed transfer handler
	 */
	public static <T> TypedTransferHandler<T> target(Class<T> type, TypedDropConsumer<T> consumer) {
		return new TypedTransferHandler<>(type, null, consumer);
	}

	/**
	 * Creates a new {@link TypedTransferHandler} for a component that acts in both roles.
	 * @param <T> the generic type
	 * @param type the type
	 * @param provider the provider
	 * @param consumer the consumer
	 * @return the typed transfer handler
	 */
	public static <T> TypedTransferHandler<T> both(Class<T> type, TypedDragProvider<T> provider, TypedDropConsumer<T> consumer) {
		return new TypedTransferHandler<>(type, provider, consumer);
	}
	
	// ------------------------------------------
	// ---  Drag source side --------------------
	
	/* (non-Javadoc)
	 * @see javax.swing.TransferHandler#getSourceActions(javax.swing.JComponent)
	 */
	@Override
    public int getSourceActions(JComponent c) {
        return provider == null ? NONE : COPY_OR_MOVE;
    }

    /* (non-Javadoc)
     * @see javax.swing.TransferHandler#createTransferable(javax.swing.JComponent)
     */
    @Override
    protected Transferable createTransferable(JComponent c) {
        T data = provider.getDragData(c);
        if (data == null) return null;			// nothing to drag
        provider.dragStarted(data);
        Image img = provider.getDragImage(data);
        if (img != null) {
            setDragImage(img);
            setDragImageOffset(new Point(-10, -10));
        }
        
        return new Transferable() {
            @Override
        	public DataFlavor[] getTransferDataFlavors() {
            	return new DataFlavor[]{flavor};
            }
            
            @Override
            public boolean isDataFlavorSupported(DataFlavor f) {
            	return flavor.equals(f);
            }
            @Override
            public Object getTransferData(DataFlavor f) throws UnsupportedFlavorException {
                if (!isDataFlavorSupported(f)) throw new UnsupportedFlavorException(f);
                return data;
            }
        };
    }
    
    @Override
    protected void exportDone(JComponent source, Transferable transferable, int action) {
    	if (provider != null) {
            try {
                @SuppressWarnings("unchecked")
                T draggedObject = (T) transferable.getTransferData(flavor);
                provider.dragFinished(draggedObject, action != NONE);
            } catch (Exception ignored) { }
        }
    }
    
    // ------------------------------------------
    // --- Drop target side ---------------------
    
	/* (non-Javadoc)
     * @see javax.swing.TransferHandler#canImport(javax.swing.TransferHandler.TransferSupport)
     */
    @Override
	public boolean canImport(TransferSupport transferSupport) {
		if (consumer == null || transferSupport.isDataFlavorSupported(flavor)==false)
			return false;
		T data = extract(transferSupport);
		// Falls die Daten während des Drags nicht lesbar sind, nur nach Typ entscheiden
		return data == null || consumer.accepts(data, transferSupport);
	}

	/* (non-Javadoc)
	 * @see javax.swing.TransferHandler#importData(javax.swing.TransferHandler.TransferSupport)
	 */
	@Override
	public boolean importData(TransferSupport transferSupport) {
		if (!canImport(transferSupport))
			return false;
		T data = extract(transferSupport);
		if (data == null)
			return false;
		consumer.consume(data, transferSupport);
		return true;
	}

	/**
	 * Extracts the transfered object.
	 * @param transferSupport the transfer support
	 * @return the t
	 */
	private T extract(TransferSupport transferSupport) {
		try {
			return type.cast(transferSupport.getTransferable().getTransferData(flavor));
		} catch (Exception e) { // UnsupportedFlavor, IO, InvalidDnDOperation
			return null;
		}
	}

}
