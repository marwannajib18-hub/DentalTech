package ma.project.dentalTech.repository.modules.patient.impl;

import ma.project.dentalTech.entities.patient.Patient;
import ma.project.dentalTech.entities.enums.Assurance;
import ma.project.dentalTech.entities.enums.Sexe;
import ma.project.dentalTech.repository.common.RepositoryChecks;
import ma.project.dentalTech.repository.modules.patient.api.PatientRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientRepositoryImpl implements PatientRepository {

    private Connection connection;

    public PatientRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Patient save(Patient patient) {
        if (patient.getCabinetId() == null) {
            patient.setCabinetId(1L);
        }

        String sql = """
                INSERT INTO Patient
                (nom, prenom, adresse, telephone, email, dateNaissance, dateCreation, cabinetId)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, patient.getNom());
            ps.setString(2, patient.getPrenom());
            ps.setString(3, patient.getAdresse());
            ps.setString(4, patient.getTelephone());
            ps.setString(5, patient.getEmail());
            ps.setDate(6, Date.valueOf(patient.getDateNaissance()));
            ps.setTimestamp(7, Timestamp.valueOf(patient.getDateCreation()));
            ps.setObject(8, patient.getCabinetId());

            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucun patient n'a ete insere");

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                patient.setId(rs.getLong(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Impossible d'enregistrer le patient", e);
        }
        return patient;
    }

    @Override
    public Patient findById(Long id) {
        String sql = "SELECT * FROM Patient WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapToPatient(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Patient> findAll() {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM Patient ORDER BY id DESC";

        try (Statement st = connection.createStatement()) {

            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                list.add(mapToPatient(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Patient> findAllByCabinetId(Long cabinetId) {
        if (cabinetId == null) {
            return findAll();
        }

        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM Patient WHERE cabinetId = ? ORDER BY id DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, cabinetId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToPatient(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Patient> findByNom(String nom) {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM Patient WHERE nom LIKE ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, "%" + nom + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapToPatient(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void update(Patient patient) {
        String sql = """
                UPDATE Patient SET
                nom = ?, prenom = ?, adresse = ?, telephone = ?, email = ?,
                dateNaissance = ?, cabinetId = ?
                WHERE id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, patient.getNom());
            ps.setString(2, patient.getPrenom());
            ps.setString(3, patient.getAdresse());
            ps.setString(4, patient.getTelephone());
            ps.setString(5, patient.getEmail());
            ps.setDate(6, Date.valueOf(patient.getDateNaissance()));
            ps.setObject(7, patient.getCabinetId());
            ps.setLong(8, patient.getId());

            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucun patient n'a ete mis a jour");

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Impossible de mettre a jour le patient", e);
        }
    }

    @Override
    public void delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID patient requis pour la suppression");
        }

        boolean autoCommit = true;
        try {
            autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            deletePatientDependencies(id);
            int affected = executeDelete("DELETE FROM Patient WHERE id = ?", id);
            RepositoryChecks.requireAffected(affected, "Aucun patient n'a ete supprime");

            connection.commit();
        } catch (SQLException e) {
            rollbackQuietly();
            e.printStackTrace();
            throw new RuntimeException("Impossible de supprimer le patient", e);
        } catch (RuntimeException e) {
            rollbackQuietly();
            throw e;
        } finally {
            try {
                connection.setAutoCommit(autoCommit);
            } catch (SQLException ignored) {
            }
        }
    }

    private void deletePatientDependencies(Long patientId) throws SQLException {
        executeDelete("DELETE FROM AgendaPatient WHERE rdvId IN (SELECT id FROM RDV WHERE patientId = ?)", patientId);
        executeDelete("DELETE FROM AgendaPatient WHERE patientId = ?", patientId);
        executeDelete("DELETE FROM FileAttente WHERE patientId = ?", patientId);

        executeDelete("""
                DELETE FROM consultation_acte
                WHERE consultation_id IN (SELECT id FROM Consultation WHERE patientId = ?)
                """, patientId);

        executeDelete("""
                DELETE FROM Prescription
                WHERE ordonnanceId IN (SELECT id FROM Ordonnance WHERE patientId = ?)
                   OR patientId = ?
                """, patientId, patientId);
        executeDelete("DELETE FROM Certificat WHERE patientId = ?", patientId);
        executeDelete("DELETE FROM Ordonnance WHERE patientId = ?", patientId);
        executeDelete("DELETE FROM Consultation WHERE patientId = ?", patientId);
        executeDelete("DELETE FROM InterventionMedecin WHERE patientId = ?", patientId);

        executeDelete("""
                DELETE FROM Revenues
                WHERE factureId IN (SELECT id FROM Facture WHERE patientId = ?)
                """, patientId);
        executeDelete("DELETE FROM Facture WHERE patientId = ?", patientId);
        executeDelete("DELETE FROM SituationFinanciere WHERE patientId = ?", patientId);
        executeDelete("DELETE FROM DossierMedical WHERE patientId = ?", patientId);
        executeDelete("DELETE FROM Antecedent WHERE patientId = ?", patientId);
        executeDelete("DELETE FROM RDV WHERE patientId = ?", patientId);
    }

    private int executeDelete(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate();
        }
    }

    private void rollbackQuietly() {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
        }
    }

    private Patient mapToPatient(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setId(rs.getLong("id"));
        patient.setNom(rs.getString("nom"));
        patient.setPrenom(rs.getString("prenom"));
        patient.setAdresse(rs.getString("adresse"));
        patient.setTelephone(rs.getString("telephone"));
        patient.setEmail(rs.getString("email"));
        try {
            if (rs.getObject("dateNaissance") != null) {
                patient.setDateNaissance(rs.getDate("dateNaissance").toLocalDate());
            }
        } catch (SQLException ignored) {
        }

        try {
            if (rs.getObject("dateCreation") != null) {
                patient.setDateCreation(rs.getTimestamp("dateCreation").toLocalDateTime());
            }
        } catch (SQLException ignored) {
        }
        // Defaults for missing columns
        patient.setSexe(Sexe.HOMME);
        patient.setAssurance(Assurance.Aucune);
        patient.setCabinetId(rs.getLong("cabinetId"));
        return patient;
    }
}
