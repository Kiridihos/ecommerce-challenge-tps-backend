package com.ecommerce.backend.web.dto.product;

import com.ecommerce.backend.model.Product;
import org.hibernate.envers.DefaultRevisionEntity;
import org.hibernate.envers.RevisionType;

import java.util.Date;

public class ProductRevisionDTO {
    private Product product;
    private int revisionNumber;
    private Date revisionTimestamp;
    private RevisionType revisionType;

    public ProductRevisionDTO(Product product, DefaultRevisionEntity revisionEntity, RevisionType revisionType) {
        this.product = product;
        this.revisionNumber = revisionEntity.getId();
        this.revisionTimestamp = revisionEntity.getRevisionDate();
        this.revisionType = revisionType;
    }

    // Getters and setters
    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getRevisionNumber() {
        return revisionNumber;
    }

    public void setRevisionNumber(int revisionNumber) {
        this.revisionNumber = revisionNumber;
    }

    public Date getRevisionTimestamp() {
        return revisionTimestamp;
    }

    public void setRevisionTimestamp(Date revisionTimestamp) {
        this.revisionTimestamp = revisionTimestamp;
    }

    public RevisionType getRevisionType() {
        return revisionType;
    }

    public void setRevisionType(RevisionType revisionType) {
        this.revisionType = revisionType;
    }
}
