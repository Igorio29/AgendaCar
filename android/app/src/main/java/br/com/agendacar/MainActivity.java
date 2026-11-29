package br.com.agendacar;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;
import org.json.JSONObject;

import br.com.agendacar.activities.CadastroActivity;
import br.com.agendacar.activities.InicioActivity;
import br.com.agendacar.data.ApiClient;
import br.com.agendacar.data.SessionManager;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_main);

        Button btnEntrar = findViewById(R.id.btnEntrar);
        EditText edtEmail = findViewById(R.id.edtEmail);
        EditText edtSenha = findViewById(R.id.edtSenha);
        TextView txtCadastro = findViewById(R.id.txtCadastro);

        btnEntrar.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String senha = edtSenha.getText().toString();
            if (email.isEmpty() || senha.isEmpty()) { Toast.makeText(this, "Informe e-mail e senha.", Toast.LENGTH_SHORT).show(); return; }
            btnEntrar.setEnabled(false);
            JSONObject body = new JSONObject();
            try { body.put("email", email); body.put("senha", senha); } catch (Exception ignored) {}
            ApiClient.post("usuarios/login", body, new ApiClient.Callback() {
                public void onSuccess(String response) {
                    btnEntrar.setEnabled(true);
                    try {
                        JSONObject json = new JSONObject(response);
                        SessionManager.save(MainActivity.this, json.getInt("id"), json.getString("nome"), json.getString("email"));
                        startActivity(new Intent(MainActivity.this, InicioActivity.class)); finish();
                    } catch (Exception e) { onError("Resposta inválida da API."); }
                }
                public void onError(String message) { btnEntrar.setEnabled(true); Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show(); }
            });
        });

        txtCadastro.setOnClickListener(v -> {
            startActivity(new Intent(this, CadastroActivity.class));
        });
    }
}
