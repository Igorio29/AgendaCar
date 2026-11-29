package br.com.agendacar.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;
import br.com.agendacar.data.ApiClient;
import br.com.agendacar.data.SessionManager;

public class VeiculosActivity extends BaseActivity {
    private LinearLayout root;
    @Override protected void onCreate(Bundle b){super.onCreate(b);configurarTela(R.layout.activity_veiculos);root=findViewById(R.id.main);findViewById(R.id.btnAdicionarVeiculo).setOnClickListener(v->startActivity(new Intent(this,AdicionarVeiculoActivity.class))); View card=(View)findViewById(R.id.btnExcluirVeiculo).getParent().getParent();root.removeView(card);}
    @Override protected void onResume(){super.onResume();carregar();}
    private void carregar(){ while(root.getChildCount()>4) root.removeViewAt(4); ApiClient.get("veiculos?usuarioId="+SessionManager.userId(this),new ApiClient.Callback(){public void onSuccess(String body){try{JSONArray a=new JSONArray(body);if(a.length()==0){TextView empty=text("Nenhum veículo cadastrado.",14);root.addView(empty);}for(int i=0;i<a.length();i++)adicionarCard(a.getJSONObject(i));}catch(Exception e){onError("Não foi possível ler os veículos.");}}public void onError(String m){Toast.makeText(VeiculosActivity.this,m,Toast.LENGTH_LONG).show();}});}
    private void adicionarCard(JSONObject v)throws Exception{LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(36,30,36,30);card.setBackgroundResource(R.drawable.bg_login_card);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=20;card.setLayoutParams(lp);TextView title=text(v.getString("marca")+" "+v.getString("modelo"),19);title.setTextColor(Color.WHITE);title.setTypeface(null,1);card.addView(title);card.addView(text("Placa: "+v.getString("placa")+"  •  Ano: "+v.getInt("ano")+(v.optString("cor").isEmpty()?"":"  •  "+v.optString("cor")),13));TextView excluir=text("EXCLUIR",13);excluir.setTextColor(getColor(R.color.primary));excluir.setPadding(0,24,0,4);excluir.setOnClickListener(x->ApiClient.delete("veiculos?id="+v.optInt("id")+"&usuarioId="+SessionManager.userId(this),new ApiClient.Callback(){public void onSuccess(String r){carregar();}public void onError(String m){Toast.makeText(VeiculosActivity.this,m,Toast.LENGTH_LONG).show();}}));card.addView(excluir);root.addView(card);}
    private TextView text(String value,int size){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(getColor(R.color.text_secondary));t.setPadding(0,8,0,8);return t;}
}
