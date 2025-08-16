package app2;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.ArrayList;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

public class GestionnaireNotes {
    private static final String FICHIER_NOTES = "notes.json";
    private Map<String, List<Note>> notesParEtudiant = new HashMap<>();
    private Gson gson;
    private static GestionnaireNotes instance;

    public static class Note {
        private String matiere;
        private double valeur;
        private String date;
        private String professeur;
        private String etudiant;

        public Note(String etudiant,String matiere, double valeur, String professeur) {
        	this.etudiant = etudiant;
            this.matiere = matiere;
            this.valeur = valeur;
            this.professeur = professeur;
            this.date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }

        // Getters
        public String getMatiere() { return matiere; }
        public double getValeur() { return valeur; }
        public String getDate() { return date; }
        public String getProfesseur() { return professeur; }
        // Ajouter ce getter
        public String getEtudiant() { return etudiant;}
        

        // Setters
        public void setValeur(double valeur) { this.valeur = valeur; }
        public void setMatiere(String matiere) { this.matiere = matiere; }
        public void setProfesseur(String professeur) { this.professeur = professeur; }

        @Override
        public String toString() {
            return String.format("%s: %.2f/20 (Prof: %s, Date: %s)",
                matiere, valeur, professeur, date.substring(0, 16));
        }

        public String toFormattedString() {
            String couleur = valeur >= 16 ? "🟢" : valeur >= 14 ? "🟡" : valeur >= 10 ? "🟠" : "🔴";
            return String.format("%s %s: %.2f/20 - %s (%s)",
                couleur, matiere, valeur, professeur, date.substring(0, 10));
        }
    }

    private GestionnaireNotes() {
        gson = new GsonBuilder().setPrettyPrinting().create();
        chargerNotes();
    }

    public static synchronized GestionnaireNotes getInstance() {
        if (instance == null) {
            instance = new GestionnaireNotes();
        }
        return instance;
    }

    public synchronized void ajouterNote(String etudiant, String matiere, double valeur, String professeur) {
        if (etudiant == null || etudiant.trim().isEmpty()) {
            throw new IllegalArgumentException("Nom de l'étudiant requis");
        }
        if (matiere == null || matiere.trim().isEmpty()) {
            throw new IllegalArgumentException("Matière requise");
        }
        if (valeur < 0 || valeur > 20) {
            throw new IllegalArgumentException("La note doit être entre 0 et 20");
        }

        notesParEtudiant.computeIfAbsent(etudiant.trim(), k -> new ArrayList<>())
                       .add(new Note(etudiant,matiere.trim(), valeur, professeur));
        sauvegarderNotes();
        System.out.println("Note ajoutée: " + etudiant + " - " + matiere + " - " + valeur);
    }

    public synchronized boolean modifierNote(String etudiant, String matiere, double nouvelleValeur) {
        List<Note> notes = obtenirNotes(etudiant);
        for (Note note : notes) {
            if (note.getMatiere().equalsIgnoreCase(matiere)) {
                note.setValeur(nouvelleValeur);
                sauvegarderNotes();
                return true;
            }
        }
        return false;
    }

    public synchronized boolean supprimerNote(String etudiant, String matiere) {
        List<Note> notes = obtenirNotes(etudiant);
        boolean removed = notes.removeIf(note -> note.getMatiere().equalsIgnoreCase(matiere));
        if (removed) {
            sauvegarderNotes();
        }
        return removed;
    }

    public List<Note> obtenirNotes(String etudiant) {
        return notesParEtudiant.getOrDefault(etudiant, new ArrayList<>());
    }

    public double calculerMoyenne(String etudiant) {
        List<Note> notes = obtenirNotes(etudiant);
        if (notes.isEmpty()) {
			return 0.0;
		}
        return notes.stream()
                   .mapToDouble(Note::getValeur)
                   .average()
                   .orElse(0.0);
    }

    public List<String> obtenirEtudiantsARisque(double seuil) {
        return notesParEtudiant.keySet().stream()
                              .filter(etudiant -> calculerMoyenne(etudiant) < seuil)
                              .collect(Collectors.toList());
    }

    public Set<String> obtenirTousEtudiants() {
        return new HashSet<>(notesParEtudiant.keySet());
    }

    public Set<String> obtenirToutesMatieres() {
        return notesParEtudiant.values().stream()
                              .flatMap(List::stream)
                              .map(Note::getMatiere)
                              .collect(Collectors.toSet());
    }

    public Map<String, Double> obtenirStatistiquesGlobales() {
        Map<String, Double> stats = new HashMap<>();

        if (notesParEtudiant.isEmpty()) {
            stats.put("nombreEtudiants", 0.0);
            stats.put("moyenneGlobale", 0.0);
            stats.put("tauxReussite", 0.0);
            return stats;
        }

        double moyenneGlobale = notesParEtudiant.keySet().stream()
                                               .mapToDouble(this::calculerMoyenne)
                                               .average()
                                               .orElse(0.0);

        long etudiantsReussis = notesParEtudiant.keySet().stream()
                                               .mapToDouble(this::calculerMoyenne)
                                               .mapToLong(moyenne -> moyenne >= 10 ? 1 : 0)
                                               .sum();

        stats.put("nombreEtudiants", (double) notesParEtudiant.size());
        stats.put("moyenneGlobale", moyenneGlobale);
        stats.put("tauxReussite", (etudiantsReussis * 100.0) / notesParEtudiant.size());
        stats.put("nombreNotes", (double) notesParEtudiant.values().stream()
                                                         .mapToInt(List::size)
                                                         .sum());

        return stats;
    }

    public Map<String, List<String>> obtenirNotesParMatiere() {
        Map<String, List<String>> notesParMatiere = new HashMap<>();

        for (Map.Entry<String, List<Note>> entry : notesParEtudiant.entrySet()) {
            String etudiant = entry.getKey();
            for (Note note : entry.getValue()) {
                notesParMatiere.computeIfAbsent(note.getMatiere(), k -> new ArrayList<>())
                              .add(etudiant + ": " + note.getValeur());
            }
        }

        return notesParMatiere;
    }

    private synchronized void sauvegarderNotes() {
        try (FileWriter writer = new FileWriter(FICHIER_NOTES)) {
            gson.toJson(notesParEtudiant, writer);
            System.out.println("Données sauvegardées avec succès dans " + FICHIER_NOTES);
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void chargerNotes() {
        File fichier = new File(FICHIER_NOTES);
        if (!fichier.exists()) {
            System.out.println("Fichier de notes non trouvé, création d'un nouveau.");
            notesParEtudiant = new HashMap<>();
            return;
        }

        try (FileReader reader = new FileReader(FICHIER_NOTES)) {
            Type type = new TypeToken<Map<String, List<Note>>>(){}.getType();
            Map<String, List<Note>> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                notesParEtudiant = loaded;
                System.out.println("Données chargées: " + loaded.size() + " étudiants");
            } else {
                notesParEtudiant = new HashMap<>();
            }
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement: " + e.getMessage());
            notesParEtudiant = new HashMap<>();
        }
    }

    public void reinitialiser() {
        notesParEtudiant.clear();
        sauvegarderNotes();
    }

    public boolean etudiantExiste(String etudiant) {
        return notesParEtudiant.containsKey(etudiant);
    }

    public boolean noteExiste(String etudiant, String matiere) {
        List<Note> notes = obtenirNotes(etudiant);
        return notes.stream().anyMatch(note -> note.getMatiere().equalsIgnoreCase(matiere));
    }
}