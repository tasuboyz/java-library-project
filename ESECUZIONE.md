# Script per compilare ed eseguire il progetto Java

## Windows (PowerShell)

# Compilazione
javac -d bin -cp src src/com/learning/*.java src/com/learning/*/*.java

# Esecuzione
java -cp bin com.learning.Main

## Con Maven (se disponibile)

# Compila il progetto
mvn compile

# Esegui il main
mvn exec:java -Dexec.mainClass="com.learning.Main"

# Crea JAR eseguibile
mvn package

# Esegui il JAR
java -jar target/java-learning-project-1.0.0-jar-with-dependencies.jar

## Linux/macOS

# Compilazione
javac -d bin -cp src src/com/learning/*.java src/com/learning/*/*.java

# Esecuzione
java -cp bin com.learning.Main
