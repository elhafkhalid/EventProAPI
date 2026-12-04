package com.ex.eventpro_api.event.internal.service;

import com.ex.eventpro_api.core.exception.ResourceNotFoundException;
import com.ex.eventpro_api.event.api.EventFacade;
import com.ex.eventpro_api.event.api.dto.EventDto;
import com.ex.eventpro_api.promotion.api.PromotionFacade;
import com.ex.eventpro_api.reservation.internal.dto.request.ReservationLineRequest;
import com.ex.eventpro_api.reservation.internal.dto.request.ReservationRequest;
import com.ex.eventpro_api.reservation.internal.dto.response.ReservationResponse;
import com.ex.eventpro_api.reservation.internal.entity.Reservation;
import com.ex.eventpro_api.reservation.internal.enums.ReservationStatus;
import com.ex.eventpro_api.reservation.internal.mapper.ReservationMapper;
import com.ex.eventpro_api.reservation.internal.repository.ReservationRepository;
import com.ex.eventpro_api.reservation.internal.service.Impl.ReservationServiceImpl;
import com.ex.eventpro_api.reservation.internal.service.PricingService;
import com.ex.eventpro_api.reservation.internal.service.ReservationLineService;
import com.ex.eventpro_api.user.api.UserFacade;
import com.ex.eventpro_api.user.api.dto.ClientDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private ReservationLineService lineService;
    @Mock
    private PricingService pricingService;
    @Mock
    private ReservationMapper reservationMapper;
    @Mock
    private UserFacade userFacade;
    @Mock
    private PromotionFacade promotionFacade;
    @Mock
    private EventFacade eventFacade;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private ReservationRequest validRequest;
    private ClientDto mockClient;
    private EventDto mockEvent;

    @BeforeEach
    void setUp() {
        // Préparation d'une ligne de réservation valide (ID catégorie 5, quantité 2)
        ReservationLineRequest lineRequest = new ReservationLineRequest(5L, 2);

        // Préparation de la requête avec les 4 arguments exacts de ton record
        validRequest = new ReservationRequest(1L, 10L, null, List.of(lineRequest));

        // Attention : J'utilise un constructeur fictif pour ClientDto et EventDto.
        // Si ce sont des records, vérifie l'ordre exact des paramètres.
        mockClient = mock(ClientDto.class);
        mockEvent = mock(EventDto.class);
    }

    // =====================================================================
    // TEST 1 : Création réussie (Vérification du statut et de l'expiration)
    // =====================================================================
    @Test
    void createReservation_ShouldCreatePendingPaymentReservationWith10MinExpiration() {
        // ARRANGE
        when(userFacade.getClientById(1L)).thenReturn(mockClient);
        when(eventFacade.getEventById(10L)).thenReturn(mockEvent);

        // On simule le service de lignes qui renvoie une liste (même vide, on s'en fiche pour ce test)
        when(lineService.processLines(any(), any(), any())).thenReturn(List.of());

        // On simule le calcul du prix
        when(pricingService.calculateTotal(any(), any())).thenReturn(new BigDecimal("200.00"));

        // On simule la sauvegarde en base
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));

        // On simule le mapper pour éviter un NullPointerException à la fin
        when(reservationMapper.toResponse(any(Reservation.class))).thenReturn(mock(ReservationResponse.class));

        // ACT
        LocalDateTime beforeCall = LocalDateTime.now();
        reservationService.createReservation(validRequest);
        LocalDateTime afterCall = LocalDateTime.now();

        // ASSERT
        verify(reservationRepository).save(argThat(reservation -> {
            // 1. Statut initial obligatoire
            assertEquals(ReservationStatus.PENDING_PAYMENT, reservation.getStatus());

            // 2. Le montant total doit être calculé
            assertEquals(new BigDecimal("200.00"), reservation.getTotalAmount());

            // 3. Vérification de l'expiration (environ 10 minutes après la création)
            assertTrue(reservation.getExpirationDate().isAfter(beforeCall.plusMinutes(9)));
            assertTrue(reservation.getExpirationDate().isBefore(afterCall.plusMinutes(11)));

            // 4. Référence générée
            assertTrue(reservation.getReference().startsWith("RES-"));

            return true;
        }));
    }

    // =====================================================================
    // TEST 2 : Vérification stricte des dépendances (Client introuvable)
    // =====================================================================
    @Test
    void createReservation_ShouldThrowException_WhenClientDoesNotExist() {
        // ARRANGE : On simule que le client n'existe pas
        when(userFacade.getClientById(1L)).thenThrow(new ResourceNotFoundException("Client introuvable"));

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> {
            reservationService.createReservation(validRequest);
        });

        // VÉRIFICATION : Le reste du code ne doit jamais s'exécuter
        verify(eventFacade, never()).getEventById(anyLong());
        verify(reservationRepository, never()).save(any());
    }

    // =====================================================================
    // TEST 3 : Règle métier des 10 minutes (Test unitaire de l'entité)
    // =====================================================================
    @Test
    void reservationEntity_ExpireMethod_ShouldChangeStatusToExpired() {
        // ARRANGE
        Reservation reservation = Reservation.builder()
                .status(ReservationStatus.PENDING_PAYMENT)
                .build();

        // ACT
        reservation.expire();

        // ASSERT
        assertEquals(ReservationStatus.EXPIRED, reservation.getStatus(),
                "Le statut de la réservation doit passer à EXPIRED après expiration.");
    }
}