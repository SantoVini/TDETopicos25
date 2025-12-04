package com.biblioteca.controller;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller responsável pelo processo de logout do usuário.
 * Realiza a invalidação da sessão, remoção do cookie de autenticação e logout do Quarkus Security.
 *
 * @Named torna o bean acessível nas páginas JSF
 * @RequestScoped indica que o bean terá escopo de requisição HTTP
 */
@Named
@RequestScoped
public class LogoutController {

    private static final Logger LOGGER = Logger.getLogger(LogoutController.class.getName());

    @Inject
    HttpServletRequest request;

    @Inject
    HttpServletResponse response;

    @Inject
    FacesContext facesContext;

    /** Nome do cookie de autenticação configurado no application.properties */
    @ConfigProperty(name = "quarkus.http.auth.form.cookie-name")
    String cookieName;

    /**
     * Realiza o logout completo do usuário.
     *
     * Processo:
     * 1. Chama request.logout() para invalidar a autenticação no Quarkus Security
     * 2. Invalida a sessão HTTP
     * 3. Remove o cookie de autenticação (setMaxAge=0)
     * 4. Redireciona para a página inicial
     */
    public void logout() throws IOException {
        HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);

        // 1. Logout do Quarkus Security
        try {
            request.logout();
        } catch (ServletException e) {
            LOGGER.log(Level.WARNING, "Erro ao realizar logout no Quarkus Security", e);
        }

        // 2. Invalidar a sessão HTTP
        if (session != null) {
            session.invalidate();
        }

        // 3. Remover cookie de autenticação
        Cookie authCookie = (Cookie) facesContext.getExternalContext().getRequestCookieMap().get(cookieName);
        if (authCookie != null) {
            authCookie.setPath("/");
            authCookie.setMaxAge(0); // MaxAge=0 remove o cookie
            response.addCookie(authCookie);
        }

        // 4. Redirecionar para a página inicial
        facesContext.getExternalContext().redirect("index.xhtml?faces-redirect=true");
    }
}
