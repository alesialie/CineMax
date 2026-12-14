package cinemax;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.time.LocalDateTime;

/**
 * Gestisce la lettura e la scrittura dei dati su file CSV nella cartella "data",
 * utilizzando la virgola come separatore dei campi.
 *
 * @author Sara Parenzan - Matricola: 761574 - Sede: VA
 */
public class GestoreDati {

    private static final String DIRECTORY_DATI = "data/";
    private static final DateTimeFormatter FORMATO_DATA_ORA = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");

    /**
     * Salva la lista degli utenti su un file CSV specificato ("utenti.csv").
     *
     * @param nomeFile nome del file (es. "utenti.csv")
     * @param utenti lista degli utenti da salvare
     */

    // ==================== UTENTI ====================
    public static void salvaUtenti(String nomeFile, List<Utente> utenti) {
        String percorso = DIRECTORY_DATI + nomeFile;
        try (PrintWriter pw = new PrintWriter(new FileWriter(percorso))) {
            for (Utente u : utenti) {
                // Unisce i campi della classe Utente usando la virgola
                String riga = String.join(",",
                        gestisciVirgole(u.getNome()),
                        gestisciVirgole(u.getCognome()),
                        gestisciVirgole(u.getUsername()),
                        gestisciVirgole(u.getPasswordCifrata()),
                        (u.getDataNascita() != null ? u.getDataNascita().toString() : ""),
                        gestisciVirgole(u.getDomicilio()),
                        u.getRuolo().name()
                );
                pw.println(riga);
            }
        } catch (IOException e) {
            System.out.println("Errore durante il salvataggio del file " + nomeFile + ": " + e.getMessage());
        }
    }

    /**
     * Carica gli utenti da un file CSV specificato (es. "utenti.csv")
     * @param nomeFile nome del file da leggere
     * @return una lista di oggetti Utente caricati dal file
     */
    public static List<Utente> caricaUtenti(String nomeFile) {
        List<Utente> utenti = new ArrayList<>();
        String percorso = DIRECTORY_DATI + nomeFile;

        try (BufferedReader br = new BufferedReader(new FileReader(percorso))) {
            String riga;
            while ((riga = br.readLine()) != null) {
                if (riga.trim().isEmpty()) {
                    continue;
                }

                String[] parti = splittaRigaCsv(riga);
                if (parti.length >= 1 && parti[0].trim().equalsIgnoreCase("nome")) {
                    continue;
                }
                if (parti.length >= 7) {
                    String nome = parti[0];
                    String cognome = parti[1];
                    String username = parti[2];
                    String passwordCifrata = parti[3];
                    LocalDate dataNascita = parti[4].isEmpty() ? null : LocalDate.parse(parti[4]);
                    String domicilio = parti[5];
                    Ruolo ruolo = Ruolo.valueOf(parti[6].trim().toUpperCase());

                    // Ricostruisce l'oggetto Utente con il costruttore originale
                    utenti.add(new Utente(nome, cognome, username, passwordCifrata, dataNascita, domicilio, ruolo));

                }
            }
        } catch (IOException e) {
            System.out.println("Errore durante il caricamento dell'utente " + nomeFile + ": " + e.getMessage());
        }
        return utenti;
    }

    // ==================== PROIEZIONI ====================
    public static void salvaProiezioni(String nomeFile, List<Proiezione> proiezioni) {
        String percorso = DIRECTORY_DATI + nomeFile;
        java.util.Set<String> giaScritte = new java.util.HashSet<>(); // <--- MODIFICATO: evita duplicati

        try (PrintWriter pw = new PrintWriter(new FileWriter(percorso))) {
            for (Proiezione p : proiezioni) {
                Film f = p.getFilm();
                String dataOraFormattata = p.getDataOra().format(FORMATO_DATA_ORA);
                String chiave = dataOraFormattata + "|" + gestisciVirgole(f.getTitolo()); // <--- MODIFICATO

                if (!giaScritte.add(chiave)) { // <--- MODIFICATO: salta se già presente
                    continue;
                }

                String riga = String.join(",",
                        "\"" + dataOraFormattata + "\"",
                        gestisciVirgole(f.getTitolo()),
                        gestisciVirgole(f.getGenere()),
                        gestisciVirgole(f.getRegista()),
                        String.valueOf(f.getAnno()),
                        String.valueOf(f.getDurataMinuti()),
                        String.valueOf(f.getEtaMinima()),
                        String.valueOf(p.getCostoBiglietto())
                );
                pw.println(riga);
            }
        } catch (IOException e) {
            System.out.println("Errore durante il salvataggio del file " + nomeFile + ": " + e.getMessage());
        }
    }

    public static List<Proiezione> caricaProiezioni(String nomeFile) {
        List<Proiezione> proiezioni = new ArrayList<>();
        String percorso = DIRECTORY_DATI + nomeFile;

        try (BufferedReader br = new BufferedReader(new FileReader(percorso))) {
            String riga;
            while ((riga = br.readLine()) != null) {
                if (riga.trim().isEmpty()) {
                    continue;
                }
                String[] parti = splittaRigaCsv(riga);
                if (parti.length >= 1 && parti[0].trim().equalsIgnoreCase("data_ora_proiezione")) {
                    continue;
                }
                if (parti.length >= 8) {
                    LocalDateTime dataOra = LocalDateTime.parse(parti[0].trim(), FORMATO_DATA_ORA);
                    String titolo = parti[1].trim();
                    String genere = parti[2].trim();
                    String regista = parti[3].trim();
                    int anno = Integer.parseInt(parti[4].trim());
                    int durataMinuti = Integer.parseInt(parti[5].trim());
                    int etaMinima = Integer.parseInt(parti[6].trim());
                    double costoBiglietto = Double.parseDouble(parti[7].trim());

                    Film film = new Film(titolo, genere, regista, anno, durataMinuti, etaMinima);
                    Proiezione proiezione = new Proiezione(film, dataOra, costoBiglietto);
                    proiezioni.add(proiezione);
                }
            }
        } catch (IOException e) {
            System.out.println("Errore durante il caricamento delle proiezioni " + nomeFile + ": " + e.getMessage());
        }
        return proiezioni;
    }

    // ==================== PRENOTAZIONI ====================
    public static void salvaPrenotazioni(String nomeFile, List<Prenotazione> prenotazioni) {
        String percorso = DIRECTORY_DATI + nomeFile;
        try (PrintWriter pw = new PrintWriter(new FileWriter(percorso))) {
            for (Prenotazione pr : prenotazioni) {
                String riga = String.join(",",
                        gestisciVirgole(pr.getCodice()),
                        gestisciVirgole(pr.getCliente().getUsername()),
                        gestisciVirgole(pr.getProiezione().getFilm().getTitolo()),
                        pr.getProiezione().getDataOra().toString(),
                        pr.getProiezione().getDataOra().format(FORMATO_DATA_ORA),
                        String.valueOf(pr.getNumeroPosti())
                );
                pw.println(riga);
            }
        } catch (IOException e) {
            System.out.println("Errore durante il salvataggio del file " + nomeFile + ": " + e.getMessage());
        }
    }

    /**
     * Carica le prenotazioni. Nota: ha bisogno della lista degli utenti e delle proiezioni
     * già caricate per associare gli oggetti corretti (`Utente` e `Proiezione`).
     */

    public static List<Prenotazione> caricaPrenotazioni(String nomeFile, List<Utente> utenti, List<Proiezione> proiezioni) {
        List<Prenotazione> prenotazioni = new ArrayList<>();
        String percorso = DIRECTORY_DATI + nomeFile;

        try (BufferedReader br = new BufferedReader(new FileReader(percorso))) {
            String riga;
            while ((riga = br.readLine()) != null) {
                if (riga.trim().isEmpty()) {
                    continue;
                }

                String[] parti = splittaRigaCsv(riga);
                if (parti.length >= 1 && (parti[0].trim().equalsIgnoreCase("codice")
                        || parti[0].trim().equalsIgnoreCase("id"))) {
                    continue;
                }
                if (parti.length >= 5) {
                    String codice = parti[0].trim();
                    String usernameCliente = parti[1].trim();
                    String titoloFilm = parti[2].trim();LocalDateTime dataOraProiezione = LocalDateTime.parse(parti[3].trim(), FORMATO_DATA_ORA);
                    int numeroPosti = Integer.parseInt(parti[4].trim());

                    // Ricerca l'utente corrispondente per username
                    Utente clienteTrovato = null;
                    for (Utente u : utenti) {
                        if (u.getUsername().equalsIgnoreCase(usernameCliente)) {
                            clienteTrovato = u;
                            break;
                        }
                    }

                    // Ricerca la proiezione corrispondente per titolo e data/ora
                    Proiezione proiezioneTrovata = null;
                    for (Proiezione p : proiezioni) {
                        if (p.getFilm().getTitolo().equalsIgnoreCase(titoloFilm) && p.getDataOra().equals(dataOraProiezione)) {
                            proiezioneTrovata = p;
                            break;
                        }
                    }

                    // Se entrambi esistono, crea e aggiunge la prenotazione
                    if (clienteTrovato != null && proiezioneTrovata != null) {
                        prenotazioni.add(new Prenotazione(codice, clienteTrovato, proiezioneTrovata, numeroPosti));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Errore durante il caricamento delle prenotazioni " + nomeFile + ": " + e.getMessage());
        }
        return prenotazioni;
    }

    /**
     * Metodo di supporto per evitare che eventuali virgole all'interno
     * di stringhe di testo spezzino il formato CSV (racchiude tra virgolette se necessario).
     */
    private static String gestisciVirgole(String testo) {
        if (testo == null) {
            return "";
        }
        if (testo.contains(",")) {
            return "\"" + testo + "\"";
        }
        return testo;
    }

    private static String[] splittaRigaCsv(String riga) {
        List<String> campi = new ArrayList<>();
        StringBuilder attuale = new StringBuilder();
        boolean traVirgolette = false;

        for (int i = 0; i < riga.length(); i++) {
            char c = riga.charAt(i);
            if (c == '"') {
                traVirgolette = !traVirgolette;
            } else if (c == ',' && !traVirgolette) {
                campi.add(attuale.toString());
                attuale.setLength(0);
            } else {
                attuale.append(c);
            }
        }
        campi.add(attuale.toString());
        return campi.toArray(new String[0]);
    }
}