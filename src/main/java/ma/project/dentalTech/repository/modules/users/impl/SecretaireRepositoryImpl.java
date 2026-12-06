package ma.project.dentalTech.repository.modules.users.impl;

import ma.project.dentalTech.entities.enums.Sexe;
import ma.project.dentalTech.entities.users.Secretaire;
import ma.project.dentalTech.repository.common.RepositoryChecks;
import ma.project.dentalTech.repository.modules.users.api.SecretaireRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SecretaireRepositoryImpl implements SecretaireRepository {

    private Connection connection;

    public SecretaireRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Secretaire save(Secretaire s) {
        String sql = """
                INSERT INTO secretaire
                (nom, prenom, email, adresse, telephone, date_creation, sexe, num_cnss, commission, login, mot_de_passe, role_id, active, cin, cabinetId)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getNom());
            ps.setString(2, s.getPrenom());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getAdresse());
            ps.setString(5, s.getTelephone());
            ps.setTimestamp(6, s.getDateCreation() != null ? Timestamp.valueOf(s.getDateCreation()) : null);
            ps.setString(7, s.getSexe() != null ? s.getSexe().name() : null);
            ps.setString(8, s.getNumCNSS());
            ps.setObject(9, s.getCommission());
            ps.setString(10, s.getLogin());
            ps.setString(11, s.getMotDePasse());
            ps.setObject(12, s.getRoleId());
            ps.setBoolean(13, s.isActive());
            ps.setString(14, s.getCin());
            ps.setObject(15, s.getCabinetId());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                s.setId(rs.getLong(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return s;
    }

    @Override
    public Secretaire findById(Long id) {
        String sql = "SELECT s.*, r.nom as role_nom, r.description as role_desc FROM secretaire s LEFT JOIN Role r ON s.role_id = r.id WHERE s.id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapToSecretaire(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Secretaire findByEmail(String email) {
        String sql = "SELECT s.*, r.nom as role_nom, r.description as role_desc FROM secretaire s LEFT JOIN Role r ON s.role_id = r.id WHERE s.email = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapToSecretaire(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Secretaire findByLogin(String login) {
        String sql = "SELECT s.*, r.nom as role_nom, r.description as role_desc FROM secretaire s LEFT JOIN Role r ON s.role_id = r.id WHERE s.login = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapToSecretaire(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Secretaire> findByRoleId(Long roleId) {
        List<Secretaire> list = new ArrayList<>();
        String sql = "SELECT s.*, r.nom as role_nom, r.description as role_desc FROM secretaire s LEFT JOIN Role r ON s.role_id = r.id WHERE s.role_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, roleId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToSecretaire(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Secretaire> findAllByCabinetId(Long cabinetId) {
        List<Secretaire> list = new ArrayList<>();
        String sql = "SELECT s.*, r.nom as role_nom, r.description as role_desc FROM secretaire s LEFT JOIN Role r ON s.role_id = r.id WHERE s.cabinetId = ? ORDER BY s.nom";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, cabinetId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToSecretaire(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Secretaire> findAll() {
        List<Secretaire> list = new ArrayList<>();
        String sql = "SELECT s.*, r.nom as role_nom, r.description as role_desc FROM secretaire s LEFT JOIN Role r ON s.role_id = r.id ORDER BY s.nom";
        try (Statement st = connection.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                list.add(mapToSecretaire(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void update(Secretaire s) {
        String sql = """
                UPDATE secretaire SET
                nom = ?, prenom = ?, email = ?, adresse = ?, telephone = ?,
                date_creation = ?, sexe = ?, num_cnss = ?, commission = ?,
                login = ?, mot_de_passe = ?, role_id = ?, active = ?, cin = ?, cabinetId = ?
                WHERE id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, s.getNom());
            ps.setString(2, s.getPrenom());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getAdresse());
            ps.setString(5, s.getTelephone());
            ps.setTimestamp(6, s.getDateCreation() != null ? Timestamp.valueOf(s.getDateCreation()) : null);
            ps.setString(7, s.getSexe() != null ? s.getSexe().name() : null);
            ps.setString(8, s.getNumCNSS());
            ps.setObject(9, s.getCommission());
            ps.setString(10, s.getLogin());
            ps.setString(11, s.getMotDePasse());
            ps.setObject(12, s.getRoleId());
            ps.setBoolean(13, s.isActive());
            ps.setString(14, s.getCin());
            ps.setObject(15, s.getCabinetId());
            ps.setLong(16, s.getId());

            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucune secretaire n'a ete mise a jour");
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de mettre a jour la secretaire", e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM secretaire WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucune secretaire n'a ete supprimee");
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de supprimer la secretaire", e);
        }
    }

    private Secretaire mapToSecretaire(ResultSet rs) throws SQLException {
        Secretaire s = new Secretaire();
        s.setId(rs.getLong("id"));
        s.setNom(rs.getString("nom"));
        s.setPrenom(rs.getString("prenom"));
        s.setEmail(rs.getString("email"));
        s.setAdresse(rs.getString("adresse"));
        s.setTelephone(rs.getString("telephone"));
        Timestamp ts = rs.getTimestamp("date_creation");
        if (ts != null)
            s.setDateCreation(ts.toLocalDateTime());
        String sexeStr = rs.getString("sexe");
        if (sexeStr != null)
            s.setSexe(Sexe.valueOf(sexeStr));
        s.setNumCNSS(rs.getString("num_cnss"));
        s.setCommission(rs.getObject("commission") != null ? rs.getDouble("commission") : null);

        s.setLogin(rs.getString("login"));
        s.setMotDePasse(rs.getString("mot_de_passe"));

        Long rId = rs.getObject("role_id") != null ? rs.getLong("role_id") : null;
        s.setRoleId(rId);
        s.setActive(rs.getBoolean("active"));

        // Map Role
        if (rId != null) {
            ma.project.dentalTech.entities.users.Role role = new ma.project.dentalTech.entities.users.Role();
            role.setId(rId);
            role.setNom(rs.getString("role_nom"));
            role.setDescription(rs.getString("role_desc"));
            s.setRole(role);
        }

        s.setCin(rs.getString("cin")); // added cin mapping
        s.setCabinetId(rs.getLong("cabinetId"));

        return s;
    }
}
