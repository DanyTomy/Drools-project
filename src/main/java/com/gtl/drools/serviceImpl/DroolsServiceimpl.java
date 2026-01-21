package com.gtl.drools.serviceImpl;


// import com.example.drools.model.Order;
import com.gtl.drools.model.Data;
import com.gtl.drools.service.DroolsService;

import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DroolsServiceimpl implements DroolsService {
    
    private static final Logger logger = LoggerFactory.getLogger(DroolsService.class);
    
    @Autowired
    private KieContainer kieContainer;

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