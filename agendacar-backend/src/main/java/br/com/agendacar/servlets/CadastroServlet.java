
package br.com.agendacar.servlets;

import java.io.BufferedReader;
import java.io.IOException;

import br.com.agendacar.dao.UsuarioDAO;
import br.com.agendacar.models.Usuario;

import com.google.gson.Gson;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/usuarios/cadastrar")
/** Valida o JSON de cadastro e encaminha a gravação ao UsuarioDAO. */
public class CadastroServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            StringBuilder json = new StringBuilder();
            String linha;

            try (BufferedReader reader = request.getReader()) {
                while ((linha = reader.readLine()) != null) {
                    json.append(linha);
                }
            }

            Usuario usuario = gson.fromJson(json.toString(), Usuario.class);

            if (usuario == null ||
                usuario.getNome() == null ||
                usuario.getEmail() == null ||
                usuario.getSenha() == null) {

                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                    "{\"status\":\"error\",\"message\":\"Dados obrigatórios não informados.\"}"
                );
                return;
            }

            if (usuarioDAO.cadastrar(usuario)) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                response.getWriter().write(
                    "{\"status\":\"success\",\"message\":\"Usuário cadastrado!\"}"
                );
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write(
                    "{\"status\":\"error\",\"message\":\"Erro ao cadastrar usuário.\"}"
                );
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "{\"status\":\"error\",\"message\":\"JSON inválido.\"}"
            );
        }
    }
}
