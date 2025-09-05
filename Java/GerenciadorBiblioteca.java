import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;
import java.io.*;

public class GerenciadorBiblioteca {
    // Usamos HashSet para evitar livros duplicados com o mesmo ISBN
    private HashSet<Livro> livros;
    // Usamos ArrayList para armazenar autores
    private ArrayList<Autor> autores;
    private Scanner scanner;
    private static final String ARQUIVO_LIVROS = "livros.dat";
    private static final String ARQUIVO_AUTORES = "autores.dat";

    public GerenciadorBiblioteca() {
        this.livros = new HashSet<>();
        this.autores = new ArrayList<>();
        this.scanner = new Scanner(System.in, "UTF-8"); // Garante o encoding para acentuação
        carregarDados();
    }

    public void exibirMenu() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n--- Menu da Biblioteca ---");
            System.out.println("1. Cadastrar Autor");
            System.out.println("2. Cadastrar Livro");
            System.out.println("3. Listar Autores");
            System.out.println("4. Listar Livros");
            System.out.println("5. Pesquisar Livro por Título ou ISBN");
            System.out.println("6. Salvar Dados");
            System.out.println("7. Carregar Dados");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");
            
            try {
                String entrada = scanner.nextLine().trim();
                if (!entrada.isEmpty()) {
                    opcao = Integer.parseInt(entrada);
                    processarOpcao(opcao);
                }
            } catch (NumberFormatException e) {
                System.out.println("Opção inválida. Por favor, digite um número.");
                opcao = -1;
            }
        }
        System.out.println("Saindo do sistema. Até mais!");
        scanner.close();
    }

    private void processarOpcao(int opcao) {
        switch (opcao) {
            case 1:
                cadastrarAutor();
                break;
            case 2:
                cadastrarLivro();
                break;
            case 3:
                listarAutores();
                break;
            case 4:
                listarLivros();
                break;
            case 5:
                pesquisarLivro();
                break;
            case 6:
                salvarDados();
                break;
            case 7:
                carregarDados();
                break;
            case 0:
                salvarDados(); // Salva automaticamente ao sair
                break;
            default:
                System.out.println("Opção inválida.");
        }
    }

    public void cadastrarAutor() {
        System.out.println("\n--- Cadastro de Autor ---");
        System.out.print("Digite o nome do autor: ");
        String nome = scanner.nextLine().trim();
        
        if (nome.isEmpty()) {
            System.out.println("Nome não pode estar vazio.");
            return;
        }
        
        System.out.print("Digite o sobrenome do autor: ");
        String sobrenome = scanner.nextLine().trim();
        
        if (sobrenome.isEmpty()) {
            System.out.println("Sobrenome não pode estar vazio.");
            return;
        }
        
        int novoId = autores.isEmpty() ? 1 : autores.get(autores.size() - 1).getId() + 1;
        Autor novoAutor = new Autor(nome, sobrenome, novoId);
        autores.add(novoAutor);
        
        System.out.println("Autor cadastrado com sucesso! ID: " + novoAutor.getId());
    }

    public void cadastrarLivro() {
        if (autores.isEmpty()) {
            System.out.println("Não é possível cadastrar um livro. Primeiro, cadastre um autor.");
            return;
        }

        System.out.println("\n--- Cadastro de Livro ---");
        System.out.print("Digite o título do livro: ");
        String titulo = scanner.nextLine().trim();
        
        if (titulo.isEmpty()) {
            System.out.println("Título não pode estar vazio.");
            return;
        }

        String isbn = null;
        boolean isbnValido = false;
        
        while (!isbnValido) {
            System.out.print("Digite o ISBN do livro (código único): ");
            isbn = scanner.nextLine().trim();
            
            if (isbn.isEmpty()) {
                System.out.println("ISBN não pode estar vazio.");
                continue;
            }
            
            final String isbnFinal = isbn;
            if (livros.stream().anyMatch(l -> l.getIsbn().equals(isbnFinal))) {
                System.out.println("Este ISBN já existe. Por favor, digite um ISBN único.");
            } else {
                isbnValido = true;
            }
        }
        
        int ano = 0;
        while (ano <= 0) {
            try {
                System.out.print("Digite o ano de publicação: ");
                String anoStr = scanner.nextLine().trim();
                ano = Integer.parseInt(anoStr);
                
                if (ano <= 0) {
                    System.out.println("Ano deve ser um número positivo.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor, digite um ano válido.");
            }
        }

        listarAutores();
        System.out.print("Digite o ID do autor para este livro: ");
        
        try {
            final int autorId = Integer.parseInt(scanner.nextLine().trim());
            
            Autor autorSelecionado = autores.stream()
                    .filter(a -> a.getId() == autorId)
                    .findFirst()
                    .orElse(null);

            if (autorSelecionado != null) {
                Livro novoLivro = new Livro(titulo, isbn, ano, autorSelecionado);
                if (livros.add(novoLivro)) {
                    System.out.println("Livro cadastrado com sucesso!");
                } else {
                    System.out.println("Erro: Livro com ISBN já existente não foi adicionado.");
                }
            } else {
                System.out.println("Autor com ID " + autorId + " não encontrado.");
            }
        } catch (NumberFormatException e) {
            System.out.println("ID do autor inválido. O livro não será cadastrado.");
        }
    }
    
    public void listarAutores() {
        System.out.println("\n--- Autores Cadastrados ---");
        if (autores.isEmpty()) {
            System.out.println("Nenhum autor cadastrado.");
        } else {
            autores.forEach(System.out::println);
        }
    }
    
    public void listarLivros() {
        System.out.println("\n--- Livros Cadastrados ---");
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro cadastrado.");
        } else {
            livros.forEach(System.out::println);
        }
    }

    public void pesquisarLivro() {
        System.out.println("\n--- Pesquisar Livro ---");
        System.out.print("Digite o título ou ISBN do livro: ");
        String termo = scanner.nextLine().trim();
        
        if (termo.isEmpty()) {
            System.out.println("Termo de pesquisa não pode estar vazio.");
            return;
        }

        ArrayList<Livro> resultados = new ArrayList<>();
        for (Livro livro : livros) {
            if (livro.getTitulo().toLowerCase().contains(termo.toLowerCase()) || 
                livro.getIsbn().equalsIgnoreCase(termo)) {
                resultados.add(livro);
            }
        }

        if (resultados.isEmpty()) {
            System.out.println("Nenhum livro encontrado com o termo '" + termo + "'.");
        } else {
            System.out.println("Livros encontrados:");
            resultados.forEach(System.out::println);
        }
    }

    @SuppressWarnings("unchecked")
    public void carregarDados() {
        File arquivoLivros = new File(ARQUIVO_LIVROS);
        File arquivoAutores = new File(ARQUIVO_AUTORES);

        if (arquivoLivros.exists() && arquivoAutores.exists()) {
            try (FileInputStream fisAutores = new FileInputStream(arquivoAutores);
                 ObjectInputStream oisAutores = new ObjectInputStream(fisAutores);
                 FileInputStream fisLivros = new FileInputStream(arquivoLivros);
                 ObjectInputStream oisLivros = new ObjectInputStream(fisLivros)) {

                // Carrega autores primeiro
                autores = (ArrayList<Autor>) oisAutores.readObject();
                // Depois carrega livros
                livros = (HashSet<Livro>) oisLivros.readObject();
                System.out.println("Dados carregados com sucesso!");
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Erro ao carregar os dados: " + e.getMessage());
                System.out.println("Iniciando com dados vazios.");
                livros = new HashSet<>();
                autores = new ArrayList<>();
            }
        } else {
            System.out.println("Arquivos de dados não encontrados. Iniciando com dados vazios.");
        }
    }

    public void salvarDados() {
        try (FileOutputStream fosAutores = new FileOutputStream(ARQUIVO_AUTORES);
             ObjectOutputStream oosAutores = new ObjectOutputStream(fosAutores);
             FileOutputStream fosLivros = new FileOutputStream(ARQUIVO_LIVROS);
             ObjectOutputStream oosLivros = new ObjectOutputStream(fosLivros)) {

            // Salva autores primeiro
            oosAutores.writeObject(autores);
            // Depois salva livros
            oosLivros.writeObject(livros);
            System.out.println("Dados salvos com sucesso!");
        } catch (IOException e) {
            System.out.println("Erro ao salvar os dados: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        GerenciadorBiblioteca sistema = new GerenciadorBiblioteca();
        sistema.exibirMenu();
    }
}