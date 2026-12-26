package com.example.Sale_system.config;

import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.net.InetAddress;

@Configuration(proxyBeanMethods = false)
@Profile("demo")
public class DemoIsolation {
    // Bind before Hibernate starts. Environment overrides must never point demo DDL at a real DB.
    @Bean
    DataSource demoDatabase() {
        return new DriverManagerDataSource("jdbc:h2:mem:shop;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
    }

    @Bean
    WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> loopbackOnly() {
        return factory -> factory.setAddress(InetAddress.getLoopbackAddress());
    }
}
