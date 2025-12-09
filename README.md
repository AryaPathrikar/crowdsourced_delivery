# Crowdsourced Delivery System

A full-stack application that allows daily commuters to earn money by delivering packages on their way to their destination. Customers can create delivery requests, and commuters can accept and complete deliveries while earning money.

## 🏗️ Architecture

- **Backend**: Java Spring Boot 3.2.0 (REST API)
- **Frontend**: React.js 18.2.0
- **Database**: PostgreSQL
- **Authentication**: JWT (JSON Web Tokens)
- **Maps**: Leaflet + OpenStreetMap

## ✨ Features

### Backend Features

- ✅ **MVC Architecture** (Controllers → Services → Repositories)
- ✅ **JWT Authentication** with Spring Security
- ✅ **Role-based Access Control** (CUSTOMER, COMMUTER, ADMIN)
- ✅ **Design Patterns**:
  - **Strategy Pattern** - MatchingStrategy for delivery matching algorithms
  - **Template Method Pattern** - DeliveryService for status update workflow
  - **Observer Pattern** - Event-driven notifications (DeliveryCreatedEvent, DeliveryStatusChangedEvent)
  - **Factory Pattern** - JWT token generation
- ✅ **Dynamic Pricing System**:
  - Base price + per-kilometer pricing
  - Surge pricing based on demand (number of open deliveries)
  - Automatic price calculation from coordinates
- ✅ **Database Integration** with JPA/Hibernate
- ✅ **Global Exception Handling**
- ✅ **Input Validation** with Jakarta Validation
- ✅ **CORS Configuration** for frontend communication
- ✅ **Event-Driven Notifications** - Real-time notifications for users

### Frontend Features

- ✅ **User Authentication** (Login/Register with validation)
- ✅ **Customer Dashboard**:
  - Create delivery requests with automatic price calculation
  - View all created deliveries with status
  - Cancel open deliveries
  - Interactive maps showing pickup/drop locations
  - Price breakdown display (base + distance + surge)
- ✅ **Commuter Dashboard**:
  - View all open deliveries
  - Accept deliveries
  - Update delivery status (ASSIGNED → PICKED_UP → DELIVERED)
  - View accepted deliveries
  - Interactive maps for route visualization
- ✅ **Real-time Notifications**:
  - Pop-up notifications for new events
  - Notification sidebar with unread count
  - Automatic polling every 5 seconds
- ✅ **Map Integration**:
  - Leaflet maps with OpenStreetMap tiles
  - Geocoding addresses to coordinates
  - Distance and ETA calculations
  - Route visualization between pickup and drop locations
- ✅ **Modern, Responsive UI** with clean design
- ✅ **Protected Routes** with role-based access
- ✅ **Error Handling** with user-friendly messages

## 📋 Prerequisites

- **Java**: 17 or higher
- **Maven**: 3.6+ 
- **Node.js**: 14+ and npm
- **PostgreSQL**: 12+ (or use Docker)

## 🚀 Quick Start

### 1. Database Setup

#### Option A: Using PostgreSQL directly

```bash
# Connect to PostgreSQL (use your PostgreSQL username)
psql -U <your_username> postgres

# Create database
CREATE DATABASE crowd_delivery_db;

# Create user (optional, or use existing user)
CREATE USER crowd_user WITH PASSWORD 'password';
GRANT ALL PRIVILEGES ON DATABASE crowd_delivery_db TO crowd_user;

# Exit
\q
```

#### Option B: Using Docker

```bash
docker run --name postgres-crowd-delivery \
  -e POSTGRES_PASSWORD=password \
  -e POSTGRES_USER=crowd_user \
  -e POSTGRES_DB=crowd_delivery_db \
  -p 5432:5432 \
  -d postgres:14
```

### 2. Backend Setup

```bash
# Navigate to project root
cd crowdsourced_delivery

# Update database credentials in src/main/resources/application.yml if needed
# Default settings:
#   url: jdbc:postgresql://localhost:5432/crowd_delivery_db
#   username: crowd_user
#   password: password

# Install dependencies and compile
mvn clean install

# Run the application
mvn spring-boot:run
```

Backend will run on `http://localhost:8080`

**Note**: Tables (`users`, `deliveries`, `notifications`) are created automatically by JPA on first run.

### 3. Frontend Setup

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Start development server
npm start
```

Frontend will run on `http://localhost:3000`

## 📁 Project Structure

```
crowdsourced_delivery/
├── src/main/java/com/crowddelivery/
│   ├── config/                          # Configuration classes
│   │   ├── SecurityConfig.java          # Spring Security & JWT config
│   │   └── WebConfig.java               # CORS configuration
│   ├── controller/                      # REST Controllers
│   │   ├── AuthController.java         # Authentication endpoints
│   │   ├── DeliveryController.java     # Customer delivery endpoints
│   │   ├── CommuterController.java     # Commuter endpoints
│   │   └── NotificationController.java # Notification endpoints
│   ├── service/                         # Business Logic Layer
│   │   ├── AuthService.java            # Authentication logic
│   │   ├── DeliveryService.java        # Delivery management (Template Method)
│   │   ├── PricingService.java         # Dynamic pricing & surge pricing
│   │   ├── NotificationService.java     # Notification management
│   │   ├── MatchingStrategy.java       # Strategy pattern interface
│   │   ├── SimpleMatchingStrategy.java # Simple matching implementation
│   │   └── DistanceBasedMatchingStrategy.java # Distance-based matching
│   ├── repository/                      # Data Access Layer (JPA Repositories)
│   │   ├── UserRepository.java
│   │   ├── DeliveryRepository.java
│   │   └── NotificationRepository.java
│   ├── entity/                          # JPA Entities
│   │   ├── User.java                    # User entity
│   │   ├── Delivery.java                # Delivery entity
│   │   ├── Notification.java            # Notification entity
│   │   └── enums/
│   │       ├── Role.java                # User roles
│   │       └── DeliveryStatus.java      # Delivery statuses
│   ├── dto/                             # Data Transfer Objects
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── AuthResponse.java
│   │   ├── CreateDeliveryDto.java
│   │   ├── DeliveryResponseDto.java
│   │   ├── PriceCalculationDto.java
│   │   └── NotificationDto.java
│   ├── security/                        # Security Components
│   │   ├── JwtTokenProvider.java        # JWT token generation/validation
│   │   ├── JwtFilter.java               # JWT authentication filter
│   │   └── CustomUserDetailsService.java # User details service
│   ├── event/                           # Event Classes (Observer Pattern)
│   │   ├── DeliveryCreatedEvent.java
│   │   └── DeliveryStatusChangedEvent.java
│   ├── listener/                        # Event Listeners
│   │   └── DeliveryEventListener.java   # Creates notifications on events
│   ├── exception/                       # Exception Handling
│   │   ├── ResourceNotFoundException.java
│   │   └── GlobalExceptionHandler.java
│   ├── util/                            # Utility Classes
│   │   └── DistanceCalculator.java      # Haversine formula for distance
│   └── CrowdDeliveryApplication.java    # Main Spring Boot application
├── src/main/resources/
│   └── application.yml                  # Application configuration
├── frontend/                            # React Frontend
│   ├── src/
│   │   ├── components/                  # React Components
│   │   │   ├── DeliveryMap.js           # Leaflet map component
│   │   │   ├── Navbar.js                # Navigation bar
│   │   │   ├── NotificationSidebar.js   # Notification sidebar
│   │   │   ├── NotificationPopup.js     # Pop-up notifications
│   │   │   └── ProtectedRoute.js         # Route protection
│   │   ├── pages/                       # Page Components
│   │   │   ├── Login.js
│   │   │   ├── Register.js
│   │   │   ├── CustomerDashboard.js
│   │   │   └── CommuterDashboard.js
│   │   ├── services/                    # API Services
│   │   │   ├── api.js                   # Axios API client
│   │   │   ├── geocodingService.js      # Address to coordinates
│   │   │   └── notificationAPI.js       # Notification API
│   │   ├── context/                     # React Context
│   │   │   └── AuthContext.js           # Authentication context
│   │   ├── hooks/                       # Custom Hooks
│   │   │   └── useNotifications.js      # Notification hook
│   │   └── App.js                       # Main app component
│   └── package.json
├── pom.xml                              # Maven Configuration
└── README.md
```

## 🗄️ Database Schema

The application automatically creates **3 tables** using JPA:

### 1. `users` Table
- `id` (Primary Key)
- `email` (Unique)
- `password` (BCrypt hashed)
- `name`
- `phone`
- `role` (CUSTOMER, COMMUTER, ADMIN)
- `created_at`

### 2. `deliveries` Table
- `id` (Primary Key)
- `customer_id` (Foreign Key → users)
- `commuter_id` (Foreign Key → users, nullable)
- `pickup_location`
- `drop_location`
- `pickup_lat`, `pickup_lng` (coordinates)
- `drop_lat`, `drop_lng` (coordinates)
- `price` (calculated dynamically)
- `status` (OPEN, ASSIGNED, PICKED_UP, DELIVERED, CANCELLED)
- `created_at`
- `assigned_at`
- `picked_up_at`
- `delivered_at`

### 3. `notifications` Table
- `id` (Primary Key)
- `user_id` (Foreign Key → users)
- `delivery_id` (Foreign Key → deliveries, nullable)
- `title`
- `message`
- `type` (INFO, SUCCESS, WARNING, ERROR)
- `is_read`
- `created_at`

Tables are created automatically by JPA when you first run the application (`ddl-auto: update`).

## 🔌 API Endpoints

### Authentication (Public)
- `POST /api/auth/register` - Register new user
  ```json
  {
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123",
    "phone": "1234567890",
    "role": "CUSTOMER" // or "COMMUTER"
  }
  ```
- `POST /api/auth/login` - Login and get JWT token
  ```json
  {
    "email": "john@example.com",
    "password": "password123"
  }
  ```

### Customer Endpoints (Requires CUSTOMER role)
- `POST /api/customer/deliveries` - Create delivery request
  ```json
  {
    "pickupLocation": "123 Main St, City A",
    "dropLocation": "456 Oak Ave, City B",
    "pickupLat": 37.7749,
    "pickupLng": -122.4194,
    "dropLat": 37.7849,
    "dropLng": -122.4094
  }
  ```
  Price is automatically calculated if coordinates are provided.
- `GET /api/customer/deliveries` - Get my deliveries
- `GET /api/customer/deliveries/calculate-price?pickupLat=...&pickupLng=...&dropLat=...&dropLng=...` - Calculate price before creation
- `PUT /api/customer/deliveries/{id}/status?status=CANCELLED` - Cancel delivery

### Commuter Endpoints (Requires COMMUTER role)
- `GET /api/commuter/deliveries/open` - View all open deliveries
- `POST /api/commuter/deliveries/{id}/accept` - Accept a delivery
- `GET /api/commuter/deliveries` - Get my accepted deliveries
- `PUT /api/commuter/deliveries/{id}/status?status=PICKED_UP` - Mark as picked up
- `PUT /api/commuter/deliveries/{id}/status?status=DELIVERED` - Mark as delivered

### Notification Endpoints (Authenticated)
- `GET /api/notifications` - Get all notifications
- `GET /api/notifications/unread` - Get unread notifications
- `GET /api/notifications/count` - Get unread count
- `PUT /api/notifications/{id}/read` - Mark notification as read
- `PUT /api/notifications/read-all` - Mark all as read

## 💰 Pricing System

The system uses **dynamic pricing** with the following components:

### Base Pricing
- **Base Price**: $5.00 (fixed)
- **Price per Kilometer**: $2.50/km
- **Formula**: `Price = Base Price + (Distance × Price per km)`

### Surge Pricing
Surge pricing is applied based on current demand (number of open deliveries):

| Open Deliveries | Surge Level | Multiplier | Price Increase |
|----------------|-------------|------------|----------------|
| 0-9 | NONE | 1.0x | 0% |
| 10-19 | LOW | 1.2x | +20% |
| 20-29 | MEDIUM | 1.5x | +50% |
| 30+ | HIGH | 2.0x | +100% |

**Final Price**: `(Base + Distance Price) × Surge Multiplier`

### Price Calculation
- Prices are **automatically calculated** when coordinates are provided
- Frontend geocodes addresses and sends coordinates to backend
- Backend calculates distance using Haversine formula
- Price breakdown is displayed to customers before creation

## 🗺️ Map Features

- **Interactive Maps**: Leaflet maps with OpenStreetMap tiles
- **Geocoding**: Automatic address to coordinate conversion
- **Route Visualization**: Blue line connecting pickup and drop locations
- **Markers**: 
  - Green marker for pickup location
  - Red marker for drop location
- **Distance & ETA**: Calculated and displayed for each delivery
- **Stored Coordinates**: Coordinates are stored in database for faster map loading

## 🔔 Notification System

### Real-time Notifications
- **Pop-up Notifications**: Appear automatically for new events
- **Notification Sidebar**: Accessible via bell icon in navbar
- **Unread Count Badge**: Shows number of unread notifications
- **Auto-polling**: Checks for new notifications every 5 seconds

### Notification Types
- **New Delivery Available** (for commuters)
- **Delivery Assigned** (for customers)
- **Package Picked Up** (for customers and commuters)
- **Delivery Completed** (for customers and commuters)
- **Status Updates** (various)

Notifications are created automatically via Observer pattern when:
- A new delivery is created (notifies all commuters)
- Delivery status changes (notifies customer and commuter)

## 🎯 User Flow

### Customer Flow
1. Register/Login as Customer
2. Create delivery request:
   - Enter pickup and drop addresses
   - System automatically geocodes addresses
   - Price is calculated and displayed with breakdown
   - Confirm and create delivery
3. View all created deliveries with status
4. Receive notifications when:
   - Delivery is assigned to a commuter
   - Package is picked up
   - Delivery is completed
5. Cancel open deliveries if needed

### Commuter Flow
1. Register/Login as Commuter
2. View all open deliveries:
   - See price, distance, and ETA
   - View map for route visualization
3. Accept a delivery:
   - Delivery status changes to ASSIGNED
   - Customer receives notification
4. Update delivery status:
   - Mark as PICKED_UP (when package collected)
   - Mark as DELIVERED (when delivered)
5. Receive notifications for:
   - New delivery opportunities
   - Status update confirmations

## 🔐 Authentication

All API endpoints (except `/api/auth/**`) require JWT authentication.

### How it works:
1. User registers/logs in via `/api/auth/register` or `/api/auth/login`
2. Backend returns JWT token in response
3. Frontend stores token in localStorage
4. Token is automatically included in `Authorization` header:
   ```
   Authorization: Bearer <your_jwt_token>
   ```
5. Token expires after 24 hours (configurable)

### Security Features:
- Passwords are hashed using BCrypt
- JWT tokens are signed with secret key
- Role-based access control (CUSTOMER, COMMUTER, ADMIN)
- CORS configured for frontend communication

## 🧪 Testing

### Test Backend API with curl:

```bash
# Register Customer
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "customer@test.com",
    "password": "password123",
    "role": "CUSTOMER"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@test.com",
    "password": "password123"
  }'

# Create Delivery (replace TOKEN with actual token)
curl -X POST http://localhost:8080/api/customer/deliveries \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer TOKEN" \
  -d '{
    "pickupLocation": "123 Main St, San Francisco, CA",
    "dropLocation": "456 Oak Ave, San Francisco, CA",
    "pickupLat": 37.7749,
    "pickupLng": -122.4194,
    "dropLat": 37.7849,
    "dropLng": -122.4094
  }'
```

## 🛠️ Development

### Backend Development
```bash
# Run application
mvn spring-boot:run

# Build JAR
mvn clean package

# Run tests
mvn test

# Check for compilation errors
mvn clean compile
```

### Frontend Development
```bash
# Start development server
npm start

# Build for production
npm run build

# Run tests
npm test
```

## 📝 Configuration

### Backend Configuration (`src/main/resources/application.yml`)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/crowd_delivery_db
    username: crowd_user
    password: password
  
  jpa:
    hibernate:
      ddl-auto: update  # Auto-create/update tables
    show-sql: true      # Show SQL queries in console

server:
  port: 8080

jwt:
  secret: yourSecretKeyShouldBeAtLeast256BitsLongForHS512AlgorithmMakeItLongerForProduction
  expiration: 86400000  # 24 hours in milliseconds
```

### Frontend Configuration (`frontend/src/services/api.js`)
- API base URL: `http://localhost:8080/api`
- Token stored in localStorage
- CORS configured for `http://localhost:3000`

## 🎨 Design Patterns Implemented

### 1. Strategy Pattern
- **Interface**: `MatchingStrategy`
- **Implementations**: 
  - `SimpleMatchingStrategy` - Returns all open deliveries
  - `DistanceBasedMatchingStrategy` - Sorts by price (proxy for distance)
- **Purpose**: Allows different matching algorithms without changing client code

### 2. Template Method Pattern
- **Class**: `DeliveryService`
- **Template Method**: `updateDeliveryStatus()`
- **Steps**: 
  1. Validate status transition
  2. Update status and timestamps
  3. Save delivery
  4. Publish event
- **Purpose**: Ensures consistent workflow for status updates

### 3. Observer Pattern
- **Events**: `DeliveryCreatedEvent`, `DeliveryStatusChangedEvent`
- **Listener**: `DeliveryEventListener`
- **Purpose**: Decouples notification creation from delivery operations

### 4. Factory Pattern
- **Class**: `JwtTokenProvider`
- **Method**: `generateToken()`
- **Purpose**: Centralizes JWT token creation logic

## 🚧 Future Enhancements

- [ ] Email notifications
- [ ] Real-time location tracking with WebSockets
- [ ] Rating and review system
- [ ] Payment integration (Stripe/PayPal)
- [ ] Admin dashboard with analytics
- [ ] Push notifications for mobile
- [ ] Mobile app (React Native)
- [ ] Advanced matching algorithms (route optimization)
- [ ] Multi-language support
- [ ] Delivery history and statistics

## 📄 License

This project is open source and available for educational purposes.

## 👥 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📞 Support

For issues or questions, please open an issue on the repository.

---

**Built with ❤️ using Spring Boot and React**
