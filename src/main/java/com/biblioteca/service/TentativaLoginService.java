package com.biblioteca.service;

import com.biblioteca.entity.Usuario;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class TentativaLoginService {

    public static final int MAX_TENTATIVAS = 5;
    public static final int MINUTOS_BLOQUEIO = 15;
    public static final int MINUTOS_JANELA = 15;

    private final Map<String, TentativaLogin> tentativas = new ConcurrentHashMap<>();

    public void registrarTentativaFalha(String nomeUsuario) {
        if (nomeUsuario == null || nomeUsuario.isBlank()) {
            return;
        }

        LocalDateTime agora = LocalDateTime.now();

        tentativas.compute(nomeUsuario.toLowerCase(), (key, tentativa) -> {
            if (tentativa == null) {
                tentativa = new TentativaLogin(1, agora, agora);
            }

            long minutosDesdeUltimoLogin =
                    ChronoUnit.MINUTES.between(agora, tentativa.ultimaTentativa);

            if (minutosDesdeUltimoLogin > MINUTOS_JANELA) {
                tentativa = new TentativaLogin(1, agora, agora);
            }

            return new TentativaLogin(
                    tentativa.contador + 1,
                    tentativa.primeiraTentativa,
                    agora
            );
        });
    }

    /**
     * Verifica se usuário está bloqueado por excesso de tentativas.
     */
    public boolean isBloqueado(String username) {
        if (username == null || username.isBlank()) {
            return false;
        }

        TentativaLogin tentativa = tentativas.get(username.toLowerCase());
        if (tentativa == null) {
            return false;
        }

        // Se não atingiu o limite, não está bloqueado
        if (tentativa.contador < MAX_TENTATIVAS) {
            return false;
        }

        // Verificar se o período de bloqueio expirou
        LocalDateTime agora = LocalDateTime.now();
        long minutosDesbloqueio = ChronoUnit.MINUTES.between(
                tentativa.ultimaTentativa, agora);

        if (minutosDesbloqueio >= MINUTOS_BLOQUEIO) {
            // Período de bloqueio expirou: limpar tentativas
            limparTentativas(username);
            return false;
        }

        // Ainda bloqueado
        return true;
    }

    /**
     * Retorna quantos minutos faltam para desbloqueio.
     */
    public long minutosParaDesbloqueio(String username) {
        if (!isBloqueado(username)) {
            return 0;
        }

        TentativaLogin tentativa = tentativas.get(username.toLowerCase());
        LocalDateTime agora = LocalDateTime.now();
        long minutosPassados = ChronoUnit.MINUTES.between(
                tentativa.ultimaTentativa, agora);

        return Math.max(0, MINUTOS_BLOQUEIO - minutosPassados);
    }

    /**
     * Limpa tentativas de um usuário (após login bem-sucedido).
     */
    public void limparTentativas(String username) {
        if (username != null && !username.isBlank()) {
            tentativas.remove(username.toLowerCase());
        }
    }

    /**
     * Retorna número de tentativas falhas recentes.
     */
    public int contarTentativas(String username) {
        if (username == null || username.isBlank()) {
            return 0;
        }

        TentativaLogin tentativa = tentativas.get(username.toLowerCase());
        return tentativa != null ? tentativa.contador : 0;
    }

    private static class TentativaLogin {
        final int contador;
        final LocalDateTime primeiraTentativa;
        final LocalDateTime ultimaTentativa;

        TentativaLogin(int contador,
                       LocalDateTime primeiraTentativa,
                       LocalDateTime ultimaTentativa) {
            this.contador = contador;
            this.primeiraTentativa = primeiraTentativa;
            this.ultimaTentativa = ultimaTentativa;
        }
    }
}
