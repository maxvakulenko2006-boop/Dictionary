package com.maksym.dictionary;

public class Word {

    private long id;
    private String word;
    private String translation;
    private String language;
    private String example;
    private long createdAt;

    public Word() {
    }

    public Word(long id, String word, String translation,
                String language, String example, long createdAt) {
        this.id = id;
        this.word = word;
        this.translation = translation;
        this.language = language;
        this.example = example;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getWord() { return word; }
    public void setWord(String word) { this.word = word; }

    public String getTranslation() { return translation; }
    public void setTranslation(String translation) { this.translation = translation; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getExample() { return example; }
    public void setExample(String example) { this.example = example; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}