package com.biblioteca.controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class CadastroLivroBean implements Serializable {

    @Inject
    private LivroService livroService;
    
    @Inject
    private AutorService autorService;

    private Livro novoLivro;
    private Long autorSelecionadoId;
    private List<Autor> listaAutores;

    @PostConstruct
    public void init() {
        novoLivro = new Livro();
        listaAutores = autorService.buscarTodos(); // Popula a lista para o <selectOneMenu>
    }

    public String cadastrar() {
        try {
            // 1. Encontrar o Autor pelo ID (Regra de Negócio)
            Autor autor = autorService.buscarPorId(autorSelecionadoId); 
            
            // 2. Associar o Autor ao Livro
            novoLivro.setAutor(autor);
            
            // 3. Salvar o Livro
            livroService.salvar(novoLivro);

            // Adicionar mensagem de sucesso
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Livro cadastrado com sucesso!"));
            
            // Resetar o formulário para um novo cadastro
            novoLivro = new Livro();
            autorSelecionadoId = null;
            
            return null; // Fica na mesma página
            
        } catch (Exception e) {
            // Adicionar mensagem de erro
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao cadastrar livro: " + e.getMessage()));
            return null;
        }
    }
    
    // --- Getters e Setters ---
    public Livro getNovoLivro() { return novoLivro; }
    public void setNovoLivro(Livro novoLivro) { this.novoLivro = novoLivro; }
    
    public Long getAutorSelecionadoId() { return autorSelecionadoId; }
    public void setAutorSelecionadoId(Long autorSelecionadoId) { this.autorSelecionadoId = autorSelecionadoId; }

    public List<Autor> getListaAutores() { return listaAutores; }
}