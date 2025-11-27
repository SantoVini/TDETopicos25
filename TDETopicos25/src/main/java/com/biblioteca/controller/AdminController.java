package com.biblioteca.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import java.util.logging.Level;
import java.util.logging.Logger;

@Named
@ApplicationScoped
public class AdminController {
    private static final Logger LOGGER = Logger.getLogger(AdminController.class.getName());

    @RolesAllowed("ADMIN")
    public void somenteAdmins() {
        LOGGER.log(Level.INFO, "Somente administradores");
    }

    @RolesAllowed("SUPERVISOR")
    public void somenteSupervisores() {
        LOGGER.log(Level.INFO, "Somente supervisores");
    }


}
