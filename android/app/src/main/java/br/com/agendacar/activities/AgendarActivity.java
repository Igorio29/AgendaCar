package br.com.agendacar.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;
import br.com.agendacar.data.ApiClient;
import br.com.agendacar.data.SessionManager;

/** Reúne os dados escolhidos pelo usuário e solicita um novo agendamento. */
public class AgendarActivity extends BaseActivity {
    // Os IDs seguem a mesma ordem dos nomes mostrados no Spinner.
    private final ArrayList<Integer> veiculoIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_agendar);

        Button solicitar = findViewById(R.id.btnSolicitarAgendamento);
        Spinner veiculo = findViewById(R.id.spVeiculo);
        Spinner servico = findViewById(R.id.spServico);
        Spinner horario = findViewById(R.id.spHorario);
        EditText data = findViewById(R.id.edtData);
        EditText observacoes = findViewById(R.id.edtObservacao);

        servico.setAdapter(criarAdapter(new String[]{
                "Troca de óleo", "Revisão geral", "Freios",
                "Alinhamento e balanceamento", "Outro"
        }));
        horario.setAdapter(criarAdapter(new String[]{
                "08:00", "09:00", "10:00", "11:00",
                "13:00", "14:00", "15:00", "16:00"
        }));
        carregarVeiculos(veiculo);

        data.setOnClickListener(view -> abrirCalendario(data));
        solicitar.setOnClickListener(view -> {
            if (veiculoIds.isEmpty() || data.getText().toString().isEmpty()) {
                Toast.makeText(
                        this,
                        "Selecione um veículo e uma data.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            JSONObject body = new JSONObject();
            try {
                body.put("usuarioId", SessionManager.userId(this));
                body.put("veiculoId", veiculoIds.get(veiculo.getSelectedItemPosition()));
                body.put("dataHora", data.getText() + " " + horario.getSelectedItem() + ":00");
                body.put("servico", servico.getSelectedItem().toString());
                body.put("observacoes", observacoes.getText().toString().trim());
                body.put("status", "Agendado");
            } catch (Exception exception) {
                Toast.makeText(this, "Dados inválidos.", Toast.LENGTH_SHORT).show();
                return;
            }

            solicitar.setEnabled(false);
            ApiClient.post("agendamentos", body, new ApiClient.Callback() {
                @Override
                public void onSuccess(String response) {
                    startActivity(new Intent(
                            AgendarActivity.this,
                            MeusAgendamentosActivity.class
                    ));
                    finish();
                }

                @Override
                public void onError(String message) {
                    solicitar.setEnabled(true);
                    Toast.makeText(AgendarActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        });

        TextView voltar = findViewById(R.id.txtVoltarInicio);
        voltar.setOnClickListener(view -> finish());
    }

    private void abrirCalendario(EditText campoData) {
        Calendar hoje = Calendar.getInstance();
        new DatePickerDialog(
                this,
                (datePicker, ano, mes, dia) -> campoData.setText(
                        String.format(Locale.US, "%04d-%02d-%02d", ano, mes + 1, dia)
                ),
                hoje.get(Calendar.YEAR),
                hoje.get(Calendar.MONTH),
                hoje.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private ArrayAdapter<String> criarAdapter(String[] valores) {
        return new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                valores
        );
    }

    /** Consulta os veículos do usuário antes de liberar a escolha no formulário. */
    private void carregarVeiculos(Spinner spinner) {
        String caminho = "veiculos?usuarioId=" + SessionManager.userId(this);
        ApiClient.get(caminho, new ApiClient.Callback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONArray veiculos = new JSONArray(response);
                    ArrayList<String> nomes = new ArrayList<>();
                    veiculoIds.clear();

                    for (int indice = 0; indice < veiculos.length(); indice++) {
                        JSONObject veiculo = veiculos.getJSONObject(indice);
                        veiculoIds.add(veiculo.getInt("id"));
                        nomes.add(
                                veiculo.getString("marca") + " "
                                        + veiculo.getString("modelo") + " • "
                                        + veiculo.getString("placa")
                        );
                    }

                    spinner.setAdapter(new ArrayAdapter<>(
                            AgendarActivity.this,
                            android.R.layout.simple_spinner_dropdown_item,
                            nomes
                    ));
                } catch (Exception exception) {
                    onError("Não foi possível ler os veículos.");
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(AgendarActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
