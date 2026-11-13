package br.com.agendacar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class BaseActivity extends AppCompatActivity {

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
