package ma.project.dentalTech.mvc.controllers.otherModules.impl;

import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import ma.project.dentalTech.entities.cabinet.Charges;
import ma.project.dentalTech.entities.cabinet.Revenues;
import ma.project.dentalTech.mvc.controllers.otherModules.api.CaisseController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.pages.otherPages.CaissePanel;
import ma.project.dentalTech.repository.modules.cabinet.api.ChargesRepository;
import ma.project.dentalTech.repository.modules.cabinet.api.RevenuesRepository;

import java.util.List;

@RequiredArgsConstructor
public class CaisseControllerImpl implements CaisseController {

    private final ChargesRepository chargesRepository;
    private final RevenuesRepository revenuesRepository;
    private JPanel cached;

    @Override
    public JPanel getView(UserPrincipal principal) {
        if (cached == null)
            cached = new CaissePanel(principal, this);
        return cached;
    }

    @Override
    public List<Charges> getAllCharges(Long cabinetId) {
        if (cabinetId == null) {
            return chargesRepository.findAll();
        }
        return chargesRepository.findAllByCabinetId(cabinetId);
    }

    @Override
    public List<Revenues> getAllRevenues(Long cabinetId) {
        if (cabinetId == null) {
            return revenuesRepository.findAll();
        }
        return revenuesRepository.findAllByCabinetId(cabinetId);
    }

    @Override
    public void addCharge(Charges charge) {
        if (charge.getCabinetId() == null) {
            charge.setCabinetId(1L);
        }
        chargesRepository.save(charge);
    }

    @Override
    public void addRevenue(Revenues revenue) {
        if (revenue.getCabinetId() == null) {
            revenue.setCabinetId(1L);
        }
        revenuesRepository.save(revenue);
    }

    @Override
    public void updateCharge(Charges charge) {
        chargesRepository.update(charge);
    }

    @Override
    public void updateRevenue(Revenues revenue) {
        revenuesRepository.update(revenue);
    }

    @Override
    public void deleteCharge(Charges charge) {
        chargesRepository.delete(charge.getId());
    }

    @Override
    public void deleteRevenue(Revenues revenue) {
        revenuesRepository.delete(revenue.getId());
    }
}
