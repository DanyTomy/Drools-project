package com.example.drools.controller;

import com.example.drools.model.DecisionResponse;
import com.example.drools.model.Person;
import com.example.drools.model.Order;
import com.example.drools.model.OrderWithAgendaRequest;
import com.example.drools.model.Data;
import com.example.drools.service.DroolsService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/drools")
@CrossOrigin(origins = "*")
public class DroolsController {
    
    private static final Logger logger = LoggerFactory.getLogger(DroolsController.class);
    
    @Autowired
    private DroolsService droolsService;
    
    @PostMapping("/loan/evaluate")
    public ResponseEntity<DecisionResponse> evaluateLoan(@Valid @RequestBody Person person) {
        logger.info("Received loan evaluation request for: {}", person.getName());
        
        try {
            
            DecisionResponse response = droolsService.processLoanApplication(person);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error processing loan application", e);
            DecisionResponse errorResponse = new DecisionResponse(
                false, 
                "Error processing application: " + e.getMessage(), 
                "ERROR"
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/order")
    public Order evaluateOrder(@Valid @RequestBody Order order) {
        logger.info("Received order evaluation request for: {}", order.getName());
        try {
            Order response = droolsService.processOrder(order);
            logger.info("Processed order: {}", response);
            return response;
        } catch (Exception e) {
            logger.error("Error processing order", e);
            DecisionResponse errorResponse = new DecisionResponse(
                false, 
                "Error processing order: " + e.getMessage(), 
                "ERROR"
            );
        }
        return null;
    }

    @PostMapping("/order/with-agenda")
    public Order evaluateOrderWithAgenda(
            @Valid @RequestBody Order order,
            @RequestBody String agendaGroup) {
        logger.info("Received order evaluation request for: {} with agenda group: {}", order.getName(), agendaGroup);
        try {
            Order response = droolsService.processOrder(order, agendaGroup);
            logger.info("Processed order with agenda group: {}", response);
            return response;
        } catch (Exception e) {
            logger.error("Error processing order with agenda group", e);
            DecisionResponse errorResponse = new DecisionResponse(
                false, 
                "Error processing order: " + e.getMessage(), 
                "ERROR"
            );
        }
        return null;
    }

    @PostMapping("/order/process-with-agenda")
    public Order processOrderWithAgenda(@RequestBody OrderWithAgendaRequest request) {
        logger.info("Received order with agenda request for: {} with agenda group: {}", 
                   request.getOrder(), request.getAgendaGroup());
        try {
            Order response = droolsService.processOrder(request.getOrder(), request.getAgendaGroup());
            logger.info("Processed order with agenda group: {}", response);
            return response;
        } catch (Exception e) {
            logger.error("Error processing order with agenda group", e);
        }
        return null;
    }

    @PostMapping("/order/process-dynamic")
    public Data processDynamicOrder(@RequestBody Data request) {
        logger.info("Received dynamic order request with agenda group: {}", request.getAgendaGroup());
        logger.debug("Dynamic data: {}", request);
        try {
            Data response = droolsService.processDynamicData(request, request.getAgendaGroup());
            logger.info("Processed dynamic order with result: {}", response);
            return response;
        } catch (Exception e) {
            logger.error("Error processing dynamic order", e);
        }
        return request; // Return original data if processing fails
    }

    @PostMapping("/custom/process")
    public ResponseEntity<DecisionResponse> processCustomRules(
            @RequestBody Object data,
            @RequestParam(required = false) String ruleName) {
        
        logger.info("Processing custom rules with rule name: {}", ruleName);
        
        try {
            DecisionResponse response = droolsService.processWithCustomRules(data, ruleName);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error processing custom rules", e);
            DecisionResponse errorResponse = new DecisionResponse(
                false, 
                "Error processing custom rules: " + e.getMessage(), 
                "ERROR"
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Drools microservice is running");
    }
}