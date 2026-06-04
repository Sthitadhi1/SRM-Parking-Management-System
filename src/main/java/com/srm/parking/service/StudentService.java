package com.srm.parking.service;

import com.srm.parking.dto.StudentRequest;
import com.srm.parking.entity.Student;
import com.srm.parking.exception.BadRequestException;
import com.srm.parking.exception.ResourceNotFoundException;
import com.srm.parking.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + id));
    }

    public Student create(StudentRequest request) {
        if (studentRepository.existsByRegistrationNumber(request.registrationNumber())) {
            throw new BadRequestException("Registration number already exists");
        }
        if (studentRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already exists");
        }

        Student student = new Student();
        student.setRegistrationNumber(request.registrationNumber().toUpperCase());
        student.setName(request.name());
        student.setEmail(request.email());
        student.setPhone(request.phone());
        student.setDepartment(request.department());
        student.setYearOfStudy(request.yearOfStudy());
        return studentRepository.save(student);
    }
}
