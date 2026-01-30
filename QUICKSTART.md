# Quick Start Guide

## 🚀 5-Minute Setup

### Prerequisites
- Java 17+
- Node.js 18+
- Docker (optional, for Redis)

### Step 1: Start Redis

**With Docker (Recommended):**
```bash
cd nearby-service
docker-compose up -d redis
```

**Without Docker:**
```bash
# macOS
brew install redis && brew services start redis

# Ubuntu
sudo apt-get install redis-server && sudo systemctl start redis
```

### Step 2: Start Backend
```bash
cd backend
mvn spring-boot:run
```

Wait for: `Started NearbyFinderApplication in X seconds`

### Step 3: Start Frontend
```bash
cd frontend
npm install
npm start
```

Wait for: `Compiled successfully`

### Step 4: Access the App
Open browser: http://localhost:4200

### Step 5: Create Account & Test
1. Click "Sign Up"
2. Enter your details
3. Allow location access when prompted
4. See nearby Toronto places!

## 📍 Test Coordinates

If geolocation doesn't work, the app will use these Toronto coordinates:
- **Latitude**: 43.6532
- **Longitude**: -79.3832

## ✅ Verify Setup

### Check Redis:
```bash
redis-cli ping
# Should return: PONG
```

### Check Backend:
```bash
curl http://localhost:8080/api/auth/login
# Should return: 401 Unauthorized (expected)
```

### Check Frontend:
Visit http://localhost:4200 - you should see the login page

## 🎯 What's Next?

1. **Try Different Search Radii**: 1km, 5km, 10km, 20km
2. **Filter by Type**: Restaurants, Cafes, Hotels, etc.
3. **Add New Places**: Use the API or extend DataInitializer.java

## 🐛 Common Issues

### "Cannot connect to Redis"
- Start Redis: `docker-compose up -d redis`
- Or install locally

### "Port 8080 already in use"
- Stop other apps using port 8080
- Or change port in `application.yml`

### "Port 4200 already in use"
- Stop other Angular apps
- Or change port: `ng serve --port 4201`

### "Geolocation not working"
- Must use HTTPS or localhost
- Check browser permissions
- App falls back to Toronto coordinates

## 📚 More Help

See full README.md for:
- Architecture details
- API documentation
- Production deployment
- Troubleshooting guide
