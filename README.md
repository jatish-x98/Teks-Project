# Travel Booking System

Full-stack travel booking application built with **Java Spring Boot**, **React**, and **MySQL**.

## Features

- User registration and login (JWT authentication)
- Browse available travel options with date filter
- Select trip and number of seats
- System checks seat availability before confirming booking
- Booking details stored in MySQL
- View personal booking history
- Admin panel to manage travels and view all bookings

## Application Flow

```
User opens app → Register/Login → View available travels
    → Select trip & seats → System checks availability
    → Booking confirmed → Stored in DB → View booking history

Admin → Login → Admin Panel → CRUD travel options + view all bookings
```

## Tech Stack

| Layer    | Technology                          |
|----------|-------------------------------------|
| Backend  | Java 17, Spring Boot 3, Spring Security, JPA |
| Frontend | React 18, Vite, React Router, Axios |
| Database | MySQL 8                             |

## Prerequisites

- Java 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8 running on `localhost:3306`

## Database Setup

1. Start MySQL server
2. Update credentials in `travel-booking-backend/src/main/resources/application.properties` if needed:

```properties
spring.datasource.username=root
spring.datasource.password=root
```

The database `travel_booking` is created automatically on first run.

## Running the Backend

No global Maven install needed — use the included wrapper:

```bash
cd travel-booking-backend
.\mvnw.cmd spring-boot:run
```

On first run, the wrapper downloads Maven automatically (requires internet).

API runs at `http://localhost:8080`

### Default Admin Account

| Username | Password  |
|----------|-----------|
| admin    | admin123  |

Sample travel data is seeded on first startup.

## Running the Frontend

```bash
cd travel-booking-frontend
npm install
npm run dev
```

App runs at `http://localhost:5173`

## API Endpoints

### Auth (public)
| Method | Endpoint           | Description      |
|--------|--------------------|------------------|
| POST   | `/api/auth/register` | Register user  |
| POST   | `/api/auth/login`    | Login          |

### Travels (authenticated)
| Method | Endpoint              | Description           |
|--------|-----------------------|-----------------------|
| GET    | `/api/travels`        | List available travels |
| GET    | `/api/travels/{id}`   | Get travel by ID      |

### Bookings (authenticated)
| Method | Endpoint              | Description           |
|--------|-----------------------|-----------------------|
| POST   | `/api/bookings`       | Create booking        |
| GET    | `/api/bookings/my`    | User booking history  |

### Admin (ADMIN role only)
| Method | Endpoint                  | Description        |
|--------|---------------------------|--------------------|
| GET    | `/api/admin/travels`      | List all travels   |
| POST   | `/api/admin/travels`      | Create travel      |
| PUT    | `/api/admin/travels/{id}` | Update travel      |
| DELETE | `/api/admin/travels/{id}` | Delete travel      |
| GET    | `/api/admin/bookings`     | All bookings       |

## Project Structure

```
codingfreak/
├── travel-booking-backend/     # Spring Boot API
├── travel-booking-frontend/    # React UI
├── database/schema.sql         # MySQL reference schema
└── README.md
```
