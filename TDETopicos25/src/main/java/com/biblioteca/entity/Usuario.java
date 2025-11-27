package com.biblioteca.entity;

import io.quarkus.security.jpa.Password;
import io.quarkus.security.jpa.Roles;
import io.quarkus.security.jpa.UserDefinition;
import io.quarkus.security.jpa.Username;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Entidade JPA que representa um usuário autenticável no sistema.
 *
 * Anotações de Segurança:
 * - @UserDefinition: marca como entidade de usuário para quarkus-security-jpa
 * - @Username: indica coluna para identificação (login)
 * - @Password: indica coluna de senha (hash bcrypt)
 * - @Roles: indica coleção de papéis de autorização
 *
 * O Quarkus Security JPA usa essas anotações para:
 * 1. Localizar o usuário no banco pelo username
 * 2. Validar o hash da senha
 * 3. Carregar os papéis para autorização
 */
@Entity
@Table(name = "usuarios", indexes = {
    @Index(name = "idx_usuario_username", columnList = "username"),
    @Index(name = "idx_usuario_ativo", columnList = "ativo")
})
@UserDefinition
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Username único para autenticação.
     * Marcado com @Username para o provedor de segurança.
     */
    @NotBlank(message = "Username é obrigatório")
    @Size(min = 3, max = 50, message = "Username deve ter entre 3 e 50 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Username aceita apenas letras, números, ponto, hífen e underscore")
    @Column(unique = true, nullable = false, length = 50)
    @Username
    private String username;

    /**
     * Hash da senha (bcrypt).
     * A anotação @Password instrui o Quarkus a:
     * - Aplicar hash bcrypt ao persistir/atualizar
     * - Validar hash na autenticação
     */
    @NotBlank(message = "Senha é obrigatória")
    @Size(min = 8, message = "Senha deve ter no mínimo 8 caracteres")
    @Column(nullable = false, length = 255)
    @Password
    private String password;

    /**
     * Nome completo do usuário para exibição.
     */
    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100, message = "Nome não pode ter mais de 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nomeCompleto;

    /**
     * Email para comunicação e recuperação de senha.
     */
    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email inválido")
    @Column(unique = true, nullable = false, length = 100)
    private String email;

    /**
     * Papéis de autorização do usuário.
     * Marcado com @Roles para o provedor carregar automaticamente.
     *
     * ElementCollection cria tabela usuarios_roles:
     * - usuario_id (FK)
     * - role (String: ADMIN, USER, etc)
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "usuarios_roles",
        joinColumns = @JoinColumn(name = "usuario_id"),
        indexes = @Index(name = "idx_usuarios_roles", columnList = "usuario_id")
    )
    @Column(name = "role", length = 50)
    @Roles
    private Set<String> roles = new HashSet<>();

    /**
     * Indica se o usuário está ativo no sistema.
     * Usuários inativos não podem fazer login.
     */
    @Column(nullable = false)
    private boolean ativo = true;

    /**
     * Data de criação do usuário (auditoria).
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    /**
     * Data da última atualização (auditoria).
     */
    @Column(nullable = false)
    private LocalDateTime atualizadoEm;

    /**
     * Data do último login (rastreamento de atividade).
     */
    @Column
    private LocalDateTime ultimoLogin;

    // ==================== Lifecycle Callbacks ====================

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.criadoEm = now;
        this.atualizadoEm = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.atualizadoEm = LocalDateTime.now();
    }

    // ==================== Business Methods ====================

    /**
     * Adiciona um papel ao usuário se ainda não existir.
     */
    public void adicionarRole(String role) {
        if (role != null && !role.isBlank()) {
            this.roles.add(role.toUpperCase());
        }
    }

    /**
     * Remove um papel do usuário.
     */
    public void removerRole(String role) {
        if (role != null) {
            this.roles.remove(role.toUpperCase());
        }
    }

    /**
     * Verifica se o usuário possui um papel específico.
     */
    public boolean hasRole(String role) {
        return role != null && this.roles.contains(role.toUpperCase());
    }

    /**
     * Registra data/hora do login atual.
     */
    public void registrarLogin() {
        this.ultimoLogin = LocalDateTime.now();
    }

    // ==================== Getters/Setters ====================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles != null ? roles : new HashSet<>();
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public LocalDateTime getUltimoLogin() {
        return ultimoLogin;
    }

    public void setUltimoLogin(LocalDateTime ultimoLogin) {
        this.ultimoLogin = ultimoLogin;
    }

    // ==================== equals/hashCode ====================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return Objects.equals(id, usuario.id) &&
               Objects.equals(username, usuario.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username);
    }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", username='" + username + "', roles=" + roles + "}";
    }
}