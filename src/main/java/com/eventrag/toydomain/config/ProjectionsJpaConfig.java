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
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

@Configuration
@EnableJpaRepositories(
    basePackages = {"com.eventrag.toydomain.events", "com.eventrag.toydomain.projections"},
    entityManagerFactoryRef = "projectionsEntityManagerFactory",
    transactionManagerRef = "projectionsTransactionManager")
@EntityScan(basePackages = {"com.eventrag.toydomain.events", "com.eventrag.toydomain.projections"})
public class ProjectionsJpaConfig {

  @Bean
  @Primary
  @ConfigurationProperties("app.projections.datasource")
  public DataSourceProperties projectionsDataSourceProperties() {
    return new DataSourceProperties();
  }

  @Bean
  @Primary
  @ConfigurationProperties("app.projections.datasource.hikari")
  public DataSource projectionsDataSource(
      @Qualifier("projectionsDataSourceProperties") DataSourceProperties properties) {
    return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
  }

  @Bean
  @Primary
  public LocalContainerEntityManagerFactoryBean projectionsEntityManagerFactory(
      EntityManagerFactoryBuilder builder,
      @Qualifier("projectionsDataSource") DataSource dataSource,
      JpaProperties jpaProperties,
      HibernateProperties hibernateProperties) {
    var properties =
        hibernateProperties.determineHibernateProperties(
            jpaProperties.getProperties(), new HibernateSettings());
    return builder
        .dataSource(dataSource)
        .packages("com.eventrag.toydomain.events", "com.eventrag.toydomain.projections")
        .persistenceUnit("projections")
        .properties(properties)
        .build();
  }

  @Bean
  @Primary
  public JpaTransactionManager projectionsTransactionManager(
      @Qualifier("projectionsEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
    return new JpaTransactionManager(entityManagerFactory);
  }
}
