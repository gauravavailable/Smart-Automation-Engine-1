package org.jsp.smartautomationengine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "org.jsp.smartautomationengine",
        excludeName = "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration"
)

public class SmartAutomationEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartAutomationEngineApplication.class, args);
    }

}
