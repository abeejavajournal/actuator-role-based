# Securing Spring Boot Actuator Endpoints

This project demonstrates how to implement role-based security for Spring Boot Actuator endpoints, providing a comprehensive example of protecting management endpoints while maintaining different access levels for different types of users.

## Overview

Spring Boot Actuator provides production-ready features for monitoring and managing your application. However, these endpoints can expose sensitive information about your application's internals, making security crucial for production deployments.

This implementation showcases:
- **Role-based access control** for different actuator endpoints
- **Multi-tier user authentication** with varying privilege levels
- **Configurable endpoint access** through YAML properties
- **Secure password encoding** using BCrypt

## Security Architecture

### User Roles

The application defines three distinct user roles with hierarchical permissions:

1. **BASIC_ROLE** - Limited access to basic health information
2. **ADMIN_ROLE** - Access to application beans and configuration data
3. **SUPER_ADMIN_ROLE** - Full administrative access including dangerous operations

### Endpoint Protection

| Endpoint | Required Role | Purpose |
|----------|---------------|---------|
| `/actuator/health` | None (Public) | Basic application health status |
| `/actuator/info` | BASIC_ROLE | Application information |
| `/actuator/env` | BASIC_ROLE | Environment properties |
| `/actuator/beans` | ADMIN_ROLE | Application beans information |
| `/actuator/loggers` | SUPER_ADMIN_ROLE | Logger configuration management |
| `/actuator/shutdown` | SUPER_ADMIN_ROLE | Application shutdown (dangerous) |

## Configuration

### Application Properties (`application.yml`)

```yaml
management:
  endpoint:
    shutdown:
      access: unrestricted
  security:
    basic_user:
      login: basic_user_login
      password: basic_user_password
    admin_user:
      login: admin_user_login
      password: admin_user_password
    super_admin_user:
      login: super_admin_user_login
      password: super_admin_user_password
    actuatorRoles:
      beans: ADMIN_ROLE
      shutdown: SUPER_ADMIN_ROLE
      loggers: SUPER_ADMIN_ROLE
    actuatorUnauthenticated: /actuator/health
  endpoints:
    web:
      exposure:
        include: health,info, env, beans, loggers, shutdown
```

### Security Configuration

The security implementation consists of three main components:

#### 1. ActuatorUser (`ActuatorUser.java`)
A simple POJO representing user credentials with login and password fields.

#### 2. ActuatorSecurityProperties (`ActuatorSecurityProperties.java`)
A configuration properties class that binds YAML configuration to Java objects, managing:
- User credential mappings
- Endpoint-to-role associations
- Public endpoint definitions

#### 3. MySecurityConfiguration (`MySecurityConfiguration.java`)
The main security configuration class implementing:
- **BCrypt password encoding** for secure password storage
- **In-memory user authentication** with role assignments
- **Endpoint-specific authorization** rules
- **HTTP Basic authentication** for actuator endpoints

## Key Security Features

### 1. Password Encoding
```java
@Bean
public PasswordEncoder actuatorSecurityPasswordEncoder() {
    return new BCryptPasswordEncoder();
}
```
Uses BCrypt for secure password hashing, preventing plain-text password storage.

### 2. Role-Based Authorization
```java
private void configureSpecialActuator(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry auth) {
    actuatorSecurityProperties.getActuatorRoles().forEach((act, role)->{
        auth.requestMatchers(AntPathRequestMatcher.antMatcher("/actuator/"+act)).hasRole(role);
    });
}
```
Dynamically maps endpoints to required roles based on configuration.

### 3. Hierarchical User Privileges
```java
// Super admin has all roles
inMem.withUser(actuatorSecurityProperties.getSuperAdminUser().getLogin())
    .password(actuatorSecurityPasswordEncoder().encode(actuatorSecurityProperties.getSuperAdminUser().getPassword()))
    .roles(BASIC_USER_ROLE, ADMIN_ROLE, SUPER_ADMIN_ROLE);
```
Users inherit lower-level permissions, creating a natural privilege hierarchy.

### 4. Public Health Endpoint
```java
auth.requestMatchers(AntPathRequestMatcher.antMatcher(actuatorSecurityProperties.getActuatorUnauthenticated())).permitAll();
```
Allows unauthenticated access to health checks for load balancers and monitoring systems.

## Running the Application

### Prerequisites
- Java 17+
- Maven 3.6+

### Build and Run
```bash
mvn clean compile
mvn spring-boot:run
```

### Testing Endpoints

1. **Public Health Check**
   ```bash
   curl http://localhost:8080/actuator/health
   ```

2. **Basic User Access**
   ```bash
   curl -u basic_user_login:basic_user_password http://localhost:8080/actuator/info
   ```

3. **Admin Access**
   ```bash
   curl -u admin_user_login:admin_user_password http://localhost:8080/actuator/beans
   ```

4. **Super Admin Access**
   ```bash
   curl -u super_admin_user_login:super_admin_user_password http://localhost:8080/actuator/loggers
   ```

## Production Considerations

### 1. Credential Management
- **Never use default passwords** in production
- Store credentials securely using environment variables or external configuration
- Consider integrating with enterprise authentication systems (LDAP, OAuth2)

### 2. Network Security
- Restrict actuator endpoints to internal networks only
- Use HTTPS for all actuator communications
- Implement network-level access controls

### 3. Endpoint Exposure
- Only expose necessary endpoints in production
- Regularly audit enabled endpoints
- Consider custom endpoint implementations for specific needs

### 4. Monitoring and Auditing
- Log all actuator endpoint access attempts
- Monitor for unusual access patterns
- Implement alerting for sensitive operations

## Security Best Practices

1. **Principle of Least Privilege**: Grant users only the minimum required access
2. **Defense in Depth**: Combine application-level security with network controls
3. **Regular Updates**: Keep Spring Boot and dependencies updated
4. **Configuration Review**: Regularly audit actuator configuration and exposed endpoints
5. **Monitoring**: Implement comprehensive logging and monitoring of actuator access

## Dependencies

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

This implementation provides a solid foundation for securing Spring Boot Actuator endpoints in production environments while maintaining the flexibility to customize security requirements based on specific organizational needs.