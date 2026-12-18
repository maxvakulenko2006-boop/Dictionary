package com.maksym.dictionary;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class WordEditActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "word_id";

    private static final String[] LANGUAGES =
            {"English", "Deutsch", "Français", "Español", "Polski", "Інша"};

    private DictionaryDbHelper dbHelper;
    private EditText etWord, etTranslation, etExample;
    private Spinner spLanguage;
    private Word currentWord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_word_edit);

        dbHelper = new DictionaryDbHelper(this);

        etWord = findViewById(R.id.etWord);
        etTranslation = findViewById(R.id.etTranslation);
        etExample = findViewById(R.id.etExample);
        spLanguage = findViewById(R.id.spLanguage);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnDelete = findViewById(R.id.btnDelete);

        ArrayAdapter<String> langAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, LANGUAGES);
        spLanguage.setAdapter(langAdapter);

        long id = getIntent().getLongExtra(EXTRA_ID, -1);
        if (id != -1) {
            currentWord = dbHelper.getWord(id);
            if (currentWord != null) {
                setTitle("Редагування слова");
                etWord.setText(currentWord.getWord());
                etTranslation.setText(currentWord.getTranslation());
                etExample.setText(currentWord.getExample());
                int pos = langAdapter.getPosition(currentWord.getLanguage());
                if (pos >= 0) spLanguage.setSelection(pos);
                btnDelete.setVisibility(View.VISIBLE);
            }
        } else {
            setTitle("Нове слово");
            btnDelete.setVisibility(View.GONE);
        }

        btnSave.setOnClickListener(v -> saveWord());
        btnDelete.setOnClickListener(v -> {
            dbHelper.deleteWord(currentWord.getId());
            Toast.makeText(this, "Слово видалено", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void saveWord() {
        String word = etWord.getText().toString().trim();
        String translation = etTranslation.getText().toString().trim();

        if (TextUtils.isEmpty(word)) {
            etWord.setError("Введіть слово");
            return;
        }
        if (TextUtils.isEmpty(translation)) {
            etTranslation.setError("Введіть переклад");
            return;
        }

        Word w = (currentWord != null) ? currentWord : new Word();
        w.setWord(word);
        w.setTranslation(translation);
        w.setLanguage(spLanguage.getSelectedItem().toString());
        w.setExample(etExample.getText().toString().trim());

        if (currentWord == null) {
            dbHelper.insertWord(w);
            Toast.makeText(this, "Слово додано", Toast.LENGTH_SHORT).show();
        } else {
            dbHelper.updateWord(w);
            Toast.makeText(this, "Зміни збережено", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}