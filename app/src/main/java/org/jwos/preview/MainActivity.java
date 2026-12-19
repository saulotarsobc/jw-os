package org.jwos.preview;

import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.graphics.Typeface;
import android.text.InputType;
import android.view.inputmethod.InputMethodManager;
import jwos.DailyTextService;
import java.time.LocalDate;

public class MainActivity extends Activity {
    private LinearLayout column;
    private TextView heading, verse, body;
    private EditText code;
    private Button fetch;
    private DailyTextService service;
    private String active;
    private LocalDate loaded;

    private int dp(int n) { return Math.round(getResources().getDisplayMetrics().density * n); }

    private TextView label(String value, int size, int top, int color) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setPadding(0, dp(top), 0, 0);
        v.setLineSpacing(0, 1.16f);
        column.addView(v);
        return v;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xfff7f6f1);
        column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(24),dp(24),dp(24),dp(40));
        scroll.setOnApplyWindowInsetsListener((v,i) -> {
            v.setPadding(i.getSystemWindowInsetLeft(), i.getSystemWindowInsetTop(),
                    i.getSystemWindowInsetRight(), i.getSystemWindowInsetBottom());
            return i;
        });
        getWindow().getDecorView().setSystemUiVisibility(0x2000 | 0x10);
        scroll.addView(column);
        setContentView(scroll);
        label("JW OS    /    TEXTO DIÁRIO", 13, 0, 0xff47695e).setLetterSpacing(.12f);
        heading = label("", 18, 24, 0xff47695e);
        verse = label("", 26, 12, 0xff203c34);
        verse.setTypeface(Typeface.SERIF);
        body = label("", 17, 18, 0xff344740);
        label("Código do idioma no JW.org", 14, 26, 0xff47695e);
        LinearLayout row = new LinearLayout(this);
        column.addView(row);
        code = new EditText(this);
        code.setSingleLine();
        code.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        code.setText(getPreferences(0).getString("idioma","T"));
        row.addView(code, new LinearLayout.LayoutParams(0, -2, 1));
        fetch = new Button(this);
        fetch.setText("Consultar");
        fetch.setTextColor(0xffffffff);
        fetch.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff305d50));
        row.addView(fetch);
        fetch.setOnClickListener(v -> {
            getSystemService(InputMethodManager.class).hideSoftInputFromWindow(code.getWindowToken(),0);
            load();
        });
        load();
    }

    @Override protected void onResume() {
        super.onResume();
        if (loaded != null && !loaded.equals(LocalDate.now()) && fetch.isEnabled()) load();
    }

    private void load() {
        String requested = code.getText().toString().trim().toUpperCase(java.util.Locale.ROOT);
        heading.setText("Consultando JW.org…");
        body.setText("");
        verse.setText("");
        fetch.setEnabled(false);
        code.setEnabled(false);
        loaded = null;
        new Thread(() -> {
            try {
                if (!requested.equals(active)) {
                    service = new DailyTextService(requested);
                    active = requested;
                }
                DailyTextService.Leitura result = service.hoje();
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    loaded = result.dia;
                    getPreferences(0).edit().putString("idioma",requested).apply();
                    heading.setText(result.titulo);
                    verse.setText(result.versiculo);
                    body.setText(result.comentario);
                    ready();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    heading.setText("Leitura indisponível");
                    body.setText("Confira o código e a conexão. Tente novamente.\n" + e.getMessage());
                    ready();
                });
            }
        }).start();
    }

    private void ready() {
        code.setEnabled(true);
        fetch.setEnabled(true);
    }
}
