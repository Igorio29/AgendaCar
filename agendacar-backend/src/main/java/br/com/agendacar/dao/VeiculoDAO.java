
package br.com.agendacar.dao;

import br.com.agendacar.database.Conexao;
import br.com.agendacar.models.Veiculo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Concentra o CRUD de veículos e limita os dados ao proprietário. */
public class VeiculoDAO {

    // CADASTRAR
    public boolean cadastrar(Veiculo veiculo) {
        String sql = """
            INSERT INTO veiculos
            (usuario_id, marca, modelo, ano, placa, cor)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, veiculo.getUsuarioId());
            stmt.setString(2, veiculo.getMarca());
            stmt.setString(3, veiculo.getModelo());
            stmt.setInt(4, veiculo.getAno());
            stmt.setString(5, veiculo.getPlaca());
            stmt.setString(6, veiculo.getCor());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // LISTAR VEÍCULOS DO USUÁRIO
    public List<Veiculo> listarPorUsuario(int usuarioId) {
        List<Veiculo> veiculos = new ArrayList<>();

        String sql = "SELECT * FROM veiculos WHERE usuario_id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);

            try (ResultSet resultado = stmt.executeQuery()) {
                while (resultado.next()) {
                    veiculos.add(mapearVeiculo(resultado));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return veiculos;
    }

    // BUSCAR UM VEÍCULO
    public Veiculo buscarPorId(int id, int usuarioId) {
        String sql = """
            SELECT * FROM veiculos
            WHERE id = ? AND usuario_id = ?
        """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.setInt(2, usuarioId);

            try (ResultSet resultado = stmt.executeQuery()) {
                if (resultado.next()) {
                    return mapearVeiculo(resultado);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // EDITAR VEÍCULO
    public boolean atualizar(Veiculo veiculo) {
        String sql = """
            UPDATE veiculos
            SET marca = ?, modelo = ?, ano = ?, placa = ?, cor = ?
            WHERE id = ? AND usuario_id = ?
        """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, veiculo.getMarca());
            stmt.setString(2, veiculo.getModelo());
            stmt.setInt(3, veiculo.getAno());
            stmt.setString(4, veiculo.getPlaca());
            stmt.setString(5, veiculo.getCor());
            stmt.setInt(6, veiculo.getId());
            stmt.setInt(7, veiculo.getUsuarioId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // EXCLUIR VEÍCULO
    public boolean excluir(int id, int usuarioId) {
        String sql = """
            DELETE FROM veiculos
            WHERE id = ? AND usuario_id = ?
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

    // CONVERTER RESULTADO DO BANCO EM OBJETO
    private Veiculo mapearVeiculo(ResultSet resultado) throws SQLException {
        Veiculo veiculo = new Veiculo();

        veiculo.setId(resultado.getInt("id"));
        veiculo.setUsuarioId(resultado.getInt("usuario_id"));
        veiculo.setMarca(resultado.getString("marca"));
        veiculo.setModelo(resultado.getString("modelo"));
        veiculo.setAno(resultado.getInt("ano"));
        veiculo.setPlaca(resultado.getString("placa"));
        veiculo.setCor(resultado.getString("cor"));

        return veiculo;
    }
}
