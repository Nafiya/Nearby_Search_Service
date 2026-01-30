# API Documentation

Base URL: `http://localhost:8080/api`

## Authentication Endpoints

### 1. Sign Up
Create a new user account.

**Endpoint:** `POST /auth/signup`

**Request Body:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "email": "john@example.com",
  "name": "John Doe"
}
```

**Error Responses:**
- `400 Bad Request`: Invalid input or email already exists

---

### 2. Login
Authenticate and get JWT token.

**Endpoint:** `POST /auth/login`

**Request Body:**
```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "email": "john@example.com",
  "name": "John Doe"
}
```

**Error Responses:**
- `401 Unauthorized`: Invalid credentials

---

## Place Endpoints
All place endpoints require authentication. Include JWT token in header:
```
Authorization: Bearer YOUR_JWT_TOKEN
```

### 3. Find Nearby Places
Get all places within specified radius.

**Endpoint:** `POST /places/nearby`

**Request Body:**
```json
{
  "latitude": 43.6532,
  "longitude": -79.3832,
  "radius": 5
}
```

**Parameters:**
- `latitude` (required): User's latitude coordinate
- `longitude` (required): User's longitude coordinate
- `radius` (optional): Search radius in kilometers (default: 5, max: 50)

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "CN Tower",
    "description": "Iconic tower with observation decks and restaurant",
    "latitude": 43.6426,
    "longitude": -79.3871,
    "address": "290 Bremner Blvd, Toronto",
    "type": "ENTERTAINMENT",
    "imageUrl": "https://example.com/cntower.jpg",
    "rating": 4.5,
    "priceRange": "$$$",
    "phoneNumber": "416-868-6937",
    "distance": 1.23
  },
  {
    "id": 2,
    "name": "Canoe Restaurant",
    "description": "Contemporary Canadian cuisine with stunning city views",
    "latitude": 43.6474,
    "longitude": -79.3815,
    "address": "66 Wellington St W, Toronto",
    "type": "RESTAURANT",
    "rating": 4.5,
    "priceRange": "$$$",
    "phoneNumber": "416-364-0054",
    "distance": 0.87
  }
]
```

**Notes:**
- Results are sorted by distance (closest first)
- Distance is calculated using Haversine formula
- User's location is automatically saved to their profile

---

### 4. Find Nearby Places by Type
Get places of specific type within radius.

**Endpoint:** `POST /places/nearby/type/{type}`

**Path Parameters:**
- `type`: Place type (RESTAURANT, CAFE, HOTEL, GYM, PARK, SHOPPING, ENTERTAINMENT, HOSPITAL, PHARMACY, BANK, OTHER)

**Request Body:**
```json
{
  "latitude": 43.6532,
  "longitude": -79.3832,
  "radius": 5
}
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "Canoe Restaurant",
    "type": "RESTAURANT",
    "distance": 0.87,
    ...
  },
  {
    "id": 2,
    "name": "Pai Northern Thai Kitchen",
    "type": "RESTAURANT",
    "distance": 1.45,
    ...
  }
]
```

---

### 5. Get All Places
Retrieve all active places (admin/debug use).

**Endpoint:** `GET /places`

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "CN Tower",
    ...
  }
]
```

---

### 6. Create Place
Add a new place to the system.

**Endpoint:** `POST /places`

**Request Body:**
```json
{
  "name": "New Restaurant",
  "description": "Amazing food and atmosphere",
  "latitude": 43.6500,
  "longitude": -79.3800,
  "address": "123 Main St, Toronto",
  "type": "RESTAURANT",
  "imageUrl": "https://example.com/restaurant.jpg",
  "rating": 4.5,
  "priceRange": "$$",
  "phoneNumber": "416-555-1234"
}
```

**Response (200 OK):**
```json
{
  "id": 22,
  "name": "New Restaurant",
  "active": true,
  ...
}
```

**Notes:**
- Place is automatically added to Redis GEO database
- Geohash is calculated automatically

---

### 7. Update Place
Update an existing place.

**Endpoint:** `PUT /places/{id}`

**Path Parameters:**
- `id`: Place ID

**Request Body:**
```json
{
  "name": "Updated Restaurant Name",
  "description": "Updated description",
  ...
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "Updated Restaurant Name",
  ...
}
```

**Notes:**
- Redis GEO entry is automatically updated

---

### 8. Delete Place
Soft delete a place (sets active=false).

**Endpoint:** `DELETE /places/{id}`

**Path Parameters:**
- `id`: Place ID

**Response (200 OK):**
Empty response

**Notes:**
- Place is removed from Redis GEO database
- Database record is kept but marked inactive

---

### 9. Initialize Redis GEO
Populate Redis with all active places from database.

**Endpoint:** `POST /places/init-redis`

**Response (200 OK):**
```json
"Redis GEO initialized successfully"
```

**Use Case:**
- Run after database restore
- Re-sync Redis with database
- Clear and rebuild Redis GEO data

---

## Error Responses

### 400 Bad Request
```json
{
  "timestamp": "2024-01-29T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/auth/signup"
}
```

### 401 Unauthorized
```json
{
  "timestamp": "2024-01-29T10:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid credentials",
  "path": "/api/auth/login"
}
```

### 404 Not Found
```json
{
  "timestamp": "2024-01-29T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Place not found with id: 999",
  "path": "/api/places/999"
}
```

### 500 Internal Server Error
```json
{
  "timestamp": "2024-01-29T10:30:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred",
  "path": "/api/places/nearby"
}
```

---

## Rate Limiting
Currently no rate limiting is implemented. For production, consider:
- Redis-based rate limiting
- API Gateway rate limiting
- Per-user request limits

---

## Testing with cURL

### Complete Flow Example

```bash
# 1. Sign up
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "test@example.com",
    "password": "password123"
  }'

# Response: {"token":"eyJ...","id":1,...}

# 2. Save token
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

# 3. Find nearby places
curl -X POST http://localhost:8080/api/places/nearby \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "latitude": 43.6532,
    "longitude": -79.3832,
    "radius": 5
  }'

# 4. Filter by type
curl -X POST http://localhost:8080/api/places/nearby/type/RESTAURANT \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "latitude": 43.6532,
    "longitude": -79.3832,
    "radius": 10
  }'
```

---

## Place Types

Valid values for `type` field:
- `RESTAURANT` - Restaurants and dining
- `CAFE` - Coffee shops and cafés
- `HOTEL` - Hotels and accommodations
- `GYM` - Fitness centers and gyms
- `PARK` - Parks and outdoor spaces
- `SHOPPING` - Shopping centers and stores
- `ENTERTAINMENT` - Entertainment venues
- `HOSPITAL` - Hospitals and medical centers
- `PHARMACY` - Pharmacies and drugstores
- `GAS_STATION` - Gas stations
- `BANK` - Banks and ATMs
- `OTHER` - Other types

---

## Best Practices

1. **Authentication:**
   - Store JWT token securely (HttpOnly cookies recommended)
   - Refresh token before expiration
   - Logout clears token

2. **Location Requests:**
   - Cache user location to reduce API calls
   - Use appropriate radius for performance
   - Larger radius = more results but slower

3. **Error Handling:**
   - Always handle 401 (redirect to login)
   - Retry on 500 errors
   - Show user-friendly messages

4. **Performance:**
   - Use type filtering when possible
   - Avoid very large radius values
   - Cache frequent queries on client

---

## WebSocket Support (Future Enhancement)

For real-time location updates, consider adding:
- WebSocket endpoint for live tracking
- Server-sent events for place updates
- Real-time distance recalculation

---

## Pagination (Future Enhancement)

For large result sets, add pagination:
```json
{
  "content": [...],
  "page": 0,
  "size": 20,
  "totalElements": 100,
  "totalPages": 5
}
```
