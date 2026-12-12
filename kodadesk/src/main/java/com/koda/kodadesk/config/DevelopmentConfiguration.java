package com.koda.kodadesk.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.koda.kodadesk.ticket.services.TicketService;

@Configuration(proxyBeanMethods = false)
@Profile("dev")
public class DevelopmentConfiguration {
    private static final Logger log = LoggerFactory.getLogger(
            DevelopmentConfiguration.class);

    @Bean
    public ApplicationRunner developmentStartupLogger() {
        return args -> {
            log.info("Development environtment is active");

        };
    }

    @Bean
    @ConditionalOnProperty(prefix = "kodastore.demo", name = "proxy-enabled", havingValue = "true")
    public ApplicationRunner proxyDemonstracion(TicketService ticketService) {
        return args -> {
            log.info("[DEMO] Is AOP Proxy: {}", AopUtils.isAopProxy(ticketService));
            log.info("[DEMO] Is CGLIB Proxy: {}", AopUtils.isCglibProxy(ticketService));

            log.info("[DEMO] Case 1: Direct proxy invocation");
            var directResult = ticketService.findById(1L);
            log.info("[DEMO] Case 1: Product found: {}", directResult.isPresent());

            log.info("[DEMO] Case 2: Self-Invocation");
            var selfResult = ticketService.findByIdViaSelfInvocation(1L);
            log.info("[DEMO] Case 2: Product found: {}", selfResult.isPresent());
        };
    }

}