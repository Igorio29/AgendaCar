package br.com.agendacar.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import br.com.agendacar.BaseActivity;
import br.com.agendacar.MainActivity;
import br.com.agendacar.R;

public class PerfilActivity extends BaseActivity {

    private boolean editando = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_perfil);

        EditText edtNome = findViewById(R.id.edtNomePerfil);
        EditText edtEmail = findViewById(R.id.edtEmailPerfil);
        EditText edtTelefone = findViewById(R.id.edtTelefonePerfil);

        Button btnEditar = findViewById(R.id.btnEditarPerfil);
        Button btnSair = findViewById(R.id.btnSair);
        TextView txtVoltar = findViewById(R.id.txtVoltarInicio);

        btnEditar.setOnClickListener(v -> {
            editando = !editando;

            edtNome.setEnabled(editando);
            edtEmail.setEnabled(editando);
            edtTelefone.setEnabled(editando);

            btnEditar.setText(editando ? "SALVAR ALTERAÇÕES" : "EDITAR PERFIL");

            if (!editando) {
                Toast.makeText(this,
                        "Alterações serão salvas na integração futura!",
                        Toast.LENGTH_SHORT).show();
            }
        });

        btnSair.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        txtVoltar.setOnClickListener(v -> finish());
    }
}
