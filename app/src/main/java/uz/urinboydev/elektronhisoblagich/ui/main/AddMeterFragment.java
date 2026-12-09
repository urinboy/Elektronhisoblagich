package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;

import java.util.LinkedHashSet;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.model.MeterHelper;
import uz.urinboydev.elektronhisoblagich.model.MeterType;
import uz.urinboydev.elektronhisoblagich.ui.common.LocaleHelper;

public class AddMeterFragment extends Fragment {

    private static final String ARG_GROUP = "arg_preselected_group";

    @NonNull
    public static AddMeterFragment newInstance(@Nullable String preselectedGroup) {
        AddMeterFragment fragment = new AddMeterFragment();
        if (preselectedGroup != null && !preselectedGroup.trim().isEmpty()) {
            Bundle args = new Bundle();
            args.putString(ARG_GROUP, preselectedGroup);
            fragment.setArguments(args);
        }
        return fragment;
    }

    private MeterType selectedType = MeterType.ELECTRICITY;
    private MaterialCardView segEl;
    private MaterialCardView segGas;
    private MaterialCardView segWater;
    private TextView tvSegEl;
    private TextView tvSegGas;
    private TextView tvSegWater;
    private EditText etName;
    private EditText etAccountNumber;
    private ImageButton btnToggleAccountInput;
    private EditText etGroupName;
    private View hsvGroupChips;
    private LinearLayout llGroupChips;
    private TextView tvError;
    private MeterRepository repository;
    private boolean accountInputVisible = true;

    @Nullable
    private MainNavigator navigator;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof MainNavigator) {
            navigator = (MainNavigator) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_meter, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new MeterRepository(requireContext());

        if (getResources().getBoolean(R.bool.is_tablet)) {
            View narrow = view.findViewById(R.id.narrowContainer);
            ViewGroup.LayoutParams lp = narrow.getLayoutParams();
            lp.width = getResources().getDimensionPixelSize(R.dimen.max_narrow_width);
            narrow.setLayoutParams(lp);
        }

        segEl = view.findViewById(R.id.segEl);
        segGas = view.findViewById(R.id.segGas);
        segWater = view.findViewById(R.id.segWater);
        tvSegEl = view.findViewById(R.id.tvSegEl);
        tvSegGas = view.findViewById(R.id.tvSegGas);
        tvSegWater = view.findViewById(R.id.tvSegWater);
        etName = view.findViewById(R.id.etMeterName);
        etAccountNumber = view.findViewById(R.id.etAccountNumber);
        btnToggleAccountInput = view.findViewById(R.id.btnToggleAccountInput);
        etGroupName = view.findViewById(R.id.etGroupName);
        hsvGroupChips = view.findViewById(R.id.hsvGroupChips);
        llGroupChips = view.findViewById(R.id.llGroupChips);
        tvError = view.findViewById(R.id.tvNameError);

        segEl.setOnClickListener(v -> selectType(MeterType.ELECTRICITY));
        segGas.setOnClickListener(v -> selectType(MeterType.GAS));
        segWater.setOnClickListener(v -> selectType(MeterType.WATER));

        btnToggleAccountInput.setOnClickListener(v -> toggleAccountVisibility());

        String preselected = getArguments() != null ? getArguments().getString(ARG_GROUP, "") : "";
        if (!preselected.isEmpty()) {
            etGroupName.setText(LocaleHelper.getDisplayGroupName(requireContext(), preselected));
        }

        etGroupName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshGroupChipSelection();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        loadGroupSuggestions();
        selectType(selectedType);

        view.findViewById(R.id.btnCreateMeter).setOnClickListener(v -> createMeter());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (navigator != null) {
            navigator.updateTopBar(getString(R.string.title_add_meter), true);
        }
    }

    private void toggleAccountVisibility() {
        accountInputVisible = !accountInputVisible;
        int cursor = etAccountNumber.getSelectionEnd();
        etAccountNumber.setInputType(accountInputVisible
                ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)
                : (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD));
        if (cursor >= 0 && cursor <= etAccountNumber.getText().length()) {
            etAccountNumber.setSelection(cursor);
        }
        btnToggleAccountInput.setImageResource(accountInputVisible ? R.drawable.ic_eye : R.drawable.ic_eye_off);
    }

    private void loadGroupSuggestions() {
        repository.loadDistinctGroups(groups -> {
            if (!isAdded()) {
                return;
            }
            Context ctx = requireContext();
            LinkedHashSet<String> keys = new LinkedHashSet<>();
            keys.add(MeterHelper.SAMPLE_GROUP_HOME);
            keys.addAll(groups);

            llGroupChips.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(ctx);
            for (String key : keys) {
                if (key == null || key.trim().isEmpty()) {
                    continue;
                }
                TextView chip = (TextView) inflater.inflate(R.layout.item_group_chip, llGroupChips, false);
                String display = LocaleHelper.getDisplayGroupName(ctx, key);
                chip.setText(display);
                chip.setOnClickListener(v -> {
                    String current = etGroupName.getText().toString().trim();
                    if (display.equalsIgnoreCase(current)) {
                        etGroupName.setText("");
                    } else {
                        etGroupName.setText(display);
                        etGroupName.setSelection(display.length());
                    }
                    refreshGroupChipSelection();
                });
                llGroupChips.addView(chip);
            }
            hsvGroupChips.setVisibility(llGroupChips.getChildCount() > 0 ? View.VISIBLE : View.GONE);
            refreshGroupChipSelection();
        });
    }

    private void refreshGroupChipSelection() {
        if (!isAdded()) {
            return;
        }
        String typed = etGroupName.getText().toString().trim();
        Context ctx = requireContext();
        int accent = ContextCompat.getColor(ctx, R.color.app_accent);
        int onAccent = ContextCompat.getColor(ctx, R.color.app_on_accent);
        int soft = ContextCompat.getColor(ctx, R.color.app_soft);
        int muted = ContextCompat.getColor(ctx, R.color.app_muted);

        for (int i = 0; i < llGroupChips.getChildCount(); i++) {
            View child = llGroupChips.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                boolean selected = !typed.isEmpty() && typed.equalsIgnoreCase(tv.getText().toString().trim());
                tv.setBackgroundTintList(ColorStateList.valueOf(selected ? accent : soft));
                tv.setTextColor(selected ? onAccent : muted);
            }
        }
    }

    private void selectType(@NonNull MeterType type) {
        selectedType = type;
        styleSegment(segEl, tvSegEl, type == MeterType.ELECTRICITY);
        styleSegment(segGas, tvSegGas, type == MeterType.GAS);
        styleSegment(segWater, tvSegWater, type == MeterType.WATER);
    }

    private void styleSegment(MaterialCardView card, TextView label, boolean selected) {
        float density = getResources().getDisplayMetrics().density;
        int accent = ContextCompat.getColor(requireContext(), R.color.app_accent);
        int line = ContextCompat.getColor(requireContext(), R.color.app_line);
        int ink = ContextCompat.getColor(requireContext(), R.color.app_ink);
        int soft = ContextCompat.getColor(requireContext(), R.color.app_soft);
        int activeBg = ContextCompat.getColor(requireContext(), R.color.nav_pill_active);
        card.setCardBackgroundColor(selected ? activeBg : soft);
        card.setStrokeColor(selected ? accent : line);
        card.setStrokeWidth(Math.round((selected ? 2f : 1f) * density));
        label.setTextColor(selected ? accent : ink);
    }

    private void createMeter() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            tvError.setVisibility(View.VISIBLE);
            return;
        }
        tvError.setVisibility(View.GONE);
        String accountNumber = etAccountNumber.getText().toString().trim();
        String groupKey = MeterHelper.normalizeGroupKey(
                etGroupName.getText().toString(),
                getString(R.string.sample_group_home)
        );
        repository.createMeter(selectedType, name, accountNumber, groupKey, id -> {
            if (!isAdded()) {
                return;
            }
            Toast.makeText(requireContext(), R.string.toast_meter_added, Toast.LENGTH_SHORT).show();
            if (navigator != null) {
                navigator.openHome();
            }
        });
    }
}
