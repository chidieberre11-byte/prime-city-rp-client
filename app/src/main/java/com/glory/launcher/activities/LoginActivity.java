package com.glory.launcher.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.glory.game.R;
import com.glory.launcher.network.Links;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private TextView tvMessage;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("prime_auth", MODE_PRIVATE);
        if (!prefs.getString("access_token", "").isEmpty()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        tvMessage = findViewById(R.id.tv_login_message);
        ImageButton btnLogin = findViewById(R.id.btn_login);
        TextView tvCreate = findViewById(R.id.tv_create_account);
        TextView tvForgot = findViewById(R.id.tv_forgot_password);

        btnLogin.setOnClickListener(v -> login());
        tvCreate.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        tvForgot.setOnClickListener(v -> forgotPassword());
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        if (!email.contains("@") || !email.contains(".")) { showMessage("Enter correct email address"); return; }
        if (password.length() < 6) { showMessage("Password must be at least 6 characters"); return; }
        if (Links.SUPABASE_URL.contains("YOUR_PROJECT")) { showMessage("Login server not connected yet"); return; }

        showMessage("Checking account...");
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("email", email);
                body.put("password", password);
                String[] result = postJson(Links.SUPABASE_URL + "/auth/v1/token?grant_type=password", body);
                int code = Integer.parseInt(result[0]);
                JSONObject json = new JSONObject(result[1].isEmpty() ? "{}" : result[1]);
                if (code >= 200 && code < 300 && json.has("access_token")) {
                    String nickname = "";
                    JSONObject user = json.optJSONObject("user");
                    if (user != null) {
                        JSONObject meta = user.optJSONObject("user_metadata");
                        if (meta != null) nickname = meta.optString("nickname", "");
                    }
                    getSharedPreferences("prime_auth", MODE_PRIVATE).edit()
                        .putString("access_token", json.optString("access_token", ""))
                        .putString("refresh_token", json.optString("refresh_token", ""))
                        .putString("email", email)
                        .putString("nickname", nickname)
                        .apply();
                    runOnUiThread(() -> {
                        startActivity(new Intent(this, MainActivity.class));
                        finish();
                    });
                } else {
                    runOnUiThread(() -> showMessage("Wrong email or password"));
                }
            } catch (Exception e) {
                runOnUiThread(() -> showMessage("No internet connection"));
            }
        }).start();
    }

    private void forgotPassword() {
        String email = etEmail.getText().toString().trim();
        if (!email.contains("@") || !email.contains(".")) { showMessage("Enter your email first"); return; }
        if (Links.SUPABASE_URL.contains("YOUR_PROJECT")) { showMessage("Login server not connected yet"); return; }
        showMessage("Sending reset email...");
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("email", email);
                String[] result = postJson(Links.SUPABASE_URL + "/auth/v1/recover", body);
                int code = Integer.parseInt(result[0]);
                runOnUiThread(() -> showMessage(code >= 200 && code < 300
                    ? "Reset link sent to your email" : "Cannot send reset email"));
            } catch (Exception e) {
                runOnUiThread(() -> showMessage("No internet connection"));
            }
        }).start();
    }

    private String[] postJson(String urlText, JSONObject body) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlText).openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("apikey", Links.SUPABASE_ANON_KEY);
        conn.setRequestProperty("Authorization", "Bearer " + Links.SUPABASE_ANON_KEY);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }
        int code = conn.getResponseCode();
        InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
        StringBuilder sb = new StringBuilder();
        if (is != null) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
        }
        conn.disconnect();
        return new String[]{String.valueOf(code), sb.toString()};
    }

    private void showMessage(String text) {
        if (tvMessage != null) tvMessage.setText(text);
    }
}
