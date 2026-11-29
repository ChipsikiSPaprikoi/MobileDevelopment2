package com.example.pocketpcworkshop.ui.market;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;

/** Handles presentation-only upward paging after the current offer has been scrolled to its end. */
public final class OfferSwipeLayout extends FrameLayout {
    public interface Listener {
        void onNextOffer();
        void onTransitionChanged();
    }

    private final int touchSlop;
    private final int minimumFlingVelocity;
    private NestedScrollView scroll;
    private View card;
    private Listener listener;
    private VelocityTracker velocity;
    private float downX, downY;
    private boolean swipeEnabled, atBottomOnDown, dragging, consumeSequence, transitioning;
    private int animationGeneration;

    public OfferSwipeLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        ViewConfiguration configuration = ViewConfiguration.get(context);
        touchSlop = configuration.getScaledTouchSlop();
        minimumFlingVelocity = configuration.getScaledMinimumFlingVelocity() * 4;
        setClipChildren(true);
    }

    public void bind(NestedScrollView scroll, View card, Listener listener) {
        this.scroll = scroll; this.card = card; this.listener = listener;
    }

    public void setSwipeEnabled(boolean enabled) {
        swipeEnabled = enabled;
        if (!enabled && (transitioning || dragging)) cancelTransition();
    }

    public boolean isTransitioning() { return transitioning; }

    @Override public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {
        // A child finishing a fling at the bottom must still let the next upward gesture reach us.
        if (disallowIntercept && swipeEnabled && atBottomOnDown) return;
        super.requestDisallowInterceptTouchEvent(disallowIntercept);
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            downX = event.getX(); downY = event.getY();
            dragging = false;
            consumeSequence = transitioning;
            atBottomOnDown = swipeEnabled && scroll != null && !scroll.canScrollVertically(1);
            recycleVelocity();
            velocity = VelocityTracker.obtain();
            velocity.addMovement(event);
        }
        if (consumeSequence || transitioning) return true;
        if (event.getActionMasked() == MotionEvent.ACTION_MOVE && canStartDrag(event)) {
            dragging = true;
            getParent().requestDisallowInterceptTouchEvent(true);
            return true;
        }
        if (event.getActionMasked() == MotionEvent.ACTION_POINTER_DOWN) atBottomOnDown = false;
        if (event.getActionMasked() == MotionEvent.ACTION_UP || event.getActionMasked() == MotionEvent.ACTION_CANCEL) recycleVelocity();
        return false;
    }

    private boolean canStartDrag(MotionEvent event) {
        float dx = event.getX() - downX, dy = event.getY() - downY;
        return swipeEnabled && atBottomOnDown && event.getPointerCount() == 1
                && dy < -touchSlop && -dy > Math.abs(dx);
    }

    // This container recognizes swipes, not clicks. MarketplaceFragment supplies a named accessibility action.
    @SuppressLint("ClickableViewAccessibility")
    @Override public boolean onTouchEvent(MotionEvent event) {
        if (consumeSequence || transitioning) {
            if (event.getActionMasked() == MotionEvent.ACTION_UP || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                consumeSequence = false; recycleVelocity();
            }
            return true;
        }
        if (!dragging) return super.onTouchEvent(event);
        if (velocity != null) velocity.addMovement(event);
        float dy = Math.min(0, event.getY() - downY);
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_MOVE:
                card.setTranslationY(Math.max(-getHeight(), dy));
                card.setAlpha(Math.max(0.65f, 1f + dy / Math.max(1, getHeight()) * 0.35f));
                return true;
            case MotionEvent.ACTION_UP:
                float speed = 0;
                if (velocity != null) { velocity.computeCurrentVelocity(1000); speed = velocity.getYVelocity(); }
                float threshold = Math.min(96 * getResources().getDisplayMetrics().density, getHeight() * 0.15f);
                boolean next = -dy >= threshold || (-dy >= touchSlop * 2 && speed < -minimumFlingVelocity);
                dragging = false; recycleVelocity();
                getParent().requestDisallowInterceptTouchEvent(false);
                if (next) showNextOffer(); else restoreCard();
                return true;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_POINTER_DOWN:
                dragging = false; recycleVelocity();
                getParent().requestDisallowInterceptTouchEvent(false);
                restoreCard();
                return true;
            default: return true;
        }
    }

    /** Also used by the accessibility action; skips never depend on a touch-only code path. */
    public boolean showNextOffer() {
        if (!swipeEnabled || transitioning || card == null || listener == null) return false;
        beginTransition();
        int token = animationGeneration;
        card.animate().translationY(-getHeight()).alpha(0.3f).setDuration(160)
                .setInterpolator(new AccelerateInterpolator()).withEndAction(() -> {
                    if (token != animationGeneration || !isAttachedToWindow()) return;
                    listener.onNextOffer();
                    if (token != animationGeneration) return;
                    scroll.scrollTo(0, 0);
                    card.setTranslationY(getHeight()); card.setAlpha(0.3f);
                    card.animate().translationY(0).alpha(1).setDuration(260)
                            .setInterpolator(new DecelerateInterpolator()).withEndAction(() -> finishTransition(token));
                });
        return true;
    }

    private void restoreCard() {
        beginTransition();
        int token = animationGeneration;
        card.animate().translationY(0).alpha(1).setDuration(160)
                .setInterpolator(new DecelerateInterpolator()).withEndAction(() -> finishTransition(token));
    }

    private void beginTransition() { transitioning = true; animationGeneration++; listener.onTransitionChanged(); }

    private void finishTransition(int token) {
        if (token != animationGeneration) return;
        transitioning = false;
        if (listener != null) listener.onTransitionChanged();
    }

    /** Account changes and destroyed views must never finish an old offer's animation. */
    public void cancelTransition() {
        animationGeneration++;
        transitioning = false; dragging = false;
        recycleVelocity();
        if (card != null) {
            card.animate().withEndAction(null).cancel();
            card.setTranslationY(0); card.setAlpha(1);
        }
    }

    private void recycleVelocity() { if (velocity != null) { velocity.recycle(); velocity = null; } }

    @Override protected void onDetachedFromWindow() { cancelTransition(); super.onDetachedFromWindow(); }
}
