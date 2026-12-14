package cinemax;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

/**
 * Classe principale dell'applicazione CineMax. Contiene il metodo main
 * e il menu iniziale da cui si accede come guest, ci si registra o si
 * effettua il login.
 *
 * @author Daria Alesia Ilie - Matricola: 760592 - Sede: VA
 *  @author Elisabetta Della Moretta - Matricola: 760859 - Sede: VA
 *  @author Sara Parenzan - Matricola: 761574 - Sede: VA
 *  @author Ranya El Kachtaoui - Matricola: 761627 - Sede: VA
 */

public class CineMax {

    /**
     * Punto di ingresso dell'applicazione.
     *
     * @param args argomenti da riga di comando (non usati)
     */
    public static void main(String[] args) {

        List<Proiezione> proiezioni = GestoreDati.caricaProiezioni("proiezioni.csv");
        List<Utente> utenti = GestoreDati.caricaUtenti("utenti.csv");
        List<Prenotazione> prenotazioni = GestoreDati.caricaPrenotazioni("prenotazioni.csv", utenti, proiezioni);

        GestoreProiezioni gestoreProiezioni = new GestoreProiezioni(proiezioni);
        GestoreUtenti gestoreUtenti = new GestoreUtenti();
        GestorePrenotazioni gestorePrenotazioni = new GestorePrenotazioni(prenotazioni);

        // =====================================================================
        // MENU PRINCIPALE
        // =====================================================================
        Scanner scanner = new Scanner(System.in);
        boolean continua = true;

        while (continua) {
            System.out.println("\n=== CineMax ===");
            System.out.println("1. Login");
            System.out.println("2. Registrati");
            System.out.println("3. Visualizza tutte le proiezioni");
            System.out.println("4. Cerca proiezioni");
            System.out.println("0. Esci");
            System.out.print("Scelta: ");

            String scelta = scanner.nextLine();

            switch (scelta) {
                case "1":
                    effettuaLogin(scanner, gestoreUtenti, gestoreProiezioni, gestorePrenotazioni);
                    break;
                case "2":
                    effettuaRegistrazione(scanner, gestoreUtenti);
                    break;
                case "3":
                    mostraLista(gestoreProiezioni.getProiezioni());
                    break;
                case "4":
                    menuRicerca(scanner, gestoreProiezioni, gestorePrenotazioni);
                    break;
                case "0":
                    continua = false;
                    break;
                default:
                    System.out.println("Scelta non valida.");
            }
        }

        scanner.close();
        System.out.println("Arrivederci!");
    }

    /**
     * Gestisce la procedura di Login e reindirizza l'utente al menù del suo ruolo
     *
     */

    private static void effettuaLogin(Scanner scanner, GestoreUtenti gestoreUtenti, GestoreProiezioni gestoreProiezioni, GestorePrenotazioni gestorePrenotazioni) {
        System.out.println("\n--- LOGIN ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        Utente utenteLoggato = gestoreUtenti.login(username, password);

        if (utenteLoggato == null) {
            System.out.println("Credenziali errate o utente non trovato.");
            return;
        }

        System.out.println("\nBenvenuto/a " + utenteLoggato.getNome() + " " + utenteLoggato.getCognome() + "!");

        if (utenteLoggato.getRuolo() == Ruolo.CLIENTE) {
            menuCliente(scanner, utenteLoggato, gestoreProiezioni, gestorePrenotazioni);
        } else if (utenteLoggato.getRuolo() == Ruolo.BIGLIETTAIO) {
            System.out.println("Accesso come Bigliettaio.");
            menuBigliettaio(scanner, gestorePrenotazioni);
        } else if (utenteLoggato.getRuolo() == Ruolo.PROIEZIONISTA) {
            System.out.println("Accesso effettuato come Proiezionista.");
            menuProiezionista(scanner, utenteLoggato, gestoreProiezioni, gestorePrenotazioni);
        }
    }

    /**
     * Gestisce l'inserimento dei dati e la registrazione di un nuovo cliente.
     */
    private static void effettuaRegistrazione(Scanner scanner, GestoreUtenti gestoreUtenti) {
        System.out.println("\n--- REGISTRAZIONE ---");

        try {
            System.out.print("Nome: ");
            String nome = scanner.nextLine().trim();

            System.out.print("Cognome: ");
            String cognome = scanner.nextLine().trim();

            System.out.print("Username: ");
            String username = scanner.nextLine().trim();

            System.out.print("Password: ");
            String password = scanner.nextLine().trim();
            System.out.print("Data di nascita (GG/MM/AAAA): ");
            String dataStr = scanner.nextLine().trim();

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate dataNascita = LocalDate.parse(dataStr, fmt);

            System.out.print("Domicilio (opzionale, premere INVIO per saltare): ");
            String domicilio = scanner.nextLine().trim();

            gestoreUtenti.registra(nome, cognome, username, password, dataNascita, domicilio, Ruolo.CLIENTE);

            System.out.println("\nRegistrazione completata con successo! Ora puoi effettuare il login.");

        } catch (DateTimeParseException e) {
            System.out.println("\nErrore: Formato data non valido. Usare GG/MM/AAAA (es. 15/05/1995).");
        } catch (IllegalArgumentException e) {
            System.out.println("\nErrore nella registrazione: " + e.getMessage());
        }
    }

    /**
     * Menù per la scelta della ricerca delle proiezioni
     */
    private static void menuRicerca(Scanner scanner, GestoreProiezioni gestore, GestorePrenotazioni gestorePrenotazioni) {
        System.out.println("\n--- RICERCA PROIEZIONI ---");
        System.out.println("1. Per titolo");
        System.out.println("2. Per genere");
        System.out.println("3. Per intervallo di date");
        System.out.println("4. Per fascia di prezzo");
        System.out.println("5. Ricerca combinata");
        System.out.println("0. Torna indietro");
        System.out.print("Scelta criterio: ");

        String scelta = scanner.nextLine().trim();
        DateTimeFormatter fmtData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        switch (scelta) {
            case "1":
                System.out.print("Inserisci titolo: ");
                String titolo = scanner.nextLine();
                mostraLista(gestore.cercaTitolo(titolo));
                break;

            case "2":
                System.out.print("Inserisci genere: ");
                String genere = scanner.nextLine();
                mostraLista(gestore.cercaGenere(genere));
                break;

            case "3":
                //Ricerca per intervallo di date richiesta dalle specifiche
                try {
                    System.out.print("Data inizio (GG/MM/AAAA, INVIO per nessun limite): ");
                    String iniStr = scanner.nextLine().trim();
                    LocalDateTime inizio = iniStr.isEmpty() ? null : LocalDate.parse(iniStr, fmtData).atStartOfDay();

                    System.out.print("Data fine (GG/MM/AAAA, INVIO per nessun limite): ");
                    String finStr = scanner.nextLine().trim();
                    LocalDateTime fine = finStr.isEmpty() ? null : LocalDate.parse(finStr, fmtData).atTime(23, 59);

                    mostraLista(gestore.cercaData(inizio, fine));
                } catch (DateTimeParseException e) {
                    System.out.println("Errore: formato data non valido. Usare GG/MM/AAAA.");
                }
                break;

            case "4":
                try {
                    System.out.print("Prezzo minimo (€): ");
                    double min = Double.parseDouble(scanner.nextLine());
                    System.out.print("Prezzo massimo (€): ");
                    double max = Double.parseDouble(scanner.nextLine());
                    mostraLista(gestore.cercaCosto(min, max));
                } catch (NumberFormatException e) {
                    System.out.println("Errore: inserisci un valore numerico valido per il prezzo.");
                }
                break;

            case "5":
                //Ricerca avanzata/combinata richiesta dalle specifiche
                try {
                    System.out.print("Titolo (INVIO per saltare): ");
                    String titAv = scanner.nextLine().trim();

                    System.out.print("Genere (INVIO per saltare): ");
                    String genAv = scanner.nextLine().trim();

                    System.out.print("Data inizio GG/MM/AAAA (INVIO per saltare): ");
                    String iniAvStr = scanner.nextLine().trim();
                    LocalDateTime iniAv = iniAvStr.isEmpty() ? null : LocalDate.parse(iniAvStr, fmtData).atStartOfDay();

                    System.out.print("Data fine GG/MM/AAAA (INVIO per saltare): ");
                    String finAvStr = scanner.nextLine().trim();
                    LocalDateTime finAv = finAvStr.isEmpty() ? null : LocalDate.parse(finAvStr, fmtData).atTime(23, 59);

                    System.out.print("Prezzo minimo € (INVIO per 0): ");
                    String minStr = scanner.nextLine().trim();
                    double minAv = minStr.isEmpty() ? 0 : Double.parseDouble(minStr);

                    System.out.print("Prezzo massimo € (INVIO per nessun limite): ");
                    String maxStr = scanner.nextLine().trim();
                    double maxAv = maxStr.isEmpty() ? -1 : Double.parseDouble(maxStr);

                    mostraLista(gestore.cercaAvanzata(titAv, genAv, iniAv, finAv, minAv, maxAv));
                } catch (DateTimeParseException | NumberFormatException e) {
                    System.out.println("Errore nei parametri inseriti.");
                }
                break;

            case "0":
                break;

            default:
                System.out.println("Scelta non valida.");
        }
    }

    /**
     * Stampa lista proiezioni
     *
     * @param lista lista delle proiezioni mostrate
     */
    private static void mostraLista(List<Proiezione> lista) {
        if (lista == null || lista.isEmpty()) {
            System.out.println("Nessuna proiezione trovata.");
            return;
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        System.out.println("N.\tTITOLO\t\tGENERE\t\tDATA E ORA\t\tPREZZO");

        for (int i = 0; i < lista.size(); i++) {
            Proiezione p = lista.get(i);
            System.out.println((i + 1) + ".\t" +
                    p.getFilm().getTitolo() + "\t\t" +
                    p.getFilm().getGenere() + "\t\t" +
                    p.getDataOra().format(fmt) + "\t\t€" +
                    p.getCostoBiglietto());
        }
    }

    /**
     * Procedura per modificare una prenotazione esistente del cliente.
     */
    private static void modificaPrenotazioneCliente(Scanner scanner, Utente cliente,
                                                    GestoreProiezioni gestoreProiezioni, GestorePrenotazioni gestorePrenotazioni) {
        System.out.println("\n--- MODIFICA PRENOTAZIONE ---");
        mostraPrenotazioniCliente(cliente, gestorePrenotazioni);

        List<Prenotazione> miePrenotazioni = gestorePrenotazioni.getPrenotazioniPerUtente(cliente);
        if (miePrenotazioni.isEmpty()) {
            return;
        }

        System.out.print("\nInserisci il codice della prenotazione da modificare (INVIO per annullare): ");
        String codice = scanner.nextLine().trim();
        if (codice.isEmpty()) {
            return;
        }

        Prenotazione daModificare = gestorePrenotazioni.cercaPerCodice(codice);
        if (daModificare == null || !daModificare.getCliente().equals(cliente)) {
            System.out.println("Prenotazione non trovata.");
            return;
        }

        List<Proiezione> proiezioni = gestoreProiezioni.getProiezioni();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        System.out.println("\nSeleziona la nuova proiezione:");
        for (int i = 0; i < proiezioni.size(); i++) {
            Proiezione p = proiezioni.get(i);
            System.out.println((i + 1) + ". " + p.getFilm().getTitolo() +
                    " | Data/Ora: " + p.getDataOra().format(fmt) +
                    " | Posti disponibili: " + gestorePrenotazioni.getPostiDisponibili(p));
        }

        try {
            System.out.print("Numero nuova proiezione (0 per annullare): ");
            int idx = Integer.parseInt(scanner.nextLine().trim());
            if (idx == 0) return;

            if (idx < 1 || idx > proiezioni.size()) {
                System.out.println("Selezione non valida.");
                return;
            }

            Proiezione nuovaProiezione = proiezioni.get(idx - 1);
            boolean esito = gestorePrenotazioni.modificaPrenotazione(cliente, daModificare, nuovaProiezione);

            if (esito) {
                gestorePrenotazioni.salvaPrenotazioni();
                System.out.println("Prenotazione modificata con successo!");
            } else {
                System.out.println("Impossibile modificare la prenotazione (verificare che entrambe le date siano future e che ci siano posti disponibili).");
            }
        } catch (NumberFormatException e) {
            System.out.println("Errore: Inserire un numero valido.");
        }
    }

    // ==================== AREA CLIENTE ====================

    private static void menuCliente(Scanner scanner, Utente cliente, GestoreProiezioni gestoreProiezioni, GestorePrenotazioni gestorePrenotazioni) {
        boolean inMenuCliente = true;

        while (inMenuCliente) {
            System.out.println("\n=== AREA CLIENTE ===");
            System.out.println("1. Nuova prenotazione");
            System.out.println("2. Prenotazioni attive");
            System.out.println("3. Modifica prenotazione (cambio proiezione/data)");
            System.out.println("4. Annulla prenotazione");
            System.out.println("0. Logout");
            System.out.print("Scelta: ");

            String scelta = scanner.nextLine();

            switch (scelta) {
                case "1":
                    nuovaPrenotazione(scanner, cliente, gestoreProiezioni, gestorePrenotazioni);
                    break;

                case "2":
                    mostraPrenotazioniCliente(cliente, gestorePrenotazioni);
                    break;

                case "3":
                    modificaPrenotazioneCliente(scanner, cliente, gestoreProiezioni, gestorePrenotazioni);
                    break;

                case "4":
                    annullaPrenotazioneCliente(scanner, cliente, gestorePrenotazioni);
                    break;

                case "0":
                    inMenuCliente = false;
                    System.out.println("Logout effettuato.");
                    break;

                default:
                    System.out.println("Scelta non valida.");
            }
        }
    }

    /**
     * Procedura per effettuare una nuova prenotazione.
     */
    private static void nuovaPrenotazione(Scanner scanner, Utente cliente, GestoreProiezioni gestoreProiezioni, GestorePrenotazioni gestorePrenotazioni) {
        List<Proiezione> proiezioni = gestoreProiezioni.getProiezioni();

        if (proiezioni == null || proiezioni.isEmpty()) {
            System.out.println("Nessuna proiezione disponibile al momento.");
            return;
        }

        System.out.println("\n--- NUOVA PRENOTAZIONE ---");
        System.out.println("Elenco proiezioni disponibili:\n");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (int i = 0; i < proiezioni.size(); i++) {
            Proiezione p = proiezioni.get(i);
            int postiDisp = gestorePrenotazioni.getPostiDisponibili(p);
            System.out.println((i + 1) + ". " + p.getFilm().getTitolo() +
                    " | Data/Ora: " + p.getDataOra().format(fmt) +
                    " | Prezzo: €" + p.getCostoBiglietto() +
                    " | Posti disponibili: " + postiDisp);
        }

        try {
            System.out.print("\nInserisci il numero corrispondente alla proiezione (0 per annullare): ");
            int sceltaIndice = Integer.parseInt(scanner.nextLine());

            if (sceltaIndice == 0) {
                return;
            }

            if (sceltaIndice < 1 || sceltaIndice > proiezioni.size()) {
                System.out.println("Selezione non valida.");
                return;
            }

            Proiezione proiezioneScelta = proiezioni.get(sceltaIndice - 1);

            System.out.print("Inserisci il numero di posti da prenotare: ");
            int numeroPosti = Integer.parseInt(scanner.nextLine());

            String codicePrenotazione = "PREN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            boolean esito = gestorePrenotazioni.effettuaPrenotazione(codicePrenotazione, cliente, proiezioneScelta, numeroPosti);

            if (esito) {
                gestorePrenotazioni.salvaPrenotazioni();
                System.out.println("\nPrenotazione completata con successo!");
                System.out.println("Codice Prenotazione: " + codicePrenotazione);
                System.out.println("Costo Totale: €" + (proiezioneScelta.getCostoBiglietto() * numeroPosti));
            } else {
                System.out.println("\nImpossibile effettuare la prenotazione. Verificare la disponibilità dei posti o l'orario della proiezione.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Errore: Inserire un valore numerico valido.");
        }
    }

    private static void mostraPrenotazioniCliente(Utente cliente, GestorePrenotazioni gestorePrenotazioni) {
        List<Prenotazione> miePrenotazioni = gestorePrenotazioni.getPrenotazioniPerUtente(cliente);

        System.out.println("\n--- LE MIE PRENOTAZIONI ATTIVE ---");

        if (miePrenotazioni.isEmpty()) {
            System.out.println("Non hai nessuna prenotazione attiva.");
            return;
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (Prenotazione p : miePrenotazioni) {
            System.out.println("Codice: " + p.getCodice() +
                    " | Film: " + p.getProiezione().getFilm().getTitolo() +
                    " | Data/Ora: " + p.getProiezione().getDataOra().format(fmt) +
                    " | Posti: " + p.getNumeroPosti() +
                    " | Totale: €" + p.getCostoTotale());
        }
    }

    /**
     * Procedura per permettere al cliente di annullare una propria prenotazione esistente.
     */
    private static void annullaPrenotazioneCliente(Scanner scanner, Utente cliente, GestorePrenotazioni gestorePrenotazioni) {
        System.out.println("\n--- ANNULLA PRENOTAZIONE ---");
        mostraPrenotazioniCliente(cliente, gestorePrenotazioni);

        List<Prenotazione> miePrenotazioni = gestorePrenotazioni.getPrenotazioniPerUtente(cliente);
        if (miePrenotazioni.isEmpty()) {
            return;
        }

        System.out.print("\nInserisci il codice della prenotazione da annullare (INVIO per annullare): ");
        String codice = scanner.nextLine().trim();

        if (codice.isEmpty()) {
            return;
        }

        Prenotazione daAnnullare = gestorePrenotazioni.cercaPerCodice(codice);

        if (daAnnullare == null) {
            System.out.println("Nessuna prenotazione trovata con il codice specificato.");
            return;
        }

        boolean esito = gestorePrenotazioni.annullaPrenotazione(cliente, daAnnullare);

        if (esito) {
            gestorePrenotazioni.salvaPrenotazioni();
            System.out.println("Prenotazione annullata correttamente.");
        } else {
            System.out.println("Impossibile annullare la prenotazione (potrebbe appartenere a un altro utente o essere riferita a una proiezione già passata).");
        }
    }

    // ==================== AREA PROIEZIONISTA ====================

    private static void menuProiezionista(Scanner scanner, Utente proiezionista,
                                          GestoreProiezioni gestoreProiezioni, GestorePrenotazioni gestorePrenotazioni) {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println("\n=== AREA PROIEZIONISTA ===");
            System.out.println("1. Visualizza proiezioni");
            System.out.println("2. Inserisci nuova proiezione");
            System.out.println("3. Modifica data/ora proiezione");
            System.out.println("4. Rimuovi proiezione");
            System.out.println("0. Logout");
            System.out.print("Scelta: ");

            String scelta = scanner.nextLine().trim();

            switch (scelta) {
                case "1":
                    mostraLista(gestoreProiezioni.getProiezioni());
                    break;

                case "2":
                    inserisciProiezione(scanner, proiezionista, gestoreProiezioni);
                    break;

                case "3":
                    modificaProiezioneMenu(scanner, proiezionista, gestoreProiezioni, gestorePrenotazioni);
                    break;

                case "4":
                    rimuoviProiezione(scanner, proiezionista, gestoreProiezioni, gestorePrenotazioni);
                    break;

                case "0":
                    inMenu = false;
                    System.out.println("Logout effettuato.");
                    break;

                default:
                    System.out.println("Scelta non valida.");
            }
        }
    }

    /**
     * Procedura per l'inserimento di una nuova proiezione e del relativo film.
     */
    private static void inserisciProiezione(Scanner scanner, Utente proiezionista, GestoreProiezioni gestoreProiezioni) {
        System.out.println("\n--- INSERISCI NUOVA PROIEZIONE ---");

        try {
            System.out.print("Titolo film: ");
            String titolo = scanner.nextLine().trim();

            System.out.print("Genere: ");
            String genere = scanner.nextLine().trim();

            System.out.print("Regista: ");
            String regista = scanner.nextLine().trim();

            System.out.print("Anno di uscita: ");
            int anno = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Durata (in minuti): ");
            int durata = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Età minima: ");
            int etaMinima = Integer.parseInt(scanner.nextLine().trim());

            Film film = new Film(titolo, genere, regista, anno, durata, etaMinima);

            System.out.print("Data e Ora (formato GG/MM/AAAA HH:mm, es. 25/12/2026 21:00): ");
            String dataOraStr = scanner.nextLine().trim();

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            LocalDateTime dataOra = LocalDateTime.parse(dataOraStr, fmt);

            System.out.print("Costo del biglietto (€): ");
            double costo = Double.parseDouble(scanner.nextLine().trim());

            Proiezione nuovaProiezione = new Proiezione(film, dataOra, costo);

            boolean esito = gestoreProiezioni.aggiungiProiezione(proiezionista, nuovaProiezione);

            if (esito) {
                gestoreProiezioni.salvaDati();
                System.out.println("\nProiezione aggiunta con successo e salvata su file!");
            } else {
                System.out.println("\nImpossibile aggiungere la proiezione: orario sovrapposto con un'altra proiezione esistente o permessi insufficienti.");
            }

        } catch (DateTimeParseException e) {
            System.out.println("\nErrore: Formato data/ora non valido. Usare GG/MM/AAAA HH:mm.");
        } catch (NumberFormatException e) {
            System.out.println("\nErrore: Inserire un numero valido per anno, durata, età o costo.");
        }
    }

    /**
     * procedura per modificare data/ora di una proiezione
     */
    private static void modificaProiezioneMenu(Scanner scanner, Utente proiezionista,
                                               GestoreProiezioni gestoreProiezioni, GestorePrenotazioni gestorePrenotazioni) {
        List<Proiezione> proiezioni = gestoreProiezioni.getProiezioni();

        if (proiezioni.isEmpty()) {
            System.out.println("\nNessuna proiezione presente nel sistema.");
            return;
        }

        System.out.println("\n--- MODIFICA DATA/ORA PROIEZIONE ---");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (int i = 0; i < proiezioni.size(); i++) {
            Proiezione p = proiezioni.get(i);
            System.out.println((i + 1) + ". " + p.getFilm().getTitolo() + " | Data attuale: " + p.getDataOra().format(fmt));
        }

        try {
            System.out.print("\nSeleziona il numero della proiezione da modificare (0 per annullare): ");
            int indice = Integer.parseInt(scanner.nextLine().trim());
            if (indice == 0) return;

            if (indice < 1 || indice > proiezioni.size()) {
                System.out.println("Selezione non valida.");
                return;
            }

            Proiezione daModificare = proiezioni.get(indice - 1);

            if (gestorePrenotazioni.haPrenotazioni(daModificare)) {
                System.out.println("\nImpossibile modificare: ci sono già prenotazioni attive per questa proiezione!");
                return;
            }

            System.out.print("Inserisci nuova Data e Ora (formato GG/MM/AAAA HH:mm): ");
            LocalDateTime nuovaDataOra = LocalDateTime.parse(scanner.nextLine().trim(), fmt);

            boolean esito = gestoreProiezioni.modificaProiezione(proiezionista, daModificare, nuovaDataOra, gestorePrenotazioni);

            if (esito) {
                gestoreProiezioni.salvaDati();
                System.out.println("\nProiezione modificata e salvata con successo!");
            } else {
                System.out.println("\nImpossibile modificare la proiezione (orario sovrapposto o prenotazioni presenti).");
            }

        } catch (DateTimeParseException e) {
            System.out.println("\nErrore: Formato data/ora non valido. Usare GG/MM/AAAA HH:mm.");
        } catch (NumberFormatException e) {
            System.out.println("\nErrore: Inserire un numero valido.");
        }
    }

    /**
     * Procedura per rimuovere una proiezione esistente.
     */
    private static void rimuoviProiezione(Scanner scanner, Utente proiezionista, GestoreProiezioni gestoreProiezioni, GestorePrenotazioni gestorePrenotazioni) {
        List<Proiezione> proiezioni = gestoreProiezioni.getProiezioni();

        if (proiezioni.isEmpty()) {
            System.out.println("\nNessuna proiezione presente nel sistema.");
            return;
        }

        System.out.println("\n--- RIMUOVI PROIEZIONE ---");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (int i = 0; i < proiezioni.size(); i++) {
            Proiezione p = proiezioni.get(i);
            System.out.println((i + 1) + ". " + p.getFilm().getTitolo() + " | Data: " + p.getDataOra().format(fmt));
        }

        try {
            System.out.print("\nSeleziona il numero della proiezione da eliminare (0 per annullare): ");
            int indice = Integer.parseInt(scanner.nextLine().trim());

            if (indice == 0) {
                return;
            }

            if (indice < 1 || indice > proiezioni.size()) {
                System.out.println("Selezione non valida.");
                return;
            }

            Proiezione daRimuovere = proiezioni.get(indice - 1);

            if (gestorePrenotazioni.haPrenotazioni(daRimuovere)) {
                System.out.println("\nImpossibile eliminare: ci sono già prenotazioni attive per questa proiezione!");
                return;
            }

            boolean esito = gestoreProiezioni.eliminaProiezione(proiezionista, daRimuovere);

            if (esito) {
                gestoreProiezioni.salvaDati();
                System.out.println("\nProiezione eliminata e modifiche salvate!");
            } else {
                System.out.println("\nImpossibile eliminare la proiezione.");
            }

        } catch (NumberFormatException e) {
            System.out.println("\nErrore: Inserire un numero di opzione valido.");
        }

    }

    // ==================== AREA BIGLIETTAIO ====================

    /**
     * Sottomenu riservato agli utenti con ruolo BIGLIETTAIO.
     */
    private static void menuBigliettaio(Scanner scanner, GestorePrenotazioni gestorePrenotazioni) {
        boolean inMenu = true;

        while (inMenu) {
            System.out.println("\n=== AREA BIGLIETTAIO ===");
            System.out.println("1. Visualizza prenotazioni odierne");
            System.out.println("2. Cerca prenotazione per codice");
            System.out.println("3. Cerca prenotazioni per nome/cognome cliente");
            System.out.println("4. Cerca prenotazioni per titolo film");
            System.out.println("5. Cerca prenotazioni per intervallo di date");
            System.out.println("0. Logout");
            System.out.print("Scelta: ");

            String scelta = scanner.nextLine().trim();
            DateTimeFormatter fmtData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            switch (scelta) {
                case "1":
                    mostraPrenotazioniBigliettaio(scanner, gestorePrenotazioni.getPrenotazioniOdierne());
                    break;

                case "2":
                    System.out.print("Inserisci codice prenotazione: ");
                    String codice = scanner.nextLine().trim();
                    Prenotazione trovata = gestorePrenotazioni.cercaPerCodice(codice);
                    if (trovata == null) {
                        System.out.println("Nessuna prenotazione trovata con questo codice.");
                    } else {
                        stampaDettaglioPrenotazione(trovata);
                    }
                    break;

                case "3":
                    System.out.print("Nome cliente (INVIO per saltare): ");
                    String nome = scanner.nextLine().trim();
                    System.out.print("Cognome cliente (INVIO per saltare): ");
                    String cognome = scanner.nextLine().trim();
                    mostraPrenotazioniBigliettaio(scanner, gestorePrenotazioni.cercaPerCliente(nome, cognome));
                    break;

                case "4":
                    System.out.print("Titolo film: ");
                    String titolo = scanner.nextLine().trim();
                    mostraPrenotazioniBigliettaio(scanner, gestorePrenotazioni.cercaPerTitoloFilm(titolo));
                    break;

                case "5":
                    try {
                        System.out.print("Data inizio (GG/MM/AAAA, INVIO per nessun limite): ");
                        String iniStr = scanner.nextLine().trim();
                        LocalDateTime inizio = iniStr.isEmpty() ? null : LocalDate.parse(iniStr, fmtData).atStartOfDay();

                        System.out.print("Data fine (GG/MM/AAAA, INVIO per nessun limite): ");
                        String finStr = scanner.nextLine().trim();
                        LocalDateTime fine = finStr.isEmpty() ? null : LocalDate.parse(finStr, fmtData).atTime(23, 59);

                        mostraPrenotazioniBigliettaio(scanner, gestorePrenotazioni.cercaPerIntervalloDate(inizio, fine));
                    } catch (DateTimeParseException e) {
                        System.out.println("Errore: Formato data non valido. Usare GG/MM/AAAA.");
                    }
                    break;

                case "0":
                    inMenu = false;
                    System.out.println("Logout effettuato.");
                    break;

                default:
                    System.out.println("Scelta non valida.");
            }
        }
    }

    private static void mostraPrenotazioniBigliettaio(Scanner scanner, List<Prenotazione> lista) {
        if (lista == null || lista.isEmpty()) {
            System.out.println("Nessuna prenotazione trovata.");
            return;
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        System.out.println("\n--- ELENCO PRENOTAZIONI ---");
        for (int i = 0; i < lista.size(); i++) {
            Prenotazione p = lista.get(i);
            System.out.println((i + 1) + ". Codice: " + p.getCodice() +
                    " | Cliente: " + p.getCliente().getNome() + " " + p.getCliente().getCognome() +
                    " | Film: " + p.getProiezione().getFilm().getTitolo() +
                    " | Data/Ora: " + p.getProiezione().getDataOra().format(fmt));
        }

        System.out.print("\nInserisci il numero della prenotazione per visualizzarne i dettagli (0 per tornare indietro): ");
        try {
            int scelta = Integer.parseInt(scanner.nextLine().trim());
            if (scelta == 0) return;
            if (scelta < 1 || scelta > lista.size()) {
                System.out.println("Selezione non valida.");
                return;
            }
            stampaDettaglioPrenotazione(lista.get(scelta - 1));
        } catch (NumberFormatException e) {
            System.out.println("Inserire un numero valido.");
        }
    }

    private static void stampaDettaglioPrenotazione(Prenotazione p) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        System.out.println("\n--- DETTAGLIO PRENOTAZIONE ---");
        System.out.println("Codice prenotazione: " + p.getCodice());
        System.out.println("Cliente: " + p.getCliente().getNome() + " " + p.getCliente().getCognome());
        System.out.println("Film: " + p.getProiezione().getFilm().getTitolo());
        System.out.println("Data e ora proiezione: " + p.getProiezione().getDataOra().format(fmt));
        System.out.println("Numero biglietti: " + p.getNumeroPosti());
        System.out.println("Costo unitario: €" + p.getProiezione().getCostoBiglietto());
        System.out.println("Costo totale: €" + p.getCostoTotale());
    }

}