-- Insertar roles si no existen
INSERT IGNORE INTO rol (nombre, descripcion) VALUES 
('ADMIN', 'Administrador del sistema'),
('TECNICO', 'Técnico de soporte'),
('CLIENTE', 'Cliente del servicio');

-- Insertar usuarios de prueba (contraseña: password123 hasheada con BCrypt)
-- Password: password123 -> $2a$10$slYQmyNdGzin7olVN3p5Be7DlH.PKZbv5H8KnzzVgXXbVxzy990qm
INSERT IGNORE INTO usuario (username, email, password) VALUES 
('admin001', 'admin@example.com', '$2a$10$slYQmyNdGzin7olVN3p5Be7DlH.PKZbv5H8KnzzVgXXbVxzy990qm'),
('cliente001', 'cliente@example.com', '$2a$10$slYQmyNdGzin7olVN3p5Be7DlH.PKZbv5H8KnzzVgXXbVxzy990qm'),
('tecnico001', 'tecnico@example.com', '$2a$10$slYQmyNdGzin7olVN3p5Be7DlH.PKZbv5H8KnzzVgXXbVxzy990qm');

-- Asignar roles a usuarios
INSERT IGNORE INTO usuario_rol (usuario_id, rol_id) VALUES 
((SELECT id FROM usuario WHERE username = 'admin001'), (SELECT id FROM rol WHERE nombre = 'ADMIN')),
((SELECT id FROM usuario WHERE username = 'cliente001'), (SELECT id FROM rol WHERE nombre = 'CLIENTE')),
((SELECT id FROM usuario WHERE username = 'tecnico001'), (SELECT id FROM rol WHERE nombre = 'TECNICO'));
