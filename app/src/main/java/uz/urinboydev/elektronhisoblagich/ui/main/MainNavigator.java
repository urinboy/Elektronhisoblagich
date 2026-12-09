package uz.urinboydev.elektronhisoblagich.ui.main;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public interface MainNavigator {
    void updateTopBar(@NonNull String title, boolean showBack);

    void openHome();

    void openAuthor();

    void openSettings();

    void openAddMeter();

    void openAddMeter(@Nullable String preselectedGroup);

    void openHistory(long meterId);

    void launchScanner(long meterId);
}
