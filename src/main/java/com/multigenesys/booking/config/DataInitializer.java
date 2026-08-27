package com.multigenesys.booking.config;

import com.multigenesys.booking.entity.*;
import com.multigenesys.booking.repository.ReservationRepository;
import com.multigenesys.booking.repository.ResourceRepository;
import com.multigenesys.booking.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final ResourceRepository resourceRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           ResourceRepository resourceRepository,
                           ReservationRepository reservationRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.resourceRepository = resourceRepository;
        this.reservationRepository = reservationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedResources();
        seedReservations();
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            logger.info("Seeding initial users...");

            User admin = User.builder()
                    .username("admin")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("System Administrator")
                    .role(Role.ROLE_ADMIN)
                    .build();

            User user = User.builder()
                    .username("user")
                    .email("user@example.com")
                    .password(passwordEncoder.encode("user123"))
                    .fullName("Standard User")
                    .role(Role.ROLE_USER)
                    .build();

            User john = User.builder()
                    .username("john")
                    .email("john.doe@example.com")
                    .password(passwordEncoder.encode("user123"))
                    .fullName("John Doe")
                    .role(Role.ROLE_USER)
                    .build();

            userRepository.saveAll(List.of(admin, user, john));
            logger.info("Seeded users: admin (ROLE_ADMIN), user (ROLE_USER), john (ROLE_USER)");
        }
    }

    private void seedResources() {
        if (resourceRepository.count() == 0) {
            logger.info("Seeding initial resources...");

            Resource r1 = Resource.builder()
                    .name("Executive Boardroom")
                    .description("Premium 16-person boardroom with 4K display, polycom audio, and whiteboard.")
                    .type(ResourceType.ROOM)
                    .pricePerHour(new BigDecimal("120.00"))
                    .capacity(16)
                    .isAvailable(true)
                    .build();

            Resource r2 = Resource.builder()
                    .name("Conference Room A")
                    .description("8-person team meeting room with TV display and HDMI hookup.")
                    .type(ResourceType.ROOM)
                    .pricePerHour(new BigDecimal("50.00"))
                    .capacity(8)
                    .isAvailable(true)
                    .build();

            Resource r3 = Resource.builder()
                    .name("Tesla Model 3")
                    .description("Company electric sedan for executive travel, range 300 miles.")
                    .type(ResourceType.VEHICLE)
                    .pricePerHour(new BigDecimal("45.00"))
                    .capacity(5)
                    .isAvailable(true)
                    .build();

            Resource r4 = Resource.builder()
                    .name("Sony 4K Laser Cinema Projector")
                    .description("Portable ultra-bright 4K projector suitable for auditoriums and events.")
                    .type(ResourceType.EQUIPMENT)
                    .pricePerHour(new BigDecimal("25.00"))
                    .capacity(1)
                    .isAvailable(true)
                    .build();

            Resource r5 = Resource.builder()
                    .name("Main Auditorium Hall")
                    .description("Large event hall with stage, lighting, surround sound, and seating for 150.")
                    .type(ResourceType.FACILITY)
                    .pricePerHour(new BigDecimal("250.00"))
                    .capacity(150)
                    .isAvailable(true)
                    .build();

            resourceRepository.saveAll(List.of(r1, r2, r3, r4, r5));
            logger.info("Seeded 5 initial resources.");
        }
    }

    private void seedReservations() {
        if (reservationRepository.count() == 0) {
            logger.info("Seeding sample reservations...");
            User user = userRepository.findByUsername("user").orElse(null);
            User admin = userRepository.findByUsername("admin").orElse(null);
            Resource r1 = resourceRepository.findByNameIgnoreCase("Executive Boardroom").orElse(null);
            Resource r2 = resourceRepository.findByNameIgnoreCase("Conference Room A").orElse(null);

            if (user != null && r1 != null) {
                LocalDateTime start = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0);
                LocalDateTime end = start.plusHours(2);

                Reservation res1 = Reservation.builder()
                        .user(user)
                        .resource(r1)
                        .startTime(start)
                        .endTime(end)
                        .status(ReservationStatus.CONFIRMED)
                        .totalPrice(new BigDecimal("240.00"))
                        .notes("Q3 Strategy Planning")
                        .build();

                reservationRepository.save(res1);
            }

            if (user != null && r2 != null) {
                LocalDateTime start = LocalDateTime.now().plusDays(3).withHour(14).withMinute(0).withSecond(0).withNano(0);
                LocalDateTime end = start.plusHours(3);

                Reservation res2 = Reservation.builder()
                        .user(user)
                        .resource(r2)
                        .startTime(start)
                        .endTime(end)
                        .status(ReservationStatus.PENDING)
                        .totalPrice(new BigDecimal("150.00"))
                        .notes("Sprint Retrospective Meeting")
                        .build();

                reservationRepository.save(res2);
            }

            if (admin != null && r1 != null) {
                LocalDateTime start = LocalDateTime.now().plusDays(5).withHour(9).withMinute(0).withSecond(0).withNano(0);
                LocalDateTime end = start.plusHours(4);

                Reservation res3 = Reservation.builder()
                        .user(admin)
                        .resource(r1)
                        .startTime(start)
                        .endTime(end)
                        .status(ReservationStatus.CONFIRMED)
                        .totalPrice(new BigDecimal("480.00"))
                        .notes("Board of Directors Annual Review")
                        .build();

                reservationRepository.save(res3);
            }

            logger.info("Seeded sample reservations.");
        }
    }
}

