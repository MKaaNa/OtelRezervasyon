package com.MKaaN.OtelBackend.service;

import com.MKaaN.OtelBackend.dto.request.ReservationCreateRequest;
import com.MKaaN.OtelBackend.dto.request.ReservationUpdateRequest;
import com.MKaaN.OtelBackend.dto.response.ReservationResponse;
import com.MKaaN.OtelBackend.entity.Reservation;
import com.MKaaN.OtelBackend.entity.Room;
import com.MKaaN.OtelBackend.entity.User;
import com.MKaaN.OtelBackend.enums.ReservationStatus;
import com.MKaaN.OtelBackend.mapper.ReservationMapper;
import com.MKaaN.OtelBackend.repository.ReservationRepository;
import com.MKaaN.OtelBackend.repository.RoomRepository;
import com.MKaaN.OtelBackend.repository.UserRepository;
import com.MKaaN.OtelBackend.service.reservation.ReservationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private UserRepository userRepository;
    @Mock private RoomRepository roomRepository;
    @Mock private ReservationMapper reservationMapper;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private User testUser;
    private Room testRoom;
    private Reservation testReservation;

    @BeforeEach
    void setUp() {
        testUser = User.builder().email("test@test.com").build();
        testRoom = new Room();
        testRoom.setPrice(BigDecimal.valueOf(200));
        testReservation = Reservation.builder()
                .user(testUser)
                .room(testRoom)
                .startDate(LocalDate.now().plusDays(7))
                .endDate(LocalDate.now().plusDays(11))
                .checkInTime(java.time.LocalTime.of(14, 0))
                .status(ReservationStatus.CONFIRMED)
                .totalPrice(BigDecimal.valueOf(800))
                .build();
    }

    @Test
    void createReservation_setsUserFromSecurityContext() {
        SecurityContext ctx = mock(SecurityContext.class);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("test@test.com");
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(testUser));
        when(roomRepository.findById(any())).thenReturn(Optional.of(testRoom));
        when(reservationRepository.save(any())).thenReturn(testReservation);
        when(reservationMapper.toDTO(any())).thenReturn(new ReservationResponse());

        ReservationCreateRequest request = new ReservationCreateRequest();
        request.setRoomId("room-1");
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusDays(5));
        request.setGuestCount(2);

        reservationService.createReservation(request);

        verify(reservationRepository).save(argThat(r -> r.getUser().equals(testUser)));
    }

    @Test
    void createReservation_rejectsInvalidDateRange() {
        SecurityContext ctx = mock(SecurityContext.class);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("test@test.com");
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(testUser));
        when(roomRepository.findById(any())).thenReturn(Optional.of(testRoom));

        ReservationCreateRequest request = new ReservationCreateRequest();
        request.setRoomId("room-1");
        request.setStartDate(LocalDate.of(2025, 7, 10));
        request.setEndDate(LocalDate.of(2025, 7, 5));
        request.setGuestCount(2);

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(request));
    }

    @Test
    void getReservationById_throwsWhenNotFound() {
        when(reservationRepository.findById("nonexistent")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,
                () -> reservationService.getReservationById("nonexistent"));
    }

    @Test
    void cancelReservation_onlyOwnerCanCancel() {
        testReservation.setId("res-1");
        when(reservationRepository.findById("res-1")).thenReturn(Optional.of(testReservation));

        assertThrows(RuntimeException.class,
                () -> reservationService.cancelReservation("res-1", "other@test.com"));
    }

    @Test
    void cancelReservation_ownerCanCancel() {
        testReservation.setId("res-1");
        when(reservationRepository.findById("res-1")).thenReturn(Optional.of(testReservation));

        reservationService.cancelReservation("res-1", "test@test.com");

        verify(reservationRepository).save(argThat(r ->
                r.getStatus() == ReservationStatus.CANCELLED));
    }

    @Test
    void updateReservation_recalculatesPriceOnDateChange() {
        testReservation.setId("res-1");
        when(reservationRepository.findById("res-1")).thenReturn(Optional.of(testReservation));
        when(reservationRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(reservationMapper.toDTO(any())).thenReturn(new ReservationResponse());

        ReservationUpdateRequest update = new ReservationUpdateRequest();
        update.setEndDate(LocalDate.now().plusDays(14));

        reservationService.updateReservation("res-1", update);

        verify(reservationRepository).save(argThat(r ->
                r.getTotalPrice().compareTo(BigDecimal.valueOf(800)) != 0));
    }

    @Test
    void isReservationOwner_returnsTrueForOwner() {
        when(reservationRepository.findById("res-1")).thenReturn(Optional.of(testReservation));
        assertTrue(reservationService.isReservationOwner("res-1", "test@test.com"));
    }

    @Test
    void isReservationOwner_returnsFalseForNonOwner() {
        when(reservationRepository.findById("res-1")).thenReturn(Optional.of(testReservation));
        assertFalse(reservationService.isReservationOwner("res-1", "other@test.com"));
    }
}
