package com.learning.utils;

/**
 * Classe di utilità per confrontare Java e C#
 * Evidenzia similitudini e differenze per sviluppatori C#
 */
public class ComparisonUtils {
    
    public static void mostraConfronti() {
        System.out.println("=== CONFRONTO DETTAGLIATO JAVA vs C# ===\n");
        
        confrontoSintassi();
        confrontoOOP();
        confrontoTipiDati();
        confrontoCollections();
        confrontoMemoryManagement();
        confrontoEcosistema();
        confrontoPlatform();
        suggerimentiPerTransizione();
    }
    
    private static void confrontoSintassi() {
        System.out.println("--- SINTASSI BASE ---");
        
        System.out.println("Dichiarazione variabili:");
        System.out.println("  Java:  int numero = 10;");
        System.out.println("  C#:    int numero = 10;  (identico)");
        System.out.println();
        
        System.out.println("Inferenza di tipo:");
        System.out.println("  Java:  var lista = new ArrayList<>();  (da Java 10)");
        System.out.println("  C#:    var lista = new List<int>();");
        System.out.println();
        
        System.out.println("String interpolation:");
        System.out.println("  Java:  String.format(\"Nome: %s, Età: %d\", nome, eta)");
        System.out.println("  C#:    $\"Nome: {nome}, Età: {eta}\"");
        System.out.println();
        
        System.out.println("Null checking:");
        System.out.println("  Java:  Optional<String> opt = Optional.ofNullable(str);");
        System.out.println("  C#:    string? str = GetNullableString();");
        System.out.println();
    }
    
    private static void confrontoOOP() {
        System.out.println("--- PROGRAMMAZIONE ORIENTATA AGLI OGGETTI ---");
        
        System.out.println("Dichiarazione classe:");
        System.out.println("  Java:  public class Persona { }");
        System.out.println("  C#:    public class Persona { }  (identico)");
        System.out.println();
        
        System.out.println("Ereditarietà:");
        System.out.println("  Java:  class Studente extends Persona { }");
        System.out.println("  C#:    class Studente : Persona { }");
        System.out.println();
        
        System.out.println("Interfacce:");
        System.out.println("  Java:  class Classe implements Interfaccia { }");
        System.out.println("  C#:    class Classe : Interfaccia { }");
        System.out.println();
        
        System.out.println("Properties vs Getter/Setter:");
        System.out.println("  Java:  getName() / setName(String name)");
        System.out.println("  C#:    public string Name { get; set; }");
        System.out.println();
        
        System.out.println("Modificatori di accesso:");
        System.out.println("  Java:  public, private, protected, package-private");
        System.out.println("  C#:    public, private, protected, internal, protected internal");
        System.out.println();
    }
    
    private static void confrontoTipiDati() {
        System.out.println("--- TIPI DI DATI ---");
        
        System.out.println("Tipi primitivi:");
        System.out.println("  Java:  int, long, float, double, boolean, char, byte, short");
        System.out.println("  C#:    int, long, float, double, bool, char, byte, short");
        System.out.println("         (bool vs boolean è la principale differenza)");
        System.out.println();
        
        System.out.println("Wrapper classes vs Nullable types:");
        System.out.println("  Java:  Integer, Long, Double, Boolean...");
        System.out.println("  C#:    int?, long?, double?, bool?...");
        System.out.println();
        
        System.out.println("Stringhe:");
        System.out.println("  Java:  String (immutabile), StringBuilder (mutabile)");
        System.out.println("  C#:    string (immutabile), StringBuilder (mutabile)");
        System.out.println("         (comportamento identico)");
        System.out.println();
        
        System.out.println("Array:");
        System.out.println("  Java:  int[] array = new int[5];");
        System.out.println("  C#:    int[] array = new int[5];  (identico)");
        System.out.println();
    }
    
    private static void confrontoCollections() {
        System.out.println("--- COLLECTIONS ---");
        
        System.out.println("Liste dinamiche:");
        System.out.println("  Java:  List<String> lista = new ArrayList<>();");
        System.out.println("  C#:    List<string> lista = new List<string>();");
        System.out.println();
        
        System.out.println("Dizionari/Mappe:");
        System.out.println("  Java:  Map<String, Integer> mappa = new HashMap<>();");
        System.out.println("  C#:    Dictionary<string, int> dict = new Dictionary<string, int>();");
        System.out.println();
        
        System.out.println("Set/HashSet:");
        System.out.println("  Java:  Set<String> set = new HashSet<>();");
        System.out.println("  C#:    HashSet<string> set = new HashSet<string>();");
        System.out.println();
        
        System.out.println("Operazioni funzionali:");
        System.out.println("  Java:  lista.stream().filter(x -> x > 5).collect(toList())");
        System.out.println("  C#:    lista.Where(x => x > 5).ToList()");
        System.out.println();
    }
    
    private static void confrontoMemoryManagement() {
        System.out.println("--- GESTIONE MEMORIA ---");
        
        System.out.println("Garbage Collection:");
        System.out.println("  Java:  Automatica (JVM)");
        System.out.println("  C#:    Automatica (.NET Runtime)");
        System.out.println("         (Entrambi gestiscono automaticamente la memoria)");
        System.out.println();
        
        System.out.println("Gestione risorse:");
        System.out.println("  Java:  try-with-resources");
        System.out.println("  C#:    using statement");
        System.out.println("         (Concetto identico, sintassi simile)");
        System.out.println();
        
        System.out.println("Finalizzatori:");
        System.out.println("  Java:  finalize() method (deprecato)");
        System.out.println("  C#:    ~Destructor() e IDisposable");
        System.out.println();
    }
    
    private static void confrontoEcosistema() {
        System.out.println("--- ECOSISTEMA E TOOLING ---");
        
        System.out.println("Gestione dipendenze:");
        System.out.println("  Java:  Maven, Gradle");
        System.out.println("  C#:    NuGet, .NET CLI");
        System.out.println();
        
        System.out.println("IDE principali:");
        System.out.println("  Java:  IntelliJ IDEA, Eclipse, VS Code");
        System.out.println("  C#:    Visual Studio, VS Code, Rider");
        System.out.println();
        
        System.out.println("Testing frameworks:");
        System.out.println("  Java:  JUnit, TestNG, Mockito");
        System.out.println("  C#:    NUnit, xUnit, MSTest, Moq");
        System.out.println();
        
        System.out.println("Framework web:");
        System.out.println("  Java:  Spring Boot, Jakarta EE");
        System.out.println("  C#:    ASP.NET Core, ASP.NET MVC");
        System.out.println();
    }
    
    private static void confrontoPlatform() {
        System.out.println("--- PIATTAFORMA E DEPLOYMENT ---");
        
        System.out.println("Runtime:");
        System.out.println("  Java:  JVM (Java Virtual Machine)");
        System.out.println("  C#:    .NET Runtime");
        System.out.println();
        
        System.out.println("Cross-platform:");
        System.out.println("  Java:  'Write once, run anywhere' - JVM");
        System.out.println("  C#:    .NET Core/.NET 5+ è cross-platform");
        System.out.println();
        
        System.out.println("Compilazione:");
        System.out.println("  Java:  .java -> .class (bytecode) -> JVM");
        System.out.println("  C#:    .cs -> .dll (IL) -> .NET Runtime");
        System.out.println();
        
        System.out.println("Packaging:");
        System.out.println("  Java:  JAR, WAR files");
        System.out.println("  C#:    DLL, EXE, NuGet packages");
        System.out.println();
    }
    
    private static void suggerimentiPerTransizione() {
        System.out.println("--- SUGGERIMENTI PER LA TRANSIZIONE C# -> JAVA ---");
        
        System.out.println("Cosa imparare per primo:");
        System.out.println("1. Sintassi getter/setter invece di properties");
        System.out.println("2. Stream API invece di LINQ");
        System.out.println("3. Optional invece di nullable types");
        System.out.println("4. Package structure e import statements");
        System.out.println("5. Checked vs unchecked exceptions");
        System.out.println();
        
        System.out.println("Differenze importanti da ricordare:");
        System.out.println("- Java è case-sensitive (come C#)");
        System.out.println("- Non ha operator overloading (C# sì)");
        System.out.println("- Non ha extension methods (C# sì)");
        System.out.println("- Non ha async/await native (C# sì)");
        System.out.println("- Ha reflection simile a C#");
        System.out.println();
        
        System.out.println("Vantaggi di Java per un developer C#:");
        System.out.println("- Concetti OOP identici");
        System.out.println("- Garbage collection familiare");
        System.out.println("- Ecosistema maturo e stabile");
        System.out.println("- Performance eccellenti");
        System.out.println("- Ampia adozione enterprise");
        System.out.println();
        
        System.out.println("Piano di studio consigliato (1 settimana):");
        System.out.println("Giorno 1-2: Sintassi base e OOP");
        System.out.println("Giorno 3: Collections e Stream API");
        System.out.println("Giorno 4: Exception handling e I/O");
        System.out.println("Giorno 5: Build tools (Maven/Gradle)");
        System.out.println("Giorno 6-7: Progetto pratico");
        System.out.println();
    }
    
    // Metodo per mostrare esempi di codice side-by-side
    public static void mostraEsempiParalleli() {
        System.out.println("=== ESEMPI CODICE PARALLELI ===\n");
        
        System.out.println("--- Classe semplice ---");
        System.out.println("JAVA:");
        System.out.println("public class Persona {");
        System.out.println("    private String nome;");
        System.out.println("    public String getNome() { return nome; }");
        System.out.println("    public void setNome(String nome) { this.nome = nome; }");
        System.out.println("}");
        System.out.println();
        System.out.println("C#:");
        System.out.println("public class Persona {");
        System.out.println("    public string Nome { get; set; }");
        System.out.println("}");
        System.out.println();
        
        System.out.println("--- List filtering ---");
        System.out.println("JAVA:");
        System.out.println("List<Integer> pari = numeri.stream()");
        System.out.println("    .filter(n -> n % 2 == 0)");
        System.out.println("    .collect(Collectors.toList());");
        System.out.println();
        System.out.println("C#:");
        System.out.println("var pari = numeri");
        System.out.println("    .Where(n => n % 2 == 0)");
        System.out.println("    .ToList();");
        System.out.println();
    }
}
