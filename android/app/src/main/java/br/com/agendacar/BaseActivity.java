package br.com.agendacar;

import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import br.com.agendacar.activities.CadastroActivity;
import br.com.agendacar.data.SessionManager;

/** Comportamentos compartilhados pelas telas, como sessão e barra de status. */
public class BaseActivity extends AppCompatActivity {

    @Override
    protected void onStart() {
        super.onStart();

        boolean telaPublica = this instanceof MainActivity
                || this instanceof CadastroActivity;

        if (!telaPublica && SessionManager.userId(this) <= 0) {
            Intent login = new Intent(this, MainActivity.class);
            login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(login);
            finish();
        }
    }

    protected void configurarTela(int layout) {
        EdgeToEdge.enable(this);
        setContentView(layout);

        android.view.View main = findViewById(R.id.main);

        if (main != null) {
            final int paddingLeft = main.getPaddingLeft();
            final int paddingTop = main.getPaddingTop();
            final int paddingRight = main.getPaddingRight();
            final int paddingBottom = main.getPaddingBottom();

            ViewCompat.setOnApplyWindowInsetsListener(main, (v, insets) -> {
                Insets barras = insets.getInsets(
                        WindowInsetsCompat.Type.systemBars()
                );

                v.setPadding(
                        paddingLeft + barras.left,
                        paddingTop + barras.top,
                        paddingRight + barras.right,
                        paddingBottom + barras.bottom
                );

                return insets;
            });
        }
    }
}
