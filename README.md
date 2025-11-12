# NutriGest — Proyecto Java

## Descripción
NutriGest es una aplicación de escritorio desarrollada en Java que permite gestionar pacientes, turnos, evaluaciones y generar reportes en PDF para consultorios de nutrición.

## Estructura del Proyecto
- `pom.xml`: archivo Maven con dependencias (MySQL, HikariCP, jBCrypt, iText, JUnit).
- `sql/init.sql`: script para crear la base de datos y las tablas necesarias.
- `src/main/java/com/nutrigest/`: contiene todos los paquetes y clases Java.
  - `model`: clases de dominio (Paciente, Evaluacion, Usuario, etc.).
  - `dao`: interfaces DAO y sus implementaciones JDBC.
  - `service`: lógica de negocio y reportes (ReportService, EvaluationService, etc.).
  - `ui`: interfaz gráfica Swing.
  - `util`: utilidades como DBConfig, ConnectionManager y HashUtil.
  - `MainApp`: clase principal para ejecutar la aplicación.
- `src/test/java`: pruebas JUnit básicas.

## Instalación
1. Instalar MySQL y crear una base de datos `nutrigest`.
2. Ejecutar el script `sql/init.sql`.
cd <ruta_de_mysql>
mysql -u root -p
pedirá contraseña
seguidamente:
mysql -u root -p < ruta_del_archivo.sql>
o en su defecto ejecutar los comandos:
    -> SOURCE <ruta_del_archivo.sql>
    -> SHOW DATABASES
    -> USE nutrigest
    -> SHOW TABLES
3. Editar `DBConfig.java` con sus credenciales de MySQL.
4. Compilar el proyecto con Maven:
   ```bash
   mvn clean compile
   ```
5. Ejecutar la aplicación:
   ```bash
   mvn exec:java
   ```
Al iniciar por primera vez no habrán usuarios registrados.
Se debe apretar Ctrl+Z para ingresar al MainFrame como administrador.

## Requisitos
- Java 17+
- Maven 3.8+
- MySQL 8+

## Uso
1. Inicia sesión o crea un usuario.
2. Registra usuarios.
3. Agenda turnos.
4. Carga evaluaciones.
5. Genera reportes en PDF.

## Créditos
Proyecto desarrollado por **Elías** como parte del trabajo práctico profesional de la Licenciatura en Informática.
# NutriGest
