package com.example.firebasedemo;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final String dbUrl = "https://androidstudio-d3c86-default-rtdb.firebaseio.com/";

    private EditText editTextTitulo, editTextContenido;
    private CheckBox checkBoxImportante;
    private Button buttonAdd;
    private RecyclerView recyclerViewNotes;
    private NotesAdapter adapter;
    private List<Note> notesList;

    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar vistas
        editTextTitulo = findViewById(R.id.editTextTitulo);
        editTextContenido = findViewById(R.id.editTextContenido);
        checkBoxImportante = findViewById(R.id.checkBoxImportante);
        buttonAdd = findViewById(R.id.buttonAdd);
        recyclerViewNotes = findViewById(R.id.recyclerViewNotes);

        // Configurar RecyclerView
        notesList = new ArrayList<>();
        recyclerViewNotes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotesAdapter(notesList, new NotesAdapter.OnNoteClickListener() {
            @Override
            public void onNoteClick(Note note) {
                // Opcional: Cargar nota en los campos para editar
                editTextTitulo.setText(note.getTitulo());
                editTextContenido.setText(note.getContenido());
                checkBoxImportante.setChecked(note.isImportante());
                
                // Cambiar el texto del botón para indicar que vamos a actualizar
                buttonAdd.setText("Actualizar Nota");
                buttonAdd.setOnClickListener(v -> updateNote(note.getId()));
            }

            @Override
            public void onNoteLongClick(Note note) {
                deleteNote(note.getId());
            }
        });
        recyclerViewNotes.setAdapter(adapter);

        // Inicializar Firebase
        dbRef = FirebaseDatabase.getInstance(dbUrl).getReference("notas");

        // Escuchar cambios en la base de datos
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                notesList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Note note = postSnapshot.getValue(Note.class);
                    if (note != null) {
                        note.setId(postSnapshot.getKey());
                        notesList.add(note);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error: " + error.getMessage());
            }
        });

        // Configurar botón añadir
        buttonAdd.setOnClickListener(v -> addNote());
    }

    private void addNote() {
        String titulo = editTextTitulo.getText().toString().trim();
        String contenido = editTextContenido.getText().toString().trim();
        boolean importante = checkBoxImportante.isChecked();

        if (TextUtils.isEmpty(titulo)) {
            Toast.makeText(this, "Escribe un título", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = dbRef.push().getKey();
        Note note = new Note(id, titulo, contenido, importante);
        
        if (id != null) {
            dbRef.child(id).setValue(note)
                .addOnSuccessListener(aVoid -> {
                    limpiarCampos();
                    Toast.makeText(MainActivity.this, "Nota añadida", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(MainActivity.this, "Error al añadir", Toast.LENGTH_SHORT).show());
        }
    }

    private void updateNote(String id) {
        String titulo = editTextTitulo.getText().toString().trim();
        String contenido = editTextContenido.getText().toString().trim();
        boolean importante = checkBoxImportante.isChecked();

        Note note = new Note(id, titulo, contenido, importante);
        dbRef.child(id).setValue(note).addOnSuccessListener(aVoid -> {
            limpiarCampos();
            buttonAdd.setText("Añadir Nota");
            buttonAdd.setOnClickListener(v -> addNote());
            Toast.makeText(MainActivity.this, "Nota actualizada", Toast.LENGTH_SHORT).show();
        });
    }

    private void deleteNote(String id) {
        dbRef.child(id).removeValue().addOnSuccessListener(aVoid -> 
            Toast.makeText(MainActivity.this, "Nota eliminada", Toast.LENGTH_SHORT).show()
        );
    }

    private void limpiarCampos() {
        editTextTitulo.setText("");
        editTextContenido.setText("");
        checkBoxImportante.setChecked(false);
    }
}
