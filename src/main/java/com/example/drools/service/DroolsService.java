package com.example.drools.service;

import com.example.drools.model.DecisionResponse;
import com.example.drools.model.Person;
import com.example.drools.model.Order;
import com.example.drools.model.Data;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DroolsService {
    
    private static final Logger logger = LoggerFactory.getLogger(DroolsService.class);
    
    @Autowired
    private KieContainer kieContainer;
    
    public DecisionResponse processLoanApplication(Person person) {
        logger.info("Processing loan application for: {}", person);
        
        // Step 1: Assign credit score if not present
        if (person.getCreditScore() == null || person.getCreditScore().isEmpty()) {
            assignCreditScore(person);
            logger.info("Credit score assigned: {}", person.getCreditScore());
        }
        
        // Step 2: Determine loan approval
        processLoanApproval(person);
        logger.info("Loan approval status: {}", person.getApproved());
        
        // Step 3: If approved, determine interest rate
        if (person.getApproved() != null && person.getApproved()) {
            processInterestRate(person);
            logger.info("Interest rate assigned: {}", person.getInterestRate());
        }
        
        // Create final response with dynamic decision type detection
        DecisionResponse response = new DecisionResponse(
            person.getApproved() != null ? person.getApproved() : false,
            person.getReason() != null ? person.getReason() : "No decision made",
            "DEFAULT"
        );
        response.setProcessedData(person);
        return response;
    }
    
    private void assignCreditScore(Person person) {
        KieSession kieSession = kieContainer.newKieSession();
        try {
            kieSession.insert(person);
            int rulesFired = kieSession.fireAllRules();
            logger.info("✅ Credit score rules fired: {} rules for: {}", rulesFired, person.getName());
            if (rulesFired == 0) {
                logger.warn("❌ NO credit score rules fired - check CSV format!");
            }
        } finally {
            kieSession.dispose();
        }
    }
    
    private void processLoanApproval(Person person) {
        KieSession kieSession = kieContainer.newKieSession();
        try {
            kieSession.insert(person);
            int rulesFired = kieSession.fireAllRules();
            logger.info("✅ Loan approval rules fired: {} rules for: {}", rulesFired, person.getName());
            if (rulesFired == 0) {
                logger.warn("❌ NO loan approval rules fired - check CSV format!");
            }
        } finally {
            kieSession.dispose();
        }
    }
    
    public Order processOrder(Order order) {
        return processOrder(order, null);
    }

    public Order processOrder(Order order, String agendaGroup) {
        KieSession kieSession = kieContainer.newKieSession();
        try {
            kieSession.insert(order);
            
            // Set agenda group focus if specified
            if (agendaGroup != null && !agendaGroup.isEmpty()) {
                // Handle multiple agenda groups separated by commas
                String[] agendaGroups = agendaGroup.split(",");
                for (String group : agendaGroups) {
                    String trimmedGroup = group.trim();
                    kieSession.getAgenda().getAgendaGroup(trimmedGroup).setFocus();
                    logger.info("Setting focus to agenda group: {}", trimmedGroup);
                }
            }
            
            int rulesFired = kieSession.fireAllRules();
            logger.info("✅ Order processing rules fired: {} rules for: {}", rulesFired, order.getName());
            if (rulesFired == 0) {
                logger.warn("❌ NO order processing rules fired - check Excel format and agenda group!");
            }
            return order;
        } catch (Exception e) {
            logger.error("Error processing order: {}", e.getMessage());
            throw e;
        } finally {
            kieSession.dispose();
        }
    }


    private void processInterestRate(Person person) {
        KieSession kieSession = kieContainer.newKieSession();
        try {
            kieSession.insert(person);
            int rulesFired = kieSession.fireAllRules();
            logger.info("✅ Interest rate rules fired: {} rules for: {}", rulesFired, person.getName());
            if (rulesFired == 0) {
                logger.warn("❌ NO interest rate rules fired - check CSV format!");
            }
        } finally {
            kieSession.dispose();
        }
    }
    public DecisionResponse processWithCustomRules(Object data, String ruleName) {
        logger.info("Processing data with custom rules: {}", ruleName);
        
        KieSession kieSession = kieContainer.newKieSession();
        
        try {
            kieSession.insert(data);
            
            // Fire rules with specific agenda group if needed
            if (ruleName != null && !ruleName.isEmpty()) {
                kieSession.getAgenda().getAgendaGroup(ruleName).setFocus();
            }
            
            int rulesFired = kieSession.fireAllRules();
            logger.info("Custom rules fired: {}", rulesFired);
            
            return new DecisionResponse(true, "Custom rules processed", "CUSTOM_RULES");
            
        } finally {
            kieSession.dispose();
        }
    }

    /**
     * Process dynamic data using XPath operations
     * Supports any JSON structure with agenda groups
     */
    public Data processDynamicData(Data data, String agendaGroup) {
        logger.info("Processing dynamic data with agenda group: {}", agendaGroup);
        logger.debug("Input data: {}", data);
        
        KieSession kieSession = kieContainer.newKieSession();
        try {
            kieSession.insert(data);
            
            // Set agenda group focus if specified
            if (agendaGroup != null && !agendaGroup.isEmpty()) {
                // Handle multiple agenda groups separated by commas
                String[] agendaGroups = agendaGroup.split(",");
                for (String group : agendaGroups) {
                    String trimmedGroup = group.trim();
                    kieSession.getAgenda().getAgendaGroup(trimmedGroup).setFocus();
                    logger.info("Setting focus to agenda group: {}", trimmedGroup);
                }
            }
            
            int rulesFired = kieSession.fireAllRules();
            logger.info("✅ Dynamic rules fired: {} rules", rulesFired);
            logger.debug("Output data: {}", data);
            
            if (rulesFired == 0) {
                logger.warn("❌ NO dynamic rules fired - check DRL format and agenda group!");
            }
            
            return data;
        } catch (Exception e) {
            logger.error("Error processing dynamic data: {}", e.getMessage());
            throw e;
        } finally {
            kieSession.dispose();
        }
    }
}