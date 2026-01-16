// package com.example.drools.service;

// import com.example.drools.config.DroolsConfig;
// import com.example.drools.model.DecisionResponse;
// import com.example.drools.model.Person;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.test.context.junit.jupiter.SpringExtension;

// import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(SpringExtension.class)
// @SpringBootTest(classes = {DroolsConfig.class, DroolsService.class})
// class DroolsServiceTest {

//     @Autowired
//     private DroolsService droolsService;

//     @Test
//     void testLoanApprovalHighIncome() {
//         // Given
//         Person person = new Person("John Doe", 30, 90000.0);

//         // When
//         DecisionResponse response = droolsService.processLoanApplication(person);

//         // Then
//         assertNotNull(response);
//         assertTrue(response.isApproved());
//         assertEquals("DRL_RULES", response.getDecisionType());
//         assertNotNull(response.getReason());
//     }

//     @Test
//     void testLoanRejectionLowIncome() {
//         // Given
//         Person person = new Person("Jane Smith", 25, 20000.0);

//         // When
//         DecisionResponse response = droolsService.processLoanApplication(person);

//         // Then
//         assertNotNull(response);
//         assertFalse(response.isApproved());
//         assertEquals("DRL_RULES", response.getDecisionType());
//         assertTrue(response.getReason().contains("Rejected"));
//     }

//     @Test
//     void testLoanRejectionAgeRestriction() {
//         // Given
//         Person person = new Person("Under Age", 16, 50000.0);

//         // When
//         DecisionResponse response = droolsService.processLoanApplication(person);

//         // Then
//         assertNotNull(response);
//         assertFalse(response.isApproved());
//         assertTrue(response.getReason().contains("Age requirement"));
//     }
// }