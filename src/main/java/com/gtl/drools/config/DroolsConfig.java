package com.gtl.drools.config;

import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.internal.io.ResourceFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class DroolsConfig {

    @Value("${drools.File.path}")
    String rulesPath;
    
    private static final Logger logger = LoggerFactory.getLogger(DroolsConfig.class);
    @Bean
    public KieContainer kieContainer() {

        KieServices ks = KieServices.Factory.get();
        KieFileSystem kfs = ks.newKieFileSystem();

        try {
            //  LOAD EXCEL DECISION TABLE
            java.io.File rulesDir = new java.io.File(rulesPath);
            java.io.File[] files = rulesDir.listFiles((dir, name) -> name.endsWith(".xls") || name.endsWith(".xlsx"));
            if (files != null) {
                for (java.io.File file : files) {
                    kfs.write(org.kie.internal.io.ResourceFactory.newFileResource(file)
                        .setResourceType(org.kie.api.io.ResourceType.DTABLE));
                    logger.info("Loaded decision table: {}", file.getName());
            }
        }

            logger.info("Loading Drools Excel decision table");

            KieBuilder kieBuilder = ks.newKieBuilder(kfs).buildAll();
            // 🔍 VALIDATE BUILD
            if (kieBuilder.getResults().hasMessages()) {
                kieBuilder.getResults().getMessages().forEach(msg ->
                    logger.error("Drools error [{}]: {}",
                        msg.getLevel(), msg.getText())
                );
                throw new IllegalStateException("Drools build failed");
            }

            logger.info("Drools build successful");

            // Fix KieModule resolution issue
            return ks.newKieContainer(kieBuilder.getKieModule().getReleaseId());

        } catch (Exception e) {
            logger.error("Error building Drools KieContainer", e);
            throw new RuntimeException(e);
        }
    }

    @Bean
    public KieSession kieSession() {
        return kieContainer().newKieSession();
    }
}

