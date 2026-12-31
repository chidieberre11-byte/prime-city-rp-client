package com.glory.launcher.activities;

import android.content.Intent;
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

public class RegisterActivity extends AppCompatActivity {
    private EditText etNickname, etEmail, etPassword, etConfirmPassword;
    private TextView tvMessage;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etNickname = findViewById(R.id.et_nickname);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        tvMessage = findViewById(R.id.tv_register_message);
        ImageButton btnRegister = findViewById(R.id.btn_register);
        TextView tvBackLogin = findViewById(R.id.tv_back_login);

        btnRegister.setOnClickListener(v -> register());
        tvBackLogin.setOnClickListener(v -> finish());
    }

    private void register() {
        String nickname = etNickname.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        if (!nickname.matches("[A-Za-z]+_[A-Za-z]+")) {
            showMessage("Nickname must be like Destiny_Chinaza");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            showMessage("Enter correct email address");
            return;
        }
        if (password.length() < 6) {
            showMessage("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(confirm)) {
            showMessage("Passwords do not match");
            return;
        }
        if (Links.SUPABASE_URL.contains("YOUR_PROJECT")) {
            showMessage("Register server not connected yet");
            return;
        }

        showMessage("Creating account...");
        new Thread(() -> {
            try {
                JSONObject data = new JSONObject();
                data.put("nickname", nickname);

                JSONObject body = new JSONObject();
                body.put("email", email);
                body.put("password", password);
                body.put("data", data);

                String[] result = postJson(Links.SUPABASE_URL + "/auth/v1/signup", body);
                int code = Integer.parseInt(result[0]);
                JSONObject json = new JSONObject(result[1].isEmpty() ? "{}" : result[1]);

                if (code >= 200 && code < 300) {
                    if (json.has("access_token")) {
                        getSharedPreferences("prime_auth", MODE_PRIVATE).edit()
                            .putString("access_token", json.optString("access_token", ""))
                            .putString("refresh_token", json.optString("refresh_token", ""))
                            .putString("email", email)
                            .putString("nickname", nickname)
                            .apply();
                        runOnUiThread(() -> {
                            Intent i = new Intent(this, MainActivity.class);
                            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(i);
                            finish();
                        });
                    } else {
                        runOnUiThread(() -> showMessage("Account created. Confirm your email, then login"));
                    }
                } else {
                    String msg = json.optString("msg", json.optString("message", "Cannot create account"));
                    runOnUiThread(() -> showMessage(msg));
                }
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
