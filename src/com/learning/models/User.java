package com.learning.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Classe User - Dimostra validazione e gestione collezioni
 * Confronto con C#:
 * - Java usa ArrayList invece di List<T>
 * - Pattern matching diverso da C# (usa Pattern.matches())
 * - Gestione eccezioni simile ma sintassi leggermente diversa
 */
public class User {
    private String nome;
    private String email;
    private int eta;
    private LocalDateTime dataRegistrazione;
    private List<Book> libriInPrestito;
    private boolean attivo;
    
    // Pattern per validazione email (simile a Regex in C#)
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    
    // Costruttori
    public User() {
        this.libriInPrestito = new ArrayList<>();
        this.dataRegistrazione = LocalDateTime.now();
        this.attivo = true;
    }
    
    public User(String nome, String email, int eta) {
        this();
        setNome(nome);
        setEmail(email);
        setEta(eta);
    }
    
    // Getter e Setter con validazione
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome non può essere vuoto");
        }
        if (nome.length() < 2) {
            throw new IllegalArgumentException("Il nome deve avere almeno 2 caratteri");
        }
        this.nome = nome.trim();
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("L'email non può essere vuota");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Formato email non valido");
        }
        this.email = email.toLowerCase().trim();
    }
    
    public int getEta() {
        return eta;
    }
    
    public void setEta(int eta) {
        if (eta < 0 || eta > 150) {
            throw new IllegalArgumentException("L'età deve essere tra 0 e 150 anni");
        }
        this.eta = eta;
    }
    
    public LocalDateTime getDataRegistrazione() {
        return dataRegistrazione;
    }
    
    public List<Book> getLibriInPrestito() {
        // Restituisce una copia per sicurezza (simile a defensive copying in C#)
        return new ArrayList<>(libriInPrestito);
    }
    
    public boolean isAttivo() {
        return attivo;
    }
    
    public void setAttivo(boolean attivo) {
        this.attivo = attivo;
    }
    
    // Metodi di business logic
    public void prendiInPrestito(Book libro) {
        if (!attivo) {
            throw new IllegalStateException("Utente non attivo");
        }
        if (libriInPrestito.size() >= 5) {
            throw new IllegalStateException("Limite massimo di libri in prestito raggiunto");
        }
        if (libriInPrestito.contains(libro)) {
            throw new IllegalArgumentException("Libro già in prestito per questo utente");
        }
        
        libro.prestito();
        libriInPrestito.add(libro);
    }
    
    public void restituisciLibro(Book libro) {
        if (!libriInPrestito.contains(libro)) {
            throw new IllegalArgumentException("Libro non in prestito per questo utente");
        }
        
        libro.restituzione();
        libriInPrestito.remove(libro);
    }
    
    public int getNumeroLibriInPrestito() {
        return libriInPrestito.size();
    }
    
    public boolean haLibriInPrestito() {
        return !libriInPrestito.isEmpty();
    }
    
    // Metodi di validazione
    public boolean isAdulto() {
        return eta >= 18;
    }
    
    public boolean isMinorenne() {
        return eta < 18;
    }
    
    // Metodi Object override
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        User user = (User) obj;
        return Objects.equals(email, user.email);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
    
    @Override
    public String toString() {
        return String.format("User{nome='%s', email='%s', età=%d, libri in prestito=%d, attivo=%s}", 
                           nome, email, eta, libriInPrestito.size(), attivo ? "Sì" : "No");
    }
    
    // Metodo per creare un utente di test
    public static User creaUtenteTest() {
        return new User("Mario Rossi", "mario.rossi@email.com", 25);
    }
}
