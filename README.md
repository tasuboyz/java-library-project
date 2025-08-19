# Progetto di Apprendimento Java per Sviluppatori C#

# Progetto di Apprendimento Java per Sviluppatori C#

## Panoramica

Questo progetto è pensato per sviluppatori C# che vogliono apprendere Java con esempi pratici. Contiene una semplice applicazione console, servizi che persistono su file e un frontend web leggero (ES6) che mostra come esporre API REST dalla JVM.

## Struttura del Progetto (essenziale)

```
src/
├── com/learning/
│   ├── Main.java                    # Classe principale con menu interattivo
│   ├── models/                      # Modelli di dominio (Book, User)
│   ├── services/                    # Logica di business (LibraryService, UserService)
│   └── utils/                       # Utilità e confronti
├── com/learning/web/ApiServer.java  # Server REST (SparkJava) + static files
src/web/                             # Frontend statico (index.html, app.js, style.css)
```

## Web frontend (ES6)

Ho aggiunto un piccolo server web con SparkJava e una UI ES6 statica in `src/web`.

- URL frontend (dopo avvio): http://localhost:4567/
- Endpoint principali:
   - `GET  /api/books`  -> lista libri
   - `POST /api/books`  -> aggiungi libro (JSON)
   - `GET  /api/users`  -> lista utenti
   - `POST /api/users`  -> aggiungi utente (JSON)

Formato dati (esempi):
- Libro JSON: { "titolo":"1984", "autore":"Orwell", "isbn":"...", "annoPublicazione":1949 }
- Utente JSON: { "nome":"Mario Rossi", "email":"mario@esempio.com", "eta":35 }

I file statici si trovano in `src/web` (index.html, app.js, style.css) — apri il browser dopo aver avviato il server.

## File dati

I servizi leggono/scrivono file di testo nella root del progetto:
- `biblioteca.txt` — formato pipe-separated: titolo|autore|isbn|anno|disponibile
- `utenti.txt`    — formato pipe-separated: nome|email|eta|attivo

Il server crea questi file al primo salvataggio se non esistono.

## Come avviare il server web (PowerShell)

1) Con Maven (consigliato, scarica dipendenze automaticamente):

```powershell
cd C:\Temp\java-learning-project
# Costruisce e scarica dipendenze
mvn -q package
# Avvia il server (o usa exec:java)
mvn -q exec:java -Dexec.mainClass="com.learning.web.ApiServer"
```

2) Se `mvn` non è disponibile ma hai i .class compilati in `bin/`:

```powershell
cd C:\Temp\java-learning-project
java -cp bin com.learning.web.ApiServer
```

3) Dopo l'avvio, apri il browser su http://localhost:4567

## Test rapido (PowerShell / curl)

```powershell
# Lista libri
curl http://localhost:4567/api/books

# Aggiungi libro (JSON)
curl -X POST http://localhost:4567/api/books -H "Content-Type: application/json" -d '{"titolo":"Nuovo","autore":"Autore","isbn":"111","annoPublicazione":2024}'

# Lista utenti
curl http://localhost:4567/api/users

# Aggiungi utente
curl -X POST http://localhost:4567/api/users -H "Content-Type: application/json" -d '{"nome":"Giulia","email":"giulia@ex.com","eta":30}'
```

## Note tecniche e cambi recenti

- Aggiunto server leggero `ApiServer` che espone REST e serve i file statici in `src/web`.
- Aggiornato `pom.xml` con le dipendenze SparkJava e Gson e plugin `exec` per sviluppo.
- Registrati adapter Gson per `LocalDate` / `LocalDateTime` (evita errori di reflection su Java 11+).
- Aggiunte risorse frontend `src/web/index.html`, `app.js`, `style.css` e qualche utente d'esempio in `utenti.txt`.

## Cosa puoi fare ora

- Avviare il server e aprire il frontend nel browser per esplorare libri e utenti.
- Provare ad aggiungere libri/utenti dalla UI o via API.
- Se vuoi, aggiungo autenticazione base oppure persistenza su database (JDBC/H2).

---

Se vuoi che esegua io il server qui nel workspace (avvio Maven / test API) fammi sapere e lo lancio; in alternativa posso creare test JUnit di esempio per `LibraryService`/`UserService`.

Buono studio! 🚀
