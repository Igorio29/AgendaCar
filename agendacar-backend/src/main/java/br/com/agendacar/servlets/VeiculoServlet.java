
package br.com.agendacar.servlets;

import br.com.agendacar.dao.VeiculoDAO;
import br.com.agendacar.models.Veiculo;

import com.google.gson.Gson;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/veiculos/*")
/** Expõe o CRUD de veículos no endpoint /api/veiculos. */
public class VeiculoServlet extends HttpServlet {

    private final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private final Gson gson = new Gson();

    private void configurarResposta(HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }

    // CADASTRAR
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");
        configurarResposta(response);

        Veiculo veiculo = gson.fromJson(request.getReader(), Veiculo.class);

        if (veiculo == null ||
            veiculo.getUsuarioId() <= 0 ||
            veiculo.getMarca() == null ||
            veiculo.getModelo() == null ||
            veiculo.getPlaca() == null ||
            veiculo.getAno() <= 0) {

            response.setStatus(400);
            response.getWriter().write(
                gson.toJson(Map.of("status", "error",
                    "message", "Dados inválidos."))
            );
            return;
        }

        if (veiculoDAO.cadastrar(veiculo)) {
            response.setStatus(201);
            response.getWriter().write(
                gson.toJson(Map.of("status", "success",
                    "message", "Veículo cadastrado!"))
            );
        } else {
            response.setStatus(500);
            response.getWriter().write(
                gson.toJson(Map.of("status", "error",
                    "message", "Não foi possível cadastrar o veículo."))
            );
        }
    }

    // LISTAR OU CONSULTAR
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        configurarResposta(response);

        String usuarioParam = request.getParameter("usuarioId");
        String idParam = request.getParameter("id");

        if (usuarioParam == null) {
            response.setStatus(400);
            response.getWriter().write(
                gson.toJson(Map.of("status", "error",
                    "message", "Informe o usuarioId."))
            );
            return;
        }

        try {
            int usuarioId = Integer.parseInt(usuarioParam);

            if (idParam != null) {
                int id = Integer.parseInt(idParam);

                Veiculo veiculo = veiculoDAO.buscarPorId(id, usuarioId);

                if (veiculo == null) {
                    response.setStatus(404);
                    response.getWriter().write(
                        gson.toJson(Map.of("status", "error",
                            "message", "Veículo não encontrado."))
                    );
                    return;
                }

                response.getWriter().write(gson.toJson(veiculo));

            } else {
                response.getWriter().write(
                    gson.toJson(veiculoDAO.listarPorUsuario(usuarioId))
                );
            }

        } catch (NumberFormatException e) {
            response.setStatus(400);
            response.getWriter().write(
                gson.toJson(Map.of("status", "error",
                    "message", "Parâmetros inválidos."))
            );
        }
    }

    // EDITAR
    @Override
    protected void doPut(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");
        configurarResposta(response);

        Veiculo veiculo = gson.fromJson(request.getReader(), Veiculo.class);

        if (veiculo == null ||
            veiculo.getId() <= 0 ||
            veiculo.getUsuarioId() <= 0 ||
            veiculo.getMarca() == null ||
            veiculo.getModelo() == null ||
            veiculo.getPlaca() == null ||
            veiculo.getAno() <= 0) {

            response.setStatus(400);
            response.getWriter().write(
                gson.toJson(Map.of("status", "error",
                    "message", "Dados inválidos."))
            );
            return;
        }

        if (veiculoDAO.atualizar(veiculo)) {
            response.getWriter().write(
                gson.toJson(Map.of("status", "success",
                    "message", "Veículo atualizado!"))
            );
        } else {
            response.setStatus(404);
            response.getWriter().write(
                gson.toJson(Map.of("status", "error",
                    "message", "Veículo não encontrado ou não atualizado."))
            );
        }
    }

    // EXCLUIR
    @Override
    protected void doDelete(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        configurarResposta(response);

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            int usuarioId = Integer.parseInt(request.getParameter("usuarioId"));

            if (veiculoDAO.excluir(id, usuarioId)) {
                response.getWriter().write(
                    gson.toJson(Map.of("status", "success",
                        "message", "Veículo excluído!"))
                );
            } else {
                response.setStatus(404);
                response.getWriter().write(
                    gson.toJson(Map.of("status", "error",
                        "message", "Veículo não encontrado."))
                );
            }

        } catch (Exception e) {
            response.setStatus(400);
            response.getWriter().write(
                gson.toJson(Map.of("status", "error",
                    "message", "Informe um ID e usuário válidos."))
            );
        }
    }
}
