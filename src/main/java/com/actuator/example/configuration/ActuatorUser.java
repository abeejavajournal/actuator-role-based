package com.actuator.example.configuration;

public class ActuatorUser {
    /** The username. */
    private String login;
    /** The password. */
    private String password;

    /**
     * Gets the username.
     * @return The username.
     */
    public String getLogin() {
        return login;
    }

    /**
     * Set the username.
     * @param login The username
     */
    public void setLogin(final String login) {
        this.login = login;
    }

    /**
     * Gets the password.
     * @return The password.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Set the password.
     * @param password The password
     */
    public void setPassword(final String password) {
        this.password = password;
    }
}