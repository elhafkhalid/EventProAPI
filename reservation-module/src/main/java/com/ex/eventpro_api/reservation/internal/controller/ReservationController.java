package com.ex.eventpro_api.reservation.internal.controller;

import com.ex.eventpro_api.reservation.internal.dto.request.ReservationRequest;
import com.ex.eventpro_api.reservation.internal.dto.response.ReservationResponse;
import com.ex.eventpro_api.reservation.internal.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;



@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse createReservation(@Valid @RequestBody ReservationRequest request) {
        return reservationService.createReservation(request);
    }

    @GetMapping("/client/{clientId}")
    @ResponseStatus(HttpStatus.OK)
    public List<ReservationResponse> getClientReservations(@PathVariable Long clientId) {
        return reservationService.getClientReservations(clientId);
    }

    @GetMapping("/recherche")
    @ResponseStatus(HttpStatus.OK)
    public List<ReservationResponse> findReservationByEmailAndCateg(
            @RequestParam String email,
            @RequestParam int quantiteMin,
            @RequestParam String categName,
            @RequestParam Long eventId
    ) {
        return reservationService.findReservationByEmailAndCateg(email, quantiteMin, categName, eventId);
    }

}