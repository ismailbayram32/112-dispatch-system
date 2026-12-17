package com.merkez112.dispatch;

import com.merkez112.dispatch.entity.Facility;
import com.merkez112.dispatch.entity.Location;
import com.merkez112.dispatch.entity.Team;
import com.merkez112.dispatch.entity.User;
import com.merkez112.dispatch.enums.FacilityType;
import com.merkez112.dispatch.enums.Role;
import com.merkez112.dispatch.enums.TeamStatus;
import com.merkez112.dispatch.enums.TeamType;
import com.merkez112.dispatch.repository.DispatchRepository;
import com.merkez112.dispatch.repository.FacilityRepository;
import com.merkez112.dispatch.repository.IncidentRepository;
import com.merkez112.dispatch.repository.TeamRepository;
import com.merkez112.dispatch.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final FacilityRepository facilityRepository;
    private final IncidentRepository incidentRepository;
    private final DispatchRepository dispatchRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      TeamRepository teamRepository,
                      FacilityRepository facilityRepository,
                      IncidentRepository incidentRepository,
                      DispatchRepository dispatchRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository     = userRepository;
        this.teamRepository     = teamRepository;
        this.facilityRepository = facilityRepository;
        this.incidentRepository = incidentRepository;
        this.dispatchRepository = dispatchRepository;
        this.passwordEncoder    = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUsers();

        boolean facilitiesOk = facilityRepository.count() == 15;
        boolean teamsOk = teamRepository.count() == 75;
        boolean baseFacilityOk = teamsOk && teamRepository.findAll().stream()
                .allMatch(t -> t.getBaseFacility() != null);

        if (facilitiesOk && teamsOk && baseFacilityOk) {
            log.info("Seed verisi güncel, atlanıyor.");
            return;
        }

        log.info("Eksik/hatalı seed verisi tespit edildi — yeniden oluşturuluyor.");
        clearOperationalData();
        seedFacilitiesAndTeams();
    }

    // ── Kullanıcılar ────────────────────────────────────────────────

    private void seedUsers() {
        if (userRepository.existsByUsername("admin")) return;

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setFullName("Sistem Yöneticisi");
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);

        User operator = new User();
        operator.setUsername("operatör");
        operator.setPassword(passwordEncoder.encode("112112"));
        operator.setFullName("Merkez Operatörü");
        operator.setRole(Role.OPERATOR);
        userRepository.save(operator);

        log.info("Kullanıcılar oluşturuldu.");
    }

    // ── Mevcut operasyonel verileri temizle ─────────────────────────

    private void clearOperationalData() {
        // İhbarlar ve dispatch'ler kasıtlı olarak silinmiyor — geçmiş atama kaydı korunuyor.
        // Dispatch'lerdeki team FK'sı NULL yapılır; teamCode snapshot'ı sayesinde
        // hangi ekibin gittiği bilgisi yine de görünür.
        dispatchRepository.detachAllTeams();
        teamRepository.deleteAll();
        facilityRepository.deleteAll();
        log.info("Eski ekip/tesis verileri temizlendi (ihbarlar ve atama geçmişi korundu).");
    }

    // ── Tesisler + Araçlar ──────────────────────────────────────────

    private void seedFacilitiesAndTeams() {

        // ── Hastaneler (AMBULANS) ────────────────────────────────
        addFacilityWithTeams("Kartal E.A. Hastanesi",
                FacilityType.HASTANE, 40.9103, 29.1851, 350, 210, "KRL", TeamType.AMBULANS);

        addFacilityWithTeams("Göztepe Şehir Hastanesi",
                FacilityType.HASTANE, 40.9826, 29.0661, 500, 380, "GZT", TeamType.AMBULANS);

        addFacilityWithTeams("Bakırköy Dr. Sadi Konuk Hastanesi",
                FacilityType.HASTANE, 40.9808, 28.8682, 280, 195, "BKR", TeamType.AMBULANS);

        addFacilityWithTeams("Şişli Etfal E.A. Hastanesi",
                FacilityType.HASTANE, 41.0615, 28.9873, 320, 240, "SSL", TeamType.AMBULANS);

        addFacilityWithTeams("Haseki E.A. Hastanesi",
                FacilityType.HASTANE, 41.0123, 28.9492, 250, 175, "HSK", TeamType.AMBULANS);

        // ── Emniyet Müdürlükleri (POLİS) ────────────────────────
        addFacilityWithTeams("Kadıköy İlçe Emniyet Müd.",
                FacilityType.POLIS_MERKEZI, 40.9866, 29.0287, 90, 48, "KDK", TeamType.POLIS);

        addFacilityWithTeams("Beşiktaş İlçe Emniyet Müd.",
                FacilityType.POLIS_MERKEZI, 41.0420, 29.0067, 75, 39, "BST", TeamType.POLIS);

        addFacilityWithTeams("Fatih İlçe Emniyet Müd.",
                FacilityType.POLIS_MERKEZI, 41.0055, 28.9450, 100, 62, "FTH", TeamType.POLIS);

        addFacilityWithTeams("Bakırköy İlçe Emniyet Müd.",
                FacilityType.POLIS_MERKEZI, 40.9816, 28.8730, 80, 44, "BKP", TeamType.POLIS);

        addFacilityWithTeams("Üsküdar İlçe Emniyet Müd.",
                FacilityType.POLIS_MERKEZI, 41.0244, 29.0148, 85, 55, "USK", TeamType.POLIS);

        // ── İtfaiye İstasyonları (İTFAİYE) ──────────────────────
        addFacilityWithTeams("Kadıköy İtfaiye İstasyonu",
                FacilityType.ITFAIYE_ISTASYONU, 40.9921, 29.0420, 0, 0, "KDI", TeamType.ITFAIYE);

        addFacilityWithTeams("Beşiktaş İtfaiye İstasyonu",
                FacilityType.ITFAIYE_ISTASYONU, 41.0410, 29.0073, 0, 0, "BSI", TeamType.ITFAIYE);

        addFacilityWithTeams("Fatih İtfaiye İstasyonu",
                FacilityType.ITFAIYE_ISTASYONU, 41.0157, 28.9393, 0, 0, "FTI", TeamType.ITFAIYE);

        addFacilityWithTeams("Bakırköy İtfaiye İstasyonu",
                FacilityType.ITFAIYE_ISTASYONU, 40.9853, 28.8723, 0, 0, "BKI", TeamType.ITFAIYE);

        addFacilityWithTeams("Üsküdar İtfaiye İstasyonu",
                FacilityType.ITFAIYE_ISTASYONU, 41.0251, 29.0152, 0, 0, "USI", TeamType.ITFAIYE);

        log.info("15 tesis ve 75 araç oluşturuldu.");
    }

    private void addFacilityWithTeams(String name, FacilityType type,
                                      double lat, double lng,
                                      int capacity, int occupancy,
                                      String prefix, TeamType teamType) {
        // Tesis
        Facility facility = new Facility();
        facility.setName(name);
        facility.setType(type);
        facility.setTotalCapacity(capacity);
        facility.setCurrentOccupancy(occupancy);
        Location loc = new Location();
        loc.setLatitude(lat);
        loc.setLongitude(lng);
        facility.setLocation(loc);
        facility = facilityRepository.save(facility);

        // 5 araç — her biri tam tesis konumunda başlar
        String typeCode = switch (teamType) {
            case AMBULANS -> "AMB";
            case POLIS    -> "POL";
            case ITFAIYE  -> "ITF";
        };

        for (int i = 1; i <= 5; i++) {
            Team team = new Team();
            team.setTeamCode(String.format("%s-%s-%02d", prefix, typeCode, i));
            team.setType(teamType);
            team.setStatus(TeamStatus.MUSAIT);
            team.setBaseFacility(facility);
            Location tLoc = new Location();
            tLoc.setLatitude(lat);
            tLoc.setLongitude(lng);
            team.setLastKnownLocation(tLoc);
            teamRepository.save(team);
        }
    }
}
