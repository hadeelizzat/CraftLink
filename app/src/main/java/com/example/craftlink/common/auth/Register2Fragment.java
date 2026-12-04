package com.example.craftlink.common.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.craftlink.R;
import com.example.craftlink.common.model.AppUser;
import com.example.craftlink.customer.CustomerMainActivity;
import com.example.craftlink.customer.model.AppCustomer;
import com.example.craftlink.worker.WorkerMainActivity;
import com.example.craftlink.worker.model.AppWorker;
import com.example.craftlink.worker.model.WorkerJob;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;

public class Register2Fragment extends Fragment {
    private TextInputLayout layoutEmail, layoutPassword, layoutConfirmPassword;
    private TextInputEditText etEmail, etPassword, etConfirmPassword;
    private MaterialButton btnRegister;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private String role, firstName, lastName, city;
    private ArrayList<String> specialties;


    public Register2Fragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_register2, container, false);
        Bundle args = getArguments();
        if (args != null) {
            role = args.getString("role");
            firstName = args.getString("firstName");
            lastName = args.getString("lastName");
            city = args.getString("city");
            specialties = args.getStringArrayList("specialties");
        }
        if (specialties == null) specialties = new ArrayList<>();

        // لو فتحت الصفحة بدون بيانات الخطوة 1 نرجع
        if (role == null || firstName == null) {
            requireActivity().getSupportFragmentManager().popBackStack();
            return view;
        }

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        layoutEmail = view.findViewById(R.id.layoutEmail);
        layoutPassword = view.findViewById(R.id.layoutPassword);
        layoutConfirmPassword = view.findViewById(R.id.layoutConfirmPassword);
        etEmail = view.findViewById(R.id.etEmail);
        etPassword = view.findViewById(R.id.etPassword);
        etConfirmPassword = view.findViewById(R.id.etConfirmPassword);
        btnRegister = view.findViewById(R.id.btnRegister);

        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        btnRegister.setOnClickListener(v -> register());

        view.findViewById(R.id.tvGoLogin).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.page, new LoginFragment())
                        .addToBackStack(null)
                        .commit());

        return view;
    }

    private void register() {
        layoutEmail.setError(null);
        layoutPassword.setError(null);
        layoutConfirmPassword.setError(null);

        String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
        String pass = etPassword.getText() == null ? "" : etPassword.getText().toString();
        String confPass = etConfirmPassword.getText() == null ? "" : etConfirmPassword.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError("اكتب بريداً إلكترونياً صحيحاً");
            etEmail.requestFocus();
            return;
        }
        if (pass.length() < 6) {
            layoutPassword.setError("كلمة المرور 6 أحرف على الأقل");
            etPassword.requestFocus();
            return;
        }
        if (!pass.equals(confPass)) {
            layoutConfirmPassword.setError("كلمتا المرور غير متطابقة");
            etConfirmPassword.requestFocus();
            return;
        }

        setLoading(true);

        // 1) إنشاء الحساب في Firebase Authentication
        auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
            if (!isAdded()) return;

            if (!task.isSuccessful()) {
                setLoading(false);
                Toast.makeText(requireContext(), AuthErrors.message(task.getException()), Toast.LENGTH_LONG).show();
                return;
            }

            FirebaseUser user = task.getResult().getUser();
            if (user == null) {
                setLoading(false);
                return;
            }

            // 2) حفظ بيانات المستخدم في Firestore
            AppUser u = new AppUser();
            u.fName = firstName;
            u.lName = lastName;
            u.city = city;
            u.userType = "worker".equals(role) ? "worker" : "customer";
            WriteBatch batch = db.batch();
            batch.set(db.collection("users").document(user.getUid()), u);

            if ("worker".equals(role)) {
                AppWorker w = new AppWorker();
                w.workerId = user.getUid();
                batch.set(db.collection("workers").document(user.getUid()), w);

                // سجل WorkerJob لكل تخصص اختاره العامل
                for (String categoryId : specialties) {
                    WorkerJob job = new WorkerJob();
                    job.workerId = user.getUid();
                    job.categoryId = categoryId;
                    batch.set(db.collection("workerJobs").document(), job);
                }
            } else {
                AppCustomer c = new AppCustomer();
                c.customerId = user.getUid();
                batch.set(db.collection("customers").document(user.getUid()), c);
            }

            batch.commit().addOnCompleteListener(t2 -> {
                if (!isAdded()) return;

                if (t2.isSuccessful()) {
                    goHome();
                } else {
                    // فشل الحفظ: نحذف الحساب ليقدر يعيد المحاولة
                    user.delete();
                    setLoading(false);
                    Toast.makeText(requireContext(), "تعذر حفظ البيانات، حاول مرة أخرى", Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void setLoading(boolean loading) {
        if (!isAdded()) return;
        btnRegister.setEnabled(!loading);
        btnRegister.setText(loading ? "جاري إنشاء الحساب..." : getString(R.string.create_account));
    }

    private void goHome() {
        Class<?> target = "worker".equals(role)
                ? WorkerMainActivity.class
                : CustomerMainActivity.class;
        Intent intent = new Intent(requireContext(), target);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}