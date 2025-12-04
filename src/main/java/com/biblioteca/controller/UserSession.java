package com.biblioteca.controller;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;
import java.security.Principal;

/**
 * Bean de sessão que fornece informações sobre o usuário autenticado.
 * Utilizado nas páginas XHTML para verificar autenticação e autorização.
 *
 * @Named("userSession") torna o bean acessível nas páginas JSF com o nome "userSession"
 * @SessionScoped mantém o bean ativo durante toda a sessão HTTP do usuário
 */
@Named("userSession")
@SessionScoped
public class UserSession implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Obtém o ExternalContext do JSF de forma segura.
     * @return ExternalContext ou null se não houver FacesContext
     */
    private ExternalContext externalContext() {
        FacesContext fc = FacesContext.getCurrentInstance();
        return fc == null ? null : fc.getExternalContext();
    }

    /**
     * Verifica se o usuário autenticado possui a role ADMIN.
     * @return true se o usuário é administrador, false caso contrário
     */
    public boolean isAdmin() {
        ExternalContext ec = externalContext();
        return ec != null && ec.isUserInRole("ADMIN");
    }

    /**
     * Verifica se o usuário autenticado possui a role USUARIO.
     * @return true se o usuário possui a role USUARIO, false caso contrário
     */
    public boolean isUser() {
        ExternalContext ec = externalContext();
        return ec != null && ec.isUserInRole("USUARIO");
    }

    /**
     * Verifica se existe um usuário autenticado na sessão.
     * @return true se há um usuário autenticado, false caso contrário
     */
    public boolean isAuthenticated() {
        ExternalContext ec = externalContext();
        return ec != null && ec.getUserPrincipal() != null;
    }

    /**
     * Obtém o nome do usuário autenticado.
     * @return nome do usuário ou null se não houver usuário autenticado
     */
    public String getUserName() {
        ExternalContext ec = externalContext();
        Principal p = ec == null ? null : ec.getUserPrincipal();
        return p == null ? null : p.getName();
    }

    /**
     * Obtém o context path da aplicação.
     * @return context path da aplicação (ex: /lab-seguranca)
     */
    public String getRequestContextPath() {
        ExternalContext ec = externalContext();
        return ec == null ? "" : ec.getRequestContextPath();
    }
}
