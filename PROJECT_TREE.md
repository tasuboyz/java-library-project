# Project tree — java-learning-project

Struttura del progetto con brevi descrizioni dei file e delle cartelle principali.

```
c:\Temp\java-learning-project
├── ESECUZIONE.md
├── README.md                         # Documentazione e istruzioni (aggiornata)
├── PROJECT_TREE.md                   # (questo file) albero del progetto
├── pom.xml                           # Build (Maven), dipendenze e plugin
├── utenti.txt                        # Dati utenti (pipe-separated)
├── biblioteca.txt                    # Dati libri (pipe-separated), creato al primo salvataggio
├── bin/                              # .class precompilati (usabili senza Maven)
│   └── com/
│       └── learning/
│           ├── Main.class
│           ├── models/
│           │   ├── Book.class
│           │   └── User.class
│           ├── services/
│           │   ├── LibraryService.class
│           │   └── UserService.class
│           └── utils/
│               ├── CollectionUtils.class
│               ├── ComparisonUtils.class
│               └── ExceptionUtils.class
├── src/                              # Sorgenti Java
│   └── com/
│       └── learning/
│           ├── Main.java             # Entry point console (menu CLI)
│           ├── models/
│           │   ├── Book.java         # Entità Book: campi, getter/setter, metodi prestito
│           │   └── User.java         # Entità User: validazioni, prestiti
│           ├── services/
│           │   ├── LibraryService.java  # Gestisce libri, file I/O, ricerche
│           │   └── UserService.java     # Gestisce utenti, file I/O, prestiti
│           ├── utils/
│           │   ├── CollectionUtils.java # Esempi Collections e Stream API
│           │   ├── ComparisonUtils.java # Confronti Java vs C# (didattico)
│           │   └── ExceptionUtils.java  # Esempi di gestione eccezioni
│           └── web/
│               └── ApiServer.java    # Server REST (SparkJava) che serve static files
├── src/web/                          # Frontend statico (ES6)
│   ├── index.html                    # UI base per libri e utenti
│   ├── app.js                        # Logica fetch/DOM (ES6 module)
│   └── style.css                     # Stili semplici
└── target/                           # Output Maven (jar, classes) se si esegue mvn package
    ├── classes/
    └── test-classes/
```

## Note rapide
- `ApiServer.java` serve i file statici da `src/web` e espone API REST su porta 4567:
  - `GET /api/books`, `POST /api/books`
  - `GET /api/users`, `POST /api/users`
- I file `utenti.txt` e `biblioteca.txt` sono usati per persistenza semplice. Formato: pipe-separated.
- Per sviluppare: usare Maven (`mvn package` + `mvn exec:java`) o eseguire direttamente i `.class` in `bin/`.

Se vuoi, aggiungo ora un piccolo script PowerShell `run-server.ps1` per avviare il server automaticamente (con fallback a `java -cp bin`). Vuoi che lo aggiunga?
