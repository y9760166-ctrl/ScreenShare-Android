package com.screenshare.devsettings;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(28, 28, 28, 28);

        TextView title = new TextView(this);
        title.setText("הגדרות מפתחים");
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        layout.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView info = new TextView(this);
        info.setText("לחץ על הכפתור כדי לפתוח את אפשרויות המפתחים במקרן.");
        info.setTextSize(17);
        info.setGravity(Gravity.CENTER);
        info.setPadding(0, 24, 0, 24);
        layout.addView(info, new LinearLayout.LayoutParams(-1, -2));

        Button open = new Button(this);
        open.setText("פתח הגדרות מפתחים");
        open.setTextSize(18);
        layout.addView(open, new LinearLayout.LayoutParams(-1, -2));
        open.setOnClickListener(v -> openDeveloperSettings());
        setContentView(layout);
    }

    private void openDeveloperSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
        } catch (Exception e) {
            Toast.makeText(this, "לא ניתן לפתוח ישירות את מסך המפתחים במקרן.", Toast.LENGTH_LONG).show();
            try { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            catch (Exception ignored) { }
        }
    }
}
