package br.com.agendacar.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import org.json.JSONObject;

import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;
import br.com.agendacar.data.ApiClient;

/** Coleta os dados de uma nova conta e os envia ao endpoint de cadastro. */
public class CadastroActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_cadastro);

        TextView txtVoltarLogin = findViewById(R.id.txtVoltarLogin);
        EditText nome = findViewById(R.id.edtNome);
        EditText email = findViewById(R.id.edtEmail);
        EditText telefone = findViewById(R.id.edtTelefone);
        EditText senha = findViewById(R.id.edtSenha);
        EditText confirmar = findViewById(R.id.edtConfirmarSenha);
        Button cadastrar = findViewById(R.id.btnCadastrar);

        cadastrar.setOnClickListener(v -> {
            boolean faltamDados = nome.getText().toString().trim().isEmpty()
                    || email.getText().toString().trim().isEmpty()
                    || senha.getText().toString().isEmpty();
            if (faltamDados) {
                Toast.makeText(
                        this,
                        "Preencha os campos obrigatórios.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            if (!senha.getText().toString().equals(confirmar.getText().toString())) {
                Toast.makeText(
                        this,
                        "As senhas não conferem.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
            JSONObject body = new JSONObject();
            try {
                body.put("nome", nome.getText().toString().trim());
                body.put("email", email.getText().toString().trim());
                body.put("telefone", telefone.getText().toString().trim());
                body.put("senha", senha.getText().toString());
            } catch (Exception exception) {
                Toast.makeText(this, "Dados inválidos.", Toast.LENGTH_SHORT).show();
                return;
            }
            cadastrar.setEnabled(false);
            ApiClient.post("usuarios/cadastrar", body, new ApiClient.Callback() {
                @Override
                public void onSuccess(String response) {
                    Toast.makeText(
                            CadastroActivity.this,
                            "Conta criada. Faça seu login.",
                            Toast.LENGTH_LONG
                    ).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    cadastrar.setEnabled(true);
                    Toast.makeText(
                            CadastroActivity.this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();
                }
            });
        });

        txtVoltarLogin.setOnClickListener(v -> finish());
    }
}
