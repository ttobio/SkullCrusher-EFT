# SkullCrusher Motos — Gestión de Inventario y Ventas 

Aplicación de escritorio desarrollada en **Java 17 + JavaFX + SQLite** bajo arquitectura **MVC + DAO + Repository** para la Evaluación Final Transversal (DSY1102).

[Primer proyectito de primeros 2 semestre de carrera] 

## Características principales
- **Modelo POO:** Clase abstracta `Moto`, herencia (`MotoDeportiva`, `MotoChopper`), interfaz `Comercializable` y enumeración `EstadoMoto` (`DISPONIBLE`, `RESERVADA`, `VENDIDA`).
- **Persistencia SQLite:** Creación automática de base de datos (`skullcrusher.db`) y tabla mediante `ConexionBD`, con consultas parametrizadas (`PreparedStatement`) en `MotoDaoSqlite` y reglas de negocio en `MotoRepository`.
- **Interfaz JavaFX + CSS:** Vista principal con filtros dinámicos, indicadores KPI en tiempo real, previsualización de fotografía, reproducción de sonido del motor (`javafx.media`) y formulario modal de registro/edición.
