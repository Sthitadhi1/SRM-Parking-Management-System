package com.srm.parking.config;

import com.srm.parking.smart.entity.ParkingZone;
import com.srm.parking.smart.entity.UserAccount;
import com.srm.parking.smart.entity.UserRole;
import com.srm.parking.smart.entity.ZoneType;
import com.srm.parking.smart.repository.ParkingZoneRepository;
import com.srm.parking.smart.repository.UserAccountRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner smartPlatformSeed(ParkingZoneRepository zoneRepository,
                                      UserAccountRepository accountRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            if (zoneRepository.count() == 0) {
                List<ParkingZone> zones = List.of(
                        zone("Zone A", ZoneType.GENERAL, 96, 51, false, false, "North Entry Lane", "General smart grid", 0, 0),
                        zone("Zone B", ZoneType.GENERAL, 82, 39, false, false, "East Entry Lane", "Compact mixed-use grid", 0, 0),
                        zone("Zone C", ZoneType.GENERAL, 76, 58, false, false, "South Entry Lane", "High-density overflow grid", 0, 0),
                        zone("Faculty Zone", ZoneType.FACULTY, 54, 29, false, true, "Priority Entry Lane", "Professor reserved grid", 0, 0),
                        zone("Visitor Zone", ZoneType.VISITOR, 42, 19, false, false, "Visitor Entry Lane", "Temporary booking grid", 0, 0),
                        zone("EV Zone", ZoneType.EV, 30, 17, true, true, "EV Charging Lane", "Charging-enabled grid", 0, 0)
                );
                zoneRepository.saveAll(zones);
            }
            createAccount(accountRepository, passwordEncoder, "admin@smartparking.local", "admin@smartparking.local", UserRole.ADMIN);
            createAccount(accountRepository, passwordEncoder, "security@smartparking.local", "security@smartparking.local", UserRole.SECURITY);
            createAccount(accountRepository, passwordEncoder, "professor@smartparking.local", "professor@smartparking.local", UserRole.PROFESSOR);
            createAccount(accountRepository, passwordEncoder, "student@smartparking.local", "student@smartparking.local", UserRole.STUDENT);
        };
    }

    private static ParkingZone zone(String name, ZoneType type, int capacity, int occupied, boolean ev,
                                    boolean faculty, String gate, String landmark, double lat, double lon) {
        ParkingZone zone = new ParkingZone();
        zone.setName(name);
        zone.setZoneType(type);
        zone.setCapacity(capacity);
        zone.setOccupied(occupied);
        zone.setEvEnabled(ev);
        zone.setFacultyPriority(faculty);
        zone.setNearestGate(gate);
        zone.setLandmark(landmark);
        zone.setLatitude(lat);
        zone.setLongitude(lon);
        return zone;
    }

    private static void createAccount(UserAccountRepository repository, PasswordEncoder encoder,
                                      String username, String email, UserRole role) {
        if (repository.existsByUsername(username)) {
            return;
        }
        UserAccount account = new UserAccount();
        account.setUsername(username);
        account.setEmail(email);
        account.setPasswordHash(encoder.encode("srm@12345"));
        account.setRole(role);
        repository.save(account);
    }
}
