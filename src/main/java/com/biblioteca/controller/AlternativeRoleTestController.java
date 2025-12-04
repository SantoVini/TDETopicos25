package com.biblioteca.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

/**
 * Controller para demonstrar verificação declarativa de roles usando @RolesAllowed.
 * Esta é uma alternativa ao RoleTestController que usa verificação programática.
 *
 * @RolesAllowed é uma anotação declarativa que restringe o acesso ao método
 * apenas para usuários com as roles especificadas. Se o usuário não possuir
 * a role necessária, uma ForbiddenException será lançada automaticamente.
 *
 * Esta abordagem é mais simples e segura, pois a verificação é feita pelo
 * framework antes do método ser executado, evitando esquecimentos de validação.
 *
 * @Named torna o bean acessível nas páginas JSF
 * @RequestScoped indica que o bean terá escopo de requisição HTTP
 */
@Named
@RequestScoped
public class AlternativeRoleTestController {

    /**
     * Método restrito a usuários com role ADMIN.
     * @RolesAllowed("ADMIN") garante que apenas ADMINs podem executar este método.
     * Se usuário não for ADMIN, será lançada uma ForbiddenException (tratada pelo CustomExceptionHandler).
     */
    @RolesAllowed("ADMIN")
    public void testarAcaoAdmin() {
        adicionarMensagem(FacesMessage.SEVERITY_INFO,
                "Sucesso: Acesso Administrativo",
                "Você executou uma operação crítica!");
    }

    /**
     * Método restrito a usuários com role USUARIO.
     * @RolesAllowed("USUARIO") garante que apenas USUARIOs podem executar este método.
     */
    @RolesAllowed("USUARIO")
    public void testarAcaoUsuario() {
        adicionarMensagem(FacesMessage.SEVERITY_INFO,
                "Sucesso: Operação Comum",
                "Você acessou uma funcionalidade padrão.");
    }

    /**
     * Método restrito a usuários com role SUPERVISOR.
     * @RolesAllowed("SUPERVISOR") garante que apenas SUPERVISORs podem executar este método.
     */
    @RolesAllowed("SUPERVISOR")
    public void testarAcaoSupervisor() {
        adicionarMensagem(FacesMessage.SEVERITY_INFO,
                "Sucesso: Aprovação",
                "Você aprovou o documento com sucesso.");
    }

    /**
     * Método auxiliar para adicionar mensagens JSF.
     * @param severity Severidade da mensagem (INFO, WARN, ERROR)
     * @param titulo Título da mensagem
     * @param detalhe Detalhe/descrição da mensagem
     */
    private void adicionarMensagem(FacesMessage.Severity severity, String titulo, String detalhe) {
        FacesContext context = FacesContext.getCurrentInstance();
        context.addMessage(null, new FacesMessage(severity, titulo, detalhe));
    }
}

