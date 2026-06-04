package com.srm.parking.smart.entity;

import com.srm.parking.entity.ParkingSlot;
import com.srm.parking.entity.Vehicle;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "slot_reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne
    @JoinColumn(name = "slot_id", nullable = false)
    private ParkingSlot slot;

    @Column(nullable = false)
    private LocalDateTime reservedFrom;

    @Column(nullable = false)
    private LocalDateTime reservedUntil;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole reservedForRole;

    @Column(nullable = false, length = 28)
    private String status = "CONFIRMED";

    private String qrPayload;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public ParkingSlot getSlot() { return slot; }
    public void setSlot(ParkingSlot slot) { this.slot = slot; }
    public LocalDateTime getReservedFrom() { return reservedFrom; }
    public void setReservedFrom(LocalDateTime reservedFrom) { this.reservedFrom = reservedFrom; }
    public LocalDateTime getReservedUntil() { return reservedUntil; }
    public void setReservedUntil(LocalDateTime reservedUntil) { this.reservedUntil = reservedUntil; }
    public UserRole getReservedForRole() { return reservedForRole; }
    public void setReservedForRole(UserRole reservedForRole) { this.reservedForRole = reservedForRole; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getQrPayload() { return qrPayload; }
    public void setQrPayload(String qrPayload) { this.qrPayload = qrPayload; }
}
