
package br.com.agendacar.servlets;

import br.com.agendacar.dao.AgendamentoDAO;
import br.com.agendacar.models.Agendamento;

import com.google.gson.Gson;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/agendamentos")
/** Expõe as operações HTTP usadas para administrar agendamentos. */
public class AgendamentoServlet extends HttpServlet {

    private final AgendamentoDAO agendamentoDAO = new AgendamentoDAO();
    private final Gson gson = new Gson();

    private void configurarResposta(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }

    private void responder(HttpServletResponse response, int status,
                           String mensagem) throws IOException {
        // Padroniza as respostas simples de sucesso e erro.
        response.setStatus(status);
        response.getWriter().write(
            gson.toJson(Map.of(
                "status", status >= 400 ? "error" : "success",
                "message", mensagem
            ))
        );
    }

    // CADASTRAR
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");
        configurarResposta(response);

        try {
            Agendamento agendamento =
                gson.fromJson(request.getReader(), Agendamento.class);

            if (agendamento == null ||
                agendamento.getUsuarioId() <= 0 ||
                agendamento.getVeiculoId() <= 0 ||
                agendamento.getDataHora() == null ||
                agendamento.getServico() == null ||
                agendamento.getServico().isBlank()) {

                responder(response, 400, "Dados inválidos.");
                return;
            }

            if (agendamentoDAO.cadastrar(agendamento)) {
                responder(response, 201, "Agendamento cadastrado!");
            } else {
                responder(response, 500, "Não foi possível cadastrar o agendamento.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            responder(response, 400, "Erro ao processar os dados.");
        }
    }

    // LISTAR OU CONSULTAR
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        configurarResposta(response);

        try {
            String usuarioParam = request.getParameter("usuarioId");
            String idParam = request.getParameter("id");

            if (usuarioParam == null) {
                responder(response, 400, "Informe o usuarioId.");
                return;
            }

            int usuarioId = Integer.parseInt(usuarioParam);

            if (idParam != null) {
                int id = Integer.parseInt(idParam);

                Agendamento agendamento =
                    agendamentoDAO.buscarPorId(id, usuarioId);

                if (agendamento == null) {
                    responder(response, 404, "Agendamento não encontrado.");
                    return;
                }

                response.getWriter().write(gson.toJson(agendamento));

            } else {
                response.getWriter().write(
                    gson.toJson(agendamentoDAO.listarPorUsuario(usuarioId))
                );
            }

        } catch (NumberFormatException e) {
            responder(response, 400, "Parâmetros inválidos.");
        }
    }

    // EDITAR
    @Override
    protected void doPut(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");
        configurarResposta(response);

        try {
            Agendamento agendamento =
                gson.fromJson(request.getReader(), Agendamento.class);

            if (agendamento == null ||
                agendamento.getId() <= 0 ||
                agendamento.getUsuarioId() <= 0 ||
                agendamento.getVeiculoId() <= 0 ||
                agendamento.getDataHora() == null ||
                agendamento.getServico() == null ||
                agendamento.getServico().isBlank()) {

                responder(response, 400, "Dados inválidos.");
                return;
            }

            if (agendamentoDAO.atualizar(agendamento)) {
                responder(response, 200, "Agendamento atualizado!");
            } else {
                responder(response, 404,
                    "Agendamento não encontrado ou não atualizado.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            responder(response, 400, "Erro ao processar os dados.");
        }
    }

    // CANCELAR
    @Override
    protected void doDelete(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        configurarResposta(response);

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            int usuarioId = Integer.parseInt(request.getParameter("usuarioId"));

            if (agendamentoDAO.cancelar(id, usuarioId)) {
                responder(response, 200, "Agendamento cancelado!");
            } else {
                responder(response, 404, "Agendamento não encontrado ou já cancelado.");
            }

        } catch (Exception e) {
            responder(response, 400, "Informe um ID e usuário válidos.");
        }
    }
}
