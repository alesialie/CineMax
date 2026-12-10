package cinemax;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestisce le prenotazioni dei clienti e le ricerche da parte dei bigliettai.
 *
 * @author Ranya El Kachtaoui - Matricola: 761627 - Sede: VA
 */
public class GestorePrenotazioni {

    private final List<Prenotazione> prenotazioni;

    public GestorePrenotazioni() {
        this.prenotazioni = new ArrayList<>();
    }

    public GestorePrenotazioni(List<Prenotazione> prenotazioni) {
        this.prenotazioni = (prenotazioni != null) ? new ArrayList<>(prenotazioni) : new ArrayList<>();
    }

    public List<Prenotazione> getPrenotazioni() {
        return new ArrayList<>(prenotazioni);
    }

    // ==================== Gestione Prenotazioni (Cliente) ====================

    public boolean effettuaPrenotazione(String codice, Utente cliente, Proiezione proiezione, int numeroPosti) {
        if (codice == null || codice.trim().isEmpty() || cliente == null || proiezione == null || numeroPosti <= 0) {
            return false;
        }

        if (cliente.getRuolo() != Ruolo.CLIENTE) {
            return false;
        }

        if (proiezione.getDataOra().isBefore(LocalDateTime.now())) {
            return false;
        }

        if (cercaPerCodice(codice) != null) {
            return false;
        }

        int postiDisponibili = getPostiDisponibili(proiezione);
        if (numeroPosti > postiDisponibili) {
            return false;
        }

        Prenotazione nuovaPrenotazione = new Prenotazione(codice, cliente, proiezione, numeroPosti);
        return prenotazioni.add(nuovaPrenotazione);
    }

    /**
     * [AGGIUNTA] Modifica (cambio proiezione/data) di una prenotazione esistente,
     * a patto che sia la vecchia che la nuova data siano successive alla data odierna
     * e che ci siano abbastanza posti disponibili nella nuova proiezione.
     */
    public boolean modificaPrenotazione(Utente cliente, Prenotazione prenotazione, Proiezione nuovaProiezione) {
        if (cliente == null || prenotazione == null || nuovaProiezione == null) {
            return false;
        }

        if (!prenotazioni.contains(prenotazione) || !prenotazione.getCliente().equals(cliente)) {
            return false;
        }

        LocalDateTime adesso = LocalDateTime.now();
        if (prenotazione.getProiezione().getDataOra().isBefore(adesso) || nuovaProiezione.getDataOra().isBefore(adesso)) {
            return false;
        }

        if (prenotazione.getProiezione().equals(nuovaProiezione)) {
            return false;
        }

        if (prenotazione.getNumeroPosti() > getPostiDisponibili(nuovaProiezione)) {
            return false;
        }

        prenotazione.setProiezione(nuovaProiezione);
        return true;
    }

    public boolean annullaPrenotazione(Utente utente, Prenotazione prenotazione) {
        if (utente == null || prenotazione == null || !prenotazioni.contains(prenotazione)) {
            return false;
        }

        boolean eProprietario = prenotazione.getCliente().equals(utente);
        boolean eProiezionista = utente.getRuolo() == Ruolo.PROIEZIONISTA;

        if (!eProprietario && !eProiezionista) {
            return false;
        }

        if (prenotazione.getProiezione().getDataOra().isBefore(LocalDateTime.now())) {
            return false;
        }

        return prenotazioni.remove(prenotazione);
    }

    // ==================== Consultazione e Ricerca (Cliente & Bigliettaio) ====================

    public Prenotazione cercaPerCodice(String codice) {
        if (codice == null) {
            return null;
        }
        for (Prenotazione p : prenotazioni) {
            if (p.getCodice().equalsIgnoreCase(codice)) {
                return p;
            }
        }
        return null;
    }

    /**
     * [AGGIUNTA] Ricerca prenotazioni per nome e/o cognome del cliente (bigliettaio).
     */
    public List<Prenotazione> cercaPerCliente(String nome, String cognome) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            Utente c = p.getCliente();
            if (c == null) continue;

            boolean matchNome = (nome == null || nome.isBlank()) ||
                    c.getNome().toLowerCase().contains(nome.trim().toLowerCase());
            boolean matchCognome = (cognome == null || cognome.isBlank()) ||
                    c.getCognome().toLowerCase().contains(cognome.trim().toLowerCase());

            if (matchNome && matchCognome) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    /**
     * [AGGIUNTA] Ricerca prenotazioni per titolo (anche parziale) del film (bigliettaio).
     */
    public List<Prenotazione> cercaPerTitoloFilm(String titolo) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (titolo == null || titolo.isBlank()) {
            return getPrenotazioni();
        }
        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione() != null && p.getProiezione().getFilm() != null &&
                    p.getProiezione().getFilm().titoloContiene(titolo.trim())) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    /**
     * [AGGIUNTA] Ricerca prenotazioni per intervallo di date (bigliettaio).
     */
    public List<Prenotazione> cercaPerIntervalloDate(LocalDateTime inizio, LocalDateTime fine) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione() == null || p.getProiezione().getDataOra() == null) continue;
            LocalDateTime dataProiezione = p.getProiezione().getDataOra();

            boolean ok = true;
            if (inizio != null && dataProiezione.isBefore(inizio)) {
                ok = false;
            }
            if (fine != null && dataProiezione.isAfter(fine)) {
                ok = false;
            }
            if (ok) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    /**
     * [AGGIUNTA] Restituisce le prenotazioni relative alle proiezioni della data odierna (bigliettaio).
     */
    public List<Prenotazione> getPrenotazioniOdierne() {
        List<Prenotazione> risultato = new ArrayList<>();
        LocalDate oggi = LocalDate.now();
        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione() != null && p.getProiezione().getDataOra() != null &&
                    p.getProiezione().getDataOra().toLocalDate().equals(oggi)) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    public List<Prenotazione> getPrenotazioniPerUtente(Utente cliente) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (cliente == null) {
            return risultato;
        }

        for (Prenotazione p : prenotazioni) {
            if (p.getCliente().equals(cliente)) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    public List<Prenotazione> getPrenotazioniPerProiezione(Proiezione proiezione) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (proiezione == null) {
            return risultato;
        }

        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione().equals(proiezione)) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    public boolean haPrenotazioni(Proiezione proiezione) {
        if (proiezione == null) {
            return false;
        }
        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione().equals(proiezione)) {
                return true;
            }
        }
        return false;
    }

    public int getPostiOccupati(Proiezione proiezione) {
        if (proiezione == null) {
            return 0;
        }

        int totaleOccupati = 0;
        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione().equals(proiezione)) {
                totaleOccupati += p.getNumeroPosti();
            }
        }
        return totaleOccupati;
    }

    public int getPostiDisponibili(Proiezione proiezione) {
        if (proiezione == null) {
            return 0;
        }
        // [MODIFICA] Usa la costante centralizzata di Proiezione
        return Proiezione.CAPIENZA_SALA - getPostiOccupati(proiezione);
    }

    public void salvaPrenotazioni() {
        GestoreDati.salvaPrenotazioni("prenotazioni.csv", this.prenotazioni);
    }
}