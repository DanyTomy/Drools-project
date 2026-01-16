package com.example.drools.controller;

import com.example.drools.model.DecisionResponse;
import com.example.drools.model.Person;
import com.example.drools.service.ExcelDecisionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/excel")
@CrossOrigin(origins = "*")
public class ExcelDecisionController {
    
    private static final Logger logger = LoggerFactory.getLogger(ExcelDecisionController.class);
    
    @Autowired
    private ExcelDecisionService excelDecisionService;
    
    @PostMapping("/decision/evaluate")
    public ResponseEntity<?> evaluateWithExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") String name,
            @RequestParam("age") Integer age,
            @RequestParam("income") Double income) {
        
        logger.info("Received Excel decision evaluation request for: {}", name);
        
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("Excel file is required");
            }
            
            Person person = new Person(name, age, income);
            DecisionResponse response = excelDecisionService.processExcelDecisionTable(file, person);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error processing Excel decision table", e);
            DecisionResponse errorResponse = new DecisionResponse(
                false, 
                "Error processing Excel file: " + e.getMessage(), 
                "EXCEL_ERROR"
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/read")
    public ResponseEntity<?> readExcelData(@RequestParam("file") MultipartFile file) {
        logger.info("Reading Excel data from file: {}", file.getOriginalFilename());
        
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("Excel file is required");
            }
            
            Map<String, Object> data = excelDecisionService.readExcelData(file);
            return ResponseEntity.ok(data);
            
        } catch (Exception e) {
            logger.error("Error reading Excel file", e);
            return ResponseEntity.badRequest().body("Error reading Excel file: " + e.getMessage());
        }
    }
    
    @PostMapping("/validate")
    public ResponseEntity<?> validatePerson(@RequestBody Person person) {
        
        logger.info("Received validation request for person: {}", person.getName());
        
        try {
            DecisionResponse response = excelDecisionService.validatePersonData(person);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error validating person data", e);
            DecisionResponse errorResponse = new DecisionResponse(
                false, 
                "Validation error: " + e.getMessage(), 
                "VALIDATION_ERROR"
            );
            return ResponseEntity.ok(errorResponse);
        }
    }
    
    @PostMapping("/validate-excel-format")
    public ResponseEntity<?> validateExcelFormat(@RequestParam("file") MultipartFile file) {
        
        logger.info("Received Excel format validation request for file: {}", file.getOriginalFilename());
        
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("Excel file is required");
            }
            
            Map<String, Object> result = excelDecisionService.validateExcelFormat(file);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("Error validating Excel format", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("valid", false);
            errorResponse.put("message", "Validation error: " + e.getMessage());
            return ResponseEntity.ok(errorResponse);
        }
    }
    
    @GetMapping("/validate-validation-xlsx")
    public ResponseEntity<?> validateValidationXlsx() {
        
        logger.info("Validating validation.xlsx from classpath");
        
        try {
            Map<String, Object> result = excelDecisionService.validateClasspathExcel("decision-tables/validation.xlsx");
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("Error validating validation.xlsx", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("valid", false);
            errorResponse.put("message", "Validation error: " + e.getMessage());
            return ResponseEntity.ok(errorResponse);
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Excel decision service is running");
    }
}