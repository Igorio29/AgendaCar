
package br.com.agendacar.servlets;

import java.io.IOException;
import java.sql.Connection;

import br.com.agendacar.database.Conexao;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/db-test")
/** Endpoint de diagnóstico que testa se a API consegue acessar o MySQL. */
public class TesteConexaoServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try (Connection conexao = Conexao.conectar()) {
            response.getWriter().write(
                    "{\"status\":\"online\",\"message\":\"MySQL conectado!\"}");

        } catch (Exception e) {
            response.setStatus(500);

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(
                    "{\"status\":\"error\",\"message\":\""
                            + e.getMessage().replace("\"", "'") + "\"}");

            e.printStackTrace();
        }
    }
}
