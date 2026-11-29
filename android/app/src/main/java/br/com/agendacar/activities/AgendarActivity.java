package br.com.agendacar.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;
import br.com.agendacar.data.ApiClient;
import br.com.agendacar.data.SessionManager;

public class AgendarActivity extends BaseActivity {
    private final ArrayList<Integer> veiculoIds=new ArrayList<>();
    @Override protected void onCreate(Bundle b){ super.onCreate(b); configurarTela(R.layout.activity_agendar);
        Button solicitar=findViewById(R.id.btnSolicitarAgendamento); Spinner veiculo=findViewById(R.id.spVeiculo),servico=findViewById(R.id.spServico),horario=findViewById(R.id.spHorario); EditText data=findViewById(R.id.edtData),obs=findViewById(R.id.edtObservacao);
        servico.setAdapter(adapter(new String[]{"Troca de óleo","Revisão geral","Freios","Alinhamento e balanceamento","Outro"})); horario.setAdapter(adapter(new String[]{"08:00","09:00","10:00","11:00","13:00","14:00","15:00","16:00"})); carregarVeiculos(veiculo);
        data.setOnClickListener(v->{ Calendar c=Calendar.getInstance(); new DatePickerDialog(this,(x,y,m,d)->data.setText(String.format(Locale.US,"%04d-%02d-%02d",y,m+1,d)),c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show(); });
        solicitar.setOnClickListener(v->{ if(veiculoIds.isEmpty()||data.getText().toString().isEmpty()){ Toast.makeText(this,"Selecione um veículo e uma data.",Toast.LENGTH_SHORT).show(); return;} JSONObject j=new JSONObject(); try{j.put("usuarioId",SessionManager.userId(this));j.put("veiculoId",veiculoIds.get(veiculo.getSelectedItemPosition()));j.put("dataHora",data.getText()+" "+horario.getSelectedItem()+":00");j.put("servico",servico.getSelectedItem().toString());j.put("observacoes",obs.getText().toString().trim());j.put("status","Agendado");}catch(Exception ignored){} solicitar.setEnabled(false); ApiClient.post("agendamentos",j,new ApiClient.Callback(){public void onSuccess(String r){startActivity(new Intent(AgendarActivity.this,MeusAgendamentosActivity.class));finish();}public void onError(String m){solicitar.setEnabled(true);Toast.makeText(AgendarActivity.this,m,Toast.LENGTH_LONG).show();}}); });
        ((TextView)findViewById(R.id.txtVoltarInicio)).setOnClickListener(v->finish());
    }
    private ArrayAdapter<String> adapter(String[] values){return new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values);}
    private void carregarVeiculos(Spinner spinner){ApiClient.get("veiculos?usuarioId="+SessionManager.userId(this),new ApiClient.Callback(){public void onSuccess(String body){try{JSONArray a=new JSONArray(body);ArrayList<String> labels=new ArrayList<>();for(int i=0;i<a.length();i++){JSONObject v=a.getJSONObject(i);veiculoIds.add(v.getInt("id"));labels.add(v.getString("marca")+" "+v.getString("modelo")+" • "+v.getString("placa"));}spinner.setAdapter(new ArrayAdapter<>(AgendarActivity.this,android.R.layout.simple_spinner_dropdown_item,labels));}catch(Exception e){onError("Não foi possível ler os veículos.");}}public void onError(String m){Toast.makeText(AgendarActivity.this,m,Toast.LENGTH_LONG).show();}});}
}
