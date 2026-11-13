package br.com.agendacar.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;

public class MeusAgendamentosActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_meus_agendamentos);

        TextView btnDetalhes = findViewById(
                R.id.btnDetalhesAgendamento);

        Button btnNovo = findViewById(R.id.btnNovoAgendamento);
        TextView txtVoltar = findViewById(R.id.txtVoltarInicio);

        btnDetalhes.setOnClickListener(v ->
                startActivity(new Intent(this,
                        DetalhesAgendamentoActivity.class)));

        btnNovo.setOnClickListener(v ->
                startActivity(new Intent(this,
                        AgendarActivity.class)));

        txtVoltar.setOnClickListener(v -> finish());
    }
}
