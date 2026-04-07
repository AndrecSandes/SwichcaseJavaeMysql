package swichcasebasico;

import java.sql.*;
import java.util.Scanner;

public class Main {

    // ===== CONFIGURAÇÕES DO BANCO =====
    private static final String URL = "";
    private static final String USER = "";
    private static final String PASSWORD = "";

    // ===== CONEXÃO =====
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ===== CRIAÇÃO DA TABELA NO BD =====
    public static void criarTabela() {
        String sql = """
                CREATE TABLE IF NOT EXISTS funcionarios (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nome VARCHAR(100) NOT NULL,
                    sobrenome VARCHAR(100) NOT NULL,
                    idade INT NOT NULL
                )
                """;
        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Tabela verificada/criada com sucesso!");
        } catch (SQLException e) {
            System.out.println("Erro ao criar tabela: " + e.getMessage());
        }
    }

    // ===== 1. INSERIR =====
    public static void inserirFuncionario(Scanner sc) {
        System.out.print("Nome: ");
        String nome = sc.nextLine();
        System.out.print("Sobrenome: ");
        String sobrenome = sc.nextLine();
        System.out.print("Idade: ");
        int idade = sc.nextInt();
        sc.nextLine();

        String sql = "INSERT INTO funcionarios (nome, sobrenome, idade) VALUES (?, ?, ?)";

        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setString(2, sobrenome);
            ps.setInt(3, idade);
            ps.executeUpdate();
            System.out.println("Funcionário inserido com sucesso!");
        } catch (SQLException e) {
            System.out.println("Erro ao inserir: " + e.getMessage());
        }
    }

    // ===== 2. LISTAR =====
    public static void listarFuncionarios() {
        String sql = "SELECT * FROM funcionarios";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n=== LISTA DE FUNCIONÁRIOS ===");
            boolean temDados = false;

            while (rs.next()) {
                temDados = true;
                System.out.printf("ID: %d | Nome: %s %s | Idade: %d%n",
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("sobrenome"),
                        rs.getInt("idade"));
            }

            if (!temDados) System.out.println("Nenhum funcionário cadastrado.");

        } catch (SQLException e) {
            System.out.println("Erro ao listar: " + e.getMessage());
        }
    }

    // ===== 3. BUSCAR POR CÓDIGO =====
    public static void buscarPorCodigo(Scanner sc) {
        System.out.print("Digite o ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "SELECT * FROM funcionarios WHERE id = ?";

        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.printf("ID: %d | Nome: %s %s | Idade: %d%n",
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("sobrenome"),
                        rs.getInt("idade"));
            } else {
                System.out.println("Funcionário não encontrado.");
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar: " + e.getMessage());
        }
    }

    // ===== 4. ATUALIZAR =====
    public static void atualizarFuncionario(Scanner sc) {
        System.out.print("ID do funcionário a atualizar: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Novo nome: ");
        String nome = sc.nextLine();
        System.out.print("Novo sobrenome: ");
        String sobrenome = sc.nextLine();
        System.out.print("Nova idade: ");
        int idade = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE funcionarios SET nome=?, sobrenome=?, idade=? WHERE id=?";

        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setString(2, sobrenome);
            ps.setInt(3, idade);
            ps.setInt(4, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Atualizado com sucesso!" : "ID não encontrado.");
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar: " + e.getMessage());
        }
    }

    // ===== 5. EXCLUIR =====
    public static void excluirFuncionario(Scanner sc) {
        System.out.print("ID do funcionário a excluir: ");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "DELETE FROM funcionarios WHERE id=?";

        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Excluído com sucesso!" : "ID não encontrado.");
        } catch (SQLException e) {
            System.out.println("Erro ao excluir: " + e.getMessage());
        }
    }

    // ===== MAIN =====
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        criarTabela();

        int opcao;

        do {
            System.out.println("\n===== MENU =====");
            System.out.println("1 - Inserir funcionário");
            System.out.println("2 - Listar funcionários");
            System.out.println("3 - Buscar funcionário por código");
            System.out.println("4 - Atualizar funcionário");
            System.out.println("5 - Excluir funcionário");
            System.out.println("0 - Sair");
            System.out.print("Escolha: ");
            opcao = sc.nextInt();
            sc.nextLine();

            switch (opcao) {
                case 1 -> inserirFuncionario(sc);
                case 2 -> listarFuncionarios();
                case 3 -> buscarPorCodigo(sc);
                case 4 -> atualizarFuncionario(sc);
                case 5 -> excluirFuncionario(sc);
                case 0 -> System.out.println("Saindo...");
                default -> System.out.println("Opção inválida!");
            }

        } while (opcao != 0);

        sc.close();
    }
}

//==== FASHION ====