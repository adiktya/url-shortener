# Quick Start Guide - URL Shortener

Get your URL Shortener up and running in just a few minutes!

## 🚀 Quick Start

### 1. Start Redis

**Option A: Using Docker Compose (Easiest)**
```bash
docker-compose up -d
```

This starts:
- Redis on port 6379
- Redis Commander (UI) on port 8081

**Option B: Local Redis**
```bash
# macOS
brew install redis && brew services start redis

# Linux
sudo apt-get install redis-server && sudo systemctl start redis

# Verify Redis is running
redis-cli ping  # Should return: PONG
```

### 2. Start the Application

```bash
./gradlew bootRun
```

Wait for the application to start. You should see:
```
Started UrlShortenerApplication in X.XXX seconds
```

The application will be available at: **http://localhost:8080**

### 3. Open the Web Interface

Open your browser and navigate to:
```
http://localhost:8080
```

You'll see a beautiful web interface where you can:
- Enter a long URL
- Set an optional expiry time
- Get a shortened URL instantly
- Copy the short URL with one click

**Optional: Redis Commander UI**
```
http://localhost:8081
```
Browse and monitor cached URLs in real-time

### 4. Test with API (Alternative)

**Create a short URL:**
```bash
curl -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"url": "https://github.com/spring-projects/spring-boot"}'
```

**Response:**
```json
{
  "shortCode": "a1b2c3",
  "shortUrl": "http://localhost:8080/a1b2c3",
  "originalUrl": "https://github.com/spring-projects/spring-boot",
  "createdAt": "2025-11-08T10:30:00",
  "expiryDate": null,
  "accessCount": 0
}
```

**Use the short URL:**
```bash
# In browser:
http://localhost:8080/a1b2c3

# Or with curl:
curl -L http://localhost:8080/a1b2c3
```

## 📋 Common Tasks

### Check Redis is Running
```bash
redis-cli ping
# Should return: PONG

# Check cached keys
redis-cli KEYS "urlshortener:*"
```

### Check Service Health
```bash
curl http://localhost:8080/api/health
```

### Get Statistics
```bash
curl http://localhost:8080/api/stats/a1b2c3
```

### Create URL with Expiry (24 hours)
```bash
curl -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"url": "https://example.com", "expiryHours": 24}'
```

### Delete a Short URL
```bash
curl -X DELETE http://localhost:8080/api/shorten/a1b2c3
```

### Cache Management
```bash
# Get cache statistics
curl http://localhost:8080/api/cache/stats

# Clear all caches
curl -X DELETE http://localhost:8080/api/cache

# Clear specific cache
curl -X DELETE http://localhost:8080/api/cache/urlMappings
```

## 🗄️ Access H2 Database Console

For development and debugging:

1. Navigate to: http://localhost:8080/h2-console
2. Use these connection details:
   - **JDBC URL:** `jdbc:h2:mem:urlshortener`
   - **Username:** `sa`
   - **Password:** (leave blank)
3. Click "Connect"

You can now browse the `URL_MAPPINGS` table and see all stored URLs.

## 🧪 Run Tests

```bash
./gradlew test
```

View test report:
```bash
open build/reports/tests/test/index.html
```

## 📦 Build JAR

```bash
./gradlew build
```

Run the JAR:
```bash
java -jar build/libs/Url_Shortener-0.0.1-SNAPSHOT.jar
```

## 🎯 Usage Examples

### Example 1: Basic Usage
```bash
# Create short URL
curl -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"url": "https://www.wikipedia.org"}' | jq

# Save the shortCode from response
SHORT_CODE="abc123"

# Access it
curl -L http://localhost:8080/$SHORT_CODE

# Check stats
curl http://localhost:8080/api/stats/$SHORT_CODE | jq
```

### Example 2: With Expiry
```bash
# Create URL that expires in 1 hour
curl -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{
    "url": "https://temporary-link.example.com",
    "expiryHours": 1
  }' | jq
```

### Example 3: Multiple URLs
```bash
# Create multiple short URLs
for url in "https://github.com" "https://stackoverflow.com" "https://reddit.com"; do
  curl -X POST http://localhost:8080/api/shorten \
    -H "Content-Type: application/json" \
    -d "{\"url\": \"$url\"}" | jq -r '.shortUrl'
done
```

## 🔧 Configuration

Edit `src/main/resources/application.properties` to customize:

```properties
# Change port
server.port=8080

# Database settings
spring.datasource.url=jdbc:h2:mem:urlshortener

# Enable/disable H2 console
spring.h2.console.enabled=true
```

## 🐛 Troubleshooting

### Redis Connection Error
```
Error: Could not connect to Redis
```

**Solution:**
```bash
# Check if Redis is running
redis-cli ping

# If not, start Redis
docker-compose up -d
# OR
brew services start redis  # macOS
sudo systemctl start redis # Linux
```

### Port Already in Use
If port 8080 is already in use:
```bash
./gradlew bootRun --args='--server.port=8081'
```

### Redis Port Already in Use
If port 6379 is in use:
```properties
# In application.properties
spring.data.redis.port=6380
```

Then start Redis on that port:
```bash
redis-server --port 6380
```

### Database Not Persisting
The H2 database is in-memory by default (data resets on restart). To persist data:
```properties
# In application.properties
spring.datasource.url=jdbc:h2:file:./data/urlshortener
```

### Build Errors
Clean and rebuild:
```bash
./gradlew clean build
```

## 📚 Next Steps

- Read the full [README.md](README.md) for detailed documentation
- Check [API_EXAMPLES.md](API_EXAMPLES.md) for more API examples
- Explore the code structure in `src/main/kotlin/`
- Customize the HTML interface in `src/main/resources/static/index.html`

## ⭐ Features Included

✅ Create short URLs  
✅ Automatic redirection  
✅ URL validation  
✅ Persistent storage (H2)  
✅ **Redis caching (NEW!)**  
✅ Optional expiry  
✅ Access tracking  
✅ Statistics endpoint  
✅ Delete functionality  
✅ **Cache management API (NEW!)**  
✅ Beautiful web UI  
✅ REST API  
✅ Health check endpoint  
✅ Comprehensive tests  

## 🎨 Web Interface

The built-in web interface (`http://localhost:8080`) provides:
- Modern, responsive design
- Real-time URL shortening
- One-click copy functionality
- Optional expiry settings
- Instant feedback
- Mobile-friendly

Just open your browser and start shortening URLs!

---

**Happy URL Shortening! 🎉**

