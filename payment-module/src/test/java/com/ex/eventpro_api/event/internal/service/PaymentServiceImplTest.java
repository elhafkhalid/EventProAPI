package com.ex.eventpro_api.event.internal.service;

import com.ex.eventpro_api.payment.internal.dto.request.PaymentRequest;
import com.ex.eventpro_api.payment.internal.dto.response.PaymentResponse;
import com.ex.eventpro_api.payment.internal.entity.Payment;
import com.ex.eventpro_api.payment.internal.enums.PaymentStatus;
import com.ex.eventpro_api.payment.internal.mapper.PaymentMapper;
import com.ex.eventpro_api.payment.internal.repository.PaymentRepository;
import com.ex.eventpro_api.payment.internal.service.Impl.PaymentServiceImpl;
import com.ex.eventpro_api.payment.internal.service.PaymentValidationService;
import com.ex.eventpro_api.reservation.api.ReservationFacade;
import com.ex.eventpro_api.reservation.api.dto.ReservationDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private PaymentMapper paymentMapper;
    @Mock
    private PaymentValidationService validationService;
    @Mock
    private ReservationFacade reservationFacade;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private PaymentRequest paymentRequest;
    private ReservationDto mockReservationDto;

    @BeforeEach
    void setUp() {
        // Initialisation de la requête avec les 4 paramètres de ton record
        paymentRequest = new PaymentRequest(1L, 10L, "unique-key-123", new BigDecimal("150.00"));

        // Création d'un mock pour le DTO de réservation
        mockReservationDto = mock(ReservationDto.class);
    }

    // =====================================================================
    // TEST 1 : Paiement normal (Succès)
    // =====================================================================
    @Test
    void processPayment_ShouldProcessSuccessfully_WhenValid() {
        // ARRANGE
        when(validationService.getAndValidateReservation(paymentRequest)).thenReturn(mockReservationDto);
        when(validationService.checkIdempotency(paymentRequest)).thenReturn(Optional.empty());

        // On simule la sauvegarde en renvoyant l'objet tel quel
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));

        // On simule le mapper pour éviter une NullPointerException
        when(paymentMapper.toResponse(any(Payment.class))).thenReturn(mock(PaymentResponse.class));

        // ACT
        PaymentResponse response = paymentService.processPayment(paymentRequest);

        // ASSERT
        assertNotNull(response);

        // On vérifie que la réservation a bien été confirmée
        verify(reservationFacade, times(1)).confirmReservation(anyLong());

        // On vérifie que le paiement a été sauvegardé avec les bonnes données
        verify(paymentRepository).save(argThat(payment -> {
            assertEquals(PaymentStatus.SUCCESS, payment.getStatus()); // Le statut doit passer à SUCCESS
            assertEquals("unique-key-123", payment.getIdempotencyKey());
            assertEquals(new BigDecimal("150.00"), payment.getAmount());
            assertTrue(payment.getReference().startsWith("PAY-")); // La référence générée
            return true;
        }));
    }

    // =====================================================================
    // TEST 2 : Mécanisme d'idempotence (Sécurité anti-double paiement)
    // =====================================================================
    @Test
    void processPayment_ShouldReturnExistingPayment_WhenIdempotencyKeyIsReused() {
        // ARRANGE
        PaymentResponse existingResponse = mock(PaymentResponse.class);

        when(validationService.getAndValidateReservation(paymentRequest)).thenReturn(mockReservationDto);

        // On simule que la clé d'idempotence existe déjà et renvoie un paiement
        when(validationService.checkIdempotency(paymentRequest)).thenReturn(Optional.of(existingResponse));

        // ACT
        PaymentResponse result = paymentService.processPayment(paymentRequest);

        // ASSERT
        assertNotNull(result);
        assertEquals(existingResponse, result);

        // CRUCIAL : Le paiement ne doit PAS être sauvegardé une deuxième fois
        verify(paymentRepository, never()).save(any(Payment.class));

        // CRUCIAL : La réservation ne doit PAS être re-confirmée
        verify(reservationFacade, never()).confirmReservation(anyLong());
    }

    // =====================================================================
    // TEST 3 : Échec de validation (Ex: Réservation expirée ou introuvable)
    // =====================================================================
    @Test
    void processPayment_ShouldThrowException_WhenValidationFails() {
        // ARRANGE
        when(validationService.getAndValidateReservation(paymentRequest))
                .thenThrow(new RuntimeException("Réservation expirée ou introuvable"));

        // ACT & ASSERT
        assertThrows(RuntimeException.class, () -> {
            paymentService.processPayment(paymentRequest);
        });

        // VÉRIFICATION : Le paiement ne doit pas être créé, et la réservation pas confirmée
        verify(paymentRepository, never()).save(any());
        verify(reservationFacade, never()).confirmReservation(anyLong());
    }
}