package br.com.agendacar.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;

public class InicioActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_inicio);

        TextView btnVeiculos = findViewById(R.id.btnVeiculos);
        TextView btnHistorico = findViewById(R.id.btnHistorico);
        TextView btnAgendar = findViewById(R.id.btnAgendar);
        TextView btnVerAgendamentos = findViewById(R.id.btnVerAgendamentos);

        btnVeiculos.setOnClickListener(v ->
                abrirTela(VeiculosActivity.class));

        btnHistorico.setOnClickListener(v ->
                abrirTela(MeusAgendamentosActivity.class));

        btnAgendar.setOnClickListener(v ->
                abrirTela(AgendarActivity.class));

        btnVerAgendamentos.setOnClickListener(v ->
                abrirTela(MeusAgendamentosActivity.class));
    }

    private void abrirTela(Class<?> tela) {
        startActivity(new Intent(this, tela));
    }
}
