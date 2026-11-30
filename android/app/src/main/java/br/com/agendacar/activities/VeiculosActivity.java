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

/** Lista os veículos do usuário e permite abrir o cadastro ou excluir um item. */
public class VeiculosActivity extends BaseActivity {
    private LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarTela(R.layout.activity_veiculos);
        root = findViewById(R.id.main);

        findViewById(R.id.btnAdicionarVeiculo).setOnClickListener(view ->
                startActivity(new Intent(this, AdicionarVeiculoActivity.class))
        );

        // O XML contém um cartão de exemplo, removido antes de mostrar dados reais.
        View cardExemplo = (View) findViewById(R.id.btnExcluirVeiculo)
                .getParent()
                .getParent();
        root.removeView(cardExemplo);
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregar();
    }

    private void carregar() {
        while (root.getChildCount() > 4) {
            root.removeViewAt(4);
        }

        String caminho = "veiculos?usuarioId=" + SessionManager.userId(this);
        ApiClient.get(caminho, new ApiClient.Callback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONArray veiculos = new JSONArray(response);
                    if (veiculos.length() == 0) {
                        root.addView(criarTexto("Nenhum veículo cadastrado.", 14));
                    }

                    for (int indice = 0; indice < veiculos.length(); indice++) {
                        adicionarCard(veiculos.getJSONObject(indice));
                    }
                } catch (Exception exception) {
                    onError("Não foi possível ler os veículos.");
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(VeiculosActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Cria um cartão na tela usando os dados de um veículo retornado pela API. */
    private void adicionarCard(JSONObject veiculo) throws Exception {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(36, 30, 36, 30);
        card.setBackgroundResource(R.drawable.bg_login_card);

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(-1, -2);
        parametros.topMargin = 20;
        card.setLayoutParams(parametros);

        String nome = veiculo.getString("marca") + " " + veiculo.getString("modelo");
        TextView titulo = criarTexto(nome, 19);
        titulo.setTextColor(Color.WHITE);
        titulo.setTypeface(null, 1);
        card.addView(titulo);

        String cor = veiculo.optString("cor");
        String detalhes = "Placa: " + veiculo.getString("placa")
                + "  •  Ano: " + veiculo.getInt("ano")
                + (cor.isEmpty() ? "" : "  •  " + cor);
        card.addView(criarTexto(detalhes, 13));

        TextView excluir = criarTexto("EXCLUIR", 13);
        excluir.setTextColor(getColor(R.color.primary));
        excluir.setPadding(0, 24, 0, 4);
        excluir.setOnClickListener(view -> excluirVeiculo(veiculo.optInt("id")));

        card.addView(excluir);
        root.addView(card);
    }

    private void excluirVeiculo(int veiculoId) {
        String caminho = "veiculos?id=" + veiculoId
                + "&usuarioId=" + SessionManager.userId(this);

        ApiClient.delete(caminho, new ApiClient.Callback() {
            @Override
            public void onSuccess(String response) {
                carregar();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(VeiculosActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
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
