package com.biblioteca.controller;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

/**
 * Controller para demonstrar verificação programática de roles/permissões.
 * Exemplifica como verificar permissões dentro do código Java usando isUserInRole().
 *
 * Esta abordagem é útil quando se deseja verificar permissões dinamicamente
 * no código, ao contrário de @RolesAllowed que é declarativo.
 *
 * @Named torna o bean acessível nas páginas JSF
 * @RequestScoped indica que o bean terá escopo de requisição HTTP
 */
@Named
@RequestScoped
public class RoleTestController {

    /**
     * Demonstra verificação de permissão para role ADMIN.
     * Verifica programaticamente se o usuário possui a role antes de executar a ação.
     */
    public void testarAcaoAdmin() {
        verificarPermissao("ADMIN", "Acesso Administrativo", "Você executou uma operação crítica!");
    }

    /**
     * Demonstra verificação de permissão para role USUARIO.
     * Verifica programaticamente se o usuário possui a role antes de executar a ação.
     */
    public void testarAcaoUsuario() {
        verificarPermissao("USUARIO", "Operação Comum", "Você acessou uma funcionalidade padrão.");
    }

    /**
     * Demonstra verificação de permissão para role SUPERVISOR.
     * Verifica programaticamente se o usuário possui a role antes de executar a ação.
     */
    public void testarAcaoSupervisor() {
        verificarPermissao("SUPERVISOR", "Aprovação", "Você aprovou o documento com sucesso.");
    }

    /**
     * Método auxiliar que realiza a verificação programática de permissão.
     * Utiliza isUserInRole() para verificar se o usuário possui a role exigida.
     *
     * @param roleExigida A role que o usuário deve possuir
     * @param titulo Título da mensagem de sucesso
     * @param detalhe Detalhe da mensagem de sucesso
     */
    private void verificarPermissao(String roleExigida, String titulo, String detalhe) {
        FacesContext context = FacesContext.getCurrentInstance();

        // Verificação Programática de Segurança usando isUserInRole()
        if (context.getExternalContext().isUserInRole(roleExigida)) {
            // Usuário possui a permissão necessária
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Sucesso: " + titulo, detalhe));
        } else {
            // Usuário NÃO possui a permissão necessária
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Acesso Negado", "Você não possui a role: " + roleExigida));
        }
    }
}
