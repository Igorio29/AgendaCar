package br.com.agendacar.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;
import br.com.agendacar.data.ApiClient;
import br.com.agendacar.data.SessionManager;

/** Tela responsável pelo cadastro de um veículo do usuário conectado. */
public class AdicionarVeiculoActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_adicionar_veiculo);

        Button salvar = findViewById(R.id.btnSalvarVeiculo);
        EditText marca = findViewById(R.id.edtMarca);
        EditText modelo = findViewById(R.id.edtModelo);
        EditText ano = findViewById(R.id.edtAno);
        EditText placa = findViewById(R.id.edtPlaca);
        EditText cor = findViewById(R.id.edtCor);

        salvar.setOnClickListener(view -> {
            // Os quatro primeiros campos são obrigatórios; a cor é opcional.
            boolean camposInvalidos = marca.getText().toString().trim().isEmpty()
                    || modelo.getText().toString().trim().isEmpty()
                    || ano.getText().toString().isEmpty()
                    || placa.getText().toString().trim().isEmpty();

            if (camposInvalidos) {
                Toast.makeText(
                        this,
                        "Preencha marca, modelo, ano e placa.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            JSONObject body = new JSONObject();
            try {
                // O usuarioId associa o veículo ao usuário da sessão local.
                body.put("usuarioId", SessionManager.userId(this));
                body.put("marca", marca.getText().toString().trim());
                body.put("modelo", modelo.getText().toString().trim());
                body.put("ano", Integer.parseInt(ano.getText().toString()));
                body.put("placa", placa.getText().toString().trim().toUpperCase());
                body.put("cor", cor.getText().toString().trim());
            } catch (Exception exception) {
                Toast.makeText(this, "Ano inválido.", Toast.LENGTH_SHORT).show();
                return;
            }

            salvar.setEnabled(false);
            ApiClient.post("veiculos", body, new ApiClient.Callback() {
                @Override
                public void onSuccess(String response) {
                    Toast.makeText(
                            AdicionarVeiculoActivity.this,
                            "Veículo cadastrado!",
                            Toast.LENGTH_SHORT
                    ).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    salvar.setEnabled(true);
                    Toast.makeText(
                            AdicionarVeiculoActivity.this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();
                }
            });
        });

        TextView voltar = findViewById(R.id.txtVoltarGaragem);
        voltar.setOnClickListener(view -> finish());
    }
}
