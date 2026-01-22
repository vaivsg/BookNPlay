package com.booknplay.turf.service;

import com.booknplay.turf.domain.OnboardingStatus;
import com.booknplay.turf.domain.Turf;
import com.booknplay.turf.events.OnboardingStatusChangedEvent;
import com.booknplay.turf.repository.TurfRepository;
import com.booknplay.turf.repository.TurfSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.lang.NonNull;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@SuppressWarnings("NullAway")
class TurfManagementServiceIntegrationTest {

    @Autowired
    private TurfRepository turfRepository;

    @Autowired
    private TurfSlotRepository turfSlotRepository;

    @Autowired
    private TurfManagementService turfManagementService;

    @MockBean
    private org.springframework.kafka.core.KafkaTemplate<String, OnboardingStatusChangedEvent> kafkaTemplate;

    @BeforeEach
    void cleanDatabase() {
        turfSlotRepository.deleteAll();
        turfRepository.deleteAll();
    }

    @Test
    void listApprovedWithoutFilterReturnsAllApprovedTurfs() {
        Turf indoor = approvedTurf(true, "Indoor Arena");
        Turf outdoor = approvedTurf(false, "Outdoor Field");
        turfRepository.save(indoor);
        turfRepository.save(outdoor);

        var responses = turfManagementService.listApproved(null);

        assertThat(responses)
                .extracting(r -> r.name())
                .containsExactlyInAnyOrder("Indoor Arena", "Outdoor Field");
    }

    @Test
    void listApprovedWithIndoorTrueReturnsOnlyIndoorTurfs() {
        Turf indoor = approvedTurf(true, "Indoor Arena");
        Turf outdoor = approvedTurf(false, "Outdoor Field");
        turfRepository.save(indoor);
        turfRepository.save(outdoor);

        var responses = turfManagementService.listApproved(Boolean.TRUE);

        assertThat(responses)
                .hasSize(1)
                .first()
                .extracting(r -> r.name())
                .isEqualTo("Indoor Arena");
    }

    @Test
    void listApprovedWithIndoorFalseReturnsOnlyOutdoorTurfs() {
        Turf indoor = approvedTurf(true, "Indoor Arena");
        Turf outdoor = approvedTurf(false, "Outdoor Field");
        turfRepository.save(indoor);
        turfRepository.save(outdoor);

        var responses = turfManagementService.listApproved(Boolean.FALSE);

        assertThat(responses)
                .hasSize(1)
                .first()
                .extracting(r -> r.name())
                .isEqualTo("Outdoor Field");
    }

    @Test
    void listApprovedIgnoresNonApprovedTurfs() {
        Turf approvedIndoor = approvedTurf(true, "Indoor Arena");
        Turf pendingIndoor = turf(true, "Pending Indoor", OnboardingStatus.PENDING);
        turfRepository.save(approvedIndoor);
        turfRepository.save(pendingIndoor);

        var responses = turfManagementService.listApproved(Boolean.TRUE);

        assertThat(responses)
                .hasSize(1)
                .first()
                .extracting(r -> r.name())
                .isEqualTo("Indoor Arena");
    }

    private @NonNull Turf approvedTurf(boolean indoor, String name) {
        return turf(indoor, name, OnboardingStatus.APPROVED);
    }

    private @NonNull Turf turf(boolean indoor, String name, OnboardingStatus status) {
        Turf turf = new Turf();
        turf.setOwnerId(42L);
        turf.setName(name);
        turf.setAddress("123 Main Street");
        turf.setLatitude(12.9716);
        turf.setLongitude(77.5946);
        turf.setIndoor(indoor);
        turf.setSportTypes(new HashSet<>(List.of("FOOTBALL")));
        turf.setStatus(status);
        turf.setBasePrice(BigDecimal.valueOf(999.99));
        return turf;
    }
}


