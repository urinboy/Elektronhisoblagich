package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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

        if (getResources().getBoolean(R.bool.is_tablet)) {
            View narrow = view.findViewById(R.id.narrowContainer);
            if (narrow != null) {
                ViewGroup.LayoutParams lp = narrow.getLayoutParams();
                lp.width = getResources().getDimensionPixelSize(R.dimen.max_narrow_width);
                narrow.setLayoutParams(lp);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (navigator != null) {
            navigator.updateTopBar(getString(R.string.title_author), false);
        }
    }
}
