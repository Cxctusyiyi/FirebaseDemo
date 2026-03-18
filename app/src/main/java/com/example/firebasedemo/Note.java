package com.example.firebasedemo;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class Note {
    public String id;
    public String titulo;
    public String contenido;
    public boolean importante;

    public Note() {
        // Default constructor required for calls to DataSnapshot.getValue(Note.class)
    }

    public Note(String id, String titulo, String contenido, boolean importante) {
        this.id = id;
        this.titulo = titulo;
        this.contenido = contenido;
        this.importante = importante;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public boolean isImportante() {
        return importante;
    }

    public void setImportante(boolean importante) {
        this.importante = importante;
    }
}
