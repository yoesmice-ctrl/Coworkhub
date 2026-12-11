-- =====================================================================
-- CoWorkHub - Datos iniciales (se ejecuta con spring.jpa.hibernate.ddl-auto=create)
-- Cada INSERT va en una sola linea terminada en ';'. Las fechas son relativas a CURDATE().
-- Credenciales de prueba: admin/admin123, recepcion/recepcion123, carlos/miembro123, laura/miembro123
-- =====================================================================
-- --- Sedes ---
INSERT INTO locations (id, name, city, address, opening_time, closing_time) VALUES (1, 'Sede Centro', 'Bogotá', 'Calle 72 # 10-34', '08:00:00', '20:00:00');
INSERT INTO locations (id, name, city, address, opening_time, closing_time) VALUES (2, 'Sede Norte', 'Medellín', 'Carrera 43A # 1-50', '07:00:00', '22:00:00');
-- --- Equipamiento ---
INSERT INTO equipment (id, name) VALUES (1, 'Proyector 4K');
INSERT INTO equipment (id, name) VALUES (2, 'Pizarra acrílica');
INSERT INTO equipment (id, name) VALUES (3, 'Sistema de videoconferencia');
INSERT INTO equipment (id, name) VALUES (4, 'Monitor adicional');
-- --- Planes de membresía ---
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (1, 'Basic', 5, 0.00, 2);
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (2, 'Pro', 20, 10.00, 5);
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (3, 'Enterprise', 60, 25.00, 10);
-- --- Servicios adicionales ---
INSERT INTO additional_services (id, name, unit_price) VALUES (1, 'Café y refrigerio', 15000.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (2, 'Impresiones', 5000.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (3, 'Soporte técnico', 30000.00);
-- --- Salas (la 5 esta inactiva) ---
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (1, 'Sala Andes', 'MEETING_ROOM', 10, 45000.00, 1, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (2, 'Sala Bolívar', 'MEETING_ROOM', 6, 30000.00, 1, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (3, 'Oficina Privada 101', 'PRIVATE_OFFICE', 4, 60000.00, 1, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (4, 'Escritorio Flex A1', 'DESK', 1, 8000.00, 1, 2);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (5, 'Sala Pacífico', 'MEETING_ROOM', 12, 50000.00, 0, 2);
-- --- Equipamiento por sala ---
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 3);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (2, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (3, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (3, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (4, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 3);
-- --- Miembros (el 4 esta suspendido) ---
INSERT INTO members (id, document_number, full_name, email, status, membership_plan_id) VALUES (1, '1010101010', 'Carlos Ramírez', 'carlos.ramirez@example.com', 'ACTIVE', 2);
INSERT INTO members (id, document_number, full_name, email, status, membership_plan_id) VALUES (2, '2020202020', 'Laura Gómez', 'laura.gomez@example.com', 'ACTIVE', 1);
INSERT INTO members (id, document_number, full_name, email, status, membership_plan_id) VALUES (3, '3030303030', 'Andrés Pérez', 'andres.perez@example.com', 'ACTIVE', 3);
INSERT INTO members (id, document_number, full_name, email, status, membership_plan_id) VALUES (4, '4040404040', 'Marcela Torres', 'marcela.torres@example.com', 'SUSPENDED', 1);
INSERT INTO members (id, document_number, full_name, email, status, membership_plan_id) VALUES (5, '5050505050', 'Julián Castro', 'julian.castro@example.com', 'ACTIVE', 2);
-- --- Cuentas de usuario (contrasenas con BCrypt) ---
INSERT INTO user_accounts (id, username, password, role, member_id) VALUES (1, 'admin', '$2a$10$E0Nt9VOas/Txko/v5BmO3epXfuiEQBoGi98w9DvYVgqwqLVmiJhHu', 'ADMIN', NULL);
INSERT INTO user_accounts (id, username, password, role, member_id) VALUES (2, 'recepcion', '$2a$10$IrG3lOuhjBKJXFCNRrn//eRCKPp7JfexaWk5qLyCx3WXf1V1nLOdi', 'RECEPTIONIST', NULL);
INSERT INTO user_accounts (id, username, password, role, member_id) VALUES (3, 'carlos', '$2a$10$vjzz8HA2FnOKzKO7DxD.muGVv9zyeFUhP.euV9nmx2g/uXyvgyjUq', 'MEMBER', 1);
INSERT INTO user_accounts (id, username, password, role, member_id) VALUES (4, 'laura', '$2a$10$6HeVbj/NztkOatKlIXmP6eKTWRKN/1ADUmBknSI8TbR97wamXFBvm', 'MEMBER', 2);
-- --- Reservas: (id, dia relativo, inicio, fin, asistentes, estado, costo servicios, costo total, cargo cancelacion, sala, miembro) ---
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (1, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '12:00:00'), 6, 'CONFIRMED', 30000.00, 30000.00, 0.00, 1, 1);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (2, TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '14:00:00'), TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '15:30:00'), 4, 'PENDING', 0.00, 0.00, 0.00, 2, 1);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (3, TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '11:00:00'), 8, 'COMPLETED', 30000.00, 30000.00, 0.00, 1, 1);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (4, TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '15:00:00'), TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '17:00:00'), 3, 'COMPLETED', 0.00, 0.00, 0.00, 3, 1);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (5, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '10:00:00'), 3, 'CONFIRMED', 0.00, 0.00, 0.00, 2, 2);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (6, TIMESTAMP(CURDATE() - INTERVAL 20 DAY, '08:00:00'), TIMESTAMP(CURDATE() - INTERVAL 20 DAY, '14:00:00'), 5, 'COMPLETED', 15000.00, 45000.00, 0.00, 2, 2);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (7, TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '08:00:00'), TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '10:00:00'), 1, 'PENDING', 0.00, 0.00, 0.00, 4, 2);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (8, TIMESTAMP(CURDATE() + INTERVAL 6 DAY, '11:00:00'), TIMESTAMP(CURDATE() + INTERVAL 6 DAY, '13:00:00'), 10, 'CONFIRMED', 105000.00, 105000.00, 0.00, 1, 3);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (9, TIMESTAMP(CURDATE() + INTERVAL 8 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 8 DAY, '17:00:00'), 4, 'PENDING', 0.00, 0.00, 0.00, 3, 3);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (10, TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '10:00:00'), TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '12:00:00'), 8, 'COMPLETED', 0.00, 0.00, 0.00, 5, 3);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (11, TIMESTAMP(CURDATE() + INTERVAL 7 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 7 DAY, '11:00:00'), 3, 'CANCELLED', 0.00, 27000.00, 0.00, 2, 5);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (12, TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '11:00:00'), 2, 'CANCELLED', 0.00, 108000.00, 54000.00, 3, 5);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (13, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '14:00:00'), TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '16:00:00'), 1, 'CONFIRMED', 10000.00, 24400.00, 0.00, 4, 5);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (14, TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '10:00:00'), 4, 'COMPLETED', 0.00, 0.00, 0.00, 1, 4);
INSERT INTO bookings (id, start_time, end_time, attendees, status, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (15, TIMESTAMP(CURDATE() - INTERVAL 12 DAY, '13:00:00'), TIMESTAMP(CURDATE() - INTERVAL 12 DAY, '15:00:00'), 3, 'COMPLETED', 0.00, 0.00, 0.00, 2, 4);
-- --- Servicios contratados en las reservas: (id, cantidad, precio unitario aplicado, reserva, servicio) ---
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (1, 2, 15000.00, 1, 1);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (2, 1, 30000.00, 3, 3);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (3, 3, 5000.00, 6, 2);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (4, 5, 15000.00, 8, 1);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (5, 1, 30000.00, 8, 3);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (6, 2, 5000.00, 13, 2);
