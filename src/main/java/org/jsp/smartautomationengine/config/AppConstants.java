package org.jsp.smartautomationengine.config;

import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class AppConstants {
    public static final String DB_USERNAME=System.getenv("DB_USERNAME");
    public static final String DB_PASSWORD=System.getenv("DB_PASSWORD");
    public static final String DB_URL=System.getenv("DB_URL");

    // DRIVER
    public static final String MYSQL_DRIVER = "com.mysql.cj.jdbc.Driver";

    // PACKAGE
    public static final String BASE_PACKAGE = "com.jsp.automation_engine";

    // HIBERNATE
    public static final String HBM2DDL_AUTO = "hibernate.hbm2ddl.auto";
    public static final String HBM2DDL_UPDATE = "update";
}
