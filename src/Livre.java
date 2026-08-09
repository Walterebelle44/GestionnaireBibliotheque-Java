import java.io.Serializable;
import java.time.LocalDate;

public class Livre implements Serializable {
    private static final long serialVersionUID = 1L;

    private String isbn;
    private String titre;
    private String auteur;
    private String genre;
    private int annee;
    private boolean disponible;
    private String emprunteurActuel;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;

    public Livre(String isbn, String titre, String auteur, String genre, int annee) {
        this.isbn = isbn;
        this.titre = titre;
        this.auteur = auteur;
        this.genre = genre;
        this.annee = annee;
        this.disponible = true;
    }

    public String getIsbn() { return isbn; }
    public String getTitre() { return titre; }
    public String getAuteur() { return auteur; }
    public String getGenre() { return genre; }
    public int getAnnee() { return annee; }
    public boolean isDisponible() { return disponible; }
    public String getEmprunteurActuel() { return emprunteurActuel; }
    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }

    public void setTitre(String titre) { this.titre = titre; }
    public void setAuteur(String auteur) { this.auteur = auteur; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setAnnee(int annee) { this.annee = annee; }

    public void emprunter(String emprunteur, int joursPourRetour) {
        this.disponible = false;
        this.emprunteurActuel = emprunteur;
        this.dateEmprunt = LocalDate.now();
        this.dateRetourPrevue = LocalDate.now().plusDays(joursPourRetour);
    }

    public void retourner() {
        this.disponible = true;
        this.emprunteurActuel = null;
        this.dateEmprunt = null;
        this.dateRetourPrevue = null;
    }

    public boolean estEnRetard() {
        if (disponible || dateRetourPrevue == null) return false;
        return LocalDate.now().isAfter(dateRetourPrevue);
    }

    @Override
    public String toString() {
        return titre + " - " + auteur + " (" + isbn + ")";
    }
}
