package br.com.agendacar.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;

public class AdicionarVeiculoActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_adicionar_veiculo);

        Button btnSalvar = findViewById(R.id.btnSalvarVeiculo);
        TextView txtVoltar = findViewById(R.id.txtVoltarGaragem);

        btnSalvar.setOnClickListener(v -> {
            Toast.makeText(this,
                    "Integração de cadastro será implementada depois!",
                    Toast.LENGTH_SHORT).show();
        });

        txtVoltar.setOnClickListener(v -> finish());
    }
}
