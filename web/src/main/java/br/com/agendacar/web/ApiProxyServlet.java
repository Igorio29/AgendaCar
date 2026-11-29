package br.com.agendacar.web;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Set;

/**
 * Proxy estritamente HTTP para a API existente. Não contém regras de negócio,
 * não acessa banco de dados e só encaminha os endpoints conhecidos do AgendaCar.
 */
@WebServlet(urlPatterns = "/api-proxy/*", loadOnStartup = 1)
public class ApiProxyServlet extends HttpServlet {
    private static final Set<String> ROTAS = Set.of(
            "/api/health", "/api/usuarios/login", "/api/usuarios/cadastrar",
            "/api/veiculos", "/api/agendamentos");
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();
    private String apiBaseUrl;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        String ambiente = System.getenv("AGENDACAR_API_URL");
        String configurada = ambiente == null || ambiente.isBlank()
                ? config.getServletContext().getInitParameter("agendacar.api.url") : ambiente;
        apiBaseUrl = (configurada == null || configurada.isBlank()
                ? "http://localhost:8080/agendacar-backend" : configurada).replaceAll("/+$", "");
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException { encaminhar(req, resp); }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException { encaminhar(req, resp); }
    @Override protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException { encaminhar(req, resp); }
    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException { encaminhar(req, resp); }

    private void encaminhar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String caminho = req.getPathInfo() == null ? "" : req.getPathInfo();
        if (!ROTAS.contains(caminho)) {
            jsonErro(resp, 404, "Endpoint não permitido pelo proxy web.");
            return;
        }
        String destino = apiBaseUrl + caminho + (req.getQueryString() == null ? "" : "?" + req.getQueryString());
        byte[] corpo = req.getInputStream().readAllBytes();
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(destino))
                .timeout(Duration.ofSeconds(15)).header("Accept", "application/json");
        if (corpo.length > 0) builder.header("Content-Type", "application/json; charset=UTF-8");
        builder.method(req.getMethod(), corpo.length == 0
                ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofByteArray(corpo));
        try {
            HttpResponse<byte[]> resposta = client.send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());
            resp.setStatus(resposta.statusCode());
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            // A API existente declara e produz UTF-8. A conversão explícita evita
            // que o container interprete mensagens acentuadas com o charset padrão.
            resp.getWriter().write(new String(resposta.body(), StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            jsonErro(resp, 503, "Comunicação com a API interrompida.");
        } catch (IllegalArgumentException | IOException e) {
            jsonErro(resp, 503, "API AgendaCar indisponível.");
        }
    }

    private void jsonErro(HttpServletResponse resp, int status, String mensagem) throws IOException {
        resp.setStatus(status); resp.setContentType("application/json"); resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write("{\"status\":\"error\",\"message\":\"" + mensagem + "\"}");
    }
}
