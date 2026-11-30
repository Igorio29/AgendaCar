
package br.com.agendacar.models;

/** Reúne os dados de um serviço agendado para determinado veículo. */
/** Reúne os dados de um serviço agendado para determinado veículo. */
public class Agendamento {
    private int id;
    private int usuarioId;
    private int veiculoId;
    private String dataHora;
    private String servico;
    private String observacoes;
    private String status;

    public Agendamento() {
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public int getUsuarioId() {
        return usuarioId;
    }
    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public int getVeiculoId() {
        return veiculoId;
    }
    public void setVeiculoId(int veiculoId) {
        this.veiculoId = veiculoId;
    }

    public String getDataHora() {
        return dataHora;
    }
    public void setDataHora(String dataHora) {
        this.dataHora = dataHora;
    }

    public String getServico() {
        return servico;
    }
    public void setServico(String servico) {
        this.servico = servico;
    }

    public String getObservacoes() {
        return observacoes;
    }
    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
}
