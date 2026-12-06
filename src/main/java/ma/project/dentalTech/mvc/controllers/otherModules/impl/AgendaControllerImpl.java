package ma.project.dentalTech.mvc.controllers.otherModules.impl;

import ma.project.dentalTech.entities.agenda.RDV;
import ma.project.dentalTech.mvc.controllers.otherModules.api.AgendaController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.pages.otherPages.AgendaPanel;
import ma.project.dentalTech.repository.modules.agenda.api.RdvRepository;

import javax.swing.*;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class AgendaControllerImpl implements AgendaController {

    private final RdvRepository rdvRepository;

    public AgendaControllerImpl(RdvRepository rdvRepository) {
        this.rdvRepository = rdvRepository;
    }

    @Override
    public JComponent getView(UserPrincipal principal) {
        return new AgendaPanel(principal);
    }

    @Override
    public List<RDV> getRdvsByDate(LocalDate date, Long cabinetId) {
        if (date == null)
            return Collections.emptyList();

        List<RDV> rdvs = cabinetId == null ? rdvRepository.findAll() : rdvRepository.findAllByCabinetId(cabinetId);
        return rdvs.stream()
                .filter(r -> r.getDateHeure() != null && r.getDateHeure().toLocalDate().equals(date))
                .toList();
    }

    @Override
    public List<RDV> getRdvsByMedecin(Long medecinId) {
        if (medecinId == null)
            return Collections.emptyList();
        return rdvRepository.findByMedecinId(medecinId);
    }

    @Override
    public void createRdv(RDV rdv, Runnable onSuccess) {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                if (rdv.getCabinetId() == null) {
                    rdv.setCabinetId(1L);
                }
                rdvRepository.create(rdv);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (onSuccess != null)
                        onSuccess.run();
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "Erreur lors de l'enregistrement du RDV : " + e.getMessage(),
                            "Erreur RDV",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    @Override
    public void updateRdv(RDV rdv, Runnable onSuccess) {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                rdvRepository.update(rdv);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (onSuccess != null)
                        onSuccess.run();
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "Erreur lors de la modification du RDV : " + e.getMessage(),
                            "Erreur RDV",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    @Override
    public void deleteRdv(Long rdvId, Runnable onSuccess) {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                rdvRepository.deleteById(rdvId);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (onSuccess != null)
                        onSuccess.run();
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "Erreur lors de la suppression du RDV : " + e.getMessage(),
                            "Erreur RDV",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    @Override
    public void updateRdvStatus(Long rdvId, ma.project.dentalTech.entities.enums.StatutRDV status, Runnable onSuccess) {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                RDV rdv = rdvRepository.findById(rdvId)
                        .orElseThrow(() -> new IllegalStateException("RDV introuvable: " + rdvId));
                rdv.setStatut(status);
                rdvRepository.update(rdv);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (onSuccess != null)
                        onSuccess.run();
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "Erreur lors de la mise a jour du statut : " + e.getMessage(),
                            "Erreur RDV",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
