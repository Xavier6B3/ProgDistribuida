package com.programacion.distribuida.customers.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Optional;

@Path("/config")
public class TestConfigRest {
  @Inject
  @ConfigProperty(name = "quarkus.http.port", defaultValue = "8090")
  Integer port;

  @Inject
  @ConfigProperty(name = "app.name")
  String diAppName;

  @GET
  public String test() {

    Config config = ConfigProvider.getConfig();

    config.getConfigSources().forEach(it -> {
      System.out.printf("[%5d] %s%n", it.getOrdinal(), it.getName());
    });

    String appName = config.getValue("app.name", String.class);
    Optional<String> appTitle = config.getOptionalValue("app.title", String.class);

    System.out.println("---------------------------");
    System.out.println("app.name = " + appName);
    System.out.println("port = " + port);
    System.out.println("App Name= " + diAppName);

    if (appTitle.isPresent()) {
      System.out.println("app.title= " + appTitle.get());
    } else {
      System.out.println("app.title= --");
    }

    return "";
  }
}
