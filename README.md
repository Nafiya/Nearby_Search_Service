# Nearby Finder Service

A full-stack geolocation-based service for finding nearby places using Redis GEO (geohashing), Spring Boot backend, and Angular frontend. Similar to Uber Eats/Airbnb location-based discovery.

## 🏗️ Architecture Overview

### Backend (Spring Boot)
- **Framework**: Spring Boot 3.2.0 with Java 17
- **Database**: H2 (in-memory) for demo, easily switchable to PostgreSQL
- **Caching/Geospatial**: Redis with GEO commands for geohashing
- **Security**: JWT-based authentication with Spring Security
- **API**: RESTful endpoints with proper error handling

### Frontend (Angular)
- **Framework**: Angular 17 (standalone components)
- **UI**: Responsive design with modern CSS
- **Geolocation**: Browser Geolocation API
- **State Management**: RxJS observables
- **Routing**: Angular Router with auth guards

## 🚀 Key Features

### 1. **Redis Geohashing Implementation**
The service uses Redis GEO commands which internally use geohashing for efficient spatial indexing:

- **GEOADD**: Adds places with latitude/longitude coordinates
- **GEORADIUS**: Finds places within a specified radius
- **GEODIST**: Calculates distances between locations
- Geohash precision automatically managed by Redis

### 2. **Location-Based Search**
- Real-time user location detection
- Configurable search radius (1-50 km)
- Filter by place type (restaurants, cafes, hotels, etc.)
- Distance calculation and sorting

### 3. **Authentication & Authorization**
- JWT token-based authentication
- Secure password hashing with BCrypt
- Protected routes with auth guards
- Token interceptor for API requests

### 4. **Pre-loaded Toronto Data**
Includes 21+ real Toronto locations:
- CN Tower, Royal Ontario Museum, Ripley's Aquarium
- Restaurants: Canoe, Pai Northern Thai Kitchen
- Parks: High Park, Toronto Islands
- Hotels: Fairmont Royal York, Drake Hotel
- Shopping: Eaton Centre, Yorkville Village

## 📋 Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **Node.js 18+** and npm
- **Redis Server** (local or Docker)

## 🛠️ Installation & Setup

### 1. Start Redis Server

**Option A: Local Installation**
```bash
# macOS
brew install redis
brew services start redis

# Ubuntu/Debian
sudo apt-get install redis-server
sudo systemctl start redis

# Windows
# Download from https://redis.io/download
```

**Option B: Docker**
```bash
docker run -d -p 6379:6379 --name redis-nearby redis:latest
```

Verify Redis is running:
```bash
redis-cli ping
# Should return: PONG
```

### 2. Backend Setup (Spring Boot)

```bash
cd backend

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

**Verify backend is running:**
```bash
curl http://localhost:8080/api/auth/login
```

### 3. Frontend Setup (Angular)

```bash
cd frontend

# Install dependencies
npm install

# Start development server
npm start
```

The frontend will start on `http://localhost:4200`

## 📱 Usage

### 1. **Sign Up / Login**
- Navigate to `http://localhost:4200`
- Create a new account or login with existing credentials
- The app will request location permissions

### 2. **Discover Nearby Places**
- Allow browser location access when prompted
- View places sorted by distance from your location
- Adjust search radius (1-20 km)
- Filter by place type

### 3. **Place Information**
Each place displays:
- Name and description
- Distance from your location
- Address and phone number
- Rating and price range
- Place type and icon

## 🔧 Configuration

### Backend Configuration (`application.yml`)

```yaml
# Redis Configuration
spring:
  data:
    redis:
      host: localhost
      port: 6379

# Geohash Configuration
geohash:
  city: Toronto
  default-radius: 5.0  # kilometers
  max-radius: 50.0
  redis-key: toronto:places

# JWT Configuration
jwt:
  secret: yourSecretKey
  expiration: 86400000  # 24 hours
```

### Frontend Configuration

Update API URL in services (`src/app/services/*.service.ts`):
```typescript
private apiUrl = 'http://localhost:8080/api';
```

## 🗄️ Database Schema

### User Entity
- id (Primary Key)
- email (Unique)
- password (Encrypted)
- name
- lastLatitude
- lastLongitude
- createdAt, updatedAt

### Place Entity
- id (Primary Key)
- name
- description
- latitude, longitude
- address
- type (Enum)
- imageUrl
- rating
- priceRange
- phoneNumber
- active (boolean)
- createdAt, updatedAt

## 🔐 API Endpoints

### Authentication
```
POST /api/auth/signup
POST /api/auth/login
```

### Places (Requires Authentication)
```
POST /api/places/nearby
POST /api/places/nearby/type/{type}
GET  /api/places
POST /api/places
PUT  /api/places/{id}
DELETE /api/places/{id}
POST /api/places/init-redis
```

### Example Request: Find Nearby Places
```bash
curl -X POST http://localhost:8080/api/places/nearby \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "latitude": 43.6532,
    "longitude": -79.3832,
    "radius": 5
  }'
```

## 🧪 How Geohashing Works

### Redis GEO Implementation

1. **Storing Places**:
```java
// Places are stored with geospatial coordinates
redisTemplate.opsForGeo().add(
    "toronto:places",      // Redis key
    new Point(longitude, latitude),  // Coordinates
    placeId                // Member identifier
);
```

2. **Searching Nearby Places**:
```java
// Redis uses geohash internally for efficient radius search
Point userLocation = new Point(longitude, latitude);
Distance radius = new Distance(5, KILOMETERS);
Circle searchArea = new Circle(userLocation, radius);

GeoResults results = redisTemplate.opsForGeo()
    .radius("toronto:places", searchArea);
```

### Geohash Advantages
- **Fast lookups**: O(log(N)) complexity
- **Range queries**: Efficient radius searches
- **Hierarchical**: Nearby locations share prefixes
- **Automatic**: Redis handles geohash encoding/decoding

## 🎯 Project Structure

```
nearby-service/
├── backend/
│   ├── src/main/java/com/nearbyservice/
│   │   ├── config/              # Configuration classes
│   │   │   ├── SecurityConfig.java
│   │   │   ├── RedisConfig.java
│   │   │   └── DataInitializer.java
│   │   ├── controller/          # REST controllers
│   │   │   ├── AuthController.java
│   │   │   └── PlaceController.java
│   │   ├── dto/                 # Data Transfer Objects
│   │   ├── model/               # JPA entities
│   │   │   ├── User.java
│   │   │   ├── Place.java
│   │   │   └── PlaceType.java
│   │   ├── repository/          # Spring Data repositories
│   │   ├── security/            # Security components
│   │   │   ├── JwtTokenProvider.java
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   └── CustomUserDetailsService.java
│   │   ├── service/             # Business logic
│   │   │   ├── AuthService.java
│   │   │   ├── PlaceService.java
│   │   │   └── RedisGeoService.java
│   │   └── NearbyFinderApplication.java
│   ├── src/main/resources/
│   │   └── application.yml
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   │   ├── components/      # Angular components
│   │   │   │   ├── login/
│   │   │   │   ├── signup/
│   │   │   │   └── nearby-places/
│   │   │   ├── guards/          # Route guards
│   │   │   ├── interceptors/    # HTTP interceptors
│   │   │   ├── models/          # TypeScript interfaces
│   │   │   ├── services/        # Angular services
│   │   │   │   ├── auth.service.ts
│   │   │   │   ├── place.service.ts
│   │   │   │   └── geolocation.service.ts
│   │   │   ├── app.component.ts
│   │   │   ├── app.routes.ts
│   │   │   └── app.config.ts
│   │   ├── index.html
│   │   ├── main.ts
│   │   └── styles.css
│   ├── angular.json
│   ├── package.json
│   └── tsconfig.json
│
└── README.md
```

## 🔄 Data Flow

1. **User Login** → JWT token generated → Stored in localStorage
2. **Location Request** → Browser Geolocation API → User coordinates
3. **Nearby Search** → POST to backend with coordinates + radius
4. **Redis GEO Query** → Geohash-based radius search
5. **Database Fetch** → Get full place details by IDs
6. **Response** → Places sorted by distance → Display in UI

## 🚀 Production Deployment

### Backend
1. Replace H2 with PostgreSQL in `application.yml`
2. Set up production Redis instance
3. Configure proper JWT secret
4. Enable HTTPS
5. Set up proper CORS policies
6. Configure logging and monitoring

### Frontend
1. Build for production: `ng build --configuration production`
2. Deploy to hosting service (Netlify, Vercel, S3)
3. Update API URLs to production endpoints
4. Enable HTTPS

## 🧩 Adding More Cities

To add places for other cities:

1. Create new place entries in `DataInitializer.java`
2. Update configuration:
```yaml
geohash:
  city: NewYork
  redis-key: newyork:places
```
3. You can maintain multiple city keys in Redis simultaneously

## 📝 Testing

### Test Nearby Search
```bash
# Get JWT token first
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}' \
  | jq -r '.token')

# Search nearby places (Downtown Toronto coordinates)
curl -X POST http://localhost:8080/api/places/nearby \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "latitude": 43.6532,
    "longitude": -79.3832,
    "radius": 5
  }'
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## 📄 License

This project is open source and available under the MIT License.

## 🆘 Troubleshooting

### Redis Connection Issues
- Verify Redis is running: `redis-cli ping`
- Check port 6379 is not blocked
- Review Redis logs

### Geolocation Not Working
- Ensure HTTPS or localhost (required for geolocation API)
- Check browser permissions
- Fallback to Toronto coordinates for demo

### CORS Errors
- Verify frontend URL in `SecurityConfig.java`
- Check browser console for specific errors
- Ensure credentials are allowed

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Redis GEO Commands](https://redis.io/commands#geo)
- [Angular Documentation](https://angular.io/docs)
- [Geohashing Algorithm](https://en.wikipedia.org/wiki/Geohash)

## 👥 Support

For issues and questions:
- Create an issue in the repository
- Check existing issues for solutions
- Review the troubleshooting section

---

**Built with ❤️ using Spring Boot, Redis, and Angular**

