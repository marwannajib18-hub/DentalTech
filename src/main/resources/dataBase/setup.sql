-- ======================================================================================
-- SCRIPT D'INSTALLATION COMPLET - CABINET DENTAIRE (Version 4 - Full Auth)
-- Ajout login/password pour Medecin et Secretaire
-- ======================================================================================

-- 1. CREATION DE LA BASE DE DONNEES
CREATE DATABASE IF NOT EXISTS dentaldb;
USE dentaldb;

SET FOREIGN_KEY_CHECKS = 0;

-- 2. SUPPRESSION DES TABLES EXISTANTES
DROP TABLE IF EXISTS Notification;
DROP TABLE IF EXISTS Secretaire;
DROP TABLE IF EXISTS Medecin;
DROP TABLE IF EXISTS Admin;
DROP TABLE IF EXISTS Staff;
DROP TABLE IF EXISTS Role;
DROP TABLE IF EXISTS Revenues;
DROP TABLE IF EXISTS Charges;
DROP TABLE IF EXISTS SituationFinanciere;
DROP TABLE IF EXISTS Facture;
DROP TABLE IF EXISTS Certificat;
DROP TABLE IF EXISTS Prescription;
DROP TABLE IF EXISTS Ordonnance;
DROP TABLE IF EXISTS Consultation;
DROP TABLE IF EXISTS consultation_acte;
DROP TABLE IF EXISTS InterventionMedecin;
DROP TABLE IF EXISTS Acte;
DROP TABLE IF EXISTS Medicament;
DROP TABLE IF EXISTS DossierMedical;
DROP TABLE IF EXISTS FileAttente;
DROP TABLE IF EXISTS AgendaPatient;
DROP TABLE IF EXISTS RDV;
DROP TABLE IF EXISTS AgendaMedecin;
DROP TABLE IF EXISTS Antecedent;
DROP TABLE IF EXISTS Patient;
DROP TABLE IF EXISTS Utilisateur;
DROP TABLE IF EXISTS CabinetMedical;

SET FOREIGN_KEY_CHECKS = 1;

-- 3. CREATION DES TABLES

CREATE TABLE CabinetMedical (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    adresse TEXT,
    tel1 VARCHAR(20),
    description TEXT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE Role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    description TEXT
);

-- Admin
CREATE TABLE Admin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(100),
    prenom VARCHAR(100),
    email VARCHAR(255),
    adresse TEXT,
    tel VARCHAR(20),
    sexe VARCHAR(20),
    login VARCHAR(100),
    mot_de_passe VARCHAR(255),
    role_id BIGINT,
    cin VARCHAR(50),
    active BOOLEAN DEFAULT TRUE,
    cabinetId BIGINT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cabinetId) REFERENCES CabinetMedical(id)
);

-- Medecin (Added login, mot_de_passe, role_id, active)
CREATE TABLE Medecin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(100),
    prenom VARCHAR(100),
    email VARCHAR(255),
    adresse TEXT,
    telephone VARCHAR(20),
    sexe VARCHAR(20),
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    specialite VARCHAR(100),
    agenda_mensuel TEXT,
    login VARCHAR(100),
    mot_de_passe VARCHAR(255),
    role_id BIGINT,
    cin VARCHAR(50),
    active BOOLEAN DEFAULT TRUE,
    cabinetId BIGINT,
    FOREIGN KEY (cabinetId) REFERENCES CabinetMedical(id)
);

-- Secretaire (Added login, mot_de_passe, role_id, active)
CREATE TABLE Secretaire (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(100),
    prenom VARCHAR(100),
    email VARCHAR(255),
    adresse TEXT,
    telephone VARCHAR(20),
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    sexe VARCHAR(20),
    num_cnss VARCHAR(50),
    commission DECIMAL(10,2),
    login VARCHAR(100),
    mot_de_passe VARCHAR(255),
    role_id BIGINT,
    cin VARCHAR(50),
    active BOOLEAN DEFAULT TRUE,
    cabinetId BIGINT,
    FOREIGN KEY (cabinetId) REFERENCES CabinetMedical(id)
);

-- Staff (Added)
CREATE TABLE Staff (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(100),
    prenom VARCHAR(100),
    email VARCHAR(255),
    adresse TEXT,
    tel VARCHAR(20),
    sexe VARCHAR(20),
    login VARCHAR(100),
    mot_de_passe VARCHAR(255),
    role_id BIGINT,
    date_derniere_connexion DATE,
    date_naissance DATE,
    cin VARCHAR(50),
    salaire DECIMAL(10,2),
    prime DECIMAL(10,2),
    date_embauche DATE,
    date_depart DATE,
    active BOOLEAN DEFAULT TRUE,
    cabinetId BIGINT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cabinetId) REFERENCES CabinetMedical(id)
);

CREATE TABLE Patient (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(255),
    telephone VARCHAR(20),
    adresse TEXT,
    dateNaissance DATE,
    dateCreation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    cabinetId BIGINT,
    FOREIGN KEY (cabinetId) REFERENCES CabinetMedical(id)
);

CREATE TABLE Antecedent (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patientId BIGINT,
    nom VARCHAR(255) NOT NULL,
    categorie ENUM('MEDICAL','CHIRURGICAL','ALLERGIE','HABITUDE_VIE'),
    niveauRisque ENUM('FAIBLE','MODERE','ELEVE'),
    FOREIGN KEY (patientId) REFERENCES Patient(id)
);

CREATE TABLE AgendaMedecin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    medecinId BIGINT,
    date DATE NOT NULL,
    heureDebut TIME,
    heureFin TIME,
    disponible BOOLEAN DEFAULT TRUE,
    cabinetId BIGINT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (medecinId) REFERENCES Medecin(id),
    FOREIGN KEY (cabinetId) REFERENCES CabinetMedical(id)
);

CREATE TABLE RDV (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patientId BIGINT,
    medecinId BIGINT,
    dateHeure TIMESTAMP NOT NULL,
    statut ENUM('PLANIFIE','ANNULE','TERMINE') DEFAULT 'PLANIFIE',
    motif TEXT,
    noteRdvMedecin TEXT,
    cabinetId BIGINT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patientId) REFERENCES Patient(id),
    FOREIGN KEY (cabinetId) REFERENCES CabinetMedical(id)
);

CREATE TABLE AgendaPatient (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patientId BIGINT,
    rdvId BIGINT,
    date DATE NOT NULL,
    heure TIME NOT NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patientId) REFERENCES Patient(id),
    FOREIGN KEY (rdvId) REFERENCES RDV(id)
);

CREATE TABLE FileAttente (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patientId BIGINT,
    position INT NOT NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patientId) REFERENCES Patient(id)
);

CREATE TABLE DossierMedical (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patientId BIGINT UNIQUE,
    dateCreation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notesInitiales TEXT,
    cabinetId BIGINT,
    FOREIGN KEY (patientId) REFERENCES Patient(id),
    FOREIGN KEY (cabinetId) REFERENCES CabinetMedical(id)
);

CREATE TABLE Acte (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(255) NOT NULL,
    description TEXT,
    typeActe VARCHAR(100),
    tarifBase DECIMAL(10,2),
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE InterventionMedecin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patientId BIGINT,
    utilisateurId BIGINT, 
    dateIntervention TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    typeIntervention VARCHAR(100),
    description TEXT,
    prixDePatient DECIMAL(10,2),
    nombDelit INT,
    FOREIGN KEY (patientId) REFERENCES Patient(id)
);

CREATE TABLE Consultation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patientId BIGINT,
    utilisateurId BIGINT, 
    dateConsultation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    diagnostic TEXT,
    traitement TEXT,
    statut ENUM('TERMINEE','EN_COURS','ANNULEE'),
    observationMedecin TEXT,
    interventionMedecinId BIGINT,
    FOREIGN KEY (patientId) REFERENCES Patient(id),
    FOREIGN KEY (interventionMedecinId) REFERENCES InterventionMedecin(id)
);

CREATE TABLE consultation_acte (
    consultation_id BIGINT,
    acte_id BIGINT,
    prix_pratique DECIMAL(10,2),
    note TEXT,
    PRIMARY KEY (consultation_id, acte_id),
    FOREIGN KEY (consultation_id) REFERENCES Consultation(id) ON DELETE CASCADE,
    FOREIGN KEY (acte_id) REFERENCES Acte(id)
);

CREATE TABLE Medicament (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(255) NOT NULL,
    laboratoire VARCHAR(255),
    dosage VARCHAR(100),
    presentation VARCHAR(100),
    typeDosage VARCHAR(50),
    forme VARCHAR(50),
    remboursable BOOLEAN DEFAULT FALSE,
    posologie TEXT,
    description TEXT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE Ordonnance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patientId BIGINT,
    utilisateurId BIGINT, 
    consultationId BIGINT,
    dateOrdonnance TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patientId) REFERENCES Patient(id),
    FOREIGN KEY (consultationId) REFERENCES Consultation(id)
);

CREATE TABLE Prescription (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ordonnanceId BIGINT,
    medicamentId BIGINT,
    patientId BIGINT,
    utilisateurId BIGINT, 
    datePrescription TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    description TEXT,
    frequence INT,
    dureeEnJours INT,
    FOREIGN KEY (ordonnanceId) REFERENCES Ordonnance(id),
    FOREIGN KEY (medicamentId) REFERENCES Medicament(id),
    FOREIGN KEY (patientId) REFERENCES Patient(id)
);

CREATE TABLE Certificat (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patientId BIGINT,
    utilisateurId BIGINT,
    consultationId BIGINT,
    dateEmission TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    typeCertificat VARCHAR(100),
    dureeEnJours INT,
    motif TEXT,
    FOREIGN KEY (patientId) REFERENCES Patient(id),
    FOREIGN KEY (consultationId) REFERENCES Consultation(id)
);

CREATE TABLE Facture (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patientId BIGINT,
    numeroFacture VARCHAR(50) UNIQUE,
    dateFacture TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    montantTotal DECIMAL(10,2) NOT NULL,
    totalPaye DECIMAL(10,2) DEFAULT 0,
    reste DECIMAL(10,2),
    estPayee BOOLEAN DEFAULT FALSE,
    statut VARCHAR(50) DEFAULT 'En attente',
    cabinetId BIGINT,
    FOREIGN KEY (patientId) REFERENCES Patient(id),
    FOREIGN KEY (cabinetId) REFERENCES CabinetMedical(id)
);

CREATE TABLE SituationFinanciere (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patientId BIGINT UNIQUE,
    totalDesActes DECIMAL(10,2) DEFAULT 0,
    totalePaye DECIMAL(10,2) DEFAULT 0,
    credit DECIMAL(10,2) DEFAULT 0,
    statut ENUM('SAIN','EN_RETARD','CRITIQUE') DEFAULT 'SAIN',
    observation TEXT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (patientId) REFERENCES Patient(id)
);

CREATE TABLE Charges (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cabinetId BIGINT,
    utilisateurId BIGINT,
    titre VARCHAR(255) NOT NULL,
    description TEXT,
    montant DECIMAL(10,2) NOT NULL,
    date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cabinetId) REFERENCES CabinetMedical(id)
);

CREATE TABLE Revenues (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cabinetId BIGINT,
    factureId BIGINT,
    utilisateurId BIGINT,
    titre VARCHAR(255) NOT NULL,
    description TEXT,
    montant DECIMAL(10,2) NOT NULL,
    date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cabinetId) REFERENCES CabinetMedical(id),
    FOREIGN KEY (factureId) REFERENCES Facture(id)
);

CREATE TABLE Notification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    userId BIGINT, 
    message TEXT NOT NULL,
    lue BOOLEAN DEFAULT FALSE,
    dateEnvoi TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. INSERTION DES DONNEES (SEED)

INSERT INTO CabinetMedical (nom, email, adresse, tel1, description)
VALUES
('Cabinet Dentaire Sourire', 'contact@sourire.ma', 'Rue Hassan II, Rabat', '0537123456', 'Cabinet moderne');

INSERT INTO Role (nom, description) VALUES
('ADMIN', 'Administrateur du système'),
('MEDECIN', 'Médecin du cabinet'),
('SECRETAIRE', 'Secrétaire du cabinet'),
('STAFF', 'Personnel du cabinet');

-- Admin (Seed)
INSERT INTO Admin (nom, prenom, email, adresse, tel, sexe, login, mot_de_passe, role_id, active, cabinetId)
VALUES 
('Admin', 'Systeme', 'admin@sourire.ma', 'Rabat', '06000000', 'HOMME', 'admin', 'Admin@2025', 1, TRUE, 1);

-- Medecin (Seed)
INSERT INTO Medecin (nom, prenom, email, adresse, telephone, specialite, agenda_mensuel, login, mot_de_passe, role_id, cabinetId) 
VALUES
('Bennani', 'Fatima', 'dr.bennani@sourire.ma', 'Casablanca', '0611223344', 'Dentiste', 'Plein temps', 'dr.fatima', 'Medecin@2025', 2, 1),
('Tazi', 'Karim', 'dr.tazi@sourire.ma', 'Rabat', '0655667788', 'Orthodontiste', 'Partiel', 'dr.karim', 'Medecin@2025', 2, 1);

-- Secretaire (Seed)
INSERT INTO Secretaire (nom, prenom, email, adresse, telephone, sexe, num_cnss, commission, login, mot_de_passe, role_id, cabinetId)
VALUES
('Idrissi', 'Laila', 'secretaire@sourire.ma', 'Salé', '0699887766', 'FEMME', 'CNSS-1122', 200.0, 'sec.laila', 'Sec@2025', 3, 1);



INSERT INTO Patient (nom, prenom, email, telephone, adresse, dateNaissance, cabinetId)
VALUES
('Amrani', 'Youssef', 'youssef.amrani@email.com', '0601234567', 'Rabat', '1995-06-15', 1),
('Chakir', 'Samira', 'samira.chakir@email.com', '0612345678', 'Casablanca', '1998-03-20', 1);

INSERT INTO Antecedent (patientId, nom, categorie, niveauRisque)
VALUES
(1, 'Diabète', 'MEDICAL', 'MODERE'),
(2, 'Allergie aux antibiotiques', 'ALLERGIE', 'ELEVE');

INSERT INTO AgendaMedecin (medecinId, date, heureDebut, heureFin, cabinetId)
VALUES
(1, '2025-01-15', '09:00:00', '12:00:00', 1),
(2, '2025-01-15', '13:00:00', '17:00:00', 1);

INSERT INTO RDV (patientId, medecinId, dateHeure, statut, motif, cabinetId)
VALUES
(1, 1, '2025-01-15 10:00:00', 'PLANIFIE', 'Contrôle dentaire', 1),
(2, 2, '2025-01-15 11:00:00', 'PLANIFIE', 'Détartrage', 1);

INSERT INTO AgendaPatient (patientId, rdvId, date, heure)
VALUES
(1, 1, '2025-01-15', '10:00:00'),
(2, 2, '2025-01-15', '11:00:00');

INSERT INTO FileAttente (patientId, position)
VALUES
(1, 1),
(2, 2);

INSERT INTO DossierMedical (patientId, notesInitiales, cabinetId)
VALUES
(1, 'Patient régulier, historique dentaire normal', 1),
(2, 'Sensibilité dentaire, traitement en cours', 1);

INSERT INTO Acte (nom, description, typeActe, tarifBase)
VALUES
('Détartrage', 'Nettoyage complet des dents', 'PREVENTIF', 200.00),
('Extraction', 'Extraction dentaire simple', 'CHIRURGICAL', 500.00);

INSERT INTO InterventionMedecin (patientId, utilisateurId, typeIntervention, description, prixDePatient)
VALUES
(1, 1, 'Détartrage', 'Nettoyage complet', 200.00),
(2, 2, 'Extraction', 'Extraction molaire', 500.00);

INSERT INTO Consultation (patientId, utilisateurId, diagnostic, traitement, statut, interventionMedecinId)
VALUES
(1, 1, 'Dents propres', 'Brossage quotidien', 'TERMINEE', 1),
(2, 2, 'Molaire cariée', 'Extraction nécessaire', 'TERMINEE', 2);

INSERT INTO Medicament (nom, laboratoire, dosage, presentation, typeDosage, forme)
VALUES
('Paracétamol', 'LabA', '500mg', 'Comprimé', 'Oral', 'Comprimé'),
('Amoxicilline', 'LabB', '250mg', 'Comprimé', 'Oral', 'Comprimé');

INSERT INTO Ordonnance (patientId, utilisateurId, consultationId)
VALUES
(1, 1, 1),
(2, 2, 2);

INSERT INTO Prescription (ordonnanceId, medicamentId, patientId, utilisateurId, frequence, dureeEnJours)
VALUES
(1, 1, 1, 1, 3, 5),
(2, 2, 2, 2, 2, 7);

INSERT INTO Certificat (patientId, utilisateurId, consultationId, typeCertificat, dureeEnJours)
VALUES
(1, 1, 1, 'Travail', 3),
(2, 2, 2, 'Sport', 7);

INSERT INTO Facture (patientId, numeroFacture, montantTotal, totalPaye, reste, cabinetId)
VALUES
(1, 'FAC001', 200.00, 200.00, 0.00, 1),
(2, 'FAC002', 500.00, 200.00, 300.00, 1);

INSERT INTO SituationFinanciere (patientId, totalDesActes, totalePaye, credit, statut)
VALUES
(1, 200.00, 200.00, 0.00, 'SAIN'),
(2, 500.00, 200.00, 0.00, 'EN_RETARD');

INSERT INTO Charges (cabinetId, utilisateurId, titre, montant)
VALUES
(1, 3, 'Achat matériel', 1000.00),
(1, 3, 'Entretien', 500.00);

INSERT INTO Revenues (cabinetId, factureId, utilisateurId, titre, montant)
VALUES
(1, 1, 1, 'Paiement patient Youssef', 200.00),
(1, 2, 2, 'Paiement patient Samira', 200.00);

INSERT INTO Notification (userId, message, lue) VALUES
(1, 'Bienvenue dans le système!', FALSE),
(1, 'Vous avez un nouveau RDV demain', FALSE),
(2, 'Votre agenda a été mis à jour', TRUE),
(3, 'Nouvelle tâche assignée', FALSE);
