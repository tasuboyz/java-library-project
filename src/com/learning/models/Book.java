package com.learning.models;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Classe Book - Dimostra l'encapsulation in Java
 * Confronto con C#:
 * - Java usa 'public class' invece di 'public class'
 * - Non ha properties automatiche come C# (get; set;)
 * - Usa convenzione getX()/setX() per getter/setter
 */
public class Book {
    // Campi privati (come in C#)
    private String titolo;
    private String autore;
    private String isbn;
    private int annoPublicazione;
    private boolean disponibile;
    private LocalDate dataAcquisto;
    
    // Costruttori (simili a C#, ma senza ': base()' syntax)
    public Book() {
        this.disponibile = true;
        this.dataAcquisto = LocalDate.now();
    }
    
    public Book(String titolo, String autore, String isbn, int annoPublicazione) {
        this(); // Chiama il costruttore di default
        this.titolo = titolo;
        this.autore = autore;
        this.isbn = isbn;
        this.annoPublicazione = annoPublicazione;
    }
    
    // Getter e Setter (equivalenti alle Properties di C#)
    public String getTitolo() {
        return titolo;
    }
    
    public void setTitolo(String titolo) {
        if (titolo == null || titolo.trim().isEmpty()) {
            throw new IllegalArgumentException("Il titolo non può essere vuoto");
        }
        this.titolo = titolo;
    }
    
    public String getAutore() {
        return autore;
    }
    
    public void setAutore(String autore) {
        if (autore == null || autore.trim().isEmpty()) {
            throw new IllegalArgumentException("L'autore non può essere vuoto");
        }
        this.autore = autore;
    }
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public int getAnnoPublicazione() {
        return annoPublicazione;
    }
    
    public void setAnnoPublicazione(int annoPublicazione) {
        if (annoPublicazione < 0) {
            throw new IllegalArgumentException("L'anno di pubblicazione non può essere negativo");
        }
        this.annoPublicazione = annoPublicazione;
    }
    
    public boolean isDisponibile() {
        return disponibile;
    }
    
    public void setDisponibile(boolean disponibile) {
        this.disponibile = disponibile;
    }
    
    public LocalDate getDataAcquisto() {
        return dataAcquisto;
    }
    
    public void setDataAcquisto(LocalDate dataAcquisto) {
        this.dataAcquisto = dataAcquisto;
    }
    
    // Metodi di utilità
    public void prestito() {
        if (!disponibile) {
            throw new IllegalStateException("Il libro è già in prestito");
        }
        this.disponibile = false;
    }
    
    public void restituzione() {
        if (disponibile) {
            throw new IllegalStateException("Il libro non è in prestito");
        }
        this.disponibile = true;
    }
    
    public int calcolaEta() {
        return LocalDate.now().getYear() - this.annoPublicazione;
    }
    
    // Override dei metodi Object (equivalenti ai metodi base di C#)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Book book = (Book) obj;
        return Objects.equals(isbn, book.isbn);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }
    
    @Override
    public String toString() {
        return String.format("Book{titolo='%s', autore='%s', anno=%d, disponibile=%s}", 
                           titolo, autore, annoPublicazione, disponibile ? "Sì" : "No");
    }
    
    // Metodo statico (simile a static method in C#)
    public static Book creaLibroEsempio() {
        return new Book("Libro di Esempio", "Autore Esempio", "000-0-000-00000-0", 2023);
    }
}
