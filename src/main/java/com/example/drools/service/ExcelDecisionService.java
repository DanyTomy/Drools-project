package com.example.drools.service;

import com.example.drools.model.DecisionResponse;
import com.example.drools.model.Person;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.drools.decisiontable.InputType;
import org.drools.decisiontable.SpreadsheetCompiler;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ExcelDecisionService {
    
    private static final Logger logger = LoggerFactory.getLogger(ExcelDecisionService.class);
    
    public DecisionResponse processExcelDecisionTable(MultipartFile file, Person person) throws IOException {
        logger.info("Processing Excel decision table for person: {}", person);
        
        try (InputStream inputStream = file.getInputStream()) {
            // Compile Excel to DRL
            SpreadsheetCompiler compiler = new SpreadsheetCompiler();
            String drl = compiler.compile(inputStream, InputType.XLS);
            logger.debug("Generated DRL from Excel:\n{}", drl);
            
            // Create KieSession from generated DRL
            KieServices kieServices = KieServices.Factory.get();
            KieFileSystem kieFileSystem = kieServices.newKieFileSystem();
            kieFileSystem.write("src/main/resources/dynamic-rules.drl", drl);
            
            KieBuilder kieBuilder = kieServices.newKieBuilder(kieFileSystem);
            kieBuilder.buildAll();
            
            if (kieBuilder.getResults().hasMessages()) {
                logger.warn("Dynamic rules build messages: {}", kieBuilder.getResults().getMessages());
            }
            
            KieContainer kieContainer = kieServices.newKieContainer(
                kieServices.getRepository().getDefaultReleaseId());
            KieSession kieSession = kieContainer.newKieSession();
            
            try {
                // Insert the person object and fire rules
                kieSession.insert(person);
                int rulesFired = kieSession.fireAllRules();
                logger.info("Excel rules fired: {}", rulesFired);
                
                DecisionResponse response = new DecisionResponse(
                    person.getApproved() != null ? person.getApproved() : false,
                    person.getReason() != null ? person.getReason() : "Excel decision processed",
                    "EXCEL_DECISION_TABLE"
                );
                response.setProcessedData(person);
                
                return response;
                
            } finally {
                kieSession.dispose();
            }
        }
    }
    
    public Map<String, Object> readExcelData(MultipartFile file) throws IOException {
        logger.info("Reading Excel data from file: {}", file.getOriginalFilename());
        
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        
        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            // Read headers from first row
            Row headerRow = sheet.getRow(0);
            List<String> headers = new ArrayList<>();
            
            if (headerRow != null) {
                for (Cell cell : headerRow) {
                    headers.add(getCellValueAsString(cell));
                }
            }
            
            // Read data rows
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row != null) {
                    Map<String, Object> rowData = new HashMap<>();
                    
                    for (int cellIndex = 0; cellIndex < headers.size() && cellIndex < row.getLastCellNum(); cellIndex++) {
                        Cell cell = row.getCell(cellIndex);
                        String header = headers.get(cellIndex);
                        Object value = getCellValue(cell);
                        rowData.put(header, value);
                    }
                    
                    rows.add(rowData);
                }
            }
            
            result.put("headers", headers);
            result.put("data", rows);
            result.put("totalRows", rows.size());
            
            return result;
        }
    }
    
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
    
    private Object getCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue();
                } else {
                    return cell.getNumericCellValue();
                }
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }
    }
    
    /**
     * Validate Excel decision table format using Drools SpreadsheetCompiler
     * @param file Excel file to validate
     * @return Map containing validation results
     */
    public Map<String, Object> validateExcelFormat(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            logger.info("Validating Excel decision table format for file: {}", file.getOriginalFilename());
            
            // Use Drools SpreadsheetCompiler to validate the Excel format
            SpreadsheetCompiler compiler = new SpreadsheetCompiler();
            String drlOutput = compiler.compile(file.getInputStream(), InputType.XLS);
            
            // If compilation succeeds, the format is valid
            result.put("valid", true);
            result.put("message", "Excel decision table format is valid");
            result.put("generatedDRL", drlOutput);
            
            logger.info("Excel validation successful for: {}", file.getOriginalFilename());
            
        } catch (Exception e) {
            logger.error("Excel validation failed for file: {}", file.getOriginalFilename(), e);
            result.put("valid", false);
            result.put("message", "Excel validation failed: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            result.put("detailedError", e.toString());
        }
        
        return result;
    }
    
    /**
     * Validate Excel file from classpath (for validation.xlsx)
     * @param resourcePath Path to Excel file in classpath (e.g., "decision-tables/validation.xlsx")
     * @return Map containing validation results
     */
    public Map<String, Object> validateClasspathExcel(String resourcePath) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            logger.info("Validating classpath Excel decision table: {}", resourcePath);
            
            // Load from classpath
            InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream(resourcePath);
            if (inputStream == null) {
                result.put("valid", false);
                result.put("message", "Excel file not found in classpath: " + resourcePath);
                return result;
            }
            
            // Use Drools SpreadsheetCompiler to validate
            SpreadsheetCompiler compiler = new SpreadsheetCompiler();
            String drlOutput = compiler.compile(inputStream, InputType.XLS);
            
            result.put("valid", true);
            result.put("message", "Excel decision table format is valid");
            result.put("generatedDRL", drlOutput);
            result.put("filePath", resourcePath);
            
            logger.info("Classpath Excel validation successful for: {}", resourcePath);
            
        } catch (Exception e) {
            logger.error("Classpath Excel validation failed for: {}", resourcePath, e);
            result.put("valid", false);
            result.put("message", "Excel validation failed: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            result.put("detailedError", e.toString());
            result.put("filePath", resourcePath);
        }
        
        return result;
    }

    /**
     * Validate a Person object using validation.xlsx decision table
     * @param person Person to validate
     * @return DecisionResponse with validation result
     */
    public DecisionResponse validatePersonData(Person person) {
        logger.info("Validating person data using validation.xlsx: {}", person);
        
        try {
            // Create a KieSession for validation rules (this would use validation.xlsx when enabled)
            KieServices kieServices = KieServices.Factory.get();
            KieContainer kieContainer = kieServices.getKieClasspathContainer();
            KieSession kieSession = kieContainer.newKieSession();
            
            // Insert the person object
            kieSession.insert(person);
            
            // Fire rules
            kieSession.fireAllRules();
            kieSession.dispose();
            
            // Create response based on validation results
            DecisionResponse response = new DecisionResponse();
            response.setApproved(person.getApproved());
            response.setReason("Validation completed. Approved: " + person.getApproved());
            response.setProcessedData(person);
            
            logger.info("Validation completed for: {}", person.getName());
            return response;
            
        } catch (Exception e) {
            logger.error("Error validating person data", e);
            DecisionResponse response = new DecisionResponse();
            response.setApproved(false);
            response.setReason("Validation failed: " + e.getMessage());
            response.setProcessedData(person);
            return response;
        }
    }
}