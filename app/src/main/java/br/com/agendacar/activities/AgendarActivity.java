package br.com.agendacar.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;

public class AgendarActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_agendar);

        Button btnSolicitar = findViewById(
                R.id.btnSolicitarAgendamento);

        TextView txtVoltar = findViewById(R.id.txtVoltarInicio);

        btnSolicitar.setOnClickListener(v -> {
            Toast.makeText(this,
                    "Solicitação será implementada depois!",
                    Toast.LENGTH_SHORT).show();

            startActivity(new Intent(this,
                    MeusAgendamentosActivity.class));
        });

        txtVoltar.setOnClickListener(v -> finish());
    }
}
