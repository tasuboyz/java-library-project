package com.learning.utils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.function.Function;

/**
 * Classe di utilità per dimostrare le Collections di Java
 * Confronto con C#:
 * - ArrayList vs List<T>
 * - HashMap vs Dictionary<K,V>
 * - HashSet vs HashSet<T>
 * - Stream API vs LINQ
 */
public class CollectionUtils {
    
    public static void dimostrazioneCollections() {
        System.out.println("=== DIMOSTRAZIONE COLLECTIONS JAVA ===\n");
        
        dimostraArrayList();
        dimostraHashMap();
        dimostraHashSet();
        dimostraStreamAPI();
        confrontoConCSharp();
    }
    
    private static void dimostraArrayList() {
        System.out.println("--- ArrayList (simile a List<T> in C#) ---");
        
        // Creazione e inizializzazione
        List<String> nomi = new ArrayList<>();
        nomi.add("Mario");
        nomi.add("Luigi");
        nomi.add("Peach");
        nomi.add("Bowser");
        
        // Inizializzazione diretta (Java 9+)
        List<String> citta = List.of("Roma", "Milano", "Napoli", "Torino");
        
        System.out.println("Nomi: " + nomi);
        System.out.println("Città: " + citta);
        
        // Operazioni comuni
        System.out.println("Primo nome: " + nomi.get(0));
        System.out.println("Dimensione: " + nomi.size());
        System.out.println("Contiene Mario? " + nomi.contains("Mario"));
        
        // Iterazione (diversi modi)
        System.out.print("Iterazione for-each: ");
        for (String nome : nomi) {
            System.out.print(nome + " ");
        }
        System.out.println();
        
        System.out.print("Iterazione con Stream: ");
        nomi.stream().forEach(nome -> System.out.print(nome + " "));
        System.out.println("\n");
    }
    
    private static void dimostraHashMap() {
        System.out.println("--- HashMap (simile a Dictionary<K,V> in C#) ---");
        
        // Creazione e inizializzazione
        Map<String, Integer> eta = new HashMap<>();
        eta.put("Mario", 35);
        eta.put("Luigi", 32);
        eta.put("Peach", 28);
        eta.put("Bowser", 45);
        
        System.out.println("Mappa età: " + eta);
        
        // Operazioni comuni
        System.out.println("Età di Mario: " + eta.get("Mario"));
        System.out.println("Contiene chiave Luigi? " + eta.containsKey("Luigi"));
        System.out.println("Contiene valore 28? " + eta.containsValue(28));
        
        // Iterazione
        System.out.println("Iterazione chiavi-valori:");
        eta.forEach((nome, anni) -> 
            System.out.println("  " + nome + " ha " + anni + " anni"));
        
        // Operazioni avanzate
        eta.putIfAbsent("Yoshi", 30); // Solo se non esiste
        eta.computeIfPresent("Mario", (k, v) -> v + 1); // Incrementa se esiste
        
        System.out.println("Dopo operazioni: " + eta);
        System.out.println();
    }
    
    private static void dimostraHashSet() {
        System.out.println("--- HashSet (simile a HashSet<T> in C#) ---");
        
        // Creazione e inizializzazione
        Set<String> linguaggi = new HashSet<>();
        linguaggi.add("Java");
        linguaggi.add("C#");
        linguaggi.add("Python");
        linguaggi.add("JavaScript");
        linguaggi.add("Java"); // Duplicato, non sarà aggiunto
        
        System.out.println("Linguaggi: " + linguaggi);
        System.out.println("Dimensione: " + linguaggi.size());
        
        // Operazioni di insieme
        Set<String> linguaggiOOP = Set.of("Java", "C#", "C++", "Python");
        Set<String> linguaggiWeb = Set.of("JavaScript", "TypeScript", "PHP", "Python");
        
        // Intersezione (simile a Intersect in C#)
        Set<String> intersezione = linguaggiOOP.stream()
                .filter(linguaggiWeb::contains)
                .collect(Collectors.toSet());
        
        // Unione (simile a Union in C#)
        Set<String> unione = new HashSet<>(linguaggiOOP);
        unione.addAll(linguaggiWeb);
        
        System.out.println("Linguaggi OOP: " + linguaggiOOP);
        System.out.println("Linguaggi Web: " + linguaggiWeb);
        System.out.println("Intersezione: " + intersezione);
        System.out.println("Unione: " + unione);
        System.out.println();
    }
    
    private static void dimostraStreamAPI() {
        System.out.println("--- Stream API (simile a LINQ in C#) ---");
        
        List<Integer> numeri = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        
        // Filtro e trasformazione (simile a Where e Select in C#)
        List<Integer> pariRaddoppiati = numeri.stream()
                .filter(n -> n % 2 == 0)      // Where(n => n % 2 == 0)
                .map(n -> n * 2)              // Select(n => n * 2)
                .collect(Collectors.toList());
        
        System.out.println("Numeri originali: " + numeri);
        System.out.println("Pari raddoppiati: " + pariRaddoppiati);
        
        // Aggregazioni (simile a LINQ)
        int somma = numeri.stream()
                .mapToInt(Integer::intValue)
                .sum();
        
        OptionalDouble media = numeri.stream()
                .mapToInt(Integer::intValue)
                .average();
        
        Optional<Integer> massimo = numeri.stream()
                .max(Integer::compareTo);
        
        System.out.println("Somma: " + somma);
        System.out.println("Media: " + (media.isPresent() ? media.getAsDouble() : "N/A"));
        System.out.println("Massimo: " + (massimo.isPresent() ? massimo.get() : "N/A"));
        
        // Grouping (simile a GroupBy in C#)
        List<String> parole = Arrays.asList("casa", "cane", "gatto", "automobile", "computer", "java");
        
        Map<Integer, List<String>> parolePerLunghezza = parole.stream()
                .collect(Collectors.groupingBy(String::length));
        
        System.out.println("Parole raggruppate per lunghezza:");
        parolePerLunghezza.forEach((lunghezza, lista) -> 
            System.out.println("  " + lunghezza + " caratteri: " + lista));
        
        // Any/All (simile a LINQ)
        boolean esistePiuDi10 = numeri.stream().anyMatch(n -> n > 10);
        boolean tuttiPositivi = numeri.stream().allMatch(n -> n > 0);
        
        System.out.println("Esiste numero > 10? " + esistePiuDi10);
        System.out.println("Tutti positivi? " + tuttiPositivi);
        System.out.println();
    }
    
    private static void confrontoConCSharp() {
        System.out.println("--- CONFRONTO JAVA vs C# ---");
        
        System.out.println("Collections:");
        System.out.println("  Java ArrayList      <->  C# List<T>");
        System.out.println("  Java HashMap        <->  C# Dictionary<K,V>");
        System.out.println("  Java HashSet        <->  C# HashSet<T>");
        System.out.println("  Java LinkedList     <->  C# LinkedList<T>");
        
        System.out.println("\nStream API vs LINQ:");
        System.out.println("  Java: .stream().filter(x -> x > 5)");
        System.out.println("  C#:   .Where(x => x > 5)");
        System.out.println();
        System.out.println("  Java: .stream().map(x -> x * 2)");
        System.out.println("  C#:   .Select(x => x * 2)");
        System.out.println();
        System.out.println("  Java: .collect(Collectors.toList())");
        System.out.println("  C#:   .ToList()");
        
        System.out.println("\nDifferenze principali:");
        System.out.println("- Java ha bisogno di .stream() per operazioni funzionali");
        System.out.println("- C# LINQ è integrato direttamente nelle collections");
        System.out.println("- Java usa Optional per valori nullable, C# usa ?");
        System.out.println("- Java non ha var implicito come C# (prima di Java 10)");
        System.out.println();
    }
    
    // Metodi di utilità per dimostrare tecniche avanzate
    public static <T> void stampaCollectionConIndice(Collection<T> collection) {
        int indice = 0;
        for (T elemento : collection) {
            System.out.println(indice + ": " + elemento);
            indice++;
        }
    }
    
    public static <K, V> Map<K, V> creaMappaImmutabile(K[] chiavi, V[] valori) {
        if (chiavi.length != valori.length) {
            throw new IllegalArgumentException("Array devono avere stessa lunghezza");
        }
        
        Map<K, V> mappa = new HashMap<>();
        for (int i = 0; i < chiavi.length; i++) {
            mappa.put(chiavi[i], valori[i]);
        }
        
        return Collections.unmodifiableMap(mappa);
    }
    
    public static <T> List<T> rimuoviDuplicati(List<T> lista) {
        return lista.stream()
                .distinct()
                .collect(Collectors.toList());
    }
    
    public static <T> Map<T, Long> contaElementi(List<T> lista) {
        return lista.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }
}
