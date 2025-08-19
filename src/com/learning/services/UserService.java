package com.learning.services;

import com.learning.models.User;
import com.learning.models.Book;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servizio per la gestione degli utenti
 * Dimostra:
 * - Gestione della persistenza
 * - Operazioni CRUD
 * - Validazione dei dati
 * - Gestione delle relazioni (User-Book)
 */
public class UserService {
    private Set<User> utenti;
    private Map<String, User> utentiPerEmail;
    private final String FILE_UTENTI = "utenti.txt";
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public UserService() {
        this.utenti = new HashSet<>();
        this.utentiPerEmail = new HashMap<>();
        caricaUtentiDaFile();
    }
    
    // Metodi CRUD
    public void aggiungiUtente(User utente) {
        if (utente == null) {
            throw new IllegalArgumentException("L'utente non può essere null");
        }
        
        if (utentiPerEmail.containsKey(utente.getEmail())) {
            throw new IllegalArgumentException("Utente già registrato con email: " + utente.getEmail());
        }
        
        utenti.add(utente);
        utentiPerEmail.put(utente.getEmail(), utente);
        salvaUtentiSuFile();
        
        System.out.println("Utente registrato: " + utente.getNome());
    }
    
    public void rimuoviUtente(String email) {
        User utente = utentiPerEmail.get(email);
        if (utente == null) {
            throw new IllegalArgumentException("Utente non trovato con email: " + email);
        }
        
        if (utente.haLibriInPrestito()) {
            throw new IllegalStateException("Impossibile rimuovere un utente con libri in prestito");
        }
        
        utenti.remove(utente);
        utentiPerEmail.remove(email);
        salvaUtentiSuFile();
        
        System.out.println("Utente rimosso: " + utente.getNome());
    }
    
    public User trovaUtentePerEmail(String email) {
        return utentiPerEmail.get(email);
    }
    
    public void aggiornaUtente(User utente) {
        if (utente == null) {
            throw new IllegalArgumentException("L'utente non può essere null");
        }
        
        if (!utentiPerEmail.containsKey(utente.getEmail())) {
            throw new IllegalArgumentException("Utente non trovato");
        }
        
        // Rimuovi il vecchio utente e aggiungi quello aggiornato
        User vecchioUtente = utentiPerEmail.get(utente.getEmail());
        utenti.remove(vecchioUtente);
        utenti.add(utente);
        utentiPerEmail.put(utente.getEmail(), utente);
        
        salvaUtentiSuFile();
        System.out.println("Utente aggiornato: " + utente.getNome());
    }
    
    // Metodi di ricerca
    public List<User> cercaUtenti(String termine) {
        if (termine == null || termine.trim().isEmpty()) {
            return new ArrayList<>(utenti);
        }
        
        String termineMinuscolo = termine.toLowerCase();
        
        return utenti.stream()
                .filter(utente -> 
                    utente.getNome().toLowerCase().contains(termineMinuscolo) ||
                    utente.getEmail().toLowerCase().contains(termineMinuscolo))
                .collect(Collectors.toList());
    }
    
    public List<User> trovaUtentiAttivi() {
        return utenti.stream()
                .filter(User::isAttivo)
                .collect(Collectors.toList());
    }
    
    public List<User> trovaUtentiConLibriInPrestito() {
        return utenti.stream()
                .filter(User::haLibriInPrestito)
                .collect(Collectors.toList());
    }
    
    public List<User> trovaUtentiPerEta(int etaMinima, int etaMassima) {
        return utenti.stream()
                .filter(utente -> utente.getEta() >= etaMinima && utente.getEta() <= etaMassima)
                .collect(Collectors.toList());
    }
    
    public List<User> trovaUtentiAdulti() {
        return utenti.stream()
                .filter(User::isAdulto)
                .collect(Collectors.toList());
    }
    
    public List<User> trovaUtentiMinorenni() {
        return utenti.stream()
                .filter(User::isMinorenne)
                .collect(Collectors.toList());
    }
    
    // Gestione prestiti
    public void gestisciPrestito(String emailUtente, Book libro) {
        User utente = trovaUtentePerEmail(emailUtente);
        if (utente == null) {
            throw new IllegalArgumentException("Utente non trovato");
        }
        
        try {
            utente.prendiInPrestito(libro);
            salvaUtentiSuFile();
            System.out.println("Prestito registrato per " + utente.getNome());
        } catch (Exception e) {
            throw new RuntimeException("Errore durante il prestito: " + e.getMessage(), e);
        }
    }
    
    public void gestisciRestituzione(String emailUtente, Book libro) {
        User utente = trovaUtentePerEmail(emailUtente);
        if (utente == null) {
            throw new IllegalArgumentException("Utente non trovato");
        }
        
        try {
            utente.restituisciLibro(libro);
            salvaUtentiSuFile();
            System.out.println("Restituzione registrata per " + utente.getNome());
        } catch (Exception e) {
            throw new RuntimeException("Errore durante la restituzione: " + e.getMessage(), e);
        }
    }
    
    // Metodi statistici
    public long contaUtentiTotali() {
        return utenti.size();
    }
    
    public long contaUtentiAttivi() {
        return utenti.stream()
                .filter(User::isAttivo)
                .count();
    }
    
    public OptionalDouble calcolaEtaMedia() {
        return utenti.stream()
                .mapToInt(User::getEta)
                .average();
    }
    
    public Optional<User> trovaUtentePiuGiovane() {
        return utenti.stream()
                .min(Comparator.comparingInt(User::getEta));
    }
    
    public Optional<User> trovaUtentePiuAnziano() {
        return utenti.stream()
                .max(Comparator.comparingInt(User::getEta));
    }
    
    public int calcolaTotaleLibriInPrestito() {
        return utenti.stream()
                .mapToInt(User::getNumeroLibriInPrestito)
                .sum();
    }
    
    // Metodi di visualizzazione
    public void mostraTuttiGliUtenti() {
        if (utenti.isEmpty()) {
            System.out.println("Nessun utente registrato.");
            return;
        }
        
        System.out.println("=== UTENTI REGISTRATI ===");
        utenti.stream()
                .sorted(Comparator.comparing(User::getNome))
                .forEach(utente -> System.out.println("- " + utente));
        
        System.out.println("\n=== STATISTICHE ===");
        System.out.println("Totale utenti: " + contaUtentiTotali());
        System.out.println("Utenti attivi: " + contaUtentiAttivi());
        System.out.println("Totale libri in prestito: " + calcolaTotaleLibriInPrestito());
        
        OptionalDouble etaMedia = calcolaEtaMedia();
        if (etaMedia.isPresent()) {
            System.out.printf("Età media: %.1f anni\n", etaMedia.getAsDouble());
        }
    }
    
    public void mostraUtentiConPrestiti() {
        List<User> utentiConPrestiti = trovaUtentiConLibriInPrestito();
        
        if (utentiConPrestiti.isEmpty()) {
            System.out.println("Nessun utente ha libri in prestito.");
            return;
        }
        
        System.out.println("=== UTENTI CON LIBRI IN PRESTITO ===");
        utentiConPrestiti.forEach(utente -> {
            System.out.println(utente.getNome() + " (" + utente.getEmail() + "):");
            utente.getLibriInPrestito().forEach(libro -> 
                System.out.println("  - " + libro.getTitolo()));
            System.out.println();
        });
    }
    
    // Gestione file I/O
    private void caricaUtentiDaFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_UTENTI))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] parti = linea.split("\\|");
                if (parti.length >= 3) {
                    try {
                        User utente = new User(
                            parti[0].trim(),
                            parti[1].trim(),
                            Integer.parseInt(parti[2].trim())
                        );
                        
                        if (parti.length > 3) {
                            utente.setAttivo(Boolean.parseBoolean(parti[3].trim()));
                        }
                        
                        utenti.add(utente);
                        utentiPerEmail.put(utente.getEmail(), utente);
                    } catch (NumberFormatException e) {
                        System.err.println("Errore nel parsing della linea utente: " + linea);
                    } catch (IllegalArgumentException e) {
                        System.err.println("Errore di validazione nella linea utente: " + linea);
                    }
                }
            }
            System.out.println("Caricati " + utenti.size() + " utenti dal file.");
        } catch (FileNotFoundException e) {
            System.out.println("File utenti non trovato. Sarà creato al primo salvataggio.");
        } catch (IOException e) {
            System.err.println("Errore durante la lettura del file utenti: " + e.getMessage());
        }
    }
    
    private void salvaUtentiSuFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_UTENTI))) {
            for (User utente : utenti) {
                writer.write(String.format("%s|%s|%d|%s\n",
                    utente.getNome(),
                    utente.getEmail(),
                    utente.getEta(),
                    utente.isAttivo()
                ));
            }
        } catch (IOException e) {
            System.err.println("Errore durante il salvataggio utenti: " + e.getMessage());
        }
    }
    
    // Metodi di utilità
    public void disattivaUtente(String email) {
        User utente = trovaUtentePerEmail(email);
        if (utente == null) {
            throw new IllegalArgumentException("Utente non trovato");
        }
        
        utente.setAttivo(false);
        salvaUtentiSuFile();
        System.out.println("Utente disattivato: " + utente.getNome());
    }
    
    public void attivaUtente(String email) {
        User utente = trovaUtentePerEmail(email);
        if (utente == null) {
            throw new IllegalArgumentException("Utente non trovato");
        }
        
        utente.setAttivo(true);
        salvaUtentiSuFile();
        System.out.println("Utente attivato: " + utente.getNome());
    }
}
