package br.com.agendacar.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;

public class DetalhesAgendamentoActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_detalhes_agendamento);

        Button btnCancelar = findViewById(
                R.id.btnCancelarAgendamento);

        TextView txtVoltar = findViewById(
                R.id.txtVoltarAgendamentos);

        btnCancelar.setOnClickListener(v -> {
            Toast.makeText(this,
                    "Cancelamento será implementado depois!",
                    Toast.LENGTH_SHORT).show();
        });

        txtVoltar.setOnClickListener(v -> finish());
    }
}
