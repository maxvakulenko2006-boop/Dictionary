package com.maksym.dictionary;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private DictionaryDbHelper dbHelper;
    private WordAdapter adapter;
    private final List<Word> words = new ArrayList<>();

    private EditText etSearch;
    private TextView tvCount;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DictionaryDbHelper(this);

        etSearch = findViewById(R.id.etSearch);
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        ListView lvWords = findViewById(R.id.lvWords);
        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnQuiz = findViewById(R.id.btnQuiz);

        adapter = new WordAdapter(this, words);
        lvWords.setAdapter(adapter);
        lvWords.setEmptyView(tvEmpty);

        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, WordEditActivity.class)));

        lvWords.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, WordEditActivity.class);
            intent.putExtra(WordEditActivity.EXTRA_ID, words.get(position).getId());
            startActivity(intent);
        });

        lvWords.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmDelete(words.get(position));
            return true;
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                loadWords();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        btnQuiz.setOnClickListener(v -> startQuiz());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadWords();
    }

    private void loadWords() {
        words.clear();
        words.addAll(dbHelper.getWords(etSearch.getText().toString()));
        adapter.notifyDataSetChanged();
        tvCount.setText(getString(R.string.words_count, words.size()));
    }

    private void confirmDelete(Word w) {
        new AlertDialog.Builder(this)
                .setTitle("Видалити слово?")
                .setMessage(w.getWord() + " — " + w.getTranslation())
                .setPositiveButton("Видалити", (d, which) -> {
                    dbHelper.deleteWord(w.getId());
                    loadWords();
                    Toast.makeText(this, "Слово видалено", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Скасувати", null)
                .show();
    }

    private void startQuiz() {
        List<Word> all = dbHelper.getWords(null);
        if (all.isEmpty()) {
            Toast.makeText(this, "Спочатку додайте слова", Toast.LENGTH_SHORT).show();
            return;
        }
        Word w = all.get(new Random().nextInt(all.size()));
        new AlertDialog.Builder(this)
                .setTitle("Як перекласти?")
                .setMessage(w.getWord() + "  (" + w.getLanguage() + ")")
                .setPositiveButton("Показати переклад", (d, which) -> showAnswer(w))
                .setNegativeButton("Закрити", null)
                .show();
    }

    private void showAnswer(Word w) {
        String msg = w.getWord() + " — " + w.getTranslation();
        if (w.getExample() != null && !w.getExample().isEmpty()) {
            msg += "\n\nПриклад: " + w.getExample();
        }
        new AlertDialog.Builder(this)
                .setTitle("Відповідь")
                .setMessage(msg)
                .setPositiveButton("Наступне слово", (d, which) -> startQuiz())
                .setNegativeButton("Закрити", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}