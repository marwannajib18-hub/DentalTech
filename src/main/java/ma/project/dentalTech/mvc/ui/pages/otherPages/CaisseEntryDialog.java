package ma.project.dentalTech.mvc.ui.pages.otherPages;

import ma.project.dentalTech.mvc.ui.palette.buttons.CustomButton;
import ma.project.dentalTech.mvc.ui.palette.fields.CustomTextField;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class CaisseEntryDialog extends JDialog {

    private CustomTextField tfTitre;
    private CustomTextField tfMontant;
    private boolean confirmed = false;

    public CaisseEntryDialog(Window owner, String title, String currentTitre, Double currentMontant) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setLayout(new BorderLayout());

        JPanel content = new JPanel(new GridLayout(0, 1, 10, 10));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        tfTitre = new CustomTextField("Titre");
        if (currentTitre != null)
            tfTitre.setText(currentTitre);

        tfMontant = new CustomTextField("Montant");
        if (currentMontant != null)
            tfMontant.setText(String.valueOf(currentMontant));

        content.add(new JLabel("Titre:"));
        content.add(tfTitre);
        content.add(new JLabel("Montant (MAD):"));
        content.add(tfMontant);

        add(content, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(Color.WHITE);
        JButton btnSave = new CustomButton("Enregistrer", new Color(46, 204, 113), Color.WHITE);
        btnSave.addActionListener(e -> {
            if (validateInput()) {
                confirmed = true;
                dispose();
            }
        });
        JButton btnCancel = new JButton("Annuler");
        btnCancel.addActionListener(e -> dispose());

        footer.add(btnCancel);
        footer.add(btnSave);
        add(footer, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);
    }

    private boolean validateInput() {
        if (tfTitre.getText().isBlank())
            return false;
        try {
            Double.parseDouble(tfMontant.getText());
            return true;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Montant invalide");
            return false;
        }
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getTitre() {
        return tfTitre.getText();
    }

    public Double getMontant() {
        return Double.parseDouble(tfMontant.getText());
    }
}
