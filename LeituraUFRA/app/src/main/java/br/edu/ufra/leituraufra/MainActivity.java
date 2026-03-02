package br.edu.ufra.leituraufra;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Button btnMapa;
    private FloatingActionButton fabAdicionar;
    private TextView tvContador;
    private RecyclerView rvLivros;
    private LivroAdapter adapter;
    private List<Livro> listaLivros = new ArrayList<>();
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar Auth e entrar anonimamente
        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            mAuth.signInAnonymously();
        }

        // 1. Inicializar Componentes
        db = FirebaseFirestore.getInstance();
        btnMapa = findViewById(R.id.btnMapa);
        fabAdicionar = findViewById(R.id.fabAdicionar);
        tvContador = findViewById(R.id.tvContadorLivros);
        rvLivros = findViewById(R.id.rvLivros);

        // Configurar RecyclerView
        rvLivros.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LivroAdapter(listaLivros);
        rvLivros.setAdapter(adapter);

        // 2. Buscar Dados
        buscarLivrosNoFirebase();

        // 3. Cliques
        fabAdicionar.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, CadastroLivroActivity.class);
            startActivity(intent);
        });

        btnMapa.setOnClickListener(view -> abrirMapaBiblioteca());
    }

    private void abrirMapaBiblioteca() {
        // Coordenadas atualizadas UFRA Capitão Poço
        String latitude = "-1.73520";
        String longitude = "-47.05662";
        String label = "Biblioteca UFRA - Capitão Poço";

        Uri gmmIntentUri = Uri.parse("geo:" + latitude + "," + longitude + "?q=" + latitude + "," + longitude + "(" + label + ")");
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");

        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(this, "Google Maps não encontrado", Toast.LENGTH_SHORT).show();
        }
    }

    private void buscarLivrosNoFirebase() {
        db.collection("livros").addSnapshotListener((value, error) -> {
            if (error != null) {
                Toast.makeText(this, "Erro ao carregar dados", Toast.LENGTH_SHORT).show();
                return;
            }

            if (value != null) {
                listaLivros.clear();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    Livro livro = doc.toObject(Livro.class);
                    if (livro != null) {
                        livro.id = doc.getId();
                        listaLivros.add(livro);
                    }
                }

                // Atualiza o contador na tela
                int total = listaLivros.size();
                tvContador.setText("Você tem " + total + " livros na sua estante UFRA");

                adapter.notifyDataSetChanged(); // Avisa o adapter que a lista mudou
            }
        });
    }
}