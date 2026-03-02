package br.edu.ufra.leituraufra;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class CadastroLivroActivity extends AppCompatActivity {

    private static final int REQUEST_CAMERA_PERMISSION = 100;
    private static final int REQUEST_IMAGE_CAPTURE = 101;

    private ImageView ivCapaLivro;
    private Button btnTirarFoto;
    private EditText etTitulo, etAutor, etData;
    private Button btnSalvar;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_livro);

        // Inicializar Firebase Firestore
        db = FirebaseFirestore.getInstance();

        // Vincular componentes do XML
        etTitulo = findViewById(R.id.etTituloLivro);
        etAutor = findViewById(R.id.etAutorLivro);
        btnSalvar = findViewById(R.id.btnSalvar);

        // Lógica do Botão Salvar
        btnSalvar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvarDadosNoFirebase();
            }
        });

        ivCapaLivro = findViewById(R.id.ivCapaLivro);
        btnTirarFoto = findViewById(R.id.btnTirarFoto);

        btnTirarFoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                verificarPermissaoECamera();
            }
        });

        etData = findViewById(R.id.etDataDevolucao);
        etData.setOnClickListener(v -> {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            new android.app.DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                String dataFormatada = dayOfMonth + "/" + (month + 1) + "/" + year;
                etData.setText(dataFormatada);
            }, cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH), cal.get(java.util.Calendar.DAY_OF_MONTH)).show();
        });

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Cadastrar Novo Livro");
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Fecha a tela atual e volta para a anterior
        return true;
    }

    private void verificarPermissaoECamera() {
        // Verifica se a permissão da câmera foi concedida
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        } else {
            abrirCamera();
        }
    }

    private void abrirCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Se a foto foi tirada com sucesso, exibe no ImageView
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            Bundle extras = data.getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");
            ivCapaLivro.setImageBitmap(imageBitmap);
        }
    }

    private void salvarDadosNoFirebase() {
        String titulo = etTitulo.getText().toString();
        String autor = etAutor.getText().toString();
        String data = etData.getText().toString();

        if (titulo.isEmpty() || autor.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            return;
        }

        Livro novoLivro = new Livro(null, titulo, autor, data, "Lendo");

        // Salva na coleção "livros" do Firestore
        db.collection("livros")
                .add(novoLivro)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Livro salvo com sucesso!", Toast.LENGTH_LONG).show();
                    finish(); // Fecha a tela e volta para a principal
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao salvar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}