package com.labpro.model.entity;

import com.labpro.exception.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CustomsInformationTest {

    private CustomsInformation customsInfo;
    private String validTaxCode = "TAX123";
    private Path tempPdfFile;

    @TempDir
    Path tempDir; // JUnit Jupiter annotation for temporary directory

    @BeforeEach
    void setUp() throws IOException {
        // Create a temporary valid PDF file for testing
        tempPdfFile = Files.createTempFile(tempDir, "test_customs_doc", ".pdf");
        Files.write(tempPdfFile, "This is a dummy PDF content.".getBytes()); // Write some content

        customsInfo = new CustomsInformation(validTaxCode, tempPdfFile.toString());
    }

    @Test
    @DisplayName("Constructor and Getters - Valid Data")
    void testConstructorAndGetters_ValidData() {
        assertEquals(validTaxCode, customsInfo.getTaxCode());
        assertEquals(tempPdfFile.toString(), customsInfo.getTaxDocumentPath());
    }

    @Test
    @DisplayName("Setters - Valid Data")
    void testSetters_ValidData() throws IOException {
        String newTaxCode = "NEWTAX";
        Path newTempPdf = Files.createTempFile(tempDir, "new_doc", ".pdf");
        Files.write(newTempPdf, "New PDF".getBytes());

        customsInfo.setTaxCode(newTaxCode);
        customsInfo.setTaxDocumentPath(newTempPdf.toString());

        assertEquals(newTaxCode, customsInfo.getTaxCode());
        assertEquals(newTempPdf.toString(), customsInfo.getTaxDocumentPath());
    }

    @Test
    @DisplayName("Validation - Valid Information")
    void testValidation_ValidInformation() {
        assertDoesNotThrow(() -> customsInfo.validate());
    }

    @Test
    @DisplayName("Validation - Null Tax Code")
    void testValidation_NullTaxCode() {
        customsInfo.setTaxCode(null);
        ValidationException exception = assertThrows(ValidationException.class, () ->
            customsInfo.validate()
        );
        assertEquals("Tax code cannot be empty.", exception.getUserMessage());
    }

    @Test
    @DisplayName("Validation - Empty Tax Code")
    void testValidation_EmptyTaxCode() {
        customsInfo.setTaxCode("   ");
        ValidationException exception = assertThrows(ValidationException.class, () ->
            customsInfo.validate()
        );
        assertEquals("Tax code cannot be empty.", exception.getUserMessage());
    }

    @Test
    @DisplayName("Validation - Null Tax Document Path")
    void testValidation_NullTaxDocumentPath() {
        customsInfo.setTaxDocumentPath(null);
         ValidationException exception = assertThrows(ValidationException.class, () ->
            customsInfo.validate()
        );
        assertEquals("Tax document path cannot be empty for customs information.", exception.getUserMessage());
    }
    
    @Test
    @DisplayName("Validation - Empty Tax Document Path")
    void testValidation_EmptyTaxDocumentPath() {
        customsInfo.setTaxDocumentPath("  ");
         ValidationException exception = assertThrows(ValidationException.class, () ->
            customsInfo.validate()
        );
        assertEquals("Tax document path cannot be empty for customs information.", exception.getUserMessage());
    }


    @Test
    @DisplayName("Validation - Non-Existent Tax Document Path")
    void testValidation_NonExistentTaxDocumentPath() {
        customsInfo.setTaxDocumentPath(tempDir.resolve("nonexistent.pdf").toString());
        ValidationException exception = assertThrows(ValidationException.class, () ->
            customsInfo.validate()
        );
        assertTrue(exception.getUserMessage().contains("Tax document path does not point to an existing file"));
    }

    @Test
    @DisplayName("Validation - Tax Document Path is Directory")
    void testValidation_TaxDocumentPathIsDirectory() throws IOException {
        Path tempDirectory = Files.createDirectory(tempDir.resolve("docs_dir"));
        customsInfo.setTaxDocumentPath(tempDirectory.toString());
        ValidationException exception = assertThrows(ValidationException.class, () ->
            customsInfo.validate()
        );
        assertTrue(exception.getUserMessage().contains("Tax document path does not point to a file"));
    }

    @Test
    @DisplayName("Validation - Tax Document Not PDF")
    void testValidation_TaxDocumentNotPdf() throws IOException {
        Path tempTxtFile = Files.createTempFile(tempDir, "document", ".txt");
        customsInfo.setTaxDocumentPath(tempTxtFile.toString());
        ValidationException exception = assertThrows(ValidationException.class, () ->
            customsInfo.validate()
        );
        assertTrue(exception.getUserMessage().contains("Tax document must be a PDF file"));
    }

    @Test
    @DisplayName("Equals and HashCode - Same Object")
    void testEqualsAndHashCode_SameObject() {
        assertEquals(customsInfo, customsInfo);
        assertEquals(customsInfo.hashCode(), customsInfo.hashCode());
    }

    @Test
    @DisplayName("Equals and HashCode - Equal Objects")
    void testEqualsAndHashCode_EqualObjects() {
        CustomsInformation customsInfo2 = new CustomsInformation(validTaxCode, tempPdfFile.toString());
        assertEquals(customsInfo, customsInfo2);
        assertEquals(customsInfo.hashCode(), customsInfo2.hashCode());
    }

    @Test
    @DisplayName("Equals - Different Tax Code")
    void testEquals_DifferentTaxCode() {
        CustomsInformation customsInfo2 = new CustomsInformation("OTHERTAX", tempPdfFile.toString());
        assertNotEquals(customsInfo, customsInfo2);
    }

    @Test
    @DisplayName("Equals - Different Document Path")
    void testEquals_DifferentDocumentPath() throws IOException {
        Path otherPdf = Files.createTempFile(tempDir, "other_doc", ".pdf");
        CustomsInformation customsInfo2 = new CustomsInformation(validTaxCode, otherPdf.toString());
        assertNotEquals(customsInfo, customsInfo2);
    }

    @Test
    @DisplayName("Equals - Null Object")
    void testEquals_NullObject() {
        assertNotEquals(null, customsInfo);
    }

    @Test
    @DisplayName("Equals - Different Class")
    void testEquals_DifferentClass() {
        assertNotEquals(customsInfo, new Object());
    }

    @Test
    @DisplayName("ToString Method")
    void testToString() {
        String expectedString = "CustomsInformation{" +
               "taxCode='" + validTaxCode + '\'' +
               ", taxDocumentPath='" + tempPdfFile.toString() + '\'' +
               '}';
        assertEquals(expectedString, customsInfo.toString());
    }

    @AfterEach
    void tearDown() throws IOException {
        // tempPdfFile might be null if setUp failed early, but Files.deleteIfExists handles it.
        Files.deleteIfExists(tempPdfFile);
    }
}