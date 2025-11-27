import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@ViewScoped
public class LivrosBean implements Serializable {

    @Inject
    private LivroService livroService;
    
    @Inject
    private EmprestimoService emprestimoService;
    
    @Inject
    private SessaoUsuario sessaoUsuario; // Componente que obtém o Leitor logado
    
    private List<Livro> listaLivros;

    @PostConstruct
    public void init() {
        listaLivros = livroService.buscarTodos(); 
    }

    public void emprestar(Livro livro) {
        // 1. Obtém o Leitor logado (Usuário logado)
        Leitor leitorLogado = sessaoUsuario.getLeitorLogado(); 
        
        if (leitorLogado == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Erro", "Sessão inválida."));
            return;
        }

        try {
            emprestimoService.registrarEmprestimo(livro, leitorLogado);
            
            // Re-carrega a lista para refletir a mudança de status na tela
            listaLivros = livroService.buscarTodos();
            
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Livro '" + livro.getTitulo() + "' emprestado!"));

        } catch (NegocioException e) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", e.getMessage()));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Falha ao registrar empréstimo."));
        }
    }
    
    // Método auxiliar para a renderização condicional na View (JSF)
    public boolean isDisponivel(Livro livro) {
        return livro.getStatus() == StatusLivro.DISPONIVEL;
    }
    
    // ... Getters e Setters ...
}