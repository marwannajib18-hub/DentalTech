package ma.project.dentalTech.repository.modules.dossierMedical.impl;

import ma.project.dentalTech.entities.dossierMedical.Consultation;
import ma.project.dentalTech.entities.enums.StatutRDV;
import ma.project.dentalTech.repository.common.RepositoryChecks;
import ma.project.dentalTech.repository.modules.dossierMedical.api.ConsultationRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConsultationRepositoryImpl implements ConsultationRepository {

    private final Connection connection;

    public ConsultationRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Consultation> findAll() {
        List<Consultation> list = new ArrayList<>();
        String sql = "SELECT * FROM consultation";
        try (Statement st = connection.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapToConsultation(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public Optional<Consultation> findById(Long id) {
        String sql = "SELECT * FROM consultation WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapToConsultation(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public void create(Consultation consultation) {
        String sql = "INSERT INTO consultation (patientId, utilisateurId, dateConsultation, diagnostic, traitement, statut, observationMedecin) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, consultation.getPatientId());
            ps.setLong(2, consultation.getUtilisateurId());
            ps.setTimestamp(3, Timestamp.valueOf(consultation.getDateConsultation()));
            ps.setString(4, consultation.getDiagnostic());
            ps.setString(5, consultation.getTraitement());
            ps.setString(6, toDatabaseStatut(consultation.getStatut()));
            ps.setString(7, consultation.getObservationMedecin());
            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucune consultation n'a ete creee");

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                consultation.setId(rs.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de creer la consultation", e);
        }
    }

    @Override
    public void update(Consultation consultation) {
        String sql = "UPDATE consultation SET patientId=?, utilisateurId=?, dateConsultation=?, diagnostic=?, traitement=?, statut=?, observationMedecin=? "
                +
                "WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, consultation.getPatientId());
            ps.setLong(2, consultation.getUtilisateurId());
            ps.setTimestamp(3, Timestamp.valueOf(consultation.getDateConsultation()));
            ps.setString(4, consultation.getDiagnostic());
            ps.setString(5, consultation.getTraitement());
            ps.setString(6, toDatabaseStatut(consultation.getStatut()));
            ps.setString(7, consultation.getObservationMedecin());
            ps.setLong(8, consultation.getId());
            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucune consultation n'a ete mise a jour");
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de mettre a jour la consultation", e);
        }
    }

    @Override
    public void delete(Consultation consultation) {
        deleteById(consultation.getId());
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM consultation WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucune consultation n'a ete supprimee");
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de supprimer la consultation", e);
        }
    }

    @Override
    public List<Consultation> findByPatientId(Long patientId) {
        List<Consultation> list = new ArrayList<>();
        String sql = "SELECT * FROM consultation WHERE patientId = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToConsultation(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Consultation> findByUtilisateurId(Long utilisateurId) {
        List<Consultation> list = new ArrayList<>();
        String sql = "SELECT * FROM consultation WHERE utilisateurId = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, utilisateurId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToConsultation(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Consultation> findByMedecinName(String nomMedecin) {
        List<Consultation> list = new ArrayList<>();
        String sql = """
                    SELECT c.*
                    FROM consultation c
                    JOIN utilisateur u ON c.utilisateurId = u.id
                    WHERE u.nom LIKE ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "%" + nomMedecin + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToConsultation(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Consultation> findByDateConsultationBetween(LocalDateTime debut, LocalDateTime fin) {
        return List.of();
    }

    private Consultation mapToConsultation(ResultSet rs) throws SQLException {
        Consultation c = new Consultation();
        c.setId(rs.getLong("id"));
        c.setPatientId(rs.getLong("patientId"));
        c.setUtilisateurId(rs.getLong("utilisateurId"));
        Timestamp ts = rs.getTimestamp("dateConsultation");
        c.setDateConsultation(ts != null ? ts.toLocalDateTime() : null);
        c.setDiagnostic(rs.getString("diagnostic"));
        c.setTraitement(rs.getString("traitement"));

        c.setStatut(fromDatabaseStatut(rs.getString("statut")));

        c.setObservationMedecin(rs.getString("observationMedecin"));
        return c;
    }

    private String toDatabaseStatut(StatutRDV statut) {
        if (statut == null) {
            return null;
        }
        return switch (statut) {
            case TERMINE -> "TERMINEE";
            case ANNULE -> "ANNULEE";
            case PLANIFIE -> "EN_COURS";
        };
    }

    private StatutRDV fromDatabaseStatut(String statut) {
        if (statut == null || statut.isBlank()) {
            return null;
        }
        return switch (statut.trim().toUpperCase()) {
            case "TERMINE", "TERMINEE" -> StatutRDV.TERMINE;
            case "ANNULE", "ANNULEE" -> StatutRDV.ANNULE;
            case "PLANIFIE", "EN_COURS" -> StatutRDV.PLANIFIE;
            default -> null;
        };
    }

    @Override
    public void linkActs(Long consultationId, List<Long> acteIds) {
        if (acteIds == null || acteIds.isEmpty())
            return;

        String sql = "INSERT INTO consultation_acte (consultation_id, acte_id, prix_pratique, note) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Long acteId : acteIds) {
                ps.setLong(1, consultationId);
                ps.setLong(2, acteId);
                // On pourrait récupérer le tarif de base, mais ici on met NULL ou 0 par défaut
                // pour l'instant
                // ou gérer une logique plus complexe. Simplifions à NULL (prix base).
                ps.setObject(3, null);
                ps.setString(4, "");
                ps.addBatch();
            }
            int[] affectedRows = ps.executeBatch();
            for (int affected : affectedRows) {
                RepositoryChecks.requireAffected(affected, "Un acte n'a pas ete lie a la consultation");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de lier les actes a la consultation", e);
        }
    }
}
