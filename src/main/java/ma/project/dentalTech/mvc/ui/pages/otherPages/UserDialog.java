package ma.project.dentalTech.mvc.ui.pages.otherPages;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import ma.project.dentalTech.mvc.controllers.otherModules.api.UsersController;
import ma.project.dentalTech.entities.users.*;
import ma.project.dentalTech.entities.cabinet.CabinetMedical;
import ma.project.dentalTech.mvc.ui.palette.alert.Alert;
import ma.project.dentalTech.mvc.ui.palette.buttons.CustomButton;
import ma.project.dentalTech.mvc.ui.palette.combos.CustomEnumComboBox;
import ma.project.dentalTech.mvc.ui.palette.fields.CustomTextField;
import ma.project.dentalTech.mvc.ui.palette.fields.CustomPasswordField;
import ma.project.dentalTech.entities.enums.RoleType;
import ma.project.dentalTech.entities.enums.Sexe;

public class UserDialog extends JDialog {

    private final UsersController controller;
    private final Utilisateur existingUser;
    private final Runnable onSuccess;

    private CustomEnumComboBox<RoleType> cbRole;
    private JComboBox<CabinetMedical> cbCabinet;
    private CustomTextField tfNom, tfPrenom, tfLogin, tfEmail, tfTel;
    private CustomPasswordField tfPass; // Only relevant for new users or reset
    // Specific fields
    private CustomTextField tfSpecialite; // Medecin
    private CustomTextField tfNumCNSS; // Secretaire
    private CustomTextField tfCin; // Staff
    private CustomEnumComboBox<Sexe> cbSexe;

    private JPanel specificPanel;

    public UserDialog(Window owner, UsersController controller, Utilisateur existingUser, Runnable onSuccess) {
        // ... (constructor start)
        super(owner, existingUser == null ? "Nouvel Utilisateur" : "Modifier Utilisateur",
                ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.existingUser = existingUser;
        this.onSuccess = onSuccess;

        setLayout(new BorderLayout());
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(content, BorderLayout.CENTER);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0;
        gc.gridy = 0;

        // Role Selection (only if new user, or read-only if existing)
        cbRole = new CustomEnumComboBox<>(RoleType.class, "— Rôle —");
        cbRole.setPreferredSize(new Dimension(300, 40));
        if (existingUser != null) {
            cbRole.setEnabled(false);
            if (existingUser instanceof Admin)
                cbRole.setSelectedEnum(RoleType.ADMIN);
            else if (existingUser instanceof Medecin)
                cbRole.setSelectedEnum(RoleType.MEDECIN);
            else if (existingUser instanceof Secretaire)
                cbRole.setSelectedEnum(RoleType.SECRETAIRE);
            else if (existingUser instanceof Staff)
                cbRole.setSelectedEnum(RoleType.STAFF);
        } else {
            cbRole.addActionListener(e -> updateSpecificFields());
        }
        addStart(content, gc, "Rôle", cbRole);

        // Cabinet Selection
        java.util.List<CabinetMedical> cabinets = controller.getAllCabinets();
        cbCabinet = new JComboBox<>(cabinets.toArray(new CabinetMedical[0]));
        cbCabinet.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof CabinetMedical) {
                    setText(((CabinetMedical) value).getNom());
                }
                return this;
            }
        });
        cbCabinet.setPreferredSize(new Dimension(300, 40));
        addStart(content, gc, "Cabinet", cbCabinet);

        tfNom = new CustomTextField("Nom");
        tfPrenom = new CustomTextField("Prénom");
        tfLogin = new CustomTextField("Login");
        tfEmail = new CustomTextField("Email");
        tfTel = new CustomTextField("Téléphone");
        cbSexe = new CustomEnumComboBox<>(Sexe.class, "— Sexe —");

        addStart(content, gc, "Nom", tfNom);
        addStart(content, gc, "Prénom", tfPrenom);
        addStart(content, gc, "Login", tfLogin);
        addStart(content, gc, "Email", tfEmail);
        addStart(content, gc, "Téléphone", tfTel);
        addStart(content, gc, "Sexe", cbSexe);

        if (existingUser == null) {
            tfPass = new CustomPasswordField("Mot de passe");
            addStart(content, gc, "Mot de passe", tfPass);
        }

        // Specific fields container
        specificPanel = new JPanel(new GridLayout(0, 1, 0, 10));
        specificPanel.setOpaque(false);
        gc.gridx = 0;
        gc.gridy++;
        gc.gridwidth = 2;
        content.add(specificPanel, gc);

        // Buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(Color.WHITE);
        JButton btSave = new CustomButton("Enregistrer", new Color(41, 128, 185), Color.WHITE);
        btSave.addActionListener(e -> save());
        JButton btCancel = new JButton("Annuler");
        btCancel.addActionListener(e -> dispose());
        footer.add(btCancel);
        footer.add(btSave);
        add(footer, BorderLayout.SOUTH);

        fillData();
        updateSpecificFields(); // Show initial specific fields

        pack();
        setLocationRelativeTo(owner);
        setVisible(true);
    }

    private void addStart(JPanel p, GridBagConstraints gc, String label, JComponent comp) {
        gc.gridx = 0;
        gc.weightx = 0;
        p.add(new JLabel(label), gc);
        gc.gridx = 1;
        gc.weightx = 1;
        p.add(comp, gc);
        gc.gridy++;
    }

    private void updateSpecificFields() {
        specificPanel.removeAll();
        RoleType role = cbRole.getSelectedEnum();

        if (role == RoleType.MEDECIN) {
            tfSpecialite = new CustomTextField("Spécialité");
            specificPanel.add(new JLabel("Spécialité:"));
            specificPanel.add(tfSpecialite);
            if (existingUser instanceof Medecin)
                tfSpecialite.setText(((Medecin) existingUser).getSpecialite());
        } else if (role == RoleType.SECRETAIRE) {
            tfNumCNSS = new CustomTextField("Num CNSS");
            specificPanel.add(new JLabel("Num CNSS:"));
            specificPanel.add(tfNumCNSS);
            if (existingUser instanceof Secretaire)
                tfNumCNSS.setText(((Secretaire) existingUser).getNumCNSS());
        } else if (role == RoleType.STAFF) {
            tfCin = new CustomTextField("CIN");
            specificPanel.add(new JLabel("CIN:"));
            specificPanel.add(tfCin);
            if (existingUser instanceof Staff)
                tfCin.setText(((Staff) existingUser).getCin());
        }

        specificPanel.revalidate();
        specificPanel.repaint();
        pack(); // Resize dialog
    }

    private void fillData() {
        if (existingUser == null)
            return;
        tfNom.setText(existingUser.getNom());
        tfPrenom.setText(existingUser.getPrenom());
        tfLogin.setText(existingUser.getLogin());
        tfEmail.setText(existingUser.getEmail());
        tfTel.setText(existingUser.getTel());
        cbSexe.setSelectedEnum(existingUser.getSexe());

        if (existingUser.getCabinetId() != null) {
            for (int i = 0; i < cbCabinet.getItemCount(); i++) {
                CabinetMedical c = cbCabinet.getItemAt(i);
                if (c.getId().equals(existingUser.getCabinetId())) {
                    cbCabinet.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void save() {
        RoleType role = cbRole.getSelectedEnum();
        if (role == null && existingUser == null) {
            Alert.error(this, "Veuillez sélectionner un rôle.");
            return;
        }

        Utilisateur u = existingUser;
        boolean isNew = (u == null);

        if (isNew) {
            // Factory logic
            switch (role) {
                case ADMIN -> u = new Admin();
                case MEDECIN -> u = new Medecin();
                case SECRETAIRE -> u = new Secretaire();
                case STAFF -> u = new Staff();
                default -> {
                    Alert.error(this, "Rôle non supporté.");
                    return;
                }
            }
        }

        // Populate common
        u.setNom(tfNom.getText());
        u.setPrenom(tfPrenom.getText());
        u.setLogin(tfLogin.getText());
        u.setEmail(tfEmail.getText());
        u.setTel(tfTel.getText());

        if (u instanceof Medecin)
            ((Medecin) u).setTelephone(tfTel.getText());
        if (u instanceof Secretaire)
            ((Secretaire) u).setTelephone(tfTel.getText());

        u.setSexe(cbSexe.getSelectedEnum());

        CabinetMedical selectedCabinet = (CabinetMedical) cbCabinet.getSelectedItem();
        if (selectedCabinet != null) {
            u.setCabinetId(selectedCabinet.getId());
        }

        u.setActive(true);

        if (isNew) {
            u.setMotDePasse(new String(tfPass.getPassword()));
        }

        // Populate specific
        if (u instanceof Medecin && tfSpecialite != null) {
            ((Medecin) u).setSpecialite(tfSpecialite.getText());
            ((Medecin) u).setRoleId(2L); // Hardcoded ID from setup.sql
        } else if (u instanceof Secretaire && tfNumCNSS != null) {
            ((Secretaire) u).setNumCNSS(tfNumCNSS.getText());
            ((Secretaire) u).setRoleId(3L);
        } else if (u instanceof Admin) {
            ((Admin) u).setRoleId(1L);
        } else if (u instanceof Staff && tfCin != null) {
            ((Staff) u).setCin(tfCin.getText());
            ((Staff) u).setRoleId(4L);
        }

        try {
            if (isNew)
                controller.saveUser(u);
            else
                controller.updateUser(u);

            Alert.success(this, "Utilisateur enregistré.");
            dispose();
            if (onSuccess != null)
                onSuccess.run();
        } catch (Exception e) {
            e.printStackTrace();
            Alert.error(this, "Erreur lors de l'enregistrement: " + e.getMessage());
        }
    }
}
