package org.jsp.smartautomationengine.config;

import org.springframework.stereotype.Component;

@Component
public class AppConstants {
    public static final String DB_USERNAME=System.getenv("DB_USERNAME");
    public static final String DB_PASSWORD=System.getenv("DB_PASSWORD");
    public static final String DB_URL=System.getenv("DB_URL");
}
