package com.yourname.notes;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
//import android.util.TypedValue;
import android.widget.EditText;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.JsonArray;

import org.json.JSONArray;
import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private NotesApi SERVER;

    private static final String TAG = "Lifecycle";
    private static final int[] NOTE_BACKGROUNDS = {
            R.drawable.bg_note_butter,
            R.drawable.bg_note_mint,
            R.drawable.bg_note_lavender,
            R.drawable.bg_note_peach
    };
    public static final String NOTES_APP = "notes app";

    private TextView textCount;
    private TextView textEmpty;
    private LinearLayout notesContainer;
    private int notesAdded = 0;
    private EditText editTitle;
    private EditText editBody;
    private TextView textError;
    private TextView textCounter;

    private final String urlApi ="https://bachelor-gl.site/notes";

    private final TextWatcher formWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            updateForm();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "Main onCreate");
        Log.d(NOTES_APP,"Inside on response");

        textCount = findViewById(R.id.textCount);
        textEmpty = findViewById(R.id.textEmpty);
        notesContainer = findViewById(R.id.notesContainer);
         SERVER = new Retrofit.Builder()
                .baseUrl("https://bachelor-gl.site/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(NotesApi.class);
        SERVER.getNotes().enqueue(new Callback<List<Note>>() {
            @Override
            public void onResponse(Call<List<Note>> call, Response<List<Note>> response) {
                Log.d(NOTES_APP,"Inside on response");

                if(response.isSuccessful()){
                  response.body().stream().forEach((note)->addNote(note));
                }
                else {
                    Log.e(NOTES_APP,response.message());
                }
            }

            @Override
            public void onFailure(Call<List<Note>> call, Throwable t) {
                Log.e(NOTES_APP,t.getMessage());


            }
        });
        /*addNote(getString(R.string.seed_title_1), getString(R.string.seed_body_1));
        addNote(getString(R.string.seed_title_2), getString(R.string.seed_body_2));
        addNote(getString(R.string.seed_title_3), getString(R.string.seed_body_3));
        updateCount();*/
       /* Thread call = new Thread(()->{
            try{
               String res = download(urlApi);
               Log.d(NOTES_APP, res);
                JSONArray notes = new JSONArray(res);

                Log.d(NOTES_APP,"Le nombre de notes est :"+notes.length());
                for(int i=0; i<notes.length();i++){
                    JSONObject jsonObject = notes.getJSONObject(i);
                    int id =jsonObject.getInt("id");
                    String title = jsonObject.getString("title");
                    String description = jsonObject.getString("description");
                    String created_at = jsonObject.getString("created_at");
                    String updated_at = jsonObject.getString("updated_at");
                    Note n = new Note(id,title,description,created_at,updated_at);

                    runOnUiThread(()->addNote(n));
                }

            }catch(Exception e){
                Log.e(NOTES_APP,"erroor",e);
            }
        });
        call.start();

*/
        Button buttonAdd = findViewById(R.id.buttonAdd);
        editTitle = findViewById(R.id.editTitle);
        editBody = findViewById(R.id.editBody);
        textError = findViewById(R.id.textError);
        textCounter = findViewById(R.id.textCounter);

        buttonAdd.setOnClickListener(v -> addNoteFromComposer());
        editTitle.addTextChangedListener(formWatcher);
        editBody.addTextChangedListener(formWatcher);

    }

    private void updateCount() {
        int count = notesContainer.getChildCount();
        textCount.setText(String.valueOf(count));
        textEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
    }

     /*private void addCardByHand(String title) {
        TextView card = new TextView(this);
        card.setText(title);
        card.setTextSize(16);
        card.setTextColor(getColor(R.color.ink));
        card.setBackgroundResource(R.drawable.bg_note_butter);
        int padding = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
        card.setPadding(padding, padding, padding, padding);
        notesContainer.addView(card);
    }*/
    private void addNote(Note note) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_note, notesContainer, false);
        TextView cardTitle = card.findViewById(R.id.textNoteTitle);
        TextView cardBody = card.findViewById(R.id.textNoteBody);
        cardTitle.setText(note.getTitle());
        cardBody.setText(note.getDescription());
        cardBody.setVisibility(note.getDescription().isEmpty() ? View.GONE : View.VISIBLE);
        int background = NOTE_BACKGROUNDS[notesAdded % NOTE_BACKGROUNDS.length];
        card.setBackgroundResource(background);
        notesAdded++;

        card.setOnClickListener(v -> openNote(note.getTitle(), note.getDescription(), background));
        card.setOnLongClickListener(v -> {
            notesContainer.removeView(card);
            updateCount();
            Toast.makeText(this, R.string.note_deleted, Toast.LENGTH_SHORT).show();
            return true;
        });
        notesContainer.addView(card, 0);
    }

    private void addNoteFromComposer() {
        String title = editTitle.getText().toString().trim();
        String body = editBody.getText().toString().trim();
        if (title.isEmpty()) {
            textError.setVisibility(View.VISIBLE);
            return;
        }
        textError.setVisibility(View.GONE);
        SERVER.createNote(new NotesInput(title,body)).enqueue(new Callback<Note>() {
            @Override
            public void onResponse(Call<Note> call, Response<Note> response) {
                if (response.isSuccessful()) {
                    addNote(response.body());
                }
            }

            @Override
            public void onFailure(Call<Note> call, Throwable t) {

            }
        });
        //addNote(title, body);
        updateCount();
        editTitle.setText("");
        editBody.setText("");
        Toast.makeText(this, R.string.note_added, Toast.LENGTH_SHORT).show();
    }
    private void updateForm() {
        int length = editBody.length();
        textCounter.setText(getString(R.string.counter, length));
        int colour = length >= 120 ? R.color.error : R.color.muted;
        textCounter.setTextColor(getColor(colour));
        if (editTitle.length() > 0) {
            textError.setVisibility(View.GONE);
        }
    }

    public void onClearClicked(View view) {
        editTitle.setText("");
        editBody.setText("");
        textError.setVisibility(View.GONE);
    }

    private void openNote(String title, String body, int background) {
        Intent intent = new Intent(this, NoteActivity.class);
        intent.putExtra(NoteActivity.EXTRA_TITLE, title);
        intent.putExtra(NoteActivity.EXTRA_BODY, body);
        intent.putExtra(NoteActivity.EXTRA_BACKGROUND, background);
        startActivity(intent);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "Main onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "Main onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "Main onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "Main onStop");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "Main onRestart");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "Main onDestroy");
    }

    private String download(String urlString) throws IOException {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept", "application/json");

            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + code);
            }

            try (InputStream in = conn.getInputStream();
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(in, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                }
                return sb.toString();
            }
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}