package com.eventrag.toydomain;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ToyDomainServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(ToyDomainServiceApplication.class, args);
  }
}
