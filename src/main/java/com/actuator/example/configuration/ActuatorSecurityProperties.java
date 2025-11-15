package com.actuator.example.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConfigurationProperties(prefix = "management.security")
public class ActuatorSecurityProperties {
    private ActuatorUser basicUser;
    private ActuatorUser adminUser;
    private ActuatorUser superAdminUser;
    private String actuatorUnauthenticated;
    private String userAuthenticated;
    private Map<String, String> actuatorRoles;

    public ActuatorUser getBasicUser() {
        return basicUser;
    }

    public void setBasicUser(ActuatorUser basicUser) {
        this.basicUser = basicUser;
    }

    public ActuatorUser getAdminUser() {
        return adminUser;
    }

    public void setAdminUser(ActuatorUser adminUser) {
        this.adminUser = adminUser;
    }

    public ActuatorUser getSuperAdminUser() {
        return superAdminUser;
    }

    public void setSuperAdminUser(ActuatorUser superAdminUser) {
        this.superAdminUser = superAdminUser;
    }

    public String getActuatorUnauthenticated() {
        return actuatorUnauthenticated;
    }

    public void setActuatorUnauthenticated(String actuatorUnauthenticated) {
        this.actuatorUnauthenticated = actuatorUnauthenticated;
    }

    public String getUserAuthenticated() {
        return userAuthenticated;
    }

    public void setUserAuthenticated(String userAuthenticated) {
        this.userAuthenticated = userAuthenticated;
    }

    public Map<String, String> getActuatorRoles() {
        return actuatorRoles;
    }

    public void setActuatorRoles(Map<String, String> actuatorRoles) {
        this.actuatorRoles = actuatorRoles;
    }
}