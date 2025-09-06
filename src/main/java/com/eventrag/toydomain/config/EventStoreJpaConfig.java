package com.eventrag.toydomain.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateProperties;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateSettings;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

@Configuration
@EnableJpaRepositories(
    basePackages = {"com.eventrag.toydomain.eventstore", "com.eventrag.toydomain.outbox"},
    entityManagerFactoryRef = "eventStoreEntityManagerFactory",
    transactionManagerRef = "eventStoreTransactionManager")
@EntityScan(basePackages = {"com.eventrag.toydomain.eventstore", "com.eventrag.toydomain.outbox"})
public class EventStoreJpaConfig {

  @Bean
  @ConfigurationProperties("app.eventstore.datasource")
  public DataSourceProperties eventStoreDataSourceProperties() {
    return new DataSourceProperties();
  }

  @Bean
  @ConfigurationProperties("app.eventstore.datasource.hikari")
  public DataSource eventStoreDataSource(
      @Qualifier("eventStoreDataSourceProperties") DataSourceProperties properties) {
    return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
  }

  @Bean
  public LocalContainerEntityManagerFactoryBean eventStoreEntityManagerFactory(
      EntityManagerFactoryBuilder builder,
      @Qualifier("eventStoreDataSource") DataSource dataSource,
      JpaProperties jpaProperties,
      HibernateProperties hibernateProperties) {
    var properties =
        hibernateProperties.determineHibernateProperties(
            jpaProperties.getProperties(), new HibernateSettings());
    return builder
        .dataSource(dataSource)
        .packages("com.eventrag.toydomain.eventstore", "com.eventrag.toydomain.outbox")
        .persistenceUnit("eventstore")
        .properties(properties)
        .build();
  }

  @Bean
  public JpaTransactionManager eventStoreTransactionManager(
      @Qualifier("eventStoreEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
    return new JpaTransactionManager(entityManagerFactory);
  }
}
