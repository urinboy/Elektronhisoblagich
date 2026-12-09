package uz.urinboydev.elektronhisoblagich.ui.onboarding;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.model.TariffCalculator;
import uz.urinboydev.elektronhisoblagich.ui.common.DrumCounterView;

public class OnboardingPagerAdapter extends RecyclerView.Adapter<OnboardingPagerAdapter.SlideVH> {

    static final int SLIDE_COUNT = 4;

    @NonNull
    @Override
    public SlideVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_onboarding_slide, parent, false);
        return new SlideVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SlideVH holder, int position) {
        Context ctx = holder.itemView.getContext();
        holder.stopAnimations();

        holder.artScan.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
        holder.artGroups.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
        holder.artBill.setVisibility(position == 2 ? View.VISIBLE : View.GONE);
        holder.artOffline.setVisibility(position == 3 ? View.VISIBLE : View.GONE);

        if (position == 0) {
            holder.drumSlideScan.setShowContainerBackground(false);
            holder.drumSlideScan.setUnitText(ctx.getString(R.string.unit_kwh));
            holder.drumSlideScan.setDigits("12655", true);
            holder.startLaserSweep();
            holder.tvTitle.setText(R.string.slide1_title);
            holder.tvDesc.setText(R.string.slide1_desc);
        } else if (position == 1) {
            holder.animateGroupPreview();
            holder.tvTitle.setText(R.string.slide_groups_title);
            holder.tvDesc.setText(R.string.slide_groups_desc);
        } else if (position == 2) {
            holder.tvBillAmount.setText(
                    TariffCalculator.formatMoney(87500L, ctx.getString(R.string.currency_som)));
            holder.animateBillBars();
            holder.tvTitle.setText(R.string.slide2_title);
            holder.tvDesc.setText(R.string.slide2_desc);
        } else {
            holder.startPhoneFloat();
            holder.tvTitle.setText(R.string.slide3_title);
            holder.tvDesc.setText(R.string.slide3_desc);
        }
    }

    @Override
    public void onViewRecycled(@NonNull SlideVH holder) {
        holder.stopAnimations();
        super.onViewRecycled(holder);
    }

    @Override
    public int getItemCount() {
        return SLIDE_COUNT;
    }

    static final class SlideVH extends RecyclerView.ViewHolder {
        final View slideArtBox;
        final View artScan;
        final View laserSweepLine;
        final View artGroups;
        final View artBill;
        final View[] billBars;
        final View artOffline;
        final View ivOfflinePhone;
        final DrumCounterView drumSlideScan;
        final TextView tvBillAmount;
        final TextView tvTitle;
        final TextView tvDesc;

        private ObjectAnimator laserAnimator;
        private ObjectAnimator floatAnimator;

        SlideVH(@NonNull View itemView) {
            super(itemView);
            slideArtBox = itemView.findViewById(R.id.slideArtBox);
            slideArtBox.setClipToOutline(true);

            artScan = itemView.findViewById(R.id.artScan);
            laserSweepLine = itemView.findViewById(R.id.laserSweepLine);
            artGroups = itemView.findViewById(R.id.artGroups);
            artBill = itemView.findViewById(R.id.artBill);
            billBars = new View[]{
                    itemView.findViewById(R.id.billBar0),
                    itemView.findViewById(R.id.billBar1),
                    itemView.findViewById(R.id.billBar2),
                    itemView.findViewById(R.id.billBar3)
            };
            artOffline = itemView.findViewById(R.id.artOffline);
            ivOfflinePhone = itemView.findViewById(R.id.ivOfflinePhone);
            drumSlideScan = itemView.findViewById(R.id.drumSlideScan);
            tvBillAmount = itemView.findViewById(R.id.tvSlideBillAmount);
            tvTitle = itemView.findViewById(R.id.tvSlideTitle);
            tvDesc = itemView.findViewById(R.id.tvSlideDesc);
        }

        void startLaserSweep() {
            float travelPx = 56f * itemView.getResources().getDisplayMetrics().density;
            laserSweepLine.setTranslationY(0f);
            laserAnimator = ObjectAnimator.ofFloat(laserSweepLine, View.TRANSLATION_Y, 0f, travelPx);
            laserAnimator.setDuration(1500L);
            laserAnimator.setRepeatCount(ValueAnimator.INFINITE);
            laserAnimator.setRepeatMode(ValueAnimator.REVERSE);
            laserAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            laserAnimator.start();
        }

        void animateGroupPreview() {
            artGroups.setAlpha(0f);
            artGroups.setScaleX(0.94f);
            artGroups.setScaleY(0.94f);
            artGroups.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(380L)
                    .setInterpolator(new DecelerateInterpolator(2f))
                    .start();
        }

        void animateBillBars() {
            for (int i = 0; i < billBars.length; i++) {
                View bar = billBars[i];
                final long delay = i * 70L;
                bar.post(() -> {
                    bar.setPivotY(bar.getHeight());
                    bar.setScaleY(0.05f);
                    bar.animate()
                            .scaleY(1f)
                            .setStartDelay(delay)
                            .setDuration(520L)
                            .setInterpolator(new DecelerateInterpolator(2f))
                            .start();
                });
            }
        }

        void startPhoneFloat() {
            float shift = 7f * itemView.getResources().getDisplayMetrics().density;
            ivOfflinePhone.setTranslationY(-shift);
            floatAnimator = ObjectAnimator.ofFloat(ivOfflinePhone, View.TRANSLATION_Y, -shift, shift);
            floatAnimator.setDuration(1900L);
            floatAnimator.setRepeatCount(ValueAnimator.INFINITE);
            floatAnimator.setRepeatMode(ValueAnimator.REVERSE);
            floatAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            floatAnimator.start();
        }

        void stopAnimations() {
            if (laserAnimator != null) {
                laserAnimator.cancel();
                laserAnimator = null;
            }
            if (floatAnimator != null) {
                floatAnimator.cancel();
                floatAnimator = null;
            }
            artGroups.animate().cancel();
        }
    }
}
