package com.labpro.model.entity;

import com.labpro.exception.ValidationException;

import java.io.File;
import java.util.Objects;

public class CustomsInformation {

    private String taxCode; // Kode pajak
    private String taxDocumentPath; // Path to the local PDF tax document

    public CustomsInformation() {
        // Default values can be null or empty strings initially
    }

    public CustomsInformation(String taxCode, String taxDocumentPath) {
        this.taxCode = taxCode;
        this.taxDocumentPath = taxDocumentPath;
    }

    // Getters
    public String getTaxCode() {
        return taxCode;
    }

    public String getTaxDocumentPath() {
        return taxDocumentPath;
    }

    // Setters
    public void setTaxCode(String taxCode) {
        this.taxCode = taxCode;
    }

    public void setTaxDocumentPath(String taxDocumentPath) {
        this.taxDocumentPath = taxDocumentPath;
    }

    public void validate() throws ValidationException {
        if (taxCode == null || taxCode.trim().isEmpty()) {
            throw new ValidationException("Tax code cannot be empty.");
        }

        if (taxDocumentPath != null && !taxDocumentPath.trim().isEmpty()) {
            File docFile = new File(taxDocumentPath);
            if (!docFile.exists()) {
                throw new ValidationException("Tax document path does not point to an existing file: " + taxDocumentPath);
            }
            if (!docFile.isFile()) {
                throw new ValidationException("Tax document path does not point to a file: " + taxDocumentPath);
            }
            if (!taxDocumentPath.toLowerCase().endsWith(".pdf")) {
                throw new ValidationException("Tax document must be a PDF file. Path: " + taxDocumentPath);
            }
        }
        else {
            throw new ValidationException("Tax document path cannot be empty for customs information.");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CustomsInformation that = (CustomsInformation) o;
        return Objects.equals(taxCode, that.taxCode) &&
               Objects.equals(taxDocumentPath, that.taxDocumentPath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taxCode, taxDocumentPath);
    }

    @Override
    public String toString() {
        return "CustomsInformation{" +
               "taxCode='" + taxCode + '\'' +
               ", taxDocumentPath='" + taxDocumentPath + '\'' +
               '}';
    }
}
