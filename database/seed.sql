USE srm_parking_db;

INSERT INTO students (registration_number, name, email, phone, department, year_of_study) VALUES
('STU1001', 'Aarav Mehta', 'aarav@student.smartparking.local', '9876543210', 'CSE', 2),
('STU1002', 'Maya Rao', 'maya@student.smartparking.local', '9876543211', 'ECE', 3),
('STU1003', 'Kabir Shah', 'kabir@student.smartparking.local', '9876543212', 'IT', 1);

INSERT INTO vehicles (registration_plate, vehicle_type, model, color, space_consumption_size, student_id) VALUES
('SP01BI1001', 'BIKE', 'Electric Scooter', 'White', 1, 1),
('SP01SD2002', 'SEDAN', 'Compact Sedan', 'Blue', 2, 2),
('SP01EV3003', 'EV', 'Electric SUV', 'Silver', 3, 3);

INSERT INTO parking_slots (slot_code, zone_name, zone_code, block_name, iot_sensor_id, latitude, longitude, vehicle_type, status) VALUES
('A-001', 'Zone A', 'A', 'Generic Grid', 'SENSOR-A-001', 0, 0, 'SEDAN', 'AVAILABLE'),
('A-002', 'Zone A', 'A', 'Generic Grid', 'SENSOR-A-002', 0, 0, 'BIKE', 'OCCUPIED'),
('B-001', 'Zone B', 'B', 'Generic Grid', 'SENSOR-B-001', 0, 0, 'SEDAN', 'AVAILABLE'),
('C-001', 'Zone C', 'C', 'Overflow Grid', 'SENSOR-C-001', 0, 0, 'SUV', 'OCCUPIED'),
('FAC-001', 'Faculty Zone', 'FAC', 'Priority Grid', 'SENSOR-FAC-001', 0, 0, 'SEDAN', 'AVAILABLE'),
('VIS-001', 'Visitor Zone', 'VIS', 'Temporary Grid', 'SENSOR-VIS-001', 0, 0, 'SEDAN', 'AVAILABLE'),
('EV-001', 'EV Zone', 'EV', 'Charging Grid', 'SENSOR-EV-001', 0, 0, 'EV', 'AVAILABLE'),
('EV-002', 'EV Zone', 'EV', 'Charging Grid', 'SENSOR-EV-002', 0, 0, 'EV', 'EV_CHARGING'),
('B-002', 'Zone B', 'B', 'Generic Grid', 'SENSOR-B-002', 0, 0, 'SUV', 'RESERVED');

INSERT INTO parking_zones (name, zone_type, capacity, occupied, ev_enabled, faculty_priority, nearest_gate, landmark, latitude, longitude) VALUES
('Zone A', 'GENERAL', 96, 51, FALSE, FALSE, 'North Entry Lane', 'General smart grid', 0, 0),
('Zone B', 'GENERAL', 82, 39, FALSE, FALSE, 'East Entry Lane', 'Compact mixed-use grid', 0, 0),
('Zone C', 'GENERAL', 76, 58, FALSE, FALSE, 'South Entry Lane', 'High-density overflow grid', 0, 0),
('Faculty Zone', 'FACULTY', 54, 29, FALSE, TRUE, 'Priority Entry Lane', 'Professor reserved grid', 0, 0),
('Visitor Zone', 'VISITOR', 42, 19, FALSE, FALSE, 'Visitor Entry Lane', 'Temporary booking grid', 0, 0),
('EV Zone', 'EV', 30, 17, TRUE, TRUE, 'EV Charging Lane', 'Charging-enabled grid', 0, 0);

INSERT INTO ai_predictions (zone_name, prediction_time, predicted_occupancy_percent, congestion_score, peak_window, recommendation) VALUES
('Zone C', NOW() + INTERVAL 1 HOUR, 88.2, 0.82, '17:00-18:30', 'Route new sedan bookings to Zone B'),
('EV Zone', NOW() + INTERVAL 1 HOUR, 71.4, 0.65, '10:30-12:00', 'Hold two charging bays for active EV reservations'),
('Visitor Zone', NOW() + INTERVAL 1 HOUR, 59.1, 0.48, '14:00-15:30', 'Accept temporary visitor bookings');
