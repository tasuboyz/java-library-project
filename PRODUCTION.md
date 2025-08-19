## Istruzioni per avviare il progetto in produzione

Questa guida breve e pratica descrive come buildare, avviare e mettere in produzione il progetto Java presente in questa repository.

### Checklist iniziale
- Java 11+ installato (o la versione indicata in `pom.xml`)
- Maven installato
- Accesso alla cartella del progetto (es. `c:\Temp\java-library-project`)
- Porta di ascolto libera (es. 8080)

## 1) Build
Apri PowerShell nella cartella del progetto e lancia:

```powershell
mvn -B clean package
# oppure per saltare i test
mvn -B -DskipTests clean package
```

Controlla `target/` per l'artefatto (jar) o le classi compilate in `target/classes/`.

Se il progetto non produce un jar eseguibile con tutte le dipendenze, esegui anche:

```powershell
mvn -B dependency:copy-dependencies package
```

Esempio di avvio con classpath (se non hai un uber-jar):

```powershell
# separatore di classpath su Windows è ';'
java -cp "target\classes;target\dependency\*" com.learning.Main
```

Sostituisci `com.learning.Main` con la main class reale se diversa.

## 2) Avvio in produzione - Windows (PowerShell)
Creare directory per logs e config, quindi avviare con opzioni JVM consigliate:

```powershell
New-Item -ItemType Directory -Path C:\srv\java-library\logs -Force

java -Xms512m -Xmx1024m -XX:+UseG1GC -Djava.security.egd=file:/dev/./urandom `
  -Dconfig.file="C:\srv\java-library\config\app.properties" `
  -jar "C:\Temp\java-library-project\target\il-tuo-artifact.jar" `
  > C:\srv\java-library\logs\stdout.log 2>&1
```

Note:
- Adatta `-Xms`/`-Xmx` alla memoria del server.
- Metti la configurazione di produzione in `C:\srv\java-library\config\`.

Per eseguire l'app come servizio Windows usa NSSM o winsw. Con NSSM, configura l'eseguibile `java` e gli arguments (es. `-jar ...`) e abilita restart automatico.

## 3) Avvio in produzione - Linux (systemd)
Esempio di unit file systemd (`/etc/systemd/system/java-library.service`):

```ini
[Unit]
Description=Java Library Service
After=network.target

[Service]
User=appuser
Group=appuser
WorkingDirectory=/opt/java-library
ExecStart=/usr/bin/java -Xms512m -Xmx1024m -XX:+UseG1GC -Dconfig.file=/opt/java-library/config/app.properties -jar /opt/java-library/il-tuo-artifact.jar
SuccessExitStatus=143
Restart=on-failure
RestartSec=10
StandardOutput=file:/var/log/java-library/stdout.log
StandardError=file:/var/log/java-library/stderr.log

[Install]
WantedBy=multi-user.target
```

Comandi principali (Linux):

```bash
sudo mkdir -p /opt/java-library /var/log/java-library
sudo cp target/il-tuo-artifact.jar /opt/java-library/
sudo systemctl daemon-reload
sudo systemctl enable --now java-library.service
```

## 4) Opzioni JVM consigliate
- -Xms, -Xmx: dimensiona heap in base alla RAM disponibile
- -XX:+UseG1GC: GC moderno
- -XX:MaxGCPauseMillis=200: target pause per GC (se necessario)
- -Dconfig.file=...: passare path di configurazione

## 5) Logging e rotazione
- Se usi logback/log4j: configura rolling file appender (size/time).
- Su Linux puoi usare `logrotate` per i file stdout/stderr. Esempio `/etc/logrotate.d/java-library`:

```
/var/log/java-library/*.log {
  daily
  rotate 14
  compress
  missingok
  copytruncate
}
```

## 6) Reverse proxy e HTTPS (consigliato)
Metti un reverse-proxy (es. NGINX) davanti all'app per TLS, gzip e gestione connessioni.

Snippet NGINX per proxy_pass:

```nginx
server {
  listen 80;
  server_name example.com;
  location / {
    proxy_pass http://127.0.0.1:8080;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_http_version 1.1;
    proxy_set_header Connection "";
  }
}
```

Usa certbot/Let's Encrypt per TLS.

## 7) Healthcheck e monitoring
- Esporre un endpoint `/health` o `/actuator/health` per controlli.
- Configura restart (systemd/NSSM) su failure.
- Valuta Prometheus + exporter per metriche.

## 8) Sicurezza
- Non includere segreti nel jar: usa file protetti o variabili d'ambiente.
- Esegui con utente non-root.
- Usa firewall per limitare accesso alle porte.

## 9) Troubleshooting rapido
- Jar non trovato: verifica `pom.xml` e `target/`; crea uber-jar o usa `dependency:copy-dependencies`.
- Porta occupata: cambia porta con `-Dserver.port=XXXX` o config.
- OOM: aumenta `-Xmx` o profila l'app.

## 10) Check-list operativa prima del rilascio
- Build pulito e test essenziali passati
- Config di produzione pronta (file/variabili)
- Logging e rotazione configurati
- Service installato (systemd/NSSM)
- Reverse-proxy e TLS attivi
- Healthcheck verificato

---

## Mappatura requisiti (breve)
- Istruzioni build con `pom.xml` (Maven): presente
- Avvio Windows (PowerShell): presente
- Avvio Linux (systemd): presente
- Raccomandazioni JVM e logging/rotazione: presenti
- Suggerimenti reverse-proxy e healthcheck: presenti

Se vuoi, posso: generare il file di unit systemd completo con i nomi reali degli artefatti, o creare uno script PowerShell che installa il servizio via NSSM. Dimmi quale preferisci.
