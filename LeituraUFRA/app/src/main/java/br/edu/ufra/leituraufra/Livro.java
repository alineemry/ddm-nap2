package br.edu.ufra.leituraufra;

public class Livro {
    public String id;
    public String titulo;
    public String autor;
    public String dataDevolucao;
    public String status; // "Lendo", "Concluído", "Atrasado"

    public Livro() {} // Obrigatório para o Firebase

    public Livro(String id, String titulo, String autor, String dataDevolucao, String status) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.dataDevolucao = dataDevolucao;
        this.status = status;
    }
}