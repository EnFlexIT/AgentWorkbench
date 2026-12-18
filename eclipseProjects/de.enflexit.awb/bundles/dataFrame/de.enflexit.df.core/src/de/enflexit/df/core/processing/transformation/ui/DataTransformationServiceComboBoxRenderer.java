package de.enflexit.df.core.processing.transformation.ui;

import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import javax.swing.border.Border;

import de.enflexit.df.core.processing.transformation.DataTransformationService;

/**
 * The Class DataTransformationServiceComboBoxRenderer.
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class DataTransformationServiceComboBoxRenderer extends DefaultListCellRenderer {

	private static final long serialVersionUID = 7092365231301080342L;
	
	private final Font headerFont;
	
	private final Border headerBorder;
    private final Border entryBorder;
	
	/**
	 * Instantiates a new data transformation service combo box renderer.
	 */
	public DataTransformationServiceComboBoxRenderer() {
		// --- Define how to display category headers -----
        headerFont = getFont().deriveFont(Font.BOLD);
        headerBorder = BorderFactory.createEmptyBorder(2, 4, 2, 4);
        entryBorder = BorderFactory.createEmptyBorder(2, 20, 2, 4);
    }
	
	/* (non-Javadoc)
	 * @see javax.swing.DefaultListCellRenderer#getListCellRendererComponent(javax.swing.JList, java.lang.Object, int, boolean, boolean)
	 */
	public Component getListCellRendererComponent(JList<?> list, Object item, int index, boolean isSelected, boolean cellHasFocus) {

		super.getListCellRendererComponent(list, item, index, isSelected, cellHasFocus);
		
		// --- Adjust renderer content according to the actual item -----------
		if (item==null) {
			// --- Null entry, show placeholder text --------------------------
			this.setText("--- Please Select ---");
		} else if (item instanceof DataTransformationService dtService) {
			// --- Service, show the service name -----------------------------
			this.setText(dtService.getName());
			this.setBorder(entryBorder);
		} else { 
			// --- Category header, show with different font, and remove selection highlighting. 
			this.setFont(headerFont);
			this.setBackground(list.getBackground());
			this.setForeground(list.getForeground());
			this.setBorder(headerBorder);
		}

		return this;
	}

}
