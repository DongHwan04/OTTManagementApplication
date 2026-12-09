package com.example.ottmanagementapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etId;
    private EditText etPassword;
    private SharedPreferences accounts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 이미 로그인했으면 바로 메인으로
        if (UserCurrent.getInstance(this).getUserId() != 0) {
            goMain();
            return;
        }

        setContentView(R.layout.activity_login);
        etId = findViewById(R.id.et_login_id);
        etPassword = findViewById(R.id.et_login_password);
        Button btnLogin = findViewById(R.id.btn_login);
        Button btnRegister = findViewById(R.id.btn_register);
        accounts = getSharedPreferences("accounts", MODE_PRIVATE);

        btnLogin.setOnClickListener(v -> login());
        btnRegister.setOnClickListener(v -> register());
    }

    private void login() {
        String id = etId.getText().toString().trim();
        String password = etPassword.getText().toString();
        String savedPassword = accounts.getString("pw_" + id, null);

        if (savedPassword == null || !savedPassword.equals(password)) {
            toast("아이디 또는 비밀번호가 틀렸습니다.");
            return;
        }

        UserCurrent.getInstance(this).setUserId(accounts.getInt("uid_" + id, 0));
        goMain();
    }

    private void register() {
        String id = etId.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (id.isEmpty() || password.isEmpty()) {
            toast("아이디와 비밀번호를 입력하세요.");
            return;
        }
        if (accounts.contains("pw_" + id)) {
            toast("이미 있는 아이디입니다.");
            return;
        }

        int userId = accounts.getInt("last_id", 0) + 1;
        accounts.edit()
                .putString("pw_" + id, password)
                .putInt("uid_" + id, userId)
                .putString("id_" + userId, id)
                .putInt("last_id", userId)
                .apply();

        // 설정 화면에 보일 이름
        getSharedPreferences("user_setting_prefs", MODE_PRIVATE)
                .edit().putString("name_" + userId, id).apply();

        toast("가입 완료! 로그인 버튼을 눌러주세요.");
    }

    private void goMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}