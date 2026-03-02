package br.edu.ufra.leituraufra;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LivroAdapter extends RecyclerView.Adapter<LivroAdapter.LivroViewHolder> {
    private List<Livro> listaLivros;

    public LivroAdapter(List<Livro> listaLivros) {
        this.listaLivros = listaLivros;
    }

    @NonNull
    @Override
    public LivroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_livro, parent, false);
        return new LivroViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LivroViewHolder holder, int position) {
        Livro livro = listaLivros.get(position);

        holder.tvTitulo.setText(livro.titulo != null ? livro.titulo : "Sem Título");
        holder.tvAutor.setText(livro.autor != null ? livro.autor : "Autor Desconhecido");

        // Configura o clique longo para deletar
        holder.itemView.setOnLongClickListener(v -> {
            // Cria um alerta de confirmação
            new android.app.AlertDialog.Builder(v.getContext())
                    .setTitle("Excluir Livro")
                    .setMessage("Deseja remover '" + livro.titulo + "' da sua biblioteca?")
                    .setPositiveButton("Sim, excluir", (dialog, which) -> {
                        // Deleta do Firestore usando o ID que salvamos
                        if (livro.id != null) {
                            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                    .collection("livros")
                                    .document(livro.id)
                                    .delete()
                                    .addOnSuccessListener(aVoid -> {
                                        android.widget.Toast.makeText(v.getContext(), "Livro removido!", android.widget.Toast.LENGTH_SHORT).show();
                                    })
                                    .addOnFailureListener(e -> {
                                        android.widget.Toast.makeText(v.getContext(), "Erro ao excluir: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                                    });
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();

            return true; // Indica que o clique longo foi consumido
        });

        // Verifica se a data é nula para não quebrar
        String data = (livro.dataDevolucao != null) ? livro.dataDevolucao : "--/--/--";
        holder.tvData.setText("Devolver em: " + data);

        // Verifica se o status é nulo antes de dar o toUpperCase()
        if (livro.status != null) {
            holder.tvStatus.setText(livro.status.toUpperCase());
        } else {
            holder.tvStatus.setText("LENDO"); // Padrão para livros antigos
        }
    }

    @Override
    public int getItemCount() {
        return listaLivros.size();
    }

    class LivroViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvAutor, tvData, tvStatus;
        public LivroViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTituloItem);
            tvAutor = itemView.findViewById(R.id.tvAutorItem);
            tvTitulo = itemView.findViewById(R.id.tvTituloItem);
            tvAutor = itemView.findViewById(R.id.tvAutorItem);
            tvData = itemView.findViewById(R.id.tvDataDevolucao);
            tvStatus = itemView.findViewById(R.id.tvStatusItem);
        }
    }
}