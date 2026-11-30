
package br.com.agendacar.servlets;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import br.com.agendacar.dao.UsuarioDAO;
import br.com.agendacar.models.Usuario;

import com.google.gson.Gson;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/usuarios/login")
/** Recebe as credenciais em JSON e devolve os dados básicos do usuário. */
public class LoginServlet extends HttpServlet {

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

            // O Gson transforma o JSON recebido em um objeto Usuario.
            Usuario dados = gson.fromJson(json.toString(), Usuario.class);

            if (dados == null || dados.getEmail() == null ||
                    dados.getSenha() == null) {

                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                    "{\"status\":\"error\",\"message\":\"Informe email e senha.\"}"
                );
                return;
            }

            Usuario usuario = usuarioDAO.buscarPorEmail(dados.getEmail());

            if (usuario == null ||
                    !usuario.getSenha().equals(dados.getSenha())) {

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write(
                    "{\"status\":\"error\",\"message\":\"Email ou senha incorretos.\"}"
                );
                return;
            }

            Map<String, Object> resultado = new LinkedHashMap<>();
            resultado.put("status", "success");
            resultado.put("message", "Login realizado!");
            resultado.put("id", usuario.getId());
            resultado.put("nome", usuario.getNome());
            resultado.put("email", usuario.getEmail());

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(resultado));

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "{\"status\":\"error\",\"message\":\"Erro ao processar login.\"}"
            );
        }
    }
}
