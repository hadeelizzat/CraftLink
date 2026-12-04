package com.example.craftlink.common.auth;

import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.craftlink.R;
import com.example.craftlink.common.model.City;
import com.example.craftlink.common.model.JobCategory;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Register1Fragment extends Fragment {
    private boolean isWorker = false;
    private View cardClient, cardWorker, layoutSpecialties;
    private ImageView badgeClient, badgeWorker;
    private TextView tvClientTitle, tvWorkerTitle, tvCategoriesState;
    private TextInputLayout layoutFirstName, layoutLastName, layoutCity;
    private TextInputEditText etFirstName, etLastName;
    private MaterialAutoCompleteTextView etCity;
    private ChipGroup chipGroup;

    // التصنيفات المحمّلة والمختارة (بتبقى محفوظة لما يرجع المستخدم من الشاشة التانية)
    private final ArrayList<JobCategory> categories = new ArrayList<>();
    private final Set<String> selectedIds = new HashSet<>();
    private boolean loadingCategories = false;

    // المدن المحمّلة والمدينة المختارة (بنفس الفكرة)
    private final ArrayList<City> cities = new ArrayList<>();
    private String selectedCity = null;
    private boolean loadingCities = false;

    public Register1Fragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_register1, container, false);
        cardClient = view.findViewById(R.id.cardClient);
        cardWorker = view.findViewById(R.id.cardWorker);
        badgeClient = view.findViewById(R.id.badgeClient);
        badgeWorker = view.findViewById(R.id.badgeWorker);
        tvClientTitle = view.findViewById(R.id.tvClientTitle);
        tvWorkerTitle = view.findViewById(R.id.tvWorkerTitle);
        layoutSpecialties = view.findViewById(R.id.layoutSpecialties);
        chipGroup = view.findViewById(R.id.chipGroupSpecialties);
        tvCategoriesState = view.findViewById(R.id.tvCategoriesState);

        layoutFirstName = view.findViewById(R.id.layoutFirstName);
        layoutLastName = view.findViewById(R.id.layoutLastName);
        layoutCity = view.findViewById(R.id.layoutCity);

        etFirstName = view.findViewById(R.id.etFirstName);
        etLastName = view.findViewById(R.id.etLastName);
        etCity = view.findViewById(R.id.etCity);

        view.findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            } else {
                requireActivity().finish();
            }
        });
        cardClient.setOnClickListener(v -> selectRole(false));
        cardWorker.setOnClickListener(v -> selectRole(true));
        view.findViewById(R.id.btnNext).setOnClickListener(v -> next());

        // الضغط على نص الحالة بيعيد المحاولة (عند فشل تحميل التخصصات)
        tvCategoriesState.setOnClickListener(v -> loadCategories());

        // اختيار مدينة من القائمة
        etCity.setOnItemClickListener((parent, v, position, id) -> {
            selectedCity = (String) parent.getItemAtPosition(position);
            layoutCity.setError(null);
        });
        // الضغط على الحقل بيعيد المحاولة لو القائمة فاضية (فشل التحميل)
        etCity.setOnClickListener(v -> {
            if (cities.isEmpty()) loadCities();
        });

        selectRole(isWorker);

        if (categories.isEmpty()) {
            loadCategories();
        } else {
            renderChips();
        }

        if (cities.isEmpty()) {
            loadCities();
        } else {
            renderCities();
        }

        return view;
    }

    // ---------- المدن ----------

    private void loadCities() {
        if (loadingCities) return;
        loadingCities = true;
        layoutCity.setHelperText("جاري تحميل المدن...");

        FirebaseFirestore.getInstance()
                .collection("cities")
                .orderBy("name")
                .get()
                .addOnSuccessListener(snap -> {
                    loadingCities = false;
                    if (!isAdded() || getView() == null) return;
                    cities.clear();
                    cities.addAll(snap.toObjects(City.class));
                    renderCities();
                })
                .addOnFailureListener(e -> {
                    loadingCities = false;
                    if (!isAdded() || getView() == null) return;
                    layoutCity.setHelperText("تعذر تحميل المدن، اضغط على الحقل للمحاولة مرة أخرى");
                });
    }

    private void renderCities() {
        if (cities.isEmpty()) {
            layoutCity.setHelperText("لا توجد مدن حالياً، اضغط على الحقل للتحديث");
            return;
        }
        layoutCity.setHelperText(null);

        List<String> names = new ArrayList<>();
        for (City c : cities) names.add(c.name);

        etCity.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, names));

        // نرجّع المدينة المختارة بعد ما يرجع المستخدم من الشاشة التانية
        if (selectedCity != null) etCity.setText(selectedCity, false);
    }

    // ---------- التخصصات ----------

    private void loadCategories() {
        if (loadingCategories) return;
        loadingCategories = true;

        tvCategoriesState.setText("جاري تحميل التخصصات...");
        tvCategoriesState.setClickable(false);
        tvCategoriesState.setVisibility(View.VISIBLE);

        FirebaseFirestore.getInstance()
                .collection("jobCategories")
                .orderBy("name")
                .get()
                .addOnSuccessListener(snap -> {
                    loadingCategories = false;
                    if (!isAdded() || getView() == null) return;
                    categories.clear();
                    categories.addAll(snap.toObjects(JobCategory.class));
                    renderChips();
                })
                .addOnFailureListener(e -> {
                    loadingCategories = false;
                    if (!isAdded() || getView() == null) return;
                    tvCategoriesState.setText("تعذر تحميل التخصصات، اضغط للمحاولة مرة أخرى");
                    tvCategoriesState.setClickable(true);
                });
    }

    private void renderChips() {
        chipGroup.removeAllViews();

        if (categories.isEmpty()) {
            tvCategoriesState.setText("لا توجد تخصصات حالياً، اضغط للتحديث");
            tvCategoriesState.setClickable(true);
            tvCategoriesState.setVisibility(View.VISIBLE);
            return;
        }
        tvCategoriesState.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (JobCategory c : categories) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_chip_specialty, chipGroup, false);
            chip.setText(c.name);
            chip.setTag(c.id);                                  // id المستند = categoryId
            chip.setChecked(selectedIds.contains(c.id));
            chip.setOnCheckedChangeListener((button, checked) -> {
                if (checked) selectedIds.add(c.id);
                else selectedIds.remove(c.id);
            });
            chipGroup.addView(chip);
        }
    }

    private void selectRole(boolean worker) {
        isWorker = worker;

        cardClient.setBackgroundResource(worker ? R.drawable.bg_role_unselected : R.drawable.bg_role_selected);
        cardWorker.setBackgroundResource(worker ? R.drawable.bg_role_selected : R.drawable.bg_role_unselected);

        badgeClient.setVisibility(worker ? View.GONE : View.VISIBLE);
        badgeWorker.setVisibility(worker ? View.VISIBLE : View.GONE);

        tvClientTitle.setTextColor(ContextCompat.getColor(requireContext(),
                worker ? R.color.text_dark : R.color.blue_selected));
        tvWorkerTitle.setTextColor(ContextCompat.getColor(requireContext(),
                worker ? R.color.blue_selected : R.color.text_dark));

        // التخصصات للعامل فقط
        layoutSpecialties.setVisibility(worker ? View.VISIBLE : View.GONE);
    }

    private String text(TextView tv) {
        return tv.getText() == null ? "" : tv.getText().toString().trim();
    }

    private void next() {
        String first = text(etFirstName);
        String last = text(etLastName);
        String city = selectedCity == null ? "" : selectedCity;

        layoutFirstName.setError(null);
        layoutLastName.setError(null);
        layoutCity.setError(null);

        if (first.isEmpty()) {
            layoutFirstName.setError("اكتب الاسم الأول");
            etFirstName.requestFocus();
            return;
        }
        if (last.isEmpty()) {
            layoutLastName.setError("اكتب الاسم الأخير");
            etLastName.requestFocus();
            return;
        }
        if (city.isEmpty()) {
            layoutCity.setError("اختر المدينة من القائمة");
            return;
        }

        ArrayList<String> specialties = new ArrayList<>();
        if (isWorker) {
            specialties.addAll(selectedIds);
            if (specialties.isEmpty()) {
                Toast.makeText(requireContext(), "اختر تخصصاً واحداً على الأقل", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Bundle args = new Bundle();
        args.putString("role", isWorker ? "worker" : "customer");
        args.putString("firstName", first);
        args.putString("lastName", last);
        args.putString("city", city);
        args.putStringArrayList("specialties", specialties);

        Register2Fragment fragment = new Register2Fragment();
        fragment.setArguments(args);

        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.page, fragment)
                .addToBackStack(null)
                .commit();
    }
}