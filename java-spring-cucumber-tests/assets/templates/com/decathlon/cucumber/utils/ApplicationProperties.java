/* Template: ApplicationProperties.java
 Generated dynamically based on detected API URLs

 Pattern: Spring Boot configuration properties bean using the `cucumber` prefix

 Example output for a module with product API:
*/

 package com.decathlon.cucumber.utils;

 import lombok.Getter;
 import lombok.Setter;
 import org.springframework.boot.context.properties.ConfigurationProperties;
 import org.springframework.stereotype.Component;

 @Getter
 @Setter
 @Component
 @ConfigurationProperties(prefix = "cucumber")
 public class ApplicationProperties {

     private String productUrl;
     private String stockUrl;
     private String fedidUrl;
     private String basicAuth;
 }
