package ma.project.dentalTech.repository.modules.agenda.impl;

import ma.project.dentalTech.entities.agenda.RDV;
import ma.project.dentalTech.repository.common.RepositoryChecks;
import ma.project.dentalTech.repository.common.RowMappers;
import ma.project.dentalTech.repository.modules.agenda.api.RdvRepository;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RdvRepositoryImpl implements RdvRepository {

    private final Connection connection;

    public RdvRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<RDV> findAll() {
        String sql = "SELECT * FROM RDV ORDER BY dateHeure DESC";
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                out.add(RowMappers.mapRDV(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return out;
    }

    @Override
    public Optional<RDV> findById(Long id) {
        String sql = "SELECT * FROM RDV WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(RowMappers.mapRDV(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void create(RDV r) {
        if (r.getCabinetId() == null) {
            r.setCabinetId(1L);
        }

        String sql = "INSERT INTO RDV(dateHeure, motif, statut, patientId, medecinId, cabinetId) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setTimestamp(1, Timestamp.valueOf(r.getDateHeure()));
            ps.setString(2, r.getMotif());
            ps.setString(3, r.getStatut().name());
            ps.setObject(4, r.getPatientId());
            ps.setObject(5, r.getMedecinId());
            ps.setObject(6, r.getCabinetId());

            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucun rendez-vous n'a ete mis a jour");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next())
                    r.setId(keys.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(RDV r) {
        if (r.getCabinetId() == null) {
            r.setCabinetId(1L);
        }

        String sql = """
                UPDATE RDV SET dateHeure=?, motif=?, statut=?, patientId=?, medecinId=?, cabinetId=?
                WHERE id=?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(r.getDateHeure()));
            ps.setString(2, r.getMotif());
            ps.setString(3, r.getStatut().name());
            ps.setObject(4, r.getPatientId());
            ps.setObject(5, r.getMedecinId());
            ps.setObject(6, r.getCabinetId());
            ps.setLong(7, r.getId());
            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucun rendez-vous n'a ete supprime");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(RDV r) {
        if (r != null) {
            deleteById(r.getId());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM RDV WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<RDV> findByPatientId(Long patientId) {
        String sql = "SELECT * FROM RDV WHERE patientId = ? ORDER BY dateHeure DESC";
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    out.add(RowMappers.mapRDV(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return out;
    }

    @Override
    public List<RDV> findByMedecinId(Long medecinId) {
        String sql = "SELECT * FROM RDV WHERE medecinId = ? ORDER BY dateHeure DESC";
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    out.add(RowMappers.mapRDV(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return out;
    }

    @Override
    public List<RDV> findByDateBetween(LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT * FROM RDV WHERE dateHeure BETWEEN ? AND ? ORDER BY dateHeure";
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(start));
            ps.setTimestamp(2, Timestamp.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    out.add(RowMappers.mapRDV(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return out;
    }

    @Override
    public List<RDV> findTodayRdv() {
        LocalDate today = LocalDate.now();

        LocalDateTime start = today.atStartOfDay();

        LocalDateTime end = today.plusDays(1).atStartOfDay().minusNanos(1);

        return findByDateBetween(start, end);
    }

    @Override
    public List<RDV> findTodayRdv(Long cabinetId) {
        if (cabinetId == null) {
            return findTodayRdv();
        }

        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay().minusNanos(1);

        String sql = "SELECT * FROM RDV WHERE cabinetId = ? AND dateHeure BETWEEN ? AND ? ORDER BY dateHeure";
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, cabinetId);
            ps.setTimestamp(2, Timestamp.valueOf(start));
            ps.setTimestamp(3, Timestamp.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    out.add(RowMappers.mapRDV(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return out;
    }

    public List<RDV> findAllByCabinetId(Long cabinetId) {
        if (cabinetId == null) {
            return findAll();
        }

        String sql = "SELECT * FROM RDV WHERE cabinetId = ? ORDER BY dateHeure DESC";
        List<RDV> out = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, cabinetId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    out.add(RowMappers.mapRDV(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return out;
    }
}
