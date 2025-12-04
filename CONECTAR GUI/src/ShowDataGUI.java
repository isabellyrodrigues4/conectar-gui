import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ShowDataGUI {
    private JFrame frame;
    private JTextArea textArea;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ShowDataGUI().createGUI());
    }

    // Criação da interface gráfica
    public void createGUI() {
        frame = new JFrame("Visualizador de Dados - MySQL (XAMPP)");
        frame.setSize(600, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Área de texto para exibir os resultados
        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Consolas", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(textArea);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Botão para carregar dados
        JButton loadButton = new JButton("Carregar Dados");
        loadButton.setFont(new Font("Arial", Font.BOLD, 14));
        loadButton.addActionListener(e -> loadData());
        frame.add(loadButton, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    // Método responsável por conectar e carregar os dados
    public void loadData() {
        String url = "jdbc:mysql://localhost:3306/testdb?useSSL=false&serverTimezone=UTC";
        String user = "root";
        String password = ""; // vazio por padrão no XAMPP
        String query = "SELECT * FROM users";

        try {
            // Carrega o driver JDBC manualmente
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Faz a conexão com o banco
            Connection conn = DriverManager.getConnection(url, user, password);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            textArea.setText(""); // limpa o texto anterior
            boolean temDados = false;

            while (rs.next()) {
                temDados = true;
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String email = rs.getString("email");

                textArea.append("ID: " + id + " | Nome: " + name + " | Email: " + email + "\n");
            }

            if (!temDados) {
                textArea.setText("Nenhum dado encontrado na tabela 'users'.");
            }

            rs.close();
            stmt.close();
            conn.close();

        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(frame,
                    "Driver JDBC do MySQL não encontrado!\n\nAdicione o mysql-connector-j.jar ao projeto.",
                    "Erro de Driver",
                    JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame,
                    "Erro ao conectar ou carregar dados do banco!\n\n" + e.getMessage(),
                    "Erro de Conexão",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
