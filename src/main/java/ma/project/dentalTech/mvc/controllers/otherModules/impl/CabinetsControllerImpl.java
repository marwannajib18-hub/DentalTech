package ma.project.dentalTech.mvc.controllers.otherModules.impl;

import javax.swing.JPanel;

import lombok.RequiredArgsConstructor;
import ma.project.dentalTech.entities.cabinet.CabinetMedical;
import ma.project.dentalTech.mvc.controllers.otherModules.api.CabinetsController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.pages.otherPages.CabinetsPanel;
import ma.project.dentalTech.repository.modules.cabinet.api.CabinetMedicalRepository;

import java.util.List;

@RequiredArgsConstructor
public class CabinetsControllerImpl implements CabinetsController {

    private final CabinetMedicalRepository cabinetRepository;
    private JPanel cached;

    @Override
    public JPanel getView(UserPrincipal principal) {
        if (cached == null)
            cached = new CabinetsPanel(principal, this);
        return cached;
    }

    @Override
    public List<CabinetMedical> getAllCabinets() {
        return cabinetRepository.findAll();
    }

    @Override
    public void saveCabinet(CabinetMedical cabinet) {
        if (cabinet.getId() == null) {
            cabinetRepository.save(cabinet);
        } else {
            cabinetRepository.update(cabinet);
        }
    }

    @Override
    public void deleteCabinet(CabinetMedical cabinet) {
        if (cabinet != null && cabinet.getId() != null) {
            cabinetRepository.delete(cabinet.getId());
        }
    }
}
