package cinemax;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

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

        int etaMinima = proiezione.getFilm().getEtaMinima();
        if (etaMinima > 0 && cliente.getDataNascita() != null) {
            int etaCliente = Period.between(cliente.getDataNascita(), LocalDate.now()).getYears();
            if (etaCliente < etaMinima) {
                return false;
            }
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
     * Modifica una prenotazione esistente assegnandola a una nuova proiezione,
     * a patto che sia la vecchia che la nuova data siano future e ci siano posti disponibili.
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

        int etaMinima = nuovaProiezione.getFilm().getEtaMinima();
        if (etaMinima > 0 && cliente.getDataNascita() != null) {
            int etaCliente = Period.between(cliente.getDataNascita(), LocalDate.now()).getYears();
            if (etaCliente < etaMinima) {
                return false;
            }
        }

        int postiRichiesti = prenotazione.getNumeroPosti();
        int postiDisponibili = getPostiDisponibili(nuovaProiezione);
        if (prenotazione.getProiezione().equals(nuovaProiezione)) {
            postiDisponibili += postiRichiesti;
        }

        if (postiRichiesti > postiDisponibili) {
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

    public List<Prenotazione> getPrenotazioniOdierne() {
        List<Prenotazione> risultato = new ArrayList<>();
        LocalDate oggi = LocalDate.now();
        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione().getDataOra().toLocalDate().equals(oggi)) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    public List<Prenotazione> cercaPerCliente(String nominativo) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (nominativo == null || nominativo.isBlank()) {
            return risultato;
        }
        String query = nominativo.toLowerCase().trim();
        for (Prenotazione p : prenotazioni) {
            String nomeCompleto = (p.getCliente().getNome() + " " + p.getCliente().getCognome()).toLowerCase();
            String cognomeNome = (p.getCliente().getCognome() + " " + p.getCliente().getNome()).toLowerCase();
            if (nomeCompleto.contains(query) || cognomeNome.contains(query)) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    public List<Prenotazione> cercaPerTitoloFilm(String titolo) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (titolo == null || titolo.isBlank()) {
            return risultato;
        }
        for (Prenotazione p : prenotazioni) {
            if (p.getProiezione().getFilm().titoloContiene(titolo)) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    public List<Prenotazione> cercaPerIntervalloDate(LocalDateTime inizio, LocalDateTime fine) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            LocalDateTime dataProiezione = p.getProiezione().getDataOra();
            boolean valida = true;
            if (inizio != null && dataProiezione.isBefore(inizio)) {
                valida = false;
            }
            if (fine != null && dataProiezione.isAfter(fine)) {
                valida = false;
            }
            if (valida) {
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
        return Proiezione.CAPIENZA_SALA - getPostiOccupati(proiezione);
    }

    public void salvaPrenotazioni() {
        GestoreDati.salvaPrenotazioni("prenotazioni.csv", this.prenotazioni);
    }
}