package com.example.pyschowordai;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

public abstract class ScreenActivity extends Activity {
    protected static final int INK = 0xff172751, MUTED = 0xff435474, BLUE = 0xff274dc1, PAPER = 0xfff2f5ff;
    protected FirebaseRepository repository;
    protected Users user;
    protected LinearLayout content;
    private LinearLayout shell;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        repository = new FirebaseRepository(this);
        user = repository.currentUser();
    }
    protected boolean requireUser() {
        if (user != null) return true;
        startActivity(new Intent(this, MainActivity.class).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
        return false;
    }
    protected int dp(float value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    protected GradientDrawable rounded(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        return background;
    }
    protected void shell() {
        shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        shell.setBackgroundColor(PAPER);
        shell.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets area = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(area.left, area.top, area.right, area.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        setContentView(shell);
        shell.requestApplyInsets();
    }
    protected void addHeader(View header) { shell.addView(header); }
    protected void body() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        content = new LinearLayout(this);
        content.setPadding(dp(22), dp(18), dp(22), dp(24));
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        shell.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    }
    protected void page() { shell(); body(); }
    protected TextView text(String value, int size, int color) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextColor(color);
        label.setTextSize(size);
        label.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        label.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        label.setLineSpacing(dp(3), 1);
        return label;
    }
    protected TextView heading(String value) {
        TextView label = text(value, 27, INK);
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        if (android.os.Build.VERSION.SDK_INT >= 28) label.setAccessibilityHeading(true);
        add(label, 12);
        return label;
    }
    protected TextView line(String value) {
        TextView label = text(value, 16, MUTED);
        add(label, 10);
        return label;
    }
    protected TextView tile(String value, int size) {
        TextView label = text(value, size, INK);
        label.setBackground(rounded(Color.WHITE, 16));
        label.setPadding(dp(16), dp(14), dp(16), dp(14));
        add(label, 10);
        return label;
    }
    protected void add(View view, int margin) {
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-1, -2);
        size.bottomMargin = dp(margin);
        content.addView(view, size);
    }
    protected Button action(String title, Runnable click) { return button(title, true, click); }
    protected Button option(String title, Runnable click) { return button(title, false, click); }
    private Button button(String title, boolean primary, Runnable click) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(title);
        button.setTextSize(16);
        button.setMinHeight(dp(50));
        button.setPadding(dp(14), dp(10), dp(14), dp(10));
        paint(button, primary ? BLUE : Color.WHITE, primary ? Color.WHITE : INK);
        button.setOnClickListener(v -> click.run());
        add(button, 8);
        return button;
    }
    protected void paint(Button button, int bg, int fg) {
        button.setBackground(new android.graphics.drawable.RippleDrawable(
                ColorStateList.valueOf(0x33274dc1), rounded(bg, 13), null));
        button.setTextColor(fg);
    }
    protected EditText input(String hint, int type) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setInputType(type);
        field.setTextColor(INK);
        field.setHintTextColor(MUTED);
        field.setBackground(rounded(Color.WHITE, 12));
        field.setPadding(dp(12), dp(10), dp(12), dp(10));
        field.setMinHeight(dp(52));
        add(field, 8);
        return field;
    }
    protected ProgressBar progress(int value, int max) {
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(Math.max(1, max));
        bar.setProgress(value);
        bar.setProgressTintList(ColorStateList.valueOf(BLUE));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(0xffccd6f5));
        bar.setContentDescription(value + " מתוך " + max);
        add(bar, 12);
        return bar;
    }
    protected void go(Class<?> activity) { startActivity(new Intent(this, activity)); }
}
