import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GestionBibliotheque extends JFrame {

    private List<Livre> livres;
    private static final String FICHIER_DONNEES = "bibliotheque.dat";
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final int DUREE_EMPRUNT_JOURS = 14;

    private DefaultTableModel modeleTable;
    private JTable table;
    private JTextField champRecherche;
    private JLabel labelStatistiques;

    private List<Livre> livresAffiches;
    private Livre livreSelectionne;

    public GestionBibliotheque() {
        super("Gestion d'une Bibliothèque");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1050, 620);
        setLocationRelativeTo(null);

        livres = chargerDonnees();
        livresAffiches = new ArrayList<>(livres);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                sauvegarderDonnees();
                System.exit(0);
            }
        });

        construireInterface();
        rafraichirTable();
    }

    private void construireInterface() {
        setLayout(new BorderLayout(10, 10));

        // ---------- Barre du haut : recherche ----------
        JPanel panneauHaut = new JPanel(new BorderLayout(10, 10));
        panneauHaut.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JLabel titre = new JLabel("Gestion d'une Bibliothèque", SwingConstants.LEFT);
        titre.setFont(new Font("SansSerif", Font.BOLD, 20));
        panneauHaut.add(titre, BorderLayout.WEST);

        JPanel panneauRecherche = new JPanel(new BorderLayout(5, 5));
        champRecherche = new JTextField();
        champRecherche.addActionListener(e -> rechercher());
        JButton boutonRechercher = new JButton("Rechercher");
        boutonRechercher.addActionListener(e -> rechercher());
        JButton boutonReinitialiserRecherche = new JButton("Réinitialiser");
        boutonReinitialiserRecherche.addActionListener(e -> {
            champRecherche.setText("");
            rechercher();
        });

        JPanel panneauBoutonsRecherche = new JPanel(new GridLayout(1, 2, 5, 0));
        panneauBoutonsRecherche.add(boutonRechercher);
        panneauBoutonsRecherche.add(boutonReinitialiserRecherche);

        panneauRecherche.add(new JLabel("Rechercher (titre, auteur, genre, ISBN) : "), BorderLayout.WEST);
        panneauRecherche.add(champRecherche, BorderLayout.CENTER);
        panneauRecherche.add(panneauBoutonsRecherche, BorderLayout.EAST);
        panneauRecherche.setPreferredSize(new Dimension(550, 30));

        panneauHaut.add(panneauRecherche, BorderLayout.EAST);
        add(panneauHaut, BorderLayout.NORTH);

        // ---------- Table centrale ----------
        modeleTable = new DefaultTableModel(new Object[]{
                "ISBN", "Titre", "Auteur", "Genre", "Année", "Statut", "Emprunté par", "Retour prévu"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(modeleTable);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) selectionnerLivre();
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ---------- Boutons d'action ----------
        JPanel panneauBoutons = new JPanel(new GridLayout(2, 3, 8, 8));
        panneauBoutons.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        JButton boutonAjouter = new JButton("Ajouter un livre");
        JButton boutonModifier = new JButton("Modifier");
        JButton boutonSupprimer = new JButton("Supprimer");
        JButton boutonEmprunter = new JButton("Emprunter");
        JButton boutonRetourner = new JButton("Retourner");
        JButton boutonEnRetard = new JButton("Voir les retards");

        boutonAjouter.addActionListener(e -> ajouterLivre());
        boutonModifier.addActionListener(e -> modifierLivre());
        boutonSupprimer.addActionListener(e -> supprimerLivre());
        boutonEmprunter.addActionListener(e -> emprunterLivre());
        boutonRetourner.addActionListener(e -> retournerLivre());
        boutonEnRetard.addActionListener(e -> afficherRetards());

        panneauBoutons.add(boutonAjouter);
        panneauBoutons.add(boutonModifier);
        panneauBoutons.add(boutonSupprimer);
        panneauBoutons.add(boutonEmprunter);
        panneauBoutons.add(boutonRetourner);
        panneauBoutons.add(boutonEnRetard);

        JPanel panneauBas = new JPanel(new BorderLayout());
        panneauBas.add(panneauBoutons, BorderLayout.CENTER);

        labelStatistiques = new JLabel(" ", SwingConstants.CENTER);
        labelStatistiques.setFont(new Font("SansSerif", Font.PLAIN, 13));
        labelStatistiques.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 10));
        panneauBas.add(labelStatistiques, BorderLayout.SOUTH);

        add(panneauBas, BorderLayout.SOUTH);

        // ---------- Menu ----------
        JMenuBar barreMenu = new JMenuBar();
        JMenu menuFichier = new JMenu("Fichier");
        JMenuItem itemSauvegarder = new JMenuItem("Sauvegarder");
        itemSauvegarder.addActionListener(e -> {
            sauvegarderDonnees();
            JOptionPane.showMessageDialog(this, "Données sauvegardées avec succès.");
        });
        JMenuItem itemQuitter = new JMenuItem("Quitter");
        itemQuitter.addActionListener(e -> {
            sauvegarderDonnees();
            System.exit(0);
        });
        menuFichier.add(itemSauvegarder);
        menuFichier.addSeparator();
        menuFichier.add(itemQuitter);
        barreMenu.add(menuFichier);
        setJMenuBar(barreMenu);
    }

    // ---------- Recherche ----------

    private void rechercher() {
        String texte = champRecherche.getText().trim().toLowerCase();
        if (texte.isEmpty()) {
            livresAffiches = new ArrayList<>(livres);
        } else {
            livresAffiches = new ArrayList<>();
            for (Livre l : livres) {
                if (l.getTitre().toLowerCase().contains(texte)
                        || l.getAuteur().toLowerCase().contains(texte)
                        || l.getGenre().toLowerCase().contains(texte)
                        || l.getIsbn().toLowerCase().contains(texte)) {
                    livresAffiches.add(l);
                }
            }
        }
        rafraichirTable();
    }

    private void afficherRetards() {
        List<Livre> enRetard = new ArrayList<>();
        for (Livre l : livres) {
            if (l.estEnRetard()) enRetard.add(l);
        }
        if (enRetard.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun livre en retard actuellement.", "Retards", JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder sb = new StringBuilder("Livres en retard :\n\n");
            for (Livre l : enRetard) {
                sb.append("- ").append(l.getTitre()).append(" (emprunté par ").append(l.getEmprunteurActuel())
                        .append(", retour prévu le ").append(l.getDateRetourPrevue().format(FORMAT_DATE)).append(")\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Livres en retard", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------- Gestion des livres ----------

    private void ajouterLivre() {
        JTextField champIsbn = new JTextField();
        JTextField champTitre = new JTextField();
        JTextField champAuteur = new JTextField();
        JTextField champGenre = new JTextField();
        JTextField champAnnee = new JTextField();

        Object[] message = {
                "ISBN :", champIsbn,
                "Titre :", champTitre,
                "Auteur :", champAuteur,
                "Genre :", champGenre,
                "Année de publication :", champAnnee
        };

        int resultat = JOptionPane.showConfirmDialog(this, message, "Ajouter un livre", JOptionPane.OK_CANCEL_OPTION);
        if (resultat == JOptionPane.OK_OPTION) {
            String isbn = champIsbn.getText().trim();
            String titreLivre = champTitre.getText().trim();
            String auteur = champAuteur.getText().trim();
            String genre = champGenre.getText().trim();

            if (isbn.isEmpty() || titreLivre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "L'ISBN et le titre sont obligatoires.", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            for (Livre l : livres) {
                if (l.getIsbn().equalsIgnoreCase(isbn)) {
                    JOptionPane.showMessageDialog(this, "Un livre avec cet ISBN existe déjà.", "Erreur", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            int annee;
            try {
                annee = Integer.parseInt(champAnnee.getText().trim());
            } catch (NumberFormatException ex) {
                annee = 0;
            }

            livres.add(new Livre(isbn, titreLivre, auteur, genre.isEmpty() ? "Non spécifié" : genre, annee));
            rechercher();
            sauvegarderDonnees();
        }
    }

    private void modifierLivre() {
        if (livreSelectionne == null) {
            avertirAucuneSelection();
            return;
        }

        JTextField champTitre = new JTextField(livreSelectionne.getTitre());
        JTextField champAuteur = new JTextField(livreSelectionne.getAuteur());
        JTextField champGenre = new JTextField(livreSelectionne.getGenre());
        JTextField champAnnee = new JTextField(String.valueOf(livreSelectionne.getAnnee()));

        Object[] message = {
                "Titre :", champTitre,
                "Auteur :", champAuteur,
                "Genre :", champGenre,
                "Année de publication :", champAnnee
        };

        int resultat = JOptionPane.showConfirmDialog(this, message, "Modifier le livre", JOptionPane.OK_CANCEL_OPTION);
        if (resultat == JOptionPane.OK_OPTION) {
            livreSelectionne.setTitre(champTitre.getText().trim());
            livreSelectionne.setAuteur(champAuteur.getText().trim());
            livreSelectionne.setGenre(champGenre.getText().trim());
            try {
                livreSelectionne.setAnnee(Integer.parseInt(champAnnee.getText().trim()));
            } catch (NumberFormatException ignored) {}

            rafraichirTable();
            sauvegarderDonnees();
        }
    }

    private void supprimerLivre() {
        if (livreSelectionne == null) {
            avertirAucuneSelection();
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(this,
                "Supprimer \"" + livreSelectionne.getTitre() + "\" de la bibliothèque ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            livres.remove(livreSelectionne);
            livreSelectionne = null;
            rechercher();
            sauvegarderDonnees();
        }
    }

    private void emprunterLivre() {
        if (livreSelectionne == null) {
            avertirAucuneSelection();
            return;
        }
        if (!livreSelectionne.isDisponible()) {
            JOptionPane.showMessageDialog(this, "Ce livre est déjà emprunté.", "Indisponible", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String emprunteur = JOptionPane.showInputDialog(this, "Nom de l'emprunteur :", "Emprunter un livre", JOptionPane.PLAIN_MESSAGE);
        if (emprunteur != null && !emprunteur.trim().isEmpty()) {
            livreSelectionne.emprunter(emprunteur.trim(), DUREE_EMPRUNT_JOURS);
            rafraichirTable();
            sauvegarderDonnees();
        }
    }

    private void retournerLivre() {
        if (livreSelectionne == null) {
            avertirAucuneSelection();
            return;
        }
        if (livreSelectionne.isDisponible()) {
            JOptionPane.showMessageDialog(this, "Ce livre n'est pas emprunté.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        livreSelectionne.retourner();
        rafraichirTable();
        sauvegarderDonnees();
    }

    private void selectionnerLivre() {
        int ligne = table.getSelectedRow();
        if (ligne >= 0 && ligne < livresAffiches.size()) {
            livreSelectionne = livresAffiches.get(ligne);
        }
    }

    private void avertirAucuneSelection() {
        JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre.", "Aucune sélection", JOptionPane.INFORMATION_MESSAGE);
    }

    // ---------- Rafraîchissement de l'affichage ----------

    private void rafraichirTable() {
        modeleTable.setRowCount(0);
        int disponibles = 0, empruntes = 0, enRetard = 0;

        for (Livre l : livresAffiches) {
            String statut = l.isDisponible() ? "Disponible" : (l.estEnRetard() ? "EN RETARD" : "Emprunté");
            String emprunteur = l.isDisponible() ? "-" : l.getEmprunteurActuel();
            String retour = l.isDisponible() ? "-" : l.getDateRetourPrevue().format(FORMAT_DATE);

            modeleTable.addRow(new Object[]{
                    l.getIsbn(), l.getTitre(), l.getAuteur(), l.getGenre(),
                    l.getAnnee() == 0 ? "-" : l.getAnnee(), statut, emprunteur, retour
            });
        }

        for (Livre l : livres) {
            if (l.isDisponible()) disponibles++;
            else { empruntes++; if (l.estEnRetard()) enRetard++; }
        }

        labelStatistiques.setText("Total : " + livres.size() + " livre(s)  |  Disponibles : " + disponibles
                + "  |  Empruntés : " + empruntes + "  |  En retard : " + enRetard);
    }

    // ---------- Persistance des données ----------

    @SuppressWarnings("unchecked")
    private List<Livre> chargerDonnees() {
        File fichier = new File(FICHIER_DONNEES);
        if (!fichier.exists()) return new ArrayList<>();

        try (ObjectInputStream flux = new ObjectInputStream(new FileInputStream(fichier))) {
            return (List<Livre>) flux.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this,
                    "Impossible de charger les données existantes :\n" + ex.getMessage(),
                    "Erreur de chargement", JOptionPane.ERROR_MESSAGE);
            return new ArrayList<>();
        }
    }

    private void sauvegarderDonnees() {
        try (ObjectOutputStream flux = new ObjectOutputStream(new FileOutputStream(FICHIER_DONNEES))) {
            flux.writeObject(livres);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Impossible de sauvegarder les données :\n" + ex.getMessage(),
                    "Erreur de sauvegarde", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            GestionBibliotheque app = new GestionBibliotheque();
            app.setVisible(true);
        });
    }
}
