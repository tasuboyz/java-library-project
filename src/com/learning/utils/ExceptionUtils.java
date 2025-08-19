package com.learning.utils;

import java.io.*;
import java.util.Scanner;
import java.util.InputMismatchException;

/**
 * Classe di utilità per dimostrare la gestione delle eccezioni in Java
 * Confronto con C#:
 * - try-catch-finally vs try-catch-finally
 * - throw vs throw
 * - Checked vs Unchecked exceptions (Java specifico)
 * - try-with-resources vs using statement
 */
public class ExceptionUtils {
    
    public static void dimostrazioneEccezioni() {
        System.out.println("=== GESTIONE ECCEZIONI IN JAVA ===\n");
        
        dimostraEccezioniBase();
        dimostraEccezioniChecked();
        dimostraEccezioniCustom();
        dimostraTryWithResources();
        confrontoConCSharp();
    }
    
    private static void dimostraEccezioniBase() {
        System.out.println("--- Eccezioni Base (Runtime Exceptions) ---");
        
        // NullPointerException (simile a NullReferenceException in C#)
        try {
            String str = null;
            int lunghezza = str.length(); // Genera NullPointerException
        } catch (NullPointerException e) {
            System.out.println("NullPointerException catturata: " + e.getMessage());
        }
        
        // ArrayIndexOutOfBoundsException (simile a IndexOutOfRangeException in C#)
        try {
            int[] array = {1, 2, 3};
            int valore = array[5]; // Genera ArrayIndexOutOfBoundsException
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("ArrayIndexOutOfBoundsException catturata: " + e.getMessage());
        }
        
        // NumberFormatException (simile a FormatException in C#)
        try {
            int numero = Integer.parseInt("abc"); // Genera NumberFormatException
        } catch (NumberFormatException e) {
            System.out.println("NumberFormatException catturata: " + e.getMessage());
        }
        
        // Dimostrazione try-catch-finally
        try {
            int risultato = 10 / 0; // Genera ArithmeticException
        } catch (ArithmeticException e) {
            System.out.println("ArithmeticException catturata: " + e.getMessage());
        } finally {
            System.out.println("Blocco finally sempre eseguito");
        }
        
        System.out.println();
    }
    
    private static void dimostraEccezioniChecked() {
        System.out.println("--- Eccezioni Checked (specifiche di Java) ---");
        
        // IOException - deve essere gestita obbligatoriamente
        try {
            leggiFile("file_inesistente.txt");
        } catch (IOException e) {
            System.out.println("IOException catturata: " + e.getMessage());
        }
        
        // Dimostrazione di propagazione dell'eccezione
        try {
            metodoCheLanciaEccezione();
        } catch (CustomBusinessException e) {
            System.out.println("CustomBusinessException catturata: " + e.getMessage());
            System.out.println("Codice errore: " + e.getCodiceErrore());
        }
        
        System.out.println();
    }
    
    // Metodo che dichiara di poter lanciare un'eccezione checked
    private static void leggiFile(String nomeFile) throws IOException {
        FileReader file = new FileReader(nomeFile); // Può lanciare FileNotFoundException
        // Altre operazioni...
    }
    
    private static void dimostraEccezioniCustom() {
        System.out.println("--- Eccezioni Personalizzate ---");
        
        try {
            validaEta(-5);
        } catch (EtaNonValidaException e) {
            System.out.println("EtaNonValidaException catturata: " + e.getMessage());
        }
        
        try {
            validaEmail("email-non-valida");
        } catch (EmailNonValidaException e) {
            System.out.println("EmailNonValidaException catturata: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    private static void dimostraTryWithResources() {
        System.out.println("--- Try-with-resources (simile a using in C#) ---");
        
        // Try-with-resources gestisce automaticamente la chiusura delle risorse
        String nomeFile = "temp_example.txt";
        
        // Scrittura file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(nomeFile))) {
            writer.write("Questo è un esempio di try-with-resources");
            writer.newLine();
            writer.write("Le risorse vengono chiuse automaticamente");
            System.out.println("File scritto con successo");
        } catch (IOException e) {
            System.out.println("Errore nella scrittura: " + e.getMessage());
        }
        
        // Lettura file
        try (BufferedReader reader = new BufferedReader(new FileReader(nomeFile))) {
            String linea;
            System.out.println("Contenuto del file:");
            while ((linea = reader.readLine()) != null) {
                System.out.println("  " + linea);
            }
        } catch (IOException e) {
            System.out.println("Errore nella lettura: " + e.getMessage());
        }
        
        // Pulizia
        try {
            new File(nomeFile).delete();
            System.out.println("File temporaneo eliminato");
        } catch (Exception e) {
            System.out.println("Errore nell'eliminazione del file: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    private static void confrontoConCSharp() {
        System.out.println("--- CONFRONTO JAVA vs C# ---");
        
        System.out.println("Gestione Eccezioni:");
        System.out.println("  Java: try-catch-finally  <->  C#: try-catch-finally");
        System.out.println("  Java: throw new Exception()  <->  C#: throw new Exception()");
        
        System.out.println("\nDifferenze principali:");
        System.out.println("- Java ha Checked Exceptions (devono essere dichiarate)");
        System.out.println("- C# ha solo Unchecked Exceptions");
        System.out.println("- Java: throws IOException");
        System.out.println("- C#: non serve dichiarare le eccezioni");
        System.out.println();
        System.out.println("- Java: try-with-resources");
        System.out.println("- C#: using statement");
        System.out.println();
        System.out.println("Esempi di mapping:");
        System.out.println("  NullPointerException -> NullReferenceException");
        System.out.println("  ArrayIndexOutOfBoundsException -> IndexOutOfRangeException");
        System.out.println("  NumberFormatException -> FormatException");
        System.out.println("  IllegalArgumentException -> ArgumentException");
        System.out.println();
    }
    
    // Metodi di supporto
    private static void metodoCheLanciaEccezione() throws CustomBusinessException {
        throw new CustomBusinessException("Errore di business logic", "ERR_001");
    }
    
    private static void validaEta(int eta) throws EtaNonValidaException {
        if (eta < 0 || eta > 150) {
            throw new EtaNonValidaException("L'età deve essere tra 0 e 150: " + eta);
        }
    }
    
    private static void validaEmail(String email) throws EmailNonValidaException {
        if (email == null || !email.contains("@")) {
            throw new EmailNonValidaException("Email non valida: " + email);
        }
    }
    
    // Metodo per dimostrare gestione multipla delle eccezioni
    public static void gestioneMultiplaEccezioni() {
        Scanner scanner = new Scanner(System.in);
        
        try {
            System.out.print("Inserisci un numero: ");
            int numero = scanner.nextInt();
            
            System.out.print("Inserisci il divisore: ");
            int divisore = scanner.nextInt();
            
            int risultato = numero / divisore;
            System.out.println("Risultato: " + risultato);
            
        } catch (InputMismatchException e) {
            System.out.println("Errore: Inserisci un numero valido");
        } catch (ArithmeticException e) {
            System.out.println("Errore: Divisione per zero non consentita");
        } catch (Exception e) {
            System.out.println("Errore generico: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
    
    // Esempio di chaining delle eccezioni
    public static void esempioChaining() {
        try {
            metodoCheCausaErrore();
        } catch (Exception e) {
            throw new RuntimeException("Errore durante l'elaborazione", e);
        }
    }
    
    private static void metodoCheCausaErrore() throws IOException {
        throw new IOException("Errore di I/O simulato");
    }
}

// Eccezioni personalizzate
class CustomBusinessException extends Exception {
    private String codiceErrore;
    
    public CustomBusinessException(String messaggio, String codiceErrore) {
        super(messaggio);
        this.codiceErrore = codiceErrore;
    }
    
    public String getCodiceErrore() {
        return codiceErrore;
    }
}

class EtaNonValidaException extends Exception {
    public EtaNonValidaException(String messaggio) {
        super(messaggio);
    }
}

class EmailNonValidaException extends Exception {
    public EmailNonValidaException(String messaggio) {
        super(messaggio);
    }
}
