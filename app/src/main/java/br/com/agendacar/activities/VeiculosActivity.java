package br.com.agendacar.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;

public class VeiculosActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_veiculos);

        Button btnAdicionar = findViewById(R.id.btnAdicionarVeiculo);

        btnAdicionar.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdicionarVeiculoActivity.class);
            startActivity(intent);
        });
    }
}
