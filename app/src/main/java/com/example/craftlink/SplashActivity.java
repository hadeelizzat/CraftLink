package com.example.craftlink;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.craftlink.common.auth.AuthActivity;
import com.example.craftlink.customer.CustomerMainActivity;
import com.example.craftlink.worker.WorkerMainActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class SplashActivity extends AppCompatActivity {
    private static final long SPLASH_DELAY = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_splash);
        new Handler(Looper.getMainLooper()).postDelayed(this::checkUser, SPLASH_DELAY);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void checkUser() {
        if (isFinishing() || isDestroyed()) return;

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            openAuth();
            return;
        }

        // true: نقرأ الحقل role من مستند المستخدم (id المستند = uid)
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    String role = doc.getString("userType");
                    if ("customer".equals(role)) {
                        open(CustomerMainActivity.class);
                    } else if ("worker".equals(role)) {
                        open(WorkerMainActivity.class);
                    } else {
                        // مستند ناقص أو role غير معروف
                        FirebaseAuth.getInstance().signOut();
                        openAuth();
                    }
                })
                .addOnFailureListener(e -> openAuth());   // إنترنت أو صلاحيات
    }

    private void open(Class<?> target) {
        if (isFinishing() || isDestroyed()) return;
        startActivity(new Intent(this, target));
        finish();
    }

    private void openAuth() {
        if (isFinishing() || isDestroyed()) return;
        Intent i = new Intent(this, AuthActivity.class);
        i.putExtra("start_fragment", "welcome");
        startActivity(i);
        finish();
    }
}