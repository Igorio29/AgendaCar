package br.com.agendacar.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import br.com.agendacar.BaseActivity;
import br.com.agendacar.R;
import br.com.agendacar.data.ApiClient;
import br.com.agendacar.data.SessionManager;

/** Lista os agendamentos e cria os cartões exibidos dinamicamente. */
public class MeusAgendamentosActivity extends BaseActivity {
    private LinearLayout root;
    private Button novo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_meus_agendamentos);

        root = findViewById(R.id.main);
        novo = findViewById(R.id.btnNovoAgendamento);

        // Remove o cartão de exemplo definido no XML.
        View cardExemplo = (View) findViewById(R.id.btnDetalhesAgendamento).getParent();
        root.removeView(cardExemplo);
        while (root.getChildCount() > 4) {
            root.removeViewAt(4);
        }

        novo.setOnClickListener(view ->
                startActivity(new Intent(this, AgendarActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregar();
    }

    /** Busca novamente os dados sempre que a tela volta ao primeiro plano. */
    private void carregar() {
        while (root.getChildCount() > 3) {
            root.removeViewAt(3);
        }

        String caminho = "agendamentos?usuarioId=" + SessionManager.userId(this);
        ApiClient.get(caminho, new ApiClient.Callback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONArray agendamentos = new JSONArray(response);
                    for (int indice = 0; indice < agendamentos.length(); indice++) {
                        adicionarCard(agendamentos.getJSONObject(indice));
                    }

                    if (agendamentos.length() == 0) {
                        root.addView(criarTexto("Nenhum agendamento encontrado.", 14));
                    }
                    root.addView(novo);
                } catch (Exception exception) {
                    onError("Não foi possível ler os agendamentos.");
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(
                        MeusAgendamentosActivity.this,
                        message,
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    /** Monta visualmente um cartão a partir do JSON retornado pela API. */
    private void adicionarCard(JSONObject agendamento) throws Exception {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(36, 30, 36, 30);
        card.setBackgroundResource(R.drawable.bg_login_card);

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(-1, -2);
        parametros.topMargin = 20;
        card.setLayoutParams(parametros);

        TextView status = criarTexto(
                agendamento.optString("status", "Agendado").toUpperCase(),
                11
        );
        status.setTextColor(getColor(R.color.primary));
        card.addView(status);

        TextView servico = criarTexto(agendamento.getString("servico"), 18);
        servico.setTextColor(Color.WHITE);
        servico.setTypeface(null, 1);
        card.addView(servico);
        card.addView(criarTexto(agendamento.getString("dataHora"), 14));

        TextView detalhes = criarTexto("VER DETALHES", 12);
        detalhes.setTextColor(getColor(R.color.primary));
        detalhes.setPadding(0, 24, 0, 8);
        detalhes.setOnClickListener(view -> {
            Intent intent = new Intent(this, DetalhesAgendamentoActivity.class);
            intent.putExtra("agendamento", agendamento.toString());
            startActivity(intent);
        });

        card.addView(detalhes);
        root.addView(card);
    }

    private TextView criarTexto(String texto, int tamanho) {
        TextView textView = new TextView(this);
        textView.setText(texto);
        textView.setTextSize(tamanho);
        textView.setTextColor(getColor(R.color.text_secondary));
        textView.setPadding(0, 8, 0, 8);
        return textView;
    }
}
