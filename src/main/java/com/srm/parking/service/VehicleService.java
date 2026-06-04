package com.srm.parking.service;

import com.srm.parking.dto.VehicleRequest;
import com.srm.parking.entity.Student;
import com.srm.parking.entity.Vehicle;
import com.srm.parking.exception.BadRequestException;
import com.srm.parking.exception.ResourceNotFoundException;
import com.srm.parking.repository.StudentRepository;
import com.srm.parking.repository.VehicleRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final StudentRepository studentRepository;

    public VehicleService(VehicleRepository vehicleRepository, StudentRepository studentRepository) {
        this.vehicleRepository = vehicleRepository;
        this.studentRepository = studentRepository;
    }

    public List<Vehicle> findAll() {
        return vehicleRepository.findAll();
    }

    public List<Vehicle> findByStudent(Long studentId) {
        return vehicleRepository.findByStudentId(studentId);
    }

    public Vehicle findById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id " + id));
    }

    public Vehicle create(VehicleRequest request) {
        String plate = request.registrationPlate().toUpperCase().replace(" ", "");
        if (vehicleRepository.existsByRegistrationPlate(plate)) {
            throw new BadRequestException("Vehicle registration plate already exists");
        }

        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + request.studentId()));

        Vehicle vehicle = new Vehicle();
        vehicle.setRegistrationPlate(plate);
        vehicle.setVehicleType(request.vehicleType());
        vehicle.setModel(request.model());
        vehicle.setColor(request.color());
        vehicle.setSpaceConsumptionSize(request.spaceConsumptionSize() == null
                ? defaultSpaceUnits(request.vehicleType().name())
                : request.spaceConsumptionSize());
        vehicle.setStudent(student);
        return vehicleRepository.save(vehicle);
    }

    private int defaultSpaceUnits(String vehicleType) {
        return switch (vehicleType) {
            case "BIKE", "TWO_WHEELER" -> 1;
            case "SUV", "EV" -> 3;
            default -> 2;
        };
    }
}
