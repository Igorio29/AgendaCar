package br.com.agendacar.activities;

import android.os.Bundle;
import android.widget.TextView;

import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;

public class CadastroActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_cadastro);

        TextView txtVoltarLogin = findViewById(R.id.txtVoltarLogin);

        txtVoltarLogin.setOnClickListener(v -> finish());
    }
}
