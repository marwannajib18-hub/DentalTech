package ma.project.dentalTech.repository.modules.cabinet.impl;

import ma.project.dentalTech.entities.cabinet.Revenues;
import ma.project.dentalTech.repository.common.RepositoryChecks;
import ma.project.dentalTech.repository.modules.cabinet.api.RevenuesRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RevenuesRepositoryImpl implements RevenuesRepository {

    private Connection connection;

    public RevenuesRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Revenues save(Revenues revenue) {
        if (revenue.getCabinetId() == null) {
            revenue.setCabinetId(1L);
        }

        String sql = """
                INSERT INTO revenues
                (titre, description, montant, date, cabinetId, utilisateurId, factureId)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, revenue.getTitre());
            ps.setString(2, revenue.getDescription());
            ps.setDouble(3, revenue.getMontant());
            ps.setTimestamp(4, Timestamp.valueOf(revenue.getDate()));
            ps.setObject(5, revenue.getCabinetId());
            ps.setObject(6, revenue.getUtilisateurId());
            ps.setObject(7, revenue.getFactureId());

            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucun revenu n'a ete mis a jour");

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                revenue.setId(rs.getLong(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Impossible d'enregistrer le revenu", e);
        }

        return revenue;
    }

    @Override
    public Revenues findById(Long id) {
        String sql = "SELECT * FROM revenues WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapToRevenue(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Revenues> findAll() {
        List<Revenues> list = new ArrayList<>();
        String sql = "SELECT * FROM revenues ORDER BY date DESC";

        try (Statement st = connection.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                list.add(mapToRevenue(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Revenues> findByUtilisateur(Long utilisateurId) {
        List<Revenues> list = new ArrayList<>();
        String sql = "SELECT * FROM revenues WHERE utilisateurId = ? ORDER BY date DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, utilisateurId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToRevenue(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Impossible de charger les revenus", e);
        }
        return list;
    }

    @Override
    public void update(Revenues revenue) {
        if (revenue.getCabinetId() == null) {
            revenue.setCabinetId(1L);
        }

        String sql = """
                UPDATE revenues SET
                titre = ?, description = ?, montant = ?, date = ?, cabinetId = ?, utilisateurId = ?, factureId = ?
                WHERE id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, revenue.getTitre());
            ps.setString(2, revenue.getDescription());
            ps.setDouble(3, revenue.getMontant());
            ps.setTimestamp(4, Timestamp.valueOf(revenue.getDate()));
            ps.setObject(5, revenue.getCabinetId());
            ps.setObject(6, revenue.getUtilisateurId());
            ps.setObject(7, revenue.getFactureId());
            ps.setLong(8, revenue.getId());

            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucun revenu n'a ete supprime");

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Impossible de mettre a jour le revenu", e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM revenues WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Impossible de supprimer le revenu", e);
        }
    }

    private Revenues mapToRevenue(ResultSet rs) throws SQLException {
        Revenues revenue = new Revenues();
        revenue.setId(rs.getLong("id"));
        try {
            revenue.setFactureId(rs.getObject("factureId") != null ? rs.getLong("factureId") : null);
        } catch (SQLException ignored) {
        }
        try {
            revenue.setUtilisateurId(rs.getObject("utilisateurId") != null ? rs.getLong("utilisateurId") : null);
        } catch (SQLException ignored) {
        }
        try {
            revenue.setCabinetId(rs.getObject("cabinetId") != null ? rs.getLong("cabinetId") : null);
        } catch (SQLException ignored) {
        }
        revenue.setTitre(rs.getString("titre"));
        revenue.setDescription(rs.getString("description"));
        revenue.setMontant(rs.getDouble("montant"));
        Timestamp ts = rs.getTimestamp("date");
        if (ts != null)
            revenue.setDate(ts.toLocalDateTime());
        return revenue;
    }

    public List<Revenues> findAllByCabinetId(Long cabinetId) {
        if (cabinetId == null) {
            return findAll();
        }

        List<Revenues> list = new ArrayList<>();
        String sql = "SELECT * FROM revenues WHERE cabinetId = ? ORDER BY date DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, cabinetId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToRevenue(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Impossible de charger les revenus", e);
        }
        return list;
    }
}
