package uz.urinboydev.elektronhisoblagich.ui.main;

import androidx.annotation.NonNull;

public interface MainNavigator {
    void updateTopBar(@NonNull String title, boolean showBack);

    void openHome();

    void openAddMeter();

    void openHistory(long meterId);

    void launchScanner(long meterId);
}
