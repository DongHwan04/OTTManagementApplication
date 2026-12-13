package com.example.ottmanagementapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etId;
    private EditText etPassword;
    private SharedPreferences accounts;

    private final ActivityResultLauncher<Intent> registerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String registeredId = result.getData().getStringExtra(RegisterActivity.EXTRA_REGISTERED_ID);
                    if (registeredId != null) {
                        etId.setText(registeredId);
                        etPassword.setText("");
                        etPassword.requestFocus();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 이미 로그인했으면 초기 설정 완료 여부에 따라 분기 이동
        int savedUserId = UserCurrent.getInstance(this).getUserId();
        if (savedUserId != 0) {
            navigateAfterLogin(savedUserId);
            return;
        }

        setContentView(R.layout.activity_login);
        etId = findViewById(R.id.et_login_id);
        etPassword = findViewById(R.id.et_login_password);
        Button btnLogin = findViewById(R.id.btn_login);
        Button btnRegister = findViewById(R.id.btn_register);
        accounts = getSharedPreferences("accounts", MODE_PRIVATE);

        btnLogin.setOnClickListener(v -> login());
        btnRegister.setOnClickListener(v ->
                registerLauncher.launch(new Intent(this, RegisterActivity.class))
        );
    }

    private void login() {
        String id = etId.getText().toString().trim();
        String password = etPassword.getText().toString();
        String savedPassword = accounts.getString("pw_" + id, null);

        if (savedPassword == null || !savedPassword.equals(password)) {
            toast("아이디 또는 비밀번호가 틀렸습니다.");
            return;
        }

        // 문자열 id에 매핑된 정수형 userId를 조회해 저장 후 분기
        int userId = accounts.getInt("uid_" + id, 0);
        UserCurrent.getInstance(this).setUserId(userId);
        navigateAfterLogin(userId);
    }

    private void navigateAfterLogin(int userId) {
        Class<?> destination = WatchedMovieStorage.isOnboardingCompleted(this, userId)
                ? MainActivity.class
                : InitialPreferenceActivity.class;
        startActivity(new Intent(this, destination));
        finish();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}