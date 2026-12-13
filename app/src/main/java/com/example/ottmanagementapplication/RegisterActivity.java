package com.example.ottmanagementapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    public static final String EXTRA_REGISTERED_ID = "extra_registered_id";

    private EditText etId;
    private EditText etNickname;
    private EditText etPassword;
    private EditText etPasswordConfirm;
    private SharedPreferences accounts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etId = findViewById(R.id.et_register_id);
        etNickname = findViewById(R.id.et_register_nickname);
        etPassword = findViewById(R.id.et_register_password);
        etPasswordConfirm = findViewById(R.id.et_register_password_confirm);
        Button btnSubmit = findViewById(R.id.btn_register_submit);
        Button btnBack = findViewById(R.id.btn_register_back);

        accounts = getSharedPreferences("accounts", MODE_PRIVATE);

        btnSubmit.setOnClickListener(v -> register());
        btnBack.setOnClickListener(v -> finish());
    }

    private void register() {
        String id = etId.getText().toString().trim();
        String nickname = etNickname.getText().toString().trim();
        String password = etPassword.getText().toString();
        String passwordConfirm = etPasswordConfirm.getText().toString();

        if (id.isEmpty() || password.isEmpty()) {
            toast("아이디와 비밀번호를 입력하세요.");
            return;
        }
        if (!password.equals(passwordConfirm)) {
            toast("비밀번호가 일치하지 않습니다.");
            etPasswordConfirm.requestFocus();
            return;
        }
        if (accounts.contains("pw_" + id)) {
            toast("이미 있는 아이디입니다.");
            etId.requestFocus();
            return;
        }

        int userId = accounts.getInt("last_id", 0) + 1;
        accounts.edit()
                .putString("pw_" + id, password)
                .putInt("uid_" + id, userId)
                .putString("id_" + userId, id)
                .putInt("last_id", userId)
                .apply();

        // 설정 화면에 보일 이름 (닉네임 미입력 시 아이디로 설정)
        String displayName = nickname.isEmpty() ? id : nickname;
        getSharedPreferences("user_setting_prefs", MODE_PRIVATE)
                .edit()
                .putString("name_" + userId, displayName)
                .apply();

        toast("가입 완료! 로그인해 주세요.");

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_REGISTERED_ID, id);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}