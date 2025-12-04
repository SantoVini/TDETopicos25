package com.biblioteca.repository;

import com.biblioteca.entity.Usuario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositório JPA puro para gerenciar entidades Usuario.
 * Não usa Panache - apenas EntityManager padrão JPA.
 *
 * @ApplicationScoped: instância única compartilhada (stateless)
 * @PersistenceContext: injeção do EntityManager pelo container
 */
@ApplicationScoped
public class UsuarioRepository {

    /**
     * EntityManager gerencia o ciclo de vida das entidades JPA.
     * Injetado automaticamente pelo Quarkus/Hibernate.
     */
    @PersistenceContext
    EntityManager em;

    /**
     * Busca usuário por username (usado pela autenticação).
     *
     * Join fetch carrega roles na mesma query (evita N+1).
     * O provedor de segurança chama este método internamente.
     *
     * @param username identificador único do usuário
     * @return Optional com usuário ou vazio se não encontrado
     */
    public Optional<Usuario> findByUsername(String username) {
        try {
            Usuario usuario = em.createQuery(
                    "SELECT u FROM Usuario u " +
                    "LEFT JOIN FETCH u.roles " +
                    "WHERE u.username = :username",
                    Usuario.class)
                .setParameter("username", username)
                .getSingleResult();
            return Optional.of(usuario);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    /**
     * Busca usuário por ID.
     *
     * Usa em.find() que consulta o cache de primeiro nível primeiro.
     * Carrega roles automaticamente por causa do EAGER fetch.
     */
    public Optional<Usuario> findById(Long id) {
        Usuario usuario = em.find(Usuario.class, id);
        return Optional.ofNullable(usuario);
    }

    /**
     * Busca usuário por email (útil para recuperação de senha).
     */
    public Optional<Usuario> findByEmail(String email) {
        try {
            Usuario usuario = em.createQuery(
                    "SELECT u FROM Usuario u " +
                    "LEFT JOIN FETCH u.roles " +
                    "WHERE u.email = :email",
                    Usuario.class)
                .setParameter("email", email)
                .getSingleResult();
            return Optional.of(usuario);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    /**
     * Lista todos usuários com paginação.
     *
     * distinct evita duplicatas causadas pelo join fetch
     * orderBy garante ordem consistente
     *
     * @param page página (0-based)
     * @param size quantidade por página
     * @return lista de usuários
     */
    public List<Usuario> findAll(int page, int size) {
        return em.createQuery(
                "SELECT DISTINCT u FROM Usuario u " +
                "LEFT JOIN FETCH u.roles " +
                "ORDER BY u.username",
                Usuario.class)
            .setFirstResult(page * size)
            .setMaxResults(size)
            .getResultList();
    }

    /**
     * Lista apenas usuários ativos.
     * Usado em listagens públicas ou formulários de seleção.
     */
    public List<Usuario> findAllAtivos() {
        return em.createQuery(
                "SELECT DISTINCT u FROM Usuario u " +
                "LEFT JOIN FETCH u.roles " +
                "WHERE u.ativo = true " +
                "ORDER BY u.nomeCompleto",
                Usuario.class)
            .getResultList();
    }

    /**
     * Busca usuários por role específica.
     * Exemplo: listar todos administradores.
     */
    public List<Usuario> findByRole(String role) {
        return em.createQuery(
                "SELECT DISTINCT u FROM Usuario u " +
                "JOIN u.roles r " +
                "WHERE r = :role " +
                "ORDER BY u.username",
                Usuario.class)
            .setParameter("role", role.toUpperCase())
            .getResultList();
    }

    /**
     * Conta total de usuários (para paginação).
     */
    public long count() {
        return em.createQuery(
                "SELECT COUNT(u) FROM Usuario u",
                Long.class)
            .getSingleResult();
    }

    /**
     * Conta usuários ativos.
     */
    public long countAtivos() {
        return em.createQuery(
                "SELECT COUNT(u) FROM Usuario u WHERE u.ativo = true",
                Long.class)
            .getSingleResult();
    }

    /**
     * Verifica se username já existe (validação de unicidade).
     * Útil ao criar novo usuário.
     */
    public boolean existsByUsername(String username) {
        Long count = em.createQuery(
                "SELECT COUNT(u) FROM Usuario u WHERE u.username = :username",
                Long.class)
            .setParameter("username", username)
            .getSingleResult();
        return count != null && count > 0;
    }

    /**
     * Verifica se email já existe (validação de unicidade).
     */
    public boolean existsByEmail(String email) {
        Long count = em.createQuery(
                "SELECT COUNT(u) FROM Usuario u WHERE u.email = :email",
                Long.class)
            .setParameter("email", email)
            .getSingleResult();
        return count != null && count > 0;
    }

    /**
     * Persiste novo usuário no banco.
     *
     * @Transactional: gerencia transação automaticamente
     * persist() adiciona entidade ao contexto de persistência
     * flush() força escrita no banco (opcional, útil para capturar ID)
     *
     * @param usuario entidade a persistir
     * @return usuário persistido com ID gerado
     */
    @Transactional
    public Usuario persist(Usuario usuario) {
        em.persist(usuario);
        em.flush(); // força geração do ID
        return usuario;
    }

    /**
     * Atualiza usuário existente.
     *
     * merge() sincroniza estado da entidade com o banco
     * Retorna instância gerenciada (attached) pelo EntityManager
     *
     * @param usuario entidade com alterações
     * @return instância gerenciada e atualizada
     */
    @Transactional
    public Usuario update(Usuario usuario) {
        return em.merge(usuario);
    }

    /**
     * Remove usuário por ID.
     *
     * getReference() cria proxy sem SELECT prévio (otimização)
     * remove() marca para exclusão e executa DELETE
     */
    @Transactional
    public void deleteById(Long id) {
        Usuario usuario = em.getReference(Usuario.class, id);
        em.remove(usuario);
    }

    /**
     * Remove usuário (entidade já carregada).
     */
    @Transactional
    public void delete(Usuario usuario) {
        // Se a entidade está detached, anexa primeiro
        if (!em.contains(usuario)) {
            usuario = em.merge(usuario);
        }
        em.remove(usuario);
    }

    /**
     * Atualiza data do último login do usuário.
     * Método específico para evitar carregar usuário completo.
     */
    @Transactional
    public void updateUltimoLogin(Long usuarioId, LocalDateTime dataHora) {
        em.createQuery(
                "UPDATE Usuario u SET u.ultimoLogin = :dataHora " +
                "WHERE u.id = :id")
            .setParameter("dataHora", dataHora)
            .setParameter("id", usuarioId)
            .executeUpdate();
    }

    /**
     * Desativa usuário (soft delete).
     * Preferível a exclusão física para manter histórico.
     */
    @Transactional
    public void desativar(Long usuarioId) {
        em.createQuery(
                "UPDATE Usuario u SET u.ativo = false " +
                "WHERE u.id = :id")
            .setParameter("id", usuarioId)
            .executeUpdate();
    }

    /**
     * Reativa usuário.
     */
    @Transactional
    public void ativar(Long usuarioId) {
        em.createQuery(
                "UPDATE Usuario u SET u.ativo = true " +
                "WHERE u.id = :id")
            .setParameter("id", usuarioId)
            .executeUpdate();
    }
}