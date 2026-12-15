CineMax - Sistema di Gestione Cinematografica

Applicazione console in Java per la gestione del palinsesto, delle prenotazioni e dei ruoli utente di una sala cinema (capienza: 200 posti).

Requisiti
- JDK 11 o superiore (consigliato JDK 17+)
- Cartella data/ con i file utenti.csv, proiezioni.csv e prenotazioni.csv
  nella stessa directory da cui si avvia il programma

Compilazione ed esecuzione
Dalla cartella principale del progetto:

1. Compilare le classi:
   javac -encoding UTF-8 -d bin src/cinemax/*.java

2. Avviare il programma:
   java -cp bin cinemax.CineMax

3. (Opzionale) Creare un file JAR eseguibile:
   printf 'Main-Class: cinemax.CineMax\n' > bin/manifest.txt
   jar cfm bin/CineMax.jar bin/manifest.txt -C bin cinemax
   java -jar bin/CineMax.jar

4. (Opzionale) Generare la documentazione JavaDoc:
   javadoc -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 -author -d doc/javadoc src/cinemax/*.java

Autori
Vedi il file autori.txt per l'elenco completo dei componenti del gruppo.