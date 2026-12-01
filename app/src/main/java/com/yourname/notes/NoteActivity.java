package com.yourname.notes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class NoteActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "com.yourname.notes.EXTRA_TITLE";
    public static final String EXTRA_BODY = "com.yourname.notes.EXTRA_BODY";
    public static final String EXTRA_BACKGROUND = "com.yourname.notes.EXTRA_BACKGROUND";
    private static final String TAG = "Lifecycle";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_note);
        Log.d(TAG, "Note onCreate");



        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String body = getIntent().getStringExtra(EXTRA_BODY);
        int background = getIntent().getIntExtra(EXTRA_BACKGROUND, R.drawable.bg_note_butter);

        TextView textTitle = findViewById(R.id.textTitle);
        TextView textBody = findViewById(R.id.textBody);
        textTitle.setText(title);
        textBody.setText(body);
        findViewById(R.id.noteSheet).setBackgroundResource(background);

        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
        findViewById(R.id.buttonShare).setOnClickListener(v -> share(title, body));

    }

    private void share(String title, String body) {

        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, title + "\n" + body);
        startActivity(Intent.createChooser(send, null));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "Note onDestroy");
    }
}
