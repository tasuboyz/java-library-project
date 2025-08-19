package com.learning.services;

import com.learning.models.Book;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servizio per la gestione della biblioteca
 * Dimostra:
 * - Gestione collezioni (List, Map, Set)
 * - File I/O 
 * - Stream API (simile a LINQ in C#)
 * - Exception handling
 */
public class LibraryService {
    private List<Book> libri;
    private Map<String, Book> libriPerIsbn;
    private final String FILE_BIBLIOTECA = "biblioteca.txt";
    
    public LibraryService() {
        this.libri = new ArrayList<>();
        this.libriPerIsbn = new HashMap<>();
        caricaLibriDaFile();
    }
    
    // Metodi CRUD
    public void aggiungiLibro(Book libro) {
        if (libro == null) {
            throw new IllegalArgumentException("Il libro non può essere null");
        }
        
        if (libriPerIsbn.containsKey(libro.getIsbn())) {
            throw new IllegalArgumentException("Libro con ISBN già esistente: " + libro.getIsbn());
        }
        
        libri.add(libro);
        libriPerIsbn.put(libro.getIsbn(), libro);
        salvaLibriSuFile();
        
        System.out.println("Libro aggiunto: " + libro.getTitolo());
    }
    
    public void rimuoviLibro(String isbn) {
        Book libro = libriPerIsbn.get(isbn);
        if (libro == null) {
            throw new IllegalArgumentException("Libro non trovato con ISBN: " + isbn);
        }
        
        if (!libro.isDisponibile()) {
            throw new IllegalStateException("Impossibile rimuovere un libro in prestito");
        }
        
        libri.remove(libro);
        libriPerIsbn.remove(isbn);
        salvaLibriSuFile();
        
        System.out.println("Libro rimosso: " + libro.getTitolo());
    }
    
    public Book trovaLibroPerIsbn(String isbn) {
        return libriPerIsbn.get(isbn);
    }
    
    // Metodi di ricerca usando Stream API (simile a LINQ)
    public List<Book> cercaLibri(String termine) {
        if (termine == null || termine.trim().isEmpty()) {
            return new ArrayList<>(libri);
        }
        
        String termineMinuscolo = termine.toLowerCase();
        
        return libri.stream()
                .filter(libro -> 
                    libro.getTitolo().toLowerCase().contains(termineMinuscolo) ||
                    libro.getAutore().toLowerCase().contains(termineMinuscolo))
                .collect(Collectors.toList());
    }
    
    public List<Book> trovaLibriPerAutore(String autore) {
        return libri.stream()
                .filter(libro -> libro.getAutore().equalsIgnoreCase(autore))
                .collect(Collectors.toList());
    }
    
    public List<Book> trovaLibriDisponibili() {
        return libri.stream()
                .filter(Book::isDisponibile)
                .collect(Collectors.toList());
    }
    
    public List<Book> trovaLibriPerAnno(int anno) {
        return libri.stream()
                .filter(libro -> libro.getAnnoPublicazione() == anno)
                .collect(Collectors.toList());
    }
    
    // Metodi statistici
    public long contaLibriTotali() {
        return libri.size();
    }
    
    public long contaLibriDisponibili() {
        return libri.stream()
                .filter(Book::isDisponibile)
                .count();
    }
    
    public OptionalDouble calcolaEtaMediaLibri() {
        return libri.stream()
                .mapToInt(Book::calcolaEta)
                .average();
    }
    
    public Optional<Book> trovaLibroPiuVecchio() {
        return libri.stream()
                .min(Comparator.comparingInt(Book::getAnnoPublicazione));
    }
    
    public Optional<Book> trovaLibroPiuRecente() {
        return libri.stream()
                .max(Comparator.comparingInt(Book::getAnnoPublicazione));
    }
    
    // Metodi di visualizzazione
    public void mostraTuttiILibri() {
        if (libri.isEmpty()) {
            System.out.println("Nessun libro presente nella biblioteca.");
            return;
        }
        
        System.out.println("=== CATALOGO BIBLIOTECA ===");
        libri.forEach(libro -> System.out.println("- " + libro));
        
        System.out.println("\n=== STATISTICHE ===");
        System.out.println("Totale libri: " + contaLibriTotali());
        System.out.println("Libri disponibili: " + contaLibriDisponibili());
        
        OptionalDouble etaMedia = calcolaEtaMediaLibri();
        if (etaMedia.isPresent()) {
            System.out.printf("Età media dei libri: %.1f anni\n", etaMedia.getAsDouble());
        }
    }
    
    public void mostraLibriPerAutore() {
        Map<String, List<Book>> libriPerAutore = libri.stream()
                .collect(Collectors.groupingBy(Book::getAutore));
        
        System.out.println("=== LIBRI RAGGRUPPATI PER AUTORE ===");
        libriPerAutore.forEach((autore, libriAutore) -> {
            System.out.println("\n" + autore + ":");
            libriAutore.forEach(libro -> System.out.println("  - " + libro.getTitolo()));
        });
    }
    
    // Gestione file I/O
    private void caricaLibriDaFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_BIBLIOTECA))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] parti = linea.split("\\|");
                if (parti.length >= 4) {
                    try {
                        Book libro = new Book(
                            parti[0].trim(),
                            parti[1].trim(),
                            parti[2].trim(),
                            Integer.parseInt(parti[3].trim())
                        );
                        
                        if (parti.length > 4) {
                            libro.setDisponibile(Boolean.parseBoolean(parti[4].trim()));
                        }
                        
                        libri.add(libro);
                        libriPerIsbn.put(libro.getIsbn(), libro);
                    } catch (NumberFormatException e) {
                        System.err.println("Errore nel parsing della linea: " + linea);
                    }
                }
            }
            System.out.println("Caricati " + libri.size() + " libri dal file.");
        } catch (FileNotFoundException e) {
            System.out.println("File biblioteca non trovato. Sarà creato al primo salvataggio.");
        } catch (IOException e) {
            System.err.println("Errore durante la lettura del file: " + e.getMessage());
        }
    }
    
    private void salvaLibriSuFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_BIBLIOTECA))) {
            for (Book libro : libri) {
                writer.write(String.format("%s|%s|%s|%d|%s\n",
                    libro.getTitolo(),
                    libro.getAutore(),
                    libro.getIsbn(),
                    libro.getAnnoPublicazione(),
                    libro.isDisponibile()
                ));
            }
        } catch (IOException e) {
            System.err.println("Errore durante il salvataggio: " + e.getMessage());
        }
    }
    
    // Metodo per reset/inizializzazione
    public void inizializzaConLibriDiEsempio() {
        if (libri.isEmpty()) {
            aggiungiLibro(new Book("Design Patterns", "Gang of Four", "978-0-201-63361-0", 1994));
            aggiungiLibro(new Book("Effective Java", "Joshua Bloch", "978-0-134-68599-1", 2017));
            aggiungiLibro(new Book("Java: The Complete Reference", "Herbert Schildt", "978-1-260-44034-2", 2020));
            System.out.println("Biblioteca inizializzata con libri di esempio.");
        }
    }
}
