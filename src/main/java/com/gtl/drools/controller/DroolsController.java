package com.gtl.drools.controller;


// import com.example.drools.model.Order;
// import com.example.drools.model.OrderWithAgendaRequest;
import com.gtl.drools.model.Data;
import com.gtl.drools.service.DroolsService;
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
    

    @PostMapping("/process/rules")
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

    
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Drools microservice is running");
    }
}