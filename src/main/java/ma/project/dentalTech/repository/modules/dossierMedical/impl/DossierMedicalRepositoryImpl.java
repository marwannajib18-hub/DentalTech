package ma.project.dentalTech.repository.modules.dossierMedical.impl;

import ma.project.dentalTech.entities.dossierMedical.DossierMedical;
import ma.project.dentalTech.entities.dossierMedical.Consultation;
import ma.project.dentalTech.repository.common.RepositoryChecks;
import ma.project.dentalTech.repository.modules.dossierMedical.api.DossierMedicalRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DossierMedicalRepositoryImpl implements DossierMedicalRepository {

    private final Connection connection;

    public DossierMedicalRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<DossierMedical> findAll() {
        List<DossierMedical> list = new ArrayList<>();
        String sql = "SELECT * FROM DossierMedical";
        try (Statement st = connection.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapToDossierMedical(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public Optional<DossierMedical> findById(Long id) {
        String sql = "SELECT * FROM DossierMedical WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapToDossierMedical(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public void create(DossierMedical dossierMedical) {
        String sql = "INSERT INTO DossierMedical (patientId, dateCreation, notesInitiales, cabinetId) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, dossierMedical.getPatientId());
            ps.setTimestamp(2, Timestamp.valueOf(dossierMedical.getDateCreation()));
            ps.setString(3, dossierMedical.getNotesInitiales());
            if (dossierMedical.getCabinetId() != null) {
                ps.setLong(4, dossierMedical.getCabinetId());
            } else {
                ps.setNull(4, Types.BIGINT);
            }
            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucun dossier medical n'a ete cree");

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                dossierMedical.setId(rs.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de creer le dossier medical", e);
        }
    }

    @Override
    public void update(DossierMedical dossierMedical) {
        String sql = "UPDATE DossierMedical SET patientId=?, dateCreation=?, notesInitiales=?, cabinetId=? WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, dossierMedical.getPatientId());
            ps.setTimestamp(2, Timestamp.valueOf(dossierMedical.getDateCreation()));
            ps.setString(3, dossierMedical.getNotesInitiales());
            if (dossierMedical.getCabinetId() != null) {
                ps.setLong(4, dossierMedical.getCabinetId());
            } else {
                ps.setNull(4, Types.BIGINT);
            }
            ps.setLong(5, dossierMedical.getId());
            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucun dossier medical n'a ete mis a jour");
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de mettre a jour le dossier medical", e);
        }
    }

    @Override
    public void delete(DossierMedical dossierMedical) {
        deleteById(dossierMedical.getId());
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM DossierMedical WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucun dossier medical n'a ete supprime");
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de supprimer le dossier medical", e);
        }
    }

    @Override
    public Optional<DossierMedical> findByPatientId(Long patientId) {
        String sql = "SELECT * FROM DossierMedical WHERE patientId=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapToDossierMedical(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    private DossierMedical mapToDossierMedical(ResultSet rs) throws SQLException {
        DossierMedical dossier = new DossierMedical();
        dossier.setId(rs.getLong("id"));
        dossier.setPatientId(rs.getLong("patientId"));

        Timestamp ts = rs.getTimestamp("dateCreation");
        dossier.setDateCreation(ts != null ? ts.toLocalDateTime() : null);

        dossier.setNotesInitiales(rs.getString("notesInitiales"));
        dossier.setCabinetId(rs.getLong("cabinetId"));
        if (rs.wasNull()) {
            dossier.setCabinetId(null);
        }

        dossier.setConsultations(new ArrayList<>());

        return dossier;
    }
}
