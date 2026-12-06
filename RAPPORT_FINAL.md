# Rapport Détaillé du Projet DentalTech

Ce rapport technique détaille l'intégralité du développement de l'application **DentalTech**, une solution de gestion de cabinet dentaire multi-sites. Il couvre l'architecture, chaque module fonctionnel développé, les composants graphiques personnalisés, la structure de la base de données et les décisions techniques clés.

---

## 1. Vue d'Ensemble & Architecture

### 1.1 Architecture MVC
L'application respecte strictement le modèle **Modèle-Vue-Contrôleur** pour assurer maintenabilité et extensibilité :
-   **Model (Entities)** : Classes Java simples (POJO) représentant les tables de la BDD (ex: `Patient`, `Utilisateur`, `RDV`, `DossierMedical`).
-   **View (Vue)** : Classes Swing (`JPanel`, `JFrame`) gérant l'affichage. Aucune logique métier ne s'y trouve, seulement des appels aux contrôleurs. La vue est hautement personnalisée pour éviter le look "Swing" par défaut.
-   **Controller** : Interfaces et Implémentations (ex: `AgendaControllerImpl`) faisant le lien entre la Vue et le Repository. Ils gèrent la validation et les tâches asynchrones (`SwingWorker`) pour ne pas bloquer l'interface.
-   **Repository (DAO)** : Gère toutes les requêtes SQL (JDBC) pour la persistance des données.

### 1.2 Technologies
-   **Java Swing** : Interface graphique riche.
-   **MySQL** : SGBD relationnel.
-   **JDBC** : Connectivité base de données native pour la performance.
-   **BCrypt** : Sécurité et hachage des mots de passe.
-   **Lombok** : Réduction du code boilerplate.
-   **Multi-Tenancy** : Architecture conçue pour supporter plusieurs cabinets au sein de la même base de données (colonne `cabinetId`).

---

## 2. Modules Fonctionnels Développés

### 2.1 Module d'Authentification (Sécurité)
Point d'entrée sécurisé.
-   **Fonctionnalités** : Login, Logout, Session utilisateur.
-   **Sécurité** : Vérification des hash BCrypt.
-   **Redirection** : Routage automatique vers le Dashboard approprié (Admin, Médecin, Secrétaire).
-   **Design** : Interface moderne sans bordure ("Undecorated") avec support du déplacement de fenêtre.

### 2.2 Tableaux de Bord (Dashboards)
Trois vues personnalisées selon le rôle :
1.  **Admin** : Vue globale, gestion cabinets, utilisateurs, finances.
2.  **Médecin** : Agenda personnel, mes patients, dossiers médicaux.
3.  **Secrétaire** : Agenda global, accueil patients, caisse.

### 2.3 Module Gestion Multi-Cabinets
**Nouveauté Majeure** : L'application permet de gérer plusieurs cabinets médicaux.
-   **Panel Cabinets** : CRUD complet pour créer, modifier, supprimer des cabinets.
-   **User Association** : Chaque utilisateur est lié à un cabinet spécifique ou peut être administrateur global.
-   **Isolation des Données** : Toutes les requêtes (Patients, RDV, Finances) sont filtrées par `cabinetId` pour garantir l'étanchéité des données.

### 2.4 Module Dossiers Médicaux
Gestion clinique complète.
-   **Navigation** : Accessible depuis le menu latéral ou directement depuis la liste des patients ("Voir Dossier").
-   **Fonctionnalités** :
    -   Historique des consultations.
    -   Création de consultations avec actes médicaux multiples.
    -   Suivi des traitements.
-   **Intégration** : Lié aux modules Patient et Facturation.

### 2.5 Module Agenda
Le cœur opérationnel.
-   **Vues** : Liste des RDV filtrable par date et médecin.
-   **Actions** : Planification, Modification, Annulation, Validation (Marquer comme terminé).
-   **Logique** : Vérification des disponibilités et conflits horaires.

### 2.6 Module Caisse
Gestion financière.
-   **Double Vue** : Revenus vs Dépenses.
-   **Actions Rapides** : Édition et suppression en ligne (boutons dans le tableau).
-   **Calculs** : Totaux automatiques filtrés par période ou cabinet.

### 2.7 Module Utilisateurs & Patients
-   **Utilisateurs** : Gestion RH (Médecins, Secrétaires, Staff) avec rôles et permissions granulaires.
-   **Patients** : Fichiers patients complets (Infos, Mutuelle, Historique).

---

## 3. Design System (Interface Utilisateur)

L'application utilise un système de design cohérent nommé **"Dark Neon"**.
-   **Atmosphère** : Fond sombre texturé, composants semi-transparents (Glassmorphism).
-   **Typographie** : Police "Optima" pour l'élégance.
-   **Composants Custom** :
    -   `CustomTable` : Tableaux stylisés (headers sombres, sélection néon).
    -   `PillNavButton` : Boutons de navigation latéraux ergonomiques.
    -   `CustomTextField` : Champs de saisie intégrés au thème.

---

## 4. Structure de Données (Mise à jour)

La base de données a évolué pour supporter le multi-cabinet et les dossiers médicaux complets :
-   **`CabinetMedical`** : Nouvelle entité centrale.
-   **`DossierMedical`**, **`Consultation`**, **`Acte`** : Chaîne relationnelle clinique.
-   **`cabinetId`** : Clé étrangère ajoutée à toutes les tables majeures (`Patient`, `RDV`, `Facture`...).
-   **Conformité** : Noms de colonnes normalisés (camelCase vs snake_case gérés dans le Repository).

---

## 5. État du Projet
Le projet est **Terminé et Fonctionnel**.
-   Tous les modules sont interconnectés.
-   La base de données s'initialise automatiquement (`setup.sql`).
-   L'expérience utilisateur est fluide et moderne.

---
*Généré automatiquement par l'Assistant de Développement le 2026-01-17*
