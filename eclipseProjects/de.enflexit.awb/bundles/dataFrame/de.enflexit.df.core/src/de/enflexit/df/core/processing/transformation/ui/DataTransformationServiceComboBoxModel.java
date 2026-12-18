package de.enflexit.df.core.processing.transformation.ui;

import javax.swing.DefaultComboBoxModel;

import de.enflexit.df.core.processing.transformation.DataTransformationService;


/**
 * A ComboBox model for selecting {@link DataTransformationService}s, allowing category headers and preventing them from being selected. 
 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class DataTransformationServiceComboBoxModel extends DefaultComboBoxModel<Object> {
	
	private static final long serialVersionUID = -3537927815447508188L;
	
	/* (non-Javadoc)
	 * @see javax.swing.DefaultComboBoxModel#setSelectedItem(java.lang.Object)
	 */
	@Override
	public void setSelectedItem(Object item) {
		
		// --- Prevent category headers from being selected ---------
		if (item instanceof DataTransformationService == false) {
			return;
		}
		super.setSelectedItem(item);
	}

//	/**
//	 * The Class DataTransformationComboBoxEntry.
//	 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
//	 */
//	public abstract class DataTransformationComboBoxWrapper {
//		
//		public abstract String getLabel();
//		
//		@Override
//		public String toString() {
//			return this.getLabel();
//		}
//	}
	
	/**
	 * Gets the selected service.
	 * @return the selected service
	 */
	public DataTransformationService getSelectedService() {
		if (this.getSelectedItem() instanceof DataTransformationService service) {
			return service;
		} else {
			return null;
		}
	}
	
//	/**
//	 * A ComboBox entry for an actual {@link DataTransformationService} implementation. 
//	 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
//	 */
//	public class ComboBoxEntryForTransformationService extends DataTransformationComboBoxWrapper {
//		
//		private final DataTransformationService dataTransformationService;
//
//		/**
//		 * Instantiates a new combo box entry for transformation service.
//		 * @param dataTransformationService the data transformation service
//		 */
//		public ComboBoxEntryForTransformationService(DataTransformationService dataTransformationService) {
//			this.dataTransformationService = dataTransformationService;
//		}
//		
//		/**
//		 * Gets the data transformation service.
//		 * @return the data transformation service
//		 */
//		public DataTransformationService getDataTransformationService() {
//			return dataTransformationService;
//		}
//
//		/* (non-Javadoc)
//		 * @see de.enflexit.df.core.processing.transformation.ui.DataTransformationServiceComboBoxModel.DataTransformationComboBoxEntry#getLabel()
//		 */
//		@Override
//		public String getLabel() {
//			return this.dataTransformationService.getName();
//		}
//		
//	}
//	
//	/**
//	 * A ComboBox entry for a service category.
//	 * @author Nils Loose - SOFTEC - Paluno - University of Duisburg-Essen
//	 */
//	public class ComboBoxEntryForCategoryHeader extends DataTransformationComboBoxWrapper {
//		
//		private final String categoryName;
//
//		/**
//		 * Instantiates a new combo box entry for category header.
//		 * @param categoryName the category name
//		 */
//		public ComboBoxEntryForCategoryHeader(String categoryName) {
//			this.categoryName = categoryName;
//		}
//
//		/* (non-Javadoc)
//		 * @see de.enflexit.df.core.processing.transformation.ui.DataTransformationServiceComboBoxModel.DataTransformationComboBoxWrapper#getLabel()
//		 */
//		@Override
//		public String getLabel() {
//			return categoryName;
//		}
//		
//	}
	
	
}
