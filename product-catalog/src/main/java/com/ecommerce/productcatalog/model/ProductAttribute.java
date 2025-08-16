package com.ecommerce.productcatalog.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * Product attribute entity for storing dynamic product properties and specifications.
 * This class represents various attributes that can be assigned to products,
 * allowing for flexible product specification storage.
 */
@Entity
@Table(name = "product_attributes", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "name"}))
public class ProductAttribute extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "value")
    private String value;

    @Column(name = "data_type")
    private String dataType;
    
    @Column(name = "type")
    private String type;

    @NotNull
    @Column(name = "display_order")
    private Integer displayOrder;

    /**
     * Default constructor for JPA
     */
    public ProductAttribute() {
    }

    /**
     * Creates a product attribute with required fields
     *
     * @param name         the attribute name
     * @param value        the attribute value
     * @param displayOrder the display order for sorting attributes
     */
    public ProductAttribute(String name, String value, Integer displayOrder) {
        this.name = name;
        this.value = value;
        this.displayOrder = displayOrder;
    }

    /**
     * Creates a product attribute with all fields
     *
     * @param product      the associated product
     * @param name         the attribute name
     * @param value        the attribute value
     * @param dataType     the data type of the value
     * @param type         the type of the attribute
     * @param displayOrder the display order for sorting attributes
     */
    public ProductAttribute(Product product, String name, String value, String dataType, String type, Integer displayOrder) {
        this.product = product;
        this.name = name;
        this.value = value;
        this.dataType = dataType;
        this.type = type;
        this.displayOrder = displayOrder;
    }

    /**
     * Get the product to which this attribute belongs
     *
     * @return the associated product
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Set the product to which this attribute belongs
     *
     * @param product the product to associate with this attribute
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Get the attribute name
     *
     * @return the name of the attribute
     */
    public String getName() {
        return name;
    }

    /**
     * Set the attribute name
     *
     * @param name the name to set for this attribute
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get the attribute value
     *
     * @return the value of the attribute
     */
    public String getValue() {
        return value;
    }

    /**
     * Set the attribute value
     *
     * @param value the value to set for this attribute
     */
    public void setValue(String value) {
        this.value = value;
    }

    /**
     * Get the data type of the attribute value
     *
     * @return the data type string (e.g., "string", "number", "boolean")
     */
    public String getDataType() {
        return dataType;
    }

    /**
     * Set the data type of the attribute value
     *
     * @param dataType the data type to set
     */
    public void setDataType(String dataType) {
        this.dataType = dataType;
    }
    
    /**
     * Get the attribute type
     *
     * @return the type of the attribute (e.g., "Technical", "General", "Feature")
     */
    public String getType() {
        return type;
    }

    /**
     * Set the attribute type
     *
     * @param type the type to set
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Get the display order of this attribute
     *
     * @return the display order integer
     */
    public Integer getDisplayOrder() {
        return displayOrder;
    }

    /**
     * Set the display order of this attribute
     *
     * @param displayOrder the display order to set
     */
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    /**
     * Convenience method to check if this attribute has a value
     *
     * @return true if the attribute has a non-null, non-empty value
     */
    public boolean hasValue() {
        return value != null && !value.isEmpty();
    }

    /**
     * Convenience method to parse the attribute value according to its data type
     *
     * @return the parsed value as an Object
     */
    public Object getParsedValue() {
        if (value == null) {
            return null;
        }

        try {
            if ("number".equalsIgnoreCase(dataType)) {
                return Double.parseDouble(value);
            } else if ("integer".equalsIgnoreCase(dataType)) {
                return Integer.parseInt(value);
            } else if ("boolean".equalsIgnoreCase(dataType)) {
                return Boolean.parseBoolean(value);
            }
        } catch (NumberFormatException e) {
            // TODO: Add proper logging for parsing errors
            return value; // Return as string if parsing fails
        }

        // Default to string
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductAttribute)) return false;
        if (!super.equals(o)) return false;

        ProductAttribute that = (ProductAttribute) o;

        // If we have IDs, compare them
        if (this.getId() != null && that.getId() != null) {
            return this.getId().equals(that.getId());
        }

        // Otherwise compare product and name (which should be unique together)
        return (product != null && product.equals(that.product)) &&
               (name != null && name.equals(that.name));
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (product != null ? product.getId().hashCode() : 0);
        result = 31 * result + (name != null ? name.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "ProductAttribute{" +
                "id=" + getId() +
                ", productId=" + (product != null ? product.getId() : null) +
                ", name='" + name + '\'' +
                ", value='" + value + '\'' +
                ", dataType='" + dataType + '\'' +
                ", type='" + type + '\'' +
                ", displayOrder=" + displayOrder +
                '}';
    }
}