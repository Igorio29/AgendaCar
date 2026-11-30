
package br.com.agendacar.database;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Carrega a configuração local e abre conexões JDBC com o MySQL. */
public class Conexao {

    private static final Properties CONFIG = new Properties();

    static {
        // Este bloco roda uma única vez, quando a classe é carregada.
        try (InputStream arquivo = Conexao.class
                .getClassLoader()
                .getResourceAsStream("local.properties")) {

            if (arquivo == null) {
                throw new RuntimeException(
                    "Arquivo local.properties não encontrado!"
                );
            }

            CONFIG.load(arquivo);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao carregar configurações do banco.", e);
        }
    }

    public static Connection conectar() throws SQLException {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL não encontrado!", e);
        }

        String url = CONFIG.getProperty("db.url");
        String usuario = CONFIG.getProperty("db.username");
        String senha = CONFIG.getProperty("db.password");

        return DriverManager.getConnection(url, usuario, senha);
    }
}
