package ma.project.dentalTech.mvc.ui.pages.otherPages;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import ma.project.dentalTech.entities.cabinet.CabinetMedical;
import ma.project.dentalTech.mvc.controllers.otherModules.api.CabinetsController;
import ma.project.dentalTech.mvc.ui.palette.alert.Alert;
import ma.project.dentalTech.mvc.ui.palette.buttons.CustomButton;
import ma.project.dentalTech.mvc.ui.palette.fields.CustomTextField;

public class CabinetDialog extends JDialog {

    private final CabinetsController controller;
    private final CabinetMedical existingCabinet;
    private final Runnable onSuccess;

    private CustomTextField tfNom, tfAdresse, tfEmail, tfTel1, tfTel2, tfSite, tfInsta, tfFb;
    private JTextArea taDesc;

    public CabinetDialog(Window owner, CabinetsController controller, CabinetMedical existingCabinet,
            Runnable onSuccess) {
        super(owner, existingCabinet == null ? "Nouveau Cabinet" : "Modifier Cabinet", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.existingCabinet = existingCabinet;
        this.onSuccess = onSuccess;

        setLayout(new BorderLayout());
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(content, BorderLayout.CENTER);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        gc.gridx = 0;
        gc.gridy = 0;

        tfNom = new CustomTextField("Nom du Cabinet");
        tfAdresse = new CustomTextField("Adresse");
        tfEmail = new CustomTextField("Email");
        tfTel1 = new CustomTextField("Téléphone 1");
        tfTel2 = new CustomTextField("Téléphone 2");
        tfSite = new CustomTextField("Site Web");
        tfInsta = new CustomTextField("Instagram");
        tfFb = new CustomTextField("Facebook");

        taDesc = new JTextArea(4, 20);
        taDesc.setLineWrap(true);
        taDesc.setWrapStyleWord(true);
        taDesc.setBorder(BorderFactory.createTitledBorder("Description"));
        taDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        addStart(content, gc, "Nom", tfNom);
        addStart(content, gc, "Adresse", tfAdresse);
        addStart(content, gc, "Email", tfEmail);
        addStart(content, gc, "Tel 1", tfTel1);
        addStart(content, gc, "Tel 2", tfTel2);
        addStart(content, gc, "Site Web", tfSite);
        addStart(content, gc, "Instagram", tfInsta);
        addStart(content, gc, "Facebook", tfFb);

        gc.gridx = 0;
        gc.gridy++;
        gc.gridwidth = 2;
        content.add(new JScrollPane(taDesc), gc);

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
        pack();
        setLocationRelativeTo(owner);
        setVisible(true);
    }

    private void addStart(JPanel p, GridBagConstraints gc, String label, JComponent comp) {
        gc.gridx = 0;
        gc.weightx = 0.3;
        p.add(new JLabel(label), gc);
        gc.gridx = 1;
        gc.weightx = 0.7;
        p.add(comp, gc);
        gc.gridy++;
    }

    private void fillData() {
        if (existingCabinet == null)
            return;
        tfNom.setText(existingCabinet.getNom());
        tfAdresse.setText(existingCabinet.getAdresse());
        tfEmail.setText(existingCabinet.getEmail());
        tfTel1.setText(existingCabinet.getTel1());
        tfTel2.setText(existingCabinet.getTel2());
        tfSite.setText(existingCabinet.getSiteWeb());
        tfInsta.setText(existingCabinet.getInstagram());
        tfFb.setText(existingCabinet.getFacebook());
        taDesc.setText(existingCabinet.getDescription());
    }

    private void save() {
        CabinetMedical c = existingCabinet != null ? existingCabinet : new CabinetMedical();
        c.setNom(tfNom.getText());
        c.setAdresse(tfAdresse.getText());
        c.setEmail(tfEmail.getText());
        c.setTel1(tfTel1.getText());
        c.setTel2(tfTel2.getText());
        c.setSiteWeb(tfSite.getText());
        c.setInstagram(tfInsta.getText());
        c.setFacebook(tfFb.getText());
        c.setDescription(taDesc.getText());

        try {
            controller.saveCabinet(c);
            Alert.success(this, "Cabinet enregistré !");
            dispose();
            if (onSuccess != null)
                onSuccess.run();
        } catch (Exception e) {
            e.printStackTrace();
            Alert.error(this, "Erreur lors de l'enregistrement.");
        }
    }
}
