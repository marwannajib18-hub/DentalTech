package ma.project.dentalTech.service.statisticsModule.impl;

import ma.project.dentalTech.entities.cabinet.Revenues;
import ma.project.dentalTech.repository.modules.agenda.api.RdvRepository;
import ma.project.dentalTech.repository.modules.cabinet.api.RevenuesRepository;
import ma.project.dentalTech.repository.modules.patient.api.PatientRepository;
import ma.project.dentalTech.repository.modules.users.api.UtilisateurRepository;
import ma.project.dentalTech.service.statisticsModule.api.StatisticsService;

import java.time.LocalDate;
import java.util.List;

public class StatisticsServiceImpl implements StatisticsService {

    private final PatientRepository patientRepository;
    private final UtilisateurRepository<ma.project.dentalTech.entities.users.Utilisateur> utilisateurRepository;
    private final RdvRepository rdvRepository;
    private final RevenuesRepository revenuesRepository;

    public StatisticsServiceImpl(PatientRepository patientRepository,
            UtilisateurRepository<ma.project.dentalTech.entities.users.Utilisateur> utilisateurRepository,
            RdvRepository rdvRepository,
            RevenuesRepository revenuesRepository) {
        this.patientRepository = patientRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.rdvRepository = rdvRepository;
        this.revenuesRepository = revenuesRepository;
    }

    @Override
    public int getPointsTotal(Long cabinetId) {
        return patientRepository.findAllByCabinetId(cabinetId).size();
    }

    @Override
    public int getUsersTotal(Long cabinetId) {
        return utilisateurRepository.findAllByCabinetId(cabinetId).size();
    }

    @Override
    public int getTodayRdvCount(Long cabinetId) {
        return rdvRepository.findTodayRdv(cabinetId).size();
    }

    @Override
    public double getMonthlyRevenue(Long cabinetId) {
        // Calculate revenue for current month
        LocalDate now = LocalDate.now();
        List<Revenues> all = revenuesRepository.findAllByCabinetId(cabinetId);
        // Filter in memory for now as repo doesn't support date range yet or we are
        // lazy
        return all.stream()
                .filter(r -> r.getDate() != null &&
                        r.getDate().getMonth() == now.getMonth() &&
                        r.getDate().getYear() == now.getYear())
                .mapToDouble(Revenues::getMontant)
                .sum();
    }
}
