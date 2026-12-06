package ma.project.dentalTech.repository.modules.users.impl;

import ma.project.dentalTech.entities.users.Medecin;
import ma.project.dentalTech.repository.common.RepositoryChecks;
import ma.project.dentalTech.repository.modules.users.api.MedecinRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedecinRepositoryImpl implements MedecinRepository {

    private Connection connection;

    public MedecinRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Medecin save(Medecin medecin) {
        String sql = """
                INSERT INTO medecin
                (nom, prenom, email, adresse, telephone, sexe, date_creation, specialite, agenda_mensuel, login, mot_de_passe, role_id, active, cin, cabinetId)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, medecin.getNom());
            ps.setString(2, medecin.getPrenom());
            ps.setString(3, medecin.getEmail());
            ps.setString(4, medecin.getAdresse());
            ps.setString(5, medecin.getTelephone());
            ps.setString(6, medecin.getSexe() != null ? medecin.getSexe().name() : null);
            ps.setTimestamp(7, medecin.getDateCreation() != null ? Timestamp.valueOf(medecin.getDateCreation()) : null);
            ps.setString(8, medecin.getSpecialite());
            ps.setString(9, medecin.getAgendaMensuel());
            ps.setString(10, medecin.getLogin());
            ps.setString(11, medecin.getMotDePasse());
            ps.setObject(12, medecin.getRoleId());
            ps.setBoolean(13, medecin.isActive());
            ps.setString(14, medecin.getCin());
            ps.setObject(15, medecin.getCabinetId());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                medecin.setId(rs.getLong(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return medecin;
    }

    @Override
    public Medecin findById(Long id) {
        String sql = "SELECT m.*, r.nom as role_nom, r.description as role_desc FROM medecin m LEFT JOIN Role r ON m.role_id = r.id WHERE m.id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapToMedecin(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Medecin findByEmail(String email) {
        String sql = "SELECT m.*, r.nom as role_nom, r.description as role_desc FROM medecin m LEFT JOIN Role r ON m.role_id = r.id WHERE m.email = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapToMedecin(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Medecin findByLogin(String login) {
        String sql = "SELECT m.*, r.nom as role_nom, r.description as role_desc FROM medecin m LEFT JOIN Role r ON m.role_id = r.id WHERE m.login = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapToMedecin(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Medecin> findBySpecialite(String specialite) {
        List<Medecin> list = new ArrayList<>();
        String sql = "SELECT m.*, r.nom as role_nom, r.description as role_desc FROM medecin m LEFT JOIN Role r ON m.role_id = r.id WHERE m.specialite = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, specialite);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToMedecin(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Medecin> findByRoleId(Long roleId) {
        List<Medecin> list = new ArrayList<>();
        String sql = "SELECT m.*, r.nom as role_nom, r.description as role_desc FROM medecin m LEFT JOIN Role r ON m.role_id = r.id WHERE m.role_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, roleId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToMedecin(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Medecin> findAllByCabinetId(Long cabinetId) {
        List<Medecin> list = new ArrayList<>();
        String sql = "SELECT m.*, r.nom as role_nom, r.description as role_desc FROM medecin m LEFT JOIN Role r ON m.role_id = r.id WHERE m.cabinetId = ? ORDER BY m.nom";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, cabinetId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToMedecin(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Medecin> findAll() {
        List<Medecin> list = new ArrayList<>();
        String sql = "SELECT m.*, r.nom as role_nom, r.description as role_desc FROM medecin m LEFT JOIN Role r ON m.role_id = r.id ORDER BY m.nom";
        try (Statement st = connection.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                list.add(mapToMedecin(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void update(Medecin medecin) {
        String sql = """
                UPDATE medecin SET
                nom = ?, prenom = ?, email = ?, adresse = ?, telephone = ?, sexe = ?,
                date_creation = ?, specialite = ?, agenda_mensuel = ?,
                login = ?, mot_de_passe = ?, role_id = ?, active = ?, cin = ?, cabinetId = ?
                WHERE id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, medecin.getNom());
            ps.setString(2, medecin.getPrenom());
            ps.setString(3, medecin.getEmail());
            ps.setString(4, medecin.getAdresse());
            ps.setString(5, medecin.getTelephone());
            ps.setString(6, medecin.getSexe() != null ? medecin.getSexe().name() : null);
            ps.setTimestamp(7, medecin.getDateCreation() != null ? Timestamp.valueOf(medecin.getDateCreation()) : null);
            ps.setString(8, medecin.getSpecialite());
            ps.setString(9, medecin.getAgendaMensuel());
            ps.setString(10, medecin.getLogin());
            ps.setString(11, medecin.getMotDePasse());
            ps.setObject(12, medecin.getRoleId());
            ps.setBoolean(13, medecin.isActive());
            ps.setString(14, medecin.getCin());
            ps.setObject(15, medecin.getCabinetId());
            ps.setLong(16, medecin.getId());

            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucun medecin n'a ete mis a jour");
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de mettre a jour le medecin", e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM medecin WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucun medecin n'a ete supprime");
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de supprimer le medecin", e);
        }
    }

    private Medecin mapToMedecin(ResultSet rs) throws SQLException {
        Medecin med = new Medecin();
        med.setId(rs.getLong("id"));
        med.setNom(rs.getString("nom"));
        med.setPrenom(rs.getString("prenom"));
        med.setEmail(rs.getString("email"));
        med.setAdresse(rs.getString("adresse"));
        med.setTelephone(rs.getString("telephone"));
        String sexeStr = rs.getString("sexe");
        if (sexeStr != null) {
            med.setSexe(ma.project.dentalTech.entities.enums.Sexe.valueOf(sexeStr));
        }
        Timestamp ts = rs.getTimestamp("date_creation");
        if (ts != null)
            med.setDateCreation(ts.toLocalDateTime());
        med.setSpecialite(rs.getString("specialite"));
        med.setAgendaMensuel(rs.getString("agenda_mensuel"));

        med.setLogin(rs.getString("login"));
        med.setMotDePasse(rs.getString("mot_de_passe"));

        Long rId = rs.getObject("role_id") != null ? rs.getLong("role_id") : null;
        med.setRoleId(rId);
        med.setActive(rs.getBoolean("active"));

        // Map Role
        if (rId != null) {
            ma.project.dentalTech.entities.users.Role role = new ma.project.dentalTech.entities.users.Role();
            role.setId(rId);
            role.setNom(rs.getString("role_nom"));
            role.setDescription(rs.getString("role_desc"));
            med.setRole(role);
        }

        med.setCin(rs.getString("cin")); // added cin mapping
        med.setCabinetId(rs.getLong("cabinetId"));

        return med;
    }
}
