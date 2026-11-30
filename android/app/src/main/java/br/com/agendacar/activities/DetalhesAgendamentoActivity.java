package br.com.agendacar.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;
import br.com.agendacar.data.ApiClient;
import br.com.agendacar.data.SessionManager;

/** Exibe um agendamento, completa os dados do veículo e permite cancelá-lo. */
public class DetalhesAgendamentoActivity extends BaseActivity {
    private int id;
    private int veiculoId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_detalhes_agendamento);

        Button cancelar = findViewById(R.id.btnCancelarAgendamento);

        try {
            JSONObject agendamento = new JSONObject(
                    getIntent().getStringExtra("agendamento"));
            id = agendamento.getInt("id");
            veiculoId = agendamento.getInt("veiculoId");

            String status = agendamento.optString("status", "Agendado");
            texto(R.id.txtStatusAgendamento, status);
            texto(R.id.txtServicoDetalhe, agendamento.optString("servico"));
            texto(R.id.txtDataHoraDetalhe,
                    formatarData(agendamento.optString("dataHora")));

            String observacoes = agendamento.optString("observacoes").trim();
            texto(R.id.txtObservacaoDetalhe,
                    observacoes.isEmpty() ? "Sem observações" : observacoes);

            if ("Cancelado".equalsIgnoreCase(status)) {
                cancelar.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Dados do agendamento inválidos.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        carregarVeiculo();

        cancelar.setOnClickListener(v -> ApiClient.delete(
                "agendamentos?id=" + id + "&usuarioId=" + SessionManager.userId(this),
                new ApiClient.Callback() {
                    @Override
                    public void onSuccess(String response) {
                        Toast.makeText(DetalhesAgendamentoActivity.this,
                                "Agendamento cancelado.", Toast.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(DetalhesAgendamentoActivity.this,
                                message, Toast.LENGTH_LONG).show();
                    }
                }));

        findViewById(R.id.txtVoltarAgendamentos).setOnClickListener(v -> finish());
    }

    private void carregarVeiculo() {
        String caminho = "veiculos?usuarioId=" + SessionManager.userId(this)
                + "&id=" + veiculoId;
        ApiClient.get(caminho, new ApiClient.Callback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject veiculo = new JSONObject(response);
                    texto(R.id.txtVeiculoDetalhe,
                            veiculo.optString("marca") + " " + veiculo.optString("modelo"));
                    texto(R.id.txtPlacaDetalhe, veiculo.optString("placa", "—"));
                } catch (Exception e) {
                    onError("Não foi possível ler os dados do veículo.");
                }
            }

            @Override
            public void onError(String message) {
                texto(R.id.txtVeiculoDetalhe, "Veículo #" + veiculoId);
                texto(R.id.txtPlacaDetalhe, "—");
                Toast.makeText(DetalhesAgendamentoActivity.this,
                        message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String formatarData(String valor) {
        try {
            LocalDateTime data = LocalDateTime.parse(valor);
            return data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy • HH:mm"));
        } catch (Exception ignored) {
            return valor;
        }
    }

    private void texto(int idView, String valor) {
        ((TextView) findViewById(idView)).setText(valor);
    }
}
