package com.example.pyschowordai;

import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;

public final class AuthActivity extends ScreenActivity {
    private boolean signup;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        signup = state != null && state.getBoolean("signup");
        render("", "");
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("signup", signup);
    }
    private void render(String address, String nameText) {
        page();
        heading(signup ? "יצירת חשבון" : "כניסה לחשבון");
        line("חשבון מקומי לאבטיפוס");
        EditText name = signup ? input("שם מלא", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS) : null;
        if (name != null) name.setText(nameText);
        EditText email = input("כתובת דוא״ל", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        email.setText(address);
        email.setTextDirection(android.view.View.TEXT_DIRECTION_LTR);
        EditText password = input("סיסמה (8 תווים לפחות)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        TextView error = line("");
        error.setTextColor(0xff9a283c);
        action(signup ? "הרשמה" : "התחברות", () -> {
            String e = email.getText().toString().trim();
            String pw = password.getText().toString();
            String n = name == null ? "" : name.getText().toString().trim();
            if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) { email.setError("הזינו כתובת דוא״ל תקינה"); return; }
            if (pw.length() < 8) { password.setError("הזינו סיסמה באורך 8 תווים לפחות"); return; }
            if (signup && n.isEmpty()) { name.setError("הזינו שם מלא"); return; }
            Users signedIn = signup ? repository.register(n, e, pw) : repository.login(e, pw);
            if (signedIn == null) {
                error.setText(signup ? "כבר קיים חשבון עם כתובת זו במכשיר" : "כתובת הדוא״ל או הסיסמה שגויות");
                return;
            }
            go(HomeActivity.class);
            finish();
        });
        option(signup ? "כבר יש לך חשבון? להתחברות" : "אין לך חשבון? להרשמה", () -> {
            signup = !signup;
            render(email.getText().toString(), name == null ? "" : name.getText().toString());
        });
    }
}
