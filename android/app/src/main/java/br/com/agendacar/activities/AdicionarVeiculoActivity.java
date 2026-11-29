package br.com.agendacar.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;
import br.com.agendacar.data.ApiClient;
import br.com.agendacar.data.SessionManager;

public class AdicionarVeiculoActivity extends BaseActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); configurarTela(R.layout.activity_adicionar_veiculo);
        Button salvar = findViewById(R.id.btnSalvarVeiculo);
        EditText marca=findViewById(R.id.edtMarca), modelo=findViewById(R.id.edtModelo), ano=findViewById(R.id.edtAno), placa=findViewById(R.id.edtPlaca), cor=findViewById(R.id.edtCor);
        salvar.setOnClickListener(v -> {
            if (marca.getText().toString().trim().isEmpty() || modelo.getText().toString().trim().isEmpty() || ano.getText().toString().isEmpty() || placa.getText().toString().trim().isEmpty()) { Toast.makeText(this,"Preencha marca, modelo, ano e placa.",Toast.LENGTH_SHORT).show(); return; }
            JSONObject body=new JSONObject();
            try { body.put("usuarioId",SessionManager.userId(this)); body.put("marca",marca.getText().toString().trim()); body.put("modelo",modelo.getText().toString().trim()); body.put("ano",Integer.parseInt(ano.getText().toString())); body.put("placa",placa.getText().toString().trim().toUpperCase()); body.put("cor",cor.getText().toString().trim()); } catch(Exception e) { Toast.makeText(this,"Ano inválido.",Toast.LENGTH_SHORT).show(); return; }
            salvar.setEnabled(false);
            ApiClient.post("veiculos",body,new ApiClient.Callback(){ public void onSuccess(String r){ Toast.makeText(AdicionarVeiculoActivity.this,"Veículo cadastrado!",Toast.LENGTH_SHORT).show(); finish(); } public void onError(String m){ salvar.setEnabled(true); Toast.makeText(AdicionarVeiculoActivity.this,m,Toast.LENGTH_LONG).show(); }});
        });
        ((TextView)findViewById(R.id.txtVoltarGaragem)).setOnClickListener(v -> finish());
    }
}
