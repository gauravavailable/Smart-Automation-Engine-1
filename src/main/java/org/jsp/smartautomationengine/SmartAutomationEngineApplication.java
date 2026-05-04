package org.jsp.smartautomationengine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "org.jsp.smartautomationengine",
        excludeName = "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration"
)
@EnableCaching
@EnableAsync
@EnableScheduling
public class SmartAutomationEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartAutomationEngineApplication.class, args);
    }

}
