package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.model.MeterType;

public class AddMeterFragment extends Fragment {

    private MeterType selectedType = MeterType.ELECTRICITY;
    private MaterialCardView segEl;
    private MaterialCardView segGas;
    private MaterialCardView segWater;
    private TextView tvSegEl;
    private TextView tvSegGas;
    private TextView tvSegWater;
    private EditText etName;
    private TextView tvError;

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
        tvError = view.findViewById(R.id.tvNameError);

        segEl.setOnClickListener(v -> selectType(MeterType.ELECTRICITY));
        segGas.setOnClickListener(v -> selectType(MeterType.GAS));
        segWater.setOnClickListener(v -> selectType(MeterType.WATER));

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
        new MeterRepository(requireContext()).createMeter(selectedType, name, id -> {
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
