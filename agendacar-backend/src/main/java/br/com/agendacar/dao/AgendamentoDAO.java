
package br.com.agendacar.dao;

import br.com.agendacar.database.Conexao;
import br.com.agendacar.models.Agendamento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Executa cadastro, consulta, edição e cancelamento de agendamentos. */
public class AgendamentoDAO {

    // Converte a data recebida para o formato do MySQL
    private Timestamp converterData(String dataHora) {
        // A interface envia texto; o JDBC precisa de Timestamp para gravar DATETIME.
        if (dataHora.length() == 16) {
            dataHora += ":00";
        }

        return Timestamp.valueOf(dataHora.replace("T", " "));
    }

    // CADASTRAR
    public boolean cadastrar(Agendamento agendamento) {
        String sql = """
            INSERT INTO agendamentos
            (usuario_id, veiculo_id, data_hora, servico, observacoes)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, agendamento.getUsuarioId());
            stmt.setInt(2, agendamento.getVeiculoId());
            stmt.setTimestamp(3, converterData(agendamento.getDataHora()));
            stmt.setString(4, agendamento.getServico());
            stmt.setString(5, agendamento.getObservacoes());

            return stmt.executeUpdate() > 0;

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }

    // LISTAR AGENDAMENTOS DO USUÁRIO
    public List<Agendamento> listarPorUsuario(int usuarioId) {
        List<Agendamento> agendamentos = new ArrayList<>();

        String sql = """
            SELECT * FROM agendamentos
            WHERE usuario_id = ?
            ORDER BY data_hora DESC
        """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);

            try (ResultSet resultado = stmt.executeQuery()) {
                while (resultado.next()) {
                    agendamentos.add(mapearAgendamento(resultado));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return agendamentos;
    }

    // BUSCAR AGENDAMENTO POR ID
    public Agendamento buscarPorId(int id, int usuarioId) {
        String sql = """
            SELECT * FROM agendamentos
            WHERE id = ? AND usuario_id = ?
        """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.setInt(2, usuarioId);

            try (ResultSet resultado = stmt.executeQuery()) {
                if (resultado.next()) {
                    return mapearAgendamento(resultado);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // EDITAR
    public boolean atualizar(Agendamento agendamento) {
        String sql = """
            UPDATE agendamentos
            SET veiculo_id = ?, data_hora = ?, servico = ?, observacoes = ?
            WHERE id = ? AND usuario_id = ? AND status <> 'Cancelado'
        """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, agendamento.getVeiculoId());
            stmt.setTimestamp(2, converterData(agendamento.getDataHora()));
            stmt.setString(3, agendamento.getServico());
            stmt.setString(4, agendamento.getObservacoes());
            stmt.setInt(5, agendamento.getId());
            stmt.setInt(6, agendamento.getUsuarioId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }

    // CANCELAR
    public boolean cancelar(int id, int usuarioId) {
        // Preserva o histórico alterando o status em vez de apagar o registro.
        String sql = """
            UPDATE agendamentos
            SET status = 'Cancelado'
            WHERE id = ? AND usuario_id = ? AND status <> 'Cancelado'
        """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.setInt(2, usuarioId);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // MAPEAR RESULTADO DO BANCO
    private Agendamento mapearAgendamento(ResultSet resultado)
            throws SQLException {

        Agendamento agendamento = new Agendamento();

        agendamento.setId(resultado.getInt("id"));
        agendamento.setUsuarioId(resultado.getInt("usuario_id"));
        agendamento.setVeiculoId(resultado.getInt("veiculo_id"));
        agendamento.setDataHora(
            resultado.getTimestamp("data_hora").toLocalDateTime().toString()
        );
        agendamento.setServico(resultado.getString("servico"));
        agendamento.setObservacoes(resultado.getString("observacoes"));
        agendamento.setStatus(resultado.getString("status"));

        return agendamento;
    }
}
