# **Comprehensive Analysis of the Clinic Appointment Management System**
## **Table of Contents**
1\.System Overview(system-overview)

2\.Backend Architecture(backend-architecture)

3\.Frontend Architecture(frontend-architecture)

4\.Frontend-Backend Interaction(frontend-backend-interaction)

5\.Database Schema(database-schema)

6\.Security Model(security-model)

7\.Complete File Reference(complete-file-reference)

## **System Overview**
The Clinic Appointment Management System is a full-stack web application with a **React 19.2.0 frontend** and **Spring Boot 3.5.7 backend** that manages a clinic's appointments, patients, doctors, and staff. The system supports four user roles with distinct permissions:

- ADMIN: Full system control, user management, department management, audit logs
- STAFF: Manage schedules, appointments, and patients
- DOCTOR: View appointments and schedules
- PATIENT: Book appointments, view personal appointments, and manage profile

The application architecture follows a standard layered approach:

- Frontend: React SPA with React Router v7 for navigation and Axios for API calls
- Backend: Spring Boot REST API with Spring Security and JWT authentication
- Database: MySQL with Hibernate JPA for ORM

## **Backend Architecture**
### **Application Entry Point**
#### **ClinicBackendApplication.java**
**Purpose**: Main Spring Boot application entry point

- Function: Launches the Spring context and enables: 
- Key Features:  
- Contribution: The bootstrap that makes everything else work

### **Model Layer (JPA Entities)**
The model layer defines the database schema and relationships:
#### **model/Role.java**
**Purpose**: Enumeration of user roles

- Values: PATIENT, STAFF, DOCTOR, ADMIN
- Used By: User entity, SecurityConfig for role-based authorization
- Contribution: Central role definition for access control
#### **model/User.java**
**Purpose**: Core user entity mapped to "users" table

- Fields: id, name, email, password, phone, role, active, registeredDate
- Relationships:  
- Key Features: 
- Contribution: Foundation entity that all users share
#### **model/Doctor.java**
**Purpose**: Extended profile for doctor users

- Fields: id, user (OneToOne), department (ManyToOne), bio, experience, imageUrl
- Relationships: 
- Contribution: Stores doctor-specific data separate from general user data
#### **model/Department.java**
**Purpose**: Clinic departments (e.g., Cardiology, Pediatrics)

- Fields: id, name
- Relationships: OneToMany with Doctor
- Contribution: Categorizes doctors into specialized areas
#### **model/Appointment.java**
**Purpose**: Core appointment entity

- Fields: id, patient (ManyToOne), doctor (ManyToOne), appointmentDate, appointmentTime, status
- Status Types: Scheduled, Completed, Cancelled
- Key Features:  
- Contribution: Central business entity representing the clinic's core service
#### **model/Schedule.java**
**Purpose**: Doctor availability schedules

- Fields: id, doctor (ManyToOne), date, startTime, endTime, slotDuration
- Purpose: Defines when doctors are available and slot duration for booking
- Contribution: Enables appointment availability calculation
#### **model/AuditLog.java**
**Purpose**: System activity tracking

- Fields: id, userEmail, action, timestamp
- Usage: Records all significant user actions for security and compliance
- Contribution: Provides audit trail for system accountability

### **Repository Layer (Data Access)**
Spring Data JPA repositories provide database operations:
#### **repository/UserRepository.java**
**Purpose**: User data access

- Custom Methods: 
- Contribution: User authentication and statistics queries
#### **repository/DoctorRepository.java**
**Purpose**: Doctor data access

- Custom Methods: 
- Contribution: Doctor-specific queries
#### **repository/DepartmentRepository.java**
**Purpose**: Department data access

- No Custom Methods: Standard JPA operations sufficient
- Contribution: CRUD operations for departments
#### **repository/AppointmentRepository.java**
**Purpose**: Appointment data access

- Custom Methods: 
- Contribution: Appointment queries and statistics
#### **repository/ScheduleRepository.java**
**Purpose**: Schedule data access

- Custom Methods: 
- Contribution: Availability calculation support
#### **repository/AuditLogRepository.java**
**Purpose**: Audit log data access

- No Custom Methods: Simple CRUD operations
- Contribution: Audit trail storage

### **DTO Layer (Data Transfer Objects)**
DTOs transfer data between frontend and backend, hiding entity details:
#### **Authentication DTOs**
- `AuthRequest.java`: Email/password for login
- `AuthResponse.java`: JWT token from login
- `RegisterRequest.java`: New patient registration data
#### **User Management DTOs**
- `UserDto.java`: User data for display
- `UserUpdateRequest.java`: Admin user updates
- `UpdateProfileRequest.java`: User self-updates
- `PatientManagementRequest.java`: Staff-created patient
- `StaffManagementRequest.java`: Admin-created staff
#### **Appointment & Schedule DTOs**
- `AppointmentDto.java`: Appointment data for display
- `ScheduleDto.java`: Schedule data for display
- `ScheduleRequestDto.java`: Create new schedule
#### **Doctor & Department DTOs**
- `DoctorDto.java`: Doctor info with department name
- `DoctorManagementRequest.java`: Create new doctor
- `DepartmentDto.java`: Department info
#### **Statistics DTOs**
- `DashboardStatsDto.java`: Admin dashboard metrics
- `StaffDashboardStatsDto.java`: Staff dashboard metrics
- `AppointmentStatusCountDto.java`: Chart data for appointments
- `AuditLogDto.java`: Display audit log entries

**DTO Contribution**: 

- Decouples API from database schema
- Prevents over-posting/over-fetching
- Enables validation on input

### **Service Layer (Business Logic)**
Services contain business logic and coordinate between repositories:
#### **service/AuthService.java**
**Purpose**: Authentication and registration

- Methods: 
- Key Features: 
- Contribution: User onboarding and authentication
#### **service/UserService.java**
**Purpose**: User management operations

- Key Methods: 
- Key Features: 
- Contribution: Comprehensive user lifecycle management
#### **service/DoctorService.java**
**Purpose**: Doctor and department management

- Key Methods: 
- Key Features: 
- Contribution: Doctor onboarding and department management
#### **service/AppointmentService.java**
**Purpose**: Appointment lifecycle management

- Key Methods: 
- Key Features: 
- Contribution: Core appointment booking and management
#### **service/ScheduleService.java**
**Purpose**: Doctor schedule management

- Key Methods: 
- Key Features: Logs all schedule changes
- Contribution: Doctor availability management
#### **service/AuditLogService.java**
**Purpose**: Audit trail management

- Methods: 
- Contribution: System accountability and compliance

### **Controller Layer (REST API)**
Controllers expose HTTP endpoints:
#### **controller/AuthController.java**
**Purpose**: Authentication endpoints

- Endpoints: 
- No Auth Required: Public endpoints
- Contribution: User onboarding and authentication
#### **controller/UserController.java**
**Purpose**: User profile management

- Endpoints: 
- Authentication Required: Uses @AuthenticationPrincipal
- Contribution: Self-service profile management
#### **controller/AdminController.java**
**Purpose**: Admin-only operations

- Endpoints: 
- Security: `@PreAuthorize("hasRole('ADMIN')")`
- Contribution: Complete admin control panel
#### **controller/StaffController.java**
**Purpose**: Staff operations

- Endpoints: 
- Security: `@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")`
- Contribution: Daily operations management
#### **controller/DoctorController.java**
**Purpose**: Doctor operations

- Endpoints: 
- Security: Doctor endpoints require `@PreAuthorize("hasRole('DOCTOR')")`
- Contribution: Doctor self-service
#### **controller/AppointmentController.java**
**Purpose**: Patient appointment operations

- Endpoints: 
- Security: Patient endpoints (requires PATIENT role or ADMIN)
- Contribution: Patient appointment management

**Controller Layer Contribution**:

- Exposes REST API
- Handles HTTP requests/responses
- Validates inputs
- Applies authorization
- Returns appropriate status codes

### **Security Layer**
#### **security/SecurityConfig.java**
**Purpose**: Spring Security configuration

- Features: 
- Contribution: Overall security policy
#### **security/JwtUtil.java**
**Purpose**: JWT token utilities

- Methods: 
- Claims: userId, role, email (subject)
- Configuration: Secret from application.properties
- Contribution: Token creation and validation
#### **security/JwtRequestFilter.java**
**Purpose**: Intercepts requests to validate JWT

- Process: 
- Contribution: Automatic authentication on protected endpoints
#### **security/JwtAuthenticationEntryPoint.java**
**Purpose**: Handle authentication failures

- Triggers: When unauthenticated user accesses protected resource
- Response: JSON error with appropriate status
- Contribution: Proper error handling for auth failures
#### **security/UserDetailsServiceImpl.java**
**Purpose**: Load user details for authentication

- Method: `loadUserByUsername(email)`
- Returns: Spring Security User object with authorities
- Uses: UserRepository to find user
- Contribution: Bridge between database user and Spring Security

### **Exception Handling**
#### **exception/GlobalExceptionHandler.java**
**Purpose**: Centralized error handling

- Handlers: 
- Returns: `ApiError` object with message, status, timestamp
- Contribution: Consistent error responses across API
#### **exception/ApiError.java**
**Purpose**: Standard error response format

- Fields: message, status, timestamp
- Contribution: Structured error responses
#### **Custom Exceptions**
- `ResourceNotFoundException.java`: Resource doesn't exist
- `DuplicateResourceException.java`: Resource already exists
- `OperationFailedException.java`: Business rule violation
- Contribution: Domain-specific error types

## **Frontend Architecture**
### **Entry Point**
#### **index.js**
**Purpose**: React application bootstrap

- Function: 
- Contribution: Application initialization

### **Main Application**
#### **App.js**
**Purpose**: Main application component with routing

- Features: 
- Contribution: Navigation structure and route guarding

### **Services Layer**
#### **services/api.js**
**Purpose**: Centralized API client configuration

- Features: 
- Usage: Imported by all pages that need API access
- Contribution: DRY principle for API calls and automatic authentication

**How It Works**:

// Every request automatically includes: // Authorization: Bearer <token-from-localStorage>

### **Layout Components**
Layouts wrap authenticated pages:
#### **components/AdminLayout.js**
**Purpose**: Admin interface shell

- Features: 
- Routes Protected: All admin routes
- Navigation Links: Dashboard, Manage Patients, Manage Staff, Departments, Audit Logs, Settings
- Contribution: Consistent admin UI structure
#### **components/StaffLayout.js**
**Purpose**: Staff interface shell

- Features: 
- Routes Protected: All staff routes
- Navigation Links: Dashboard, Appointments, View Patients, Manage Schedules
- Contribution: Efficient staff workflow layout
#### **components/DoctorLayout.js**
**Purpose**: Doctor interface shell

- Features: 
- Routes Protected: All doctor routes
- Navigation Links: Dashboard, My Appointments, My Schedule
- Contribution: Streamlined doctor interface
#### **components/PatientLayout.js**
**Purpose**: Patient interface shell (minimal)

- Features: 
- Routes Protected: All patient routes
- Note: Patients use individual page layouts, not a shared shell
- Contribution: Simple patient interface
#### **components/Header.js**
**Purpose**: Shared header component

- Features: 
- Used By: All layouts and public pages
- Contribution: Consistent branding
#### **components/InitialsAvatar.js**
**Purpose**: User avatar from initials

- Features: 
- Used By: All layouts showing user info
- Contribution: Visual user identification

### **Page Components (Frontend Business Logic)**
#### **Public Pages**
##### **pages/PublicLandingPage/PublicLandingPage.js**
**Purpose**: Landing page for unauthenticated users

- Features:  
- Routes: `/`
- Contribution: First impression and entry point
##### **pages/PatientLogin/PatientLogin.js**
**Purpose**: Unified login page for all roles

- Features: 
- Routes: `/login`
- Contribution: Single sign-on entry point
##### **pages/PatientRegistration/PatientRegistration.js**
**Purpose**: Patient self-registration

- Features: 
- Routes: `/register`
- Contribution: Patient onboarding
#### **Patient Pages**
##### **pages/PatientDashboard/PatientDashboard.js**
**Purpose**: Patient's personal dashboard

- Features: 
- Routes: `/patient/dashboard`
- Contribution: Patient home view
##### **pages/BookAppointment/BookAppointment.js**
**Purpose**: Multi-step appointment booking

- Features: 
- Routes: `/patient/book-appointment`
- API Calls: 
- Contribution: Core patient functionality
##### **pages/ViewDoctors/ViewDoctors.js**
**Purpose**: Browse available doctors

- Features: 
- Routes: `/patient/doctors`
- API Calls: `GET /doctors/public`
- Contribution: Doctor discovery
##### **pages/PatientAppointments/PatientAppointments.js**
**Purpose**: Patient's appointment history

- Features: 
- Routes: `/patient/my-appointments`
- API Calls: `GET /patient/my-appointments`
- Contribution: Appointment tracking
##### **pages/UserProfile/UserProfile.js**
**Purpose**: Universal profile page for all roles

- Features: 
- Routes: `/patient/profile`, `/staff/profile`, `/doctor/profile`, `/admin/profile`
- API Calls:  
- Contribution: Self-service profile management
#### **Staff Pages**
##### **pages/StaffDashboard/StaffDashboard.js**
**Purpose**: Staff operational dashboard

- Features: 
- Routes: `/staff/dashboard`
- API Calls: 
- Contribution: Staff daily overview
##### **pages/ManageAppointments/ManageAppointments.js**
**Purpose**: Staff appointment management

- Features: 
- Routes: `/staff/appointments`
- API Calls: 
- Contribution: Appointment oversight
##### **pages/ManagePatients/ViewPatients.js**
**Purpose**: Staff patient management

- Features: 
- Routes: `/staff/patients`
- API Calls: `GET /staff/patients`
- Contribution: Patient database management
##### **pages/ManageSchedules/ManageSchedules.js**
**Purpose**: Staff schedule management

- Features: 
- Routes: `/staff/schedules`
- API Calls: 
- Contribution: Doctor availability management
#### **Doctor Pages**
##### **pages/DoctorDashboard/DoctorDashboard.js**
**Purpose**: Doctor's personal dashboard

- Features: 
- Routes: `/doctor/dashboard`
- API Calls: `GET /doctor/my-appointments`
- Contribution: Doctor's daily overview
##### **pages/DoctorAppointments/DoctorAppointments.js**
**Purpose**: Doctor's appointment view

- Features: 
- Routes: `/doctor/appointments`
- API Calls: `GET /doctor/my-appointments`
- Contribution: Doctor appointment tracking
##### **pages/DoctorSchedule/DoctorSchedule.js**
**Purpose**: Doctor's schedule view

- Features: 
- Routes: `/doctor/schedule`
- API Calls: `GET /doctor/my-schedules`
- Contribution: Doctor availability awareness
#### **Admin Pages**
##### **pages/AdminDashboard/AdminDashboard.js**
**Purpose**: Admin analytics dashboard

- Features: 
- Routes: `/admin/dashboard`
- API Calls: 
- Contribution: High-level system insights
##### **pages/UserManagement/ManagePatients.js**
**Purpose**: Admin patient management

- Features: 
- Routes: `/admin/patients`
- API Calls: 
- Contribution: Complete patient control
##### **pages/ManageStaff/ManageStaff.js**
**Purpose**: Admin staff management

- Features: 
- Routes: `/admin/staff`
- API Calls: 
- Contribution: Staff lifecycle management
##### **pages/ManageDepartments/ManageDepartments.js**
**Purpose**: Admin department management

- Features: 
- Routes: `/admin/departments`
- API Calls: 
- Contribution: Organizational structure management
##### **pages/AuditLogs/AuditLogs.js**
**Purpose**: Admin audit log viewer

- Features: 
- Routes: `/admin/audit-logs`
- API Calls: `GET /admin/audit-logs`
- Contribution: System accountability
##### **pages/SystemSettings/SystemSettings.js**
**Purpose**: Admin system settings

- Features: 
- Routes: `/admin/settings`
- Contribution: System configuration
#### **Specialized Components**
##### **pages/DoctorDetails/DoctorDetails.js**
**Purpose**: Appointment details view (shared across roles)

- Routes: `/doctor/:doctorId/appointment/:appointmentId`
- Features: Detailed appointment information
- Contribution: Appointment drill-down
##### **pages/ViewDoctors/DoctorInfoModal.js**
**Purpose**: Reusable doctor info modal

- Usage: ViewDoctors page
- Features: Display full doctor profile
- Contribution: Reusable UI component
##### **pages/ManageStaff/AddPersonnelModal.js**
**Purpose**: Reusable staff creation modal

- Usage: ManageStaff page
- Features: Create new staff member form
- Contribution: Modal-based form handling

## **Frontend-Backend Interaction**
### **Authentication Flow**
1\. User logs in via PatientLogin.js

`		`↓ 

2\. PatientLogin calls POST /api/auth/login

`		`↓ 

3\. AuthController receives request

`		`↓ 

4\. AuthService.authenticate() via AuthenticationManager

`		`↓ 

5\. UserDetailsServiceImpl.loadUserByUsername() loads user

`		`↓ 

6\. JwtUtil.generateToken() creates JWT

`		`↓ 

7\. AuthResponse returned with JWT

`		`↓ 

8\. Frontend stores JWT in localStorage

`		`↓ 

9\. All subsequent requests include token via api.js interceptor

`		`↓ 

10\. JwtRequestFilter validates token

`		`↓ 

11\. SecurityContext set with user authentication
###
### **Appointment Booking Flow**

1\. Patient navigates to BookAppointment.js

`		`↓ 

2\. Component loads doctors via GET /api/doctors/public (no auth required)

`		`↓

3\. Patient selects doctor, date

`		`↓ 

4\. Component requests slots via GET /patient/slots?doctorId&date

`		`↓ 

5\. AppointmentService.getAvailableSlots() calculates availability:    - Gets doctor's schedule for date    - Gets all booked appointments for date - Subtracts booked from available slots

`		`↓ 

6\. Patient selects time slot

`		`↓ 

7\. Patient clicks "Confirm Appointment"

`		`↓ 

8\. Component sends POST /api/patient/appointments with:    - patientId: from /profile    - doctorId: selected doctor    - appointmentDate: ISO format    - appointmentTime: 24-hour format

`		`↓ 

9\. AppointmentService.createAppointment():    - Validates patient exists - Validates doctor exists    - Re-checks availability (double-check)    - Creates appointment record    - Logs action in AuditLog

`		`↓ 

10\. Returns AppointmentDto

`		`↓ 

11\. Frontend shows success and redirects to dashboard
###
### **Data Flow Patterns**
#### **Frontend → Backend (Write Operations)**
Component State → DTO → Controller → Service → Repository → Database
#### **Backend → Frontend (Read Operations)**
Database → Repository → Service → DTO → Controller → HTTP Response → Component State → UI
#### **Common API Patterns**
**GET Requests**:

- Simple: `GET /api/resource`
- With ID: `GET /api/resource/{id}`
- With Query: `GET /api/resource?param=value`

**POST Requests**:

- Create: `POST /api/resource` (body: DTO)
- Returns: Created resource as DTO

**PUT Requests**:

- Update: `PUT /api/resource/{id}` (body: DTO)
- Returns: Updated resource as DTO

**DELETE Requests**:

- Remove: `DELETE /api/resource/{id}`
- Returns: Success message or 204 No Content
### **Role-Based Access Control (RBAC)**
**Example: Viewing Appointments**

Patient Role:  

→ Can call GET /patient/my-appointments (only own)   

→ Cannot call GET /staff/appointments (403 Forbidden)    

Staff Role:   

→ Can call GET /staff/appointments (all)   

→ Cannot access admin endpoints (403 Forbidden)    

Admin Role:   

→ Can call ALL endpoints   

→ Full access via /api/admin/    

Doctor Role:   

→ Can call GET /doctor/my-appointments (only assigned)   

→ Can call GET /doctor/my-schedules   

→ Cannot create/modify appointments

**How It Works**:

1\. JWT contains role claim

2\. JwtRequestFilter authenticates and sets SecurityContext

3\. Controllers use `@PreAuthorize` annotations

4\. Spring Security evaluates role permissions

5\. Returns 403 if unauthorized

## **Database Schema**
### **Tables**
#### **users Table**
\- id (INT, PK, AUTO\_INCREMENT)

\- name (VARCHAR, NOT NULL)

\- email (VARCHAR, UNIQUE, NOT NULL)

\- password (VARCHAR, NOT NULL) -- BCrypt hash

\- phone (VARCHAR)

\- role (ENUM: PATIENT, STAFF, DOCTOR, ADMIN)

\- active (BOOLEAN, DEFAULT TRUE)

\- registered\_date (DATE)
#### **departments Table**
\- id (INT, PK, AUTO\_INCREMENT)

\- name (VARCHAR, UNIQUE, NOT NULL)
#### **doctors Table**
\- id (INT, PK, AUTO\_INCREMENT)

\- user\_id (INT, FK → users.id, UNIQUE)

\- department\_id (INT, FK → departments.id, NOT NULL)

\- bio (TEXT)

\- experience (VARCHAR)

\- image\_url (VARCHAR)
#### **appointments Table**
\- id (INT, PK, AUTO\_INCREMENT)

\- patient\_id (INT, FK → users.id, NOT NULL)

\- doctor\_id (INT, FK → doctors.id, NOT NULL)

\- appointment\_date (DATE, NOT NULL)

\- appointment\_time (TIME, NOT NULL)

\- status (VARCHAR, NOT NULL) -- 'Scheduled', 'Completed', 'Cancelled'
#### **schedules Table**
\- id (INT, PK, AUTO\_INCREMENT)

\- doctor\_id (INT, FK → doctors.id, NOT NULL)

\- date (DATE, NOT NULL)

\- start\_time (TIME, NOT NULL)

\- end\_time (TIME, NOT NULL)

\- slot\_duration (INT, NOT NULL) -- minutes
#### **audit\_logs Table**
\- id (INT, PK, AUTO\_INCREMENT)

\- user\_email (VARCHAR, NOT NULL)

\- action (TEXT, NOT NULL)

\- timestamp (DATETIME, NOT NULL)
### **Relationships**
User (PATIENT) 1---\* Appointment (books) 

Doctor 1---\* Appointment (receives) 

Doctor \*---1 Department (belongs to) 

Doctor \*---1 User (extends) 

User (DOCTOR) 1---1 

Doctor (is-a relationship) 

Doctor 1---\* Schedule (availability) 

User 1---\* AuditLog (actions recorded)
### **Data Flow**
**Creating a Doctor** (Admin creates doctor account):

1\. INSERT INTO users (...) 2. INSERT INTO doctors (user\_id, department\_id, ...)

**Booking an Appointment**:

1\. SELECT \* FROM schedules WHERE doctor\_id=? AND date=? 2. SELECT \* FROM appointments WHERE doctor\_id=? AND date=? 3. INSERT INTO appointments (...) 4. INSERT INTO audit\_logs (...)

## **Security Model**
### **Authentication**
**Method**: JWT (JSON Web Token)

- Type: Bearer Token
- Storage: localStorage (frontend) + Authorization header (API calls)
- Expiration: 24 hours (86400000 ms) from application.properties
- Secret: Configured in application.properties (256-bit recommended)

**Token Structure**:

{   "sub": "user@example.com",  // email   "userId": 123,   "role": "PATIENT",   "iat": 1234567890,          // issued at   "exp": 1234654290           // expires at }
### **Authorization**
**Role Hierarchy** (Admin > Staff > Doctor > Patient)

**Spring Security Configuration**:

// Admin routes /requestMatchers("/api/admin/").hasRole("ADMIN")  // Staff routes /requestMatchers("/api/staff/").hasAnyRole("ADMIN", "STAFF")  // Doctor routes /requestMatchers("/api/doctor/").hasRole("DOCTOR")  // Patient routes /requestMatchers("/api/patient/").hasAnyRole("PATIENT", "ADMIN")

**Method-Level Security**:

@PreAuthorize("hasRole('ADMIN')") public ResponseEntity<?> adminOnlyEndpoint() { ... }
### **Password Security**
- Algorithm: BCrypt with cost factor 10
- Storage: Hash only, never plain text
- Validation: At login, passwords are compared using BCrypt matches
### **CORS Configuration**
**Allowed Origins**: http://localhost:3000 (React dev server) **Allowed Methods**: GET, POST, PUT, DELETE, OPTIONS **Allowed Headers**: Authorization, Content-Type
### **Security Features**
1\. Stateless Authentication: No server-side sessions

2\. Password Hashing: BCrypt prevents password theft

3\. Token Expiration: Automatic logout after 24 hours

4\. Role-Based Access: Per-endpoint authorization

5\. Input Validation: Jakarta Validation on DTOs

6\. SQL Injection Protection: JPA prepared statements

7\. XSS Protection: React escapes output by default

8\. CSRF Protection: Disabled (JWT stateless, but could be enabled)

9\. Audit Logging: All actions recorded

10\. Account Deactivation: Users can be deactivated (active=false)

## **Complete File Reference**
### **Backend Files**

|**File**|**Purpose**|**Key Responsibilities**|
| :- | :- | :- |
|ClinicBackendApplication.java|Application entry|Bootstrap Spring Boot, enable scheduling|
|pom.xml|Maven config|Dependencies, build configuration|
|application.properties|Configuration|Database, JWT, Hibernate settings|
||||
|**Models**|||
|model/Role.java|User roles|PATIENT, STAFF, DOCTOR, ADMIN|
|model/User.java|Core user entity|Authentication, profile data|
|model/Doctor.java|Doctor profile|Doctor-specific data, relationships|
|model/Department.java|Clinic departments|Department catalog|
|model/Appointment.java|Appointment entity|Booking records, status|
|model/Schedule.java|Doctor availability|Working hours, slot duration|
|model/AuditLog.java|Audit trail|User actions, timestamps|
||||
|**Repositories**|||
|repository/UserRepository.java|User data access|Find by email, count by role|
|repository/DoctorRepository.java|Doctor data access|Find by user|
|repository/DepartmentRepository.java|Department access|CRUD operations|
|repository/AppointmentRepository.java|Appointment access|Find by doctor/patient, count by status|
|repository/ScheduleRepository.java|Schedule access|Find by doctor and date|
|repository/AuditLogRepository.java|Audit log access|CRUD operations|
||||
|**DTOs**|||
|dto/AuthRequest.java|Login request|Email, password|
|dto/AuthResponse.java|Login response|JWT token|
|dto/RegisterRequest.java|Registration|New patient data|
|dto/UserDto.java|User display|User data for UI|
|dto/UserUpdateRequest.java|User update|Role, active status|
|dto/UpdateProfileRequest.java|Profile update|Phone, password|
|dto/DoctorDto.java|Doctor display|Doctor info with department|
|dto/DoctorManagementRequest.java|Create doctor|New doctor data|
|dto/DepartmentDto.java|Department display|Department info|
|dto/AppointmentDto.java|Appointment display|Appointment details|
|dto/ScheduleDto.java|Schedule display|Schedule details|
|dto/ScheduleRequestDto.java|Create schedule|New schedule data|
|dto/PatientManagementRequest.java|Create patient|New patient data|
|dto/StaffManagementRequest.java|Create staff|New staff data|
|dto/DashboardStatsDto.java|Admin stats|Dashboard metrics|
|dto/StaffDashboardStatsDto.java|Staff stats|Staff dashboard metrics|
|dto/AppointmentStatusCountDto.java|Chart data|For pie chart visualization|
|dto/AuditLogDto.java|Audit display|Audit entry info|
||||
|**Services**|||
|service/AuthService.java|Authentication|Login, registration|
|service/UserService.java|User management|CRUD operations, profile|
|service/DoctorService.java|Doctor management|Create doctor, manage departments|
|service/AppointmentService.java|Appointment management|Booking, availability, statistics|
|service/ScheduleService.java|Schedule management|Create schedule, availability|
|service/AuditLogService.java|Audit logging|Record and retrieve actions|
||||
|**Controllers**|||
|controller/AuthController.java|Auth endpoints|/api/auth/register, /api/auth/login|
|controller/UserController.java|Profile endpoints|/api/profile|
|controller/AdminController.java|Admin endpoints|/api/admin/|
|controller/StaffController.java|Staff endpoints|/api/staff/|
|controller/DoctorController.java|Doctor endpoints|/api/doctor/, /api/doctors/public/|
|controller/AppointmentController.java|Patient appointments|/api/patient/|
||||
|**Security**|||
|security/SecurityConfig.java|Security policy|CORS, authorization, filters|
|security/JwtUtil.java|JWT utilities|Generate, validate, extract|
|security/JwtRequestFilter.java|Request filter|Authenticate requests|
|security/JwtAuthenticationEntryPoint.java|Auth entry point|Handle auth failures|
|security/UserDetailsServiceImpl.java|User details|Load user for authentication|
||||
|**Exceptions**|||
|exception/GlobalExceptionHandler.java|Error handling|Centralized exception management|
|exception/ApiError.java|Error format|Standard error response|
|exception/ResourceNotFoundException.java|Not found|404 errors|
|exception/DuplicateResourceException.java|Conflict|409 errors|
|exception/OperationFailedException.java|Bad request|400 errors|
||||
|**Tests**|||
|ClinicBackendApplicationTests.java|Spring test|Context loading test|
### **Frontend Files**

|**File**|**Purpose**|**Key Responsibilities**|
| :- | :- | :- |
|index.js|Entry point|Create React root, render App|
|App.js|Main app|Routing configuration|
|App.css, index.css|Global styles|Typography, layout|
|reportWebVitals.js|Performance|Web vitals reporting|
|setupTests.js|Test setup|Testing configuration|
||||
|**Services**|||
|services/api.js|API client|Axios config, JWT interceptor|
||||
|**Components**|||
|components/AdminLayout.js|Admin shell|Sidebar nav, user info|
|components/StaffLayout.js|Staff shell|Top nav, user info|
|components/DoctorLayout.js|Doctor shell|Top nav, user info|
|components/PatientLayout.js|Patient shell|Header, user info|
|components/Header.js|Header|Logo, branding|
|components/InitialsAvatar.js|Avatar|Generate from name|
||||
|**Pages - Public**|||
|pages/PublicLandingPage/PublicLandingPage.js|Landing|Entry point|
|pages/PatientLogin/PatientLogin.js|Login|Authenticate, role redirect|
|pages/PatientRegistration/PatientRegistration.js|Register|Create patient account|
||||
|**Pages - Patient**|||
|pages/PatientDashboard/PatientDashboard.js|Dashboard|Upcoming/past appointments|
|pages/BookAppointment/BookAppointment.js|Booking|Multi-step booking wizard|
|pages/PatientAppointments/PatientAppointments.js|Appointments|Patient appointment history|
|pages/ViewDoctors/ViewDoctors.js|Doctors|Browse doctors|
|pages/DoctorDetails/DoctorDetails.js|Details|Appointment details|
|pages/UserProfile/UserProfile.js|Profile|Manage profile (all roles)|
||||
|**Pages - Staff**|||
|pages/StaffDashboard/StaffDashboard.js|Dashboard|Stats, today's appointments|
|pages/ManageAppointments/ManageAppointments.js|Appointments|All appointments, status updates|
|pages/ManagePatients/ViewPatients.js|Patients|Patient management|
|pages/ManageSchedules/ManageSchedules.js|Schedules|Create/manage schedules|
||||
|**Pages - Doctor**|||
|pages/DoctorDashboard/DoctorDashboard.js|Dashboard|Appointment overview|
|pages/DoctorAppointments/DoctorAppointments.js|Appointments|Assigned appointments|
|pages/DoctorSchedule/DoctorSchedule.js|Schedule|Own schedules|
||||
|**Pages - Admin**|||
|pages/AdminDashboard/AdminDashboard.js|Dashboard|System statistics, charts|
|pages/UserManagement/ManagePatients.js|Patients|Admin patient management|
|pages/ManageStaff/ManageStaff.js|Staff|Staff CRUD operations|
|pages/ManageDepartments/ManageDepartments.js|Departments|Department CRUD|
|pages/AuditLogs/AuditLogs.js|Audit logs|System audit trail|
|pages/SystemSettings/SystemSettings.js|Settings|System configuration|
||||
|**Reusable Components**|||
|pages/ViewDoctors/DoctorInfoModal.js|Modal|Doctor info display|
|pages/ManageStaff/AddPersonnelModal.js|Modal|Staff creation form|
||||
|**Styles**|||
|pages/\*/\*.css|Page styles|Individual page styling|
|components/Header.css|Header styles|Header specific styles|
|pages/AdminCommon.css|Admin styles|Shared admin styles|
|pages/StaffCommon.css|Staff/Doctor styles|Shared staff/doctor styles|
|pages/Auth.css|Auth styles|Login/register styles|

## **How All Files Contribute to the Web App**
### **1. User Registration and Login Flow**
**Files Involved**:

- Frontend: `PatientRegistration.js`, `PatientLogin.js`, `api.js`
- Backend: `AuthController.java`, `AuthService.java`, `UserRepository.java`, `User.java`, `SecurityConfig.java`

**Flow**:

1\. Patient visits registration page (`PatientRegistration.js`)

2\. Fills form, submits → POST `/api/auth/register`

3\. `AuthService.register()` creates user with BCrypt password

4\. User redirected to login

5\. Enters credentials → POST `/api/auth/login`

6\. `AuthService.login()` authenticates, returns JWT

7\. `PatientLogin.js` stores token in localStorage

8\. `api.js` interceptor adds token to all requests

9\. User redirected based on role

**Result**: Authenticated session with JWT
### **2. Patient Booking Appointment Flow**
**Files Involved**:

- Frontend: `BookAppointment.js`, `PatientDashboard.js`, `api.js`
- Backend: `DoctorController.java`, `AppointmentController.java`, `AppointmentService.java`, `ScheduleService.java`, `AppointmentRepository.java`, `ScheduleRepository.java`, `AuditLogService.java`

**Flow**:

1\. Patient clicks "Book Appointment" from dashboard

2\. `BookAppointment.js` loads doctors → GET `/api/doctors/public`

3\. Patient selects doctor → `handleDoctorChange()`

4\. Patient selects date → Calendar component

5\. Component requests slots → GET `/patient/slots?doctorId&date`

6\. `AppointmentService.getAvailableSlots()`: 

7\. Patient selects time slot

8\. Clicks "Confirm" → POST `/patient/appointments`

9\. `AppointmentService.createAppointment()`: 

10\. Redirects to dashboard with success message

**Result**: Appointment booked and scheduled
### **3. Doctor Viewing Appointments Flow**
**Files Involved**:

- Frontend: `DoctorLayout.js`, `DoctorDashboard.js`, `DoctorAppointments.js`, `api.js`
- Backend: `DoctorController.java`, `AppointmentService.java`, `AppointmentRepository.java`, `UserRepository.java`, `DoctorRepository.java`, `User.java`, `Appointment.java`

**Flow**:

1\. Doctor logs in → JWT stored

2\. Navigates to dashboard → `DoctorDashboard.js`

3\. Component mounts → GET `/doctor/my-appointments`

4\. `AppointmentController` receives request

5\. `JwtRequestFilter` authenticates (extracts user email from token)

6\. `AppointmentService.getAppointmentsForDoctor(email)`: 

7\. Returns list of appointments

8\. Frontend displays today's appointments and stats

**Result**: Doctor sees their appointment schedule
### **4. Admin Managing Users Flow**
**Files Involved**:

- Frontend: `AdminLayout.js`, `UserManagement/ManagePatients.js`, `ManageStaff/ManageStaff.js`, `api.js`
- Backend: `AdminController.java`, `UserService.java`, `UserRepository.java`, `AuditLogService.java`, `SecurityConfig.java`

**Flow**:

1\. Admin navigates to "Manage Staff" → `ManageStaff.js`

2\. Component loads → GET `/admin/users` (filtered)

3\. Admin clicks "Add Staff" → Opens modal

4\. Fills form → POST `/admin/staff`

5\. `AdminController.createStaff()` → `UserService.createStaff()`: 

6\. Staff list refreshes

7\. Admin can also update/delete users

**Result**: Admin manages system users
### **5. Staff Managing Appointments Flow**
**Files Involved**:

- Frontend: `StaffLayout.js`, `ManageAppointments/ManageAppointments.js`, `api.js`
- Backend: `StaffController.java`, `AppointmentService.java`, `AppointmentRepository.java`

**Flow**:

1\. Staff logs in → JWT with STAFF role

2\. Navigates to "Appointments" → `ManageAppointments.js`

3\. Component loads → GET `/staff/appointments`

4\. Views all appointments in grid/table

5\. Updates appointment status → PUT `/staff/appointments/{id}/status`

6\. `AppointmentService.updateAppointmentStatus()`: 

7\. UI updates immediately

**Result**: Staff manages clinic appointments
### **6. Automatic No-Show Cancellation**
**Files Involved**:

- Backend: `AppointmentService.java`, `AuditLogService.java`, `AppointmentRepository.java`, `ClinicBackendApplication.java`

**Flow**:

1\. Application starts → `@EnableScheduling` enables scheduler

2\. `AppointmentService.cancelNoShowAppointments()` runs every 60 seconds (fixedRate = 60000)

3\. Finds all "Scheduled" appointments

4\. Checks if appointment time + 5 minutes < now

5\. If yes → Sets status to "Cancelled"

6\. Logs action as "SYSTEM"

7\. Staff can see cancelled appointments

**Result**: Automatic cleanup of no-show appointments
### **7. Dashboard Statistics Calculation**
**Files Involved**:

- Frontend: `AdminDashboard.js`, `StaffDashboard.js`, `DoctorDashboard.js`
- Backend: `AppointmentService.java`, `UserService.java`, `AppointmentRepository.java`, `UserRepository.java`

**Flow - Admin Dashboard**:

1\. Admin visits dashboard → `AdminDashboard.js`

2\. Mounts → GET `/admin/dashboard/stats`

3\. `AppointmentService.getDashboardStats()`: 

4\. Returns `DashboardStatsDto`

5\. Also fetches chart data → GET `/admin/dashboard/appointment-status-counts`

6\. `AppointmentRepository.countAppointmentsByStatus()` groups by status

7\. Frontend displays cards and pie chart using Recharts

**Result**: Real-time system statistics
### **8. Department Management**
**Files Involved**:

- Frontend: `ManageDepartments/ManageDepartments.js`
- Backend: `AdminController.java`, `DoctorService.java`, `DepartmentRepository.java`, `DoctorRepository.java`

**Flow**:

1\. Admin visits "Departments"

2\. Component loads → GET `/admin/departments`

3\. Admin clicks "Add Department" → POST `/admin/departments`

4\. `DoctorService.addDepartment()` creates department

5\. To delete → DELETE `/admin/departments/{id}`

6\. Service checks if any doctors assigned

7\. If yes → Throws `OperationFailedException`

8\. If no → Deletes department

9\. All actions logged

**Result**: Organized doctor departments
### **9. Schedule Creation and Availability**
**Files Involved**:

- Frontend: `ManageSchedules/ManageSchedules.js`, `BookAppointment.js`
- Backend: `StaffController.java`, `ScheduleService.java`, `ScheduleRepository.java`, `AppointmentService.java`

**Flow**:

1\. Staff creates schedule → POST `/api/staff/schedules`

2\. `ScheduleService.createSchedule()` saves schedule

3\. Later, patient books appointment

4\. `AppointmentService.getAvailableSlots()`: 

5\. Patient sees only available times

**Result**: Dynamic availability calculation
### **10. Audit Logging System**
**Files Involved**:

- All service files (call `AuditLogService.logAction()`)
- Backend: `AuditLogService.java`, `AuditLogRepository.java`, `AuditLog.java`
- Frontend: `AuditLogs/AuditLogs.js`

**Flow**:

1\. Any significant action occurs in service layer

2\. Service calls `auditLogService.logAction(userEmail, action)`

3\. `AuditLogService` creates `AuditLog` entry

4\. Logs stored in database

5\. Admin views logs → GET `/admin/audit-logs`

6\. Displays chronological list

**Result**: Complete audit trail

## **Summary**
This clinic appointment management system demonstrates a complete full-stack application with:

- Separation of Concerns: Clear layers (Controller, Service, Repository, Model)
- Security: JWT authentication with role-based authorization
- Data Management: JPA/Hibernate with MySQL
- Frontend: Modern React with routing and state management
- API Design: RESTful endpoints with proper HTTP methods
- Error Handling: Global exception handling with consistent responses
- Audit Trail: Comprehensive action logging
- Automated Tasks: Scheduled no-show cancellation
- User Experience: Role-based dashboards with appropriate data
- Scalability: Layered architecture supports growth

Each file has a specific responsibility, and together they create a cohesive system for managing clinic appointments, users, and operations. The frontend provides intuitive interfaces for each role, while the backend enforces security and business rules.
