# Gestion d'une Bibliothèque (Java)

Application de gestion de bibliothèque avec interface graphique Swing.

## Fonctionnalités
- Ajouter / modifier / supprimer des livres (ISBN, titre, auteur, genre, année)
- Emprunter un livre (nom de l'emprunteur, durée de 14 jours par défaut)
- Retourner un livre
- Recherche par titre, auteur, genre ou ISBN
- Détection automatique des livres en retard
- Bouton dédié pour lister les livres en retard
- Statistiques en temps réel (total, disponibles, empruntés, en retard)
- Sauvegarde automatique dans un fichier `bibliotheque.dat`
- Chargement automatique des données au démarrage

## Compiler et exécuter

```bash
javac -d bin src/*.java
java -cp bin GestionBibliotheque
```

## Structure du projet
```
GestionBibliotheque/
├── src/
│   ├── Livre.java               (modèle représentant un livre)
│   └── GestionBibliotheque.java (interface graphique principale)
├── bin/                          (généré après compilation)
└── README.md
```

## Notes techniques
- Les données sont sauvegardées automatiquement après chaque action
  (ajout, modification, suppression, emprunt, retour), et aussi à la fermeture.
- Le fichier `bibliotheque.dat` est créé au premier lancement, dans le dossier où
  vous exécutez la commande `java`.
- La durée d'emprunt par défaut est de 14 jours (modifiable dans la constante
  `DUREE_EMPRUNT_JOURS` du fichier `GestionBibliotheque.java`).
- Un livre est marqué "EN RETARD" automatiquement dès que la date du jour
  dépasse la date de retour prévue.

## Idées d'améliorations possibles
- Historique des emprunts passés
- Gestion de plusieurs exemplaires par livre
- Export de la liste des livres en CSV
- Système d'amendes pour les retards
