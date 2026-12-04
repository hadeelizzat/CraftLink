package com.example.craftlink.common.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.craftlink.R;
import com.example.craftlink.customer.CustomerMainActivity;
import com.example.craftlink.worker.WorkerMainActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginFragment extends Fragment {
    private TextInputLayout layoutEmail, layoutPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private ImageView btnBack;

    private FirebaseAuth auth;

    public LoginFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);
        auth = FirebaseAuth.getInstance();
        layoutEmail = view.findViewById(R.id.layoutEmail);
        layoutPassword = view.findViewById(R.id.layoutPassword);
        etEmail = view.findViewById(R.id.etEmail);
        etPassword = view.findViewById(R.id.etPassword);
        btnLogin = view.findViewById(R.id.btnLogin);
        btnBack = view.findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            } else {
                requireActivity().finish();
            }
        });

        btnLogin.setOnClickListener(v -> login());

        // الانتقال لشاشة التسجيل داخل نفس AuthActivity
        view.findViewById(R.id.tvGoRegister).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.page, new Register1Fragment())
                        .addToBackStack(null)
                        .commit());

        view.findViewById(R.id.tv_ForgetPassword).setOnClickListener(v ->
                showForgotPasswordDialog());

        return view;
    }

    private void login() {
        layoutEmail.setError(null);
        layoutPassword.setError(null);

        String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
        String pass = etPassword.getText() == null ? "" : etPassword.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError("اكتب بريداً إلكترونياً صحيحاً");
            return;
        }
        if (pass.isEmpty()) {
            layoutPassword.setError("اكتب كلمة المرور");
            return;
        }

        setLoading(true);
        auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
            if (!isAdded()) return;   // الفراجمنت انفصل عن الشاشة
            //  اذا غادر المستخدم الشاشة قبل وصول الرد، يكون الفراجمنت منفصلاً،
            //  واستخدام requireContext() سيسبب انهيار التطبيق. لذلك نتحقق أولاً.
            if (task.isSuccessful()) {
                goHome();
            } else {
                setLoading(false);  // هون بيصير الزر قابل للضغط والنص يلي بينعرض داخل الزر تسجيل دخول
                Toast.makeText(requireContext(),
                        AuthErrors.message(task.getException()), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showForgotPasswordDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_forgot_password, null);
        TextInputLayout layoutResetEmail = dialogView.findViewById(R.id.layoutRestEmail);
        TextInputEditText etResetEmail = dialogView.findViewById(R.id.etRestEmail);

        // لو كاتب البريد بصفحة الدخول نعبّيه تلقائياً
        String typed = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
        etResetEmail.setText(typed);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .setPositiveButton("إرسال الرابط", null) // null عشان ما يسكر تلقائياً
                .setNegativeButton("إلغاء", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSend = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSend.setOnClickListener(v -> {
                layoutResetEmail.setError(null);
                String email = etResetEmail.getText() == null
                        ? "" : etResetEmail.getText().toString().trim();

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    layoutResetEmail.setError("اكتب بريداً إلكترونياً صحيحاً");
                    return;
                }

                btnSend.setEnabled(false);
                auth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
                    if (!isAdded()) return;
                    if (task.isSuccessful()) {
                        dialog.dismiss();
                        Toast.makeText(requireContext(),
                                "إذا كان البريد مسجلاً، سيصلك رابط إعادة التعيين",
                                Toast.LENGTH_LONG).show();
                    } else {
                        btnSend.setEnabled(true);
                        String msg = task.getException() instanceof FirebaseNetworkException
                                ? "تحقق من اتصال الإنترنت"
                                : "تعذر الإرسال، حاول مرة أخرى";
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
                    }
                });
            });
        });

        dialog.show();
    }

    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        btnLogin.setText(loading ? "جاري الدخول..." : getString(R.string.login_btn));
    }

    private void goHome() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            setLoading(false);
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (!isAdded()) return;
                    String role = doc.getString("userType");
                    Class<?> target;
                    if ("worker".equals(role)) {
                        target = WorkerMainActivity.class;
                    } else if ("customer".equals(role)) {
                        target = CustomerMainActivity.class;
                    } else {
                        auth.signOut();
                        setLoading(false);
                        Toast.makeText(requireContext(), "بيانات الحساب غير مكتملة", Toast.LENGTH_LONG).show();
                        return;
                    }

                    Intent intent = new Intent(requireContext(), target);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    //CLEAR_TASK
                    // يمسح كل الشاشات السابقة، فلا يستطيع المستخدم الرجوع لشاشة الدخول بزر الرجوع.
                    startActivity(intent);
                    requireActivity().finish();
                })
                .addOnFailureListener(e -> {
                    if (!isAdded()) return;
                    auth.signOut();
                    setLoading(false);
                    Toast.makeText(requireContext(), "تعذر تحميل بيانات الحساب، حاول مرة أخرى", Toast.LENGTH_LONG).show();
                });
    }

}