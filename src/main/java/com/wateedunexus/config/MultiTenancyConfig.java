package com.wateedunexus.config;

import com.wateedunexus.security.TenantIdentifierResolver;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires {@link TenantIdentifierResolver} into Hibernate so every @TenantId entity is scoped. */
@Configuration
public class MultiTenancyConfig {

    @Bean
    public HibernatePropertiesCustomizer tenantIdentifierResolverCustomizer(TenantIdentifierResolver resolver) {
        return props -> props.put("hibernate.tenant_identifier_resolver", resolver);
    }
}
