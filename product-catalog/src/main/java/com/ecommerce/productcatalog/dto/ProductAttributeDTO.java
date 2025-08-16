package com.ecommerce.productcatalog.dto;

/**
 * Data Transfer Object for product attribute information.
 * This DTO represents attribute data for products in the catalog system.
 * It contains attribute metadata such as name, value and data type.
 */
public class ProductAttributeDTO {

    // Unique identifier for the product attribute
    private Long id;
    
    // Name of the attribute (e.g., "Color", "Size", "Material")
    private String name;
    
    // Value of the attribute (e.g., "Red", "Large", "Cotton")
    private String value;
    
    // Data type of the attribute value (e.g., "String", "Number", "Boolean")
    private String dataType;
    
    // Type of the attribute (e.g., "Technical", "General", "Feature")
    private String type;
    
    /**
     * Default constructor for ProductAttributeDTO.
     */
    public ProductAttributeDTO() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Parameterized constructor for ProductAttributeDTO.
     * 
     * @param id Unique identifier for the attribute
     * @param name Name of the attribute
     * @param value Value of the attribute
     * @param dataType Data type of the attribute value
     * @param type Type of the attribute
     */
    public ProductAttributeDTO(Long id, String name, String value, String dataType, String type) {
        this.id = id;
        this.name = name;
        this.value = value;
        this.dataType = dataType;
        this.type = type;
    }
    
    /**
     * Returns the ID of this attribute.
     * 
     * @return the attribute's unique identifier
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets the ID of this attribute.
     * 
     * @param id the unique identifier to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Returns the name of this attribute.
     * 
     * @return the attribute name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Sets the name of this attribute.
     * 
     * @param name the attribute name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Returns the value of this attribute.
     * 
     * @return the attribute value
     */
    public String getValue() {
        // TODO: Consider validation based on dataType
        return value;
    }
    
    /**
     * Sets the value of this attribute.
     * 
     * @param value the attribute value to set
     */
    public void setValue(String value) {
        // FIXME: Add validation to ensure value matches the declared dataType
        this.value = value;
    }
    
    /**
     * Returns the data type of this attribute's value.
     * 
     * @return the attribute value's data type
     */
    public String getDataType() {
        return dataType;
    }
    
    /**
     * Sets the data type of this attribute's value.
     * 
     * @param dataType the attribute value's data type to set
     */
    public void setDataType(String dataType) {
        this.dataType = dataType;
    }
    
    /**
     * Returns the type of this attribute.
     * 
     * @return the attribute type
     */
    public String getType() {
        return type;
    }
    
    /**
     * Sets the type of this attribute.
     * 
     * @param type the attribute type to set
     */
    public void setType(String type) {
        this.type = type;
    }
    
    @Override
    public String toString() {
        return "ProductAttributeDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", value='" + value + '\'' +
                ", dataType='" + dataType + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        ProductAttributeDTO that = (ProductAttributeDTO) o;
        
        if (id != null ? !id.equals(that.id) : that.id != null) return false;
        if (name != null ? !name.equals(that.name) : that.name != null) return false;
        if (value != null ? !value.equals(that.value) : that.value != null) return false;
        if (dataType != null ? !dataType.equals(that.dataType) : that.dataType != null) return false;
        return type != null ? type.equals(that.type) : that.type == null;
    }
    
    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (name != null ? name.hashCode() : 0);
        result = 31 * result + (value != null ? value.hashCode() : 0);
        result = 31 * result + (dataType != null ? dataType.hashCode() : 0);
        result = 31 * result + (type != null ? type.hashCode() : 0);
        return result;
    }
}