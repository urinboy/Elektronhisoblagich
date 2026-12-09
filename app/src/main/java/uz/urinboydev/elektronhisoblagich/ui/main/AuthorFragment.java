package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import uz.urinboydev.elektronhisoblagich.R;

public class AuthorFragment extends Fragment {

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
        return inflater.inflate(R.layout.fragment_author, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View heroCard = view.findViewById(R.id.heroCardContainer);
        if (heroCard != null) {
            heroCard.setClipToOutline(true);
        }

        TextView tvVersion = view.findViewById(R.id.tvAuthorVersion);
        if (tvVersion != null) {
            tvVersion.setText(getString(R.string.author_version_badge, getAppVersionName(requireContext())));
        }

        if (getResources().getBoolean(R.bool.is_tablet)) {
            View narrow = view.findViewById(R.id.narrowContainer);
            if (narrow != null) {
                ViewGroup.LayoutParams lp = narrow.getLayoutParams();
                lp.width = getResources().getDimensionPixelSize(R.dimen.max_narrow_width);
                narrow.setLayoutParams(lp);
            }
        }
    }

    @NonNull
    private String getAppVersionName(@NonNull Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            String packageName = context.getPackageName();
            PackageInfo info = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ? pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
                    : pm.getPackageInfo(packageName, 0);
            if (info.versionName != null && !info.versionName.isEmpty()) {
                return info.versionName;
            }
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        return "1.0.0";
    }

    @Override
    public void onResume() {
        super.onResume();
        if (navigator != null) {
            navigator.updateTopBar(getString(R.string.title_author), false);
        }
    }
}
