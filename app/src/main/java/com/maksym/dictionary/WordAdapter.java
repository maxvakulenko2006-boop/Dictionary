package com.maksym.dictionary;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;

public class WordAdapter extends ArrayAdapter<Word> {

    public WordAdapter(Context context, List<Word> words) {
        super(context, 0, words);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_word, parent, false);
        }
        Word w = getItem(position);

        TextView tvWord = convertView.findViewById(R.id.tvWord);
        TextView tvTranslation = convertView.findViewById(R.id.tvTranslation);
        TextView tvLanguage = convertView.findViewById(R.id.tvLanguage);

        tvWord.setText(w.getWord());
        tvTranslation.setText(w.getTranslation());
        tvLanguage.setText(w.getLanguage());
        return convertView;
    }
}