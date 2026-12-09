package com.example.pyschowordai;
import android.os.Bundle;
public final class MainActivity extends ScreenActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        page();
        tile("📖", 48);
        heading("PsychoWord AI");
        line("אוצר מילים לפסיכומטרי בעברית ובאנגלית");
        action("התחל", () -> {
            if (repository.currentUser() == null) go(AuthActivity.class);
            else go(HomeActivity.class);
        });
    }
}
