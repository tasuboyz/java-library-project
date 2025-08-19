package com.learning;

import com.learning.models.*;
import com.learning.services.*;
import com.learning.utils.*;
import java.util.*;

/**
 * Classe principale del progetto di apprendimento Java
 * Progetto orientato a sviluppatori C# per imparare Java
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== Progetto di Apprendimento Java per Sviluppatori C# ===\n");
        
        // Inizializzazione dei servizi
        LibraryService libraryService = new LibraryService();
        UserService userService = new UserService();
        
        Scanner scanner = new Scanner(System.in);
        boolean continua = true;
        
        while (continua) {
            mostraMenu();
            
            try {
                int scelta = scanner.nextInt();
                scanner.nextLine(); // Consuma il newline
                
                switch (scelta) {
                    case 1:
                        testGestioneLibri(libraryService, scanner);
                        break;
                    case 2:
                        testGestioneUtenti(userService, scanner);
                        break;
                    case 3:
                        testCollections();
                        break;
                    case 4:
                        testExceptionHandling();
                        break;
                    case 5:
                        mostraConfronto();
                        break;
                    case 0:
                        continua = false;
                        System.out.println("Arrivederci!");
                        break;
                    default:
                        System.out.println("Scelta non valida!");
                }
            } catch (InputMismatchException e) {
                System.out.println("Inserisci un numero valido!");
                scanner.nextLine(); // Pulisce l'input non valido
            }
            
            if (continua) {
                System.out.println("\nPremi Enter per continuare...");
                scanner.nextLine();
            }
        }
        
        scanner.close();
    }
    
    private static void mostraMenu() {
        System.out.println("\n=== MENU PRINCIPALE ===");
        System.out.println("1. Gestione Biblioteca");
        System.out.println("2. Gestione Utenti");
        System.out.println("3. Test Collections");
        System.out.println("4. Test Exception Handling");
        System.out.println("5. Confronto Java vs C#");
        System.out.println("0. Esci");
        System.out.print("Scegli un'opzione: ");
    }
    
    private static void testGestioneLibri(LibraryService libraryService, Scanner scanner) {
        System.out.println("\n=== GESTIONE BIBLIOTECA ===");
        
        // Aggiungi alcuni libri di esempio
        libraryService.aggiungiLibro(new Book("1984", "George Orwell", "978-0-452-28423-4", 1949));
        libraryService.aggiungiLibro(new Book("Il Signore degli Anelli", "J.R.R. Tolkien", "978-0-544-00341-5", 1954));
        libraryService.aggiungiLibro(new Book("Clean Code", "Robert Martin", "978-0-132-35008-9", 2008));
        
        System.out.println("Libri disponibili:");
        libraryService.mostraTuttiILibri();
        
        System.out.print("\nCerca un libro (inserisci titolo o autore): ");
        String ricerca = scanner.nextLine();
        
        List<Book> risultati = libraryService.cercaLibri(ricerca);
        if (risultati.isEmpty()) {
            System.out.println("Nessun libro trovato.");
        } else {
            System.out.println("\nRisultati ricerca:");
            risultati.forEach(System.out::println);
        }
    }
    
    private static void testGestioneUtenti(UserService userService, Scanner scanner) {
        System.out.println("\n=== GESTIONE UTENTI ===");
        
        try {
            System.out.print("Inserisci nome utente: ");
            String nome = scanner.nextLine();
            
            System.out.print("Inserisci email: ");
            String email = scanner.nextLine();
            
            System.out.print("Inserisci età: ");
            int eta = scanner.nextInt();
            scanner.nextLine();
            
            User utente = new User(nome, email, eta);
            userService.aggiungiUtente(utente);
            
            System.out.println("Utente aggiunto con successo!");
            System.out.println("Utenti registrati:");
            userService.mostraTuttiGliUtenti();
            
        } catch (IllegalArgumentException e) {
            System.out.println("Errore: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Errore imprevisto: " + e.getMessage());
        }
    }
    
    private static void testCollections() {
        System.out.println("\n=== TEST COLLECTIONS ===");
        CollectionUtils.dimostrazioneCollections();
    }
    
    private static void testExceptionHandling() {
        System.out.println("\n=== TEST EXCEPTION HANDLING ===");
        ExceptionUtils.dimostrazioneEccezioni();
    }
    
    private static void mostraConfronto() {
        System.out.println("\n=== CONFRONTO JAVA vs C# ===");
        ComparisonUtils.mostraConfronti();
    }
}
