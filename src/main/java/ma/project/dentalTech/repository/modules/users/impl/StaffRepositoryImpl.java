package ma.project.dentalTech.repository.modules.users.impl;

import ma.project.dentalTech.entities.users.Staff;
import ma.project.dentalTech.repository.common.RepositoryChecks;
import ma.project.dentalTech.repository.modules.users.api.StaffRepository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StaffRepositoryImpl extends UtilisateurRepositoryImpl<Staff> implements StaffRepository {

    public StaffRepositoryImpl(Connection connection) {
        super(connection, "staff");
    }

    @Override
    public Staff save(Staff staff) {
        // We override save because we have extra fields (cin, salaire, etc.)
        // But UtilisateurRepositoryImpl.save only saves generic fields.
        // We need a custom INSERT for staff table.

        String sql = """
                INSERT INTO staff
                (nom, prenom, email, adresse, tel, sexe, login, mot_de_passe, date_derniere_connexion, date_naissance, role_id,
                 cin, salaire, prime, date_embauche, date_depart, active, cabinetId)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, staff.getNom());
            ps.setString(2, staff.getPrenom());
            ps.setString(3, staff.getEmail());
            ps.setString(4, staff.getAdresse());
            ps.setString(5, staff.getTel());
            ps.setString(6, staff.getSexe() != null ? staff.getSexe().name() : null);
            ps.setString(7, staff.getLogin());
            ps.setString(8, staff.getMotDePasse());
            ps.setDate(9,
                    staff.getDateDerniereConnexion() != null ? Date.valueOf(staff.getDateDerniereConnexion()) : null);
            ps.setDate(10, staff.getDateNaissance() != null ? Date.valueOf(staff.getDateNaissance()) : null);
            ps.setObject(11, staff.getRoleId());

            // Specifics
            ps.setString(12, staff.getCin());
            ps.setObject(13, staff.getSalaire());
            ps.setObject(14, staff.getPrime());
            ps.setDate(15, staff.getDateEmbauche() != null ? Date.valueOf(staff.getDateEmbauche()) : null);
            ps.setDate(16, staff.getDateDepart() != null ? Date.valueOf(staff.getDateDepart()) : null);
            ps.setBoolean(17, staff.isActive());
            ps.setObject(18, staff.getCabinetId());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                staff.setId(rs.getLong(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return staff;
    }

    @Override
    public void update(Staff staff) {
        String sql = """
                UPDATE staff SET
                nom = ?, prenom = ?, email = ?, adresse = ?, tel = ?, sexe = ?, login = ?, mot_de_passe = ?, date_derniere_connexion = ?, date_naissance = ?, role_id = ?,
                cin = ?, salaire = ?, prime = ?, date_embauche = ?, date_depart = ?, active = ?, cabinetId = ?
                WHERE id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, staff.getNom());
            ps.setString(2, staff.getPrenom());
            ps.setString(3, staff.getEmail());
            ps.setString(4, staff.getAdresse());
            ps.setString(5, staff.getTel());
            ps.setString(6, staff.getSexe() != null ? staff.getSexe().name() : null);
            ps.setString(7, staff.getLogin());
            ps.setString(8, staff.getMotDePasse());
            ps.setDate(9,
                    staff.getDateDerniereConnexion() != null ? Date.valueOf(staff.getDateDerniereConnexion()) : null);
            ps.setDate(10, staff.getDateNaissance() != null ? Date.valueOf(staff.getDateNaissance()) : null);
            ps.setObject(11, staff.getRoleId());

            // Specifics
            ps.setString(12, staff.getCin());
            ps.setObject(13, staff.getSalaire());
            ps.setObject(14, staff.getPrime());
            ps.setDate(15, staff.getDateEmbauche() != null ? Date.valueOf(staff.getDateEmbauche()) : null);
            ps.setDate(16, staff.getDateDepart() != null ? Date.valueOf(staff.getDateDepart()) : null);
            ps.setBoolean(17, staff.isActive());
            ps.setObject(18, staff.getCabinetId());

            ps.setLong(19, staff.getId());

            RepositoryChecks.requireAffected(ps.executeUpdate(), "Aucun staff n'a ete mis a jour");
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de mettre a jour le staff", e);
        }
    }

    @Override
    protected Staff mapToUtilisateur(ResultSet rs) throws SQLException {
        Staff s = new Staff();
        s.setId(rs.getLong("id"));
        s.setNom(rs.getString("nom"));
        s.setPrenom(rs.getString("prenom"));
        s.setEmail(rs.getString("email"));
        s.setAdresse(rs.getString("adresse"));
        s.setTel(rs.getString("tel"));
        String sx = rs.getString("sexe");
        if (sx != null)
            s.setSexe(ma.project.dentalTech.entities.enums.Sexe.valueOf(sx));

        s.setLogin(rs.getString("login"));
        s.setMotDePasse(rs.getString("mot_de_passe"));

        Date d1 = rs.getDate("date_derniere_connexion");
        if (d1 != null)
            s.setDateDerniereConnexion(d1.toLocalDate());

        Date d2 = rs.getDate("date_naissance");
        if (d2 != null)
            s.setDateNaissance(d2.toLocalDate());

        s.setRoleId(rs.getObject("role_id") != null ? rs.getLong("role_id") : null);
        s.setActive(rs.getBoolean("active"));

        // staff specifics
        s.setCin(rs.getString("cin"));
        s.setSalaire(rs.getObject("salaire") != null ? rs.getDouble("salaire") : null);
        s.setPrime(rs.getObject("prime") != null ? rs.getDouble("prime") : null);

        Date de = rs.getDate("date_embauche");
        if (de != null)
            s.setDateEmbauche(de.toLocalDate());

        Date dd = rs.getDate("date_depart");
        if (dd != null)
            s.setDateDepart(dd.toLocalDate());

        s.setCabinetId(rs.getLong("cabinetId"));

        return s;
    }

    // Specific StaffRepository methods

    @Override
    public Staff findByCin(String cin) {
        String sql = "SELECT * FROM staff WHERE cin = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cin);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapToUtilisateur(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Staff> findAllActive() {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT * FROM staff WHERE active = true";
        try (Statement st = connection.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(mapToUtilisateur(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Staff> findByDateEmbaucheBetween(LocalDate start, LocalDate end) {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT * FROM staff WHERE date_embauche BETWEEN ? AND ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(start));
            ps.setDate(2, Date.valueOf(end));
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapToUtilisateur(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean existsByCin(String cin) {
        String sql = "SELECT count(*) FROM staff WHERE cin = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cin);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public long countStaff() {
        String sql = "SELECT count(*) FROM staff";
        try (Statement st = connection.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            if (rs.next())
                return rs.getLong(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
