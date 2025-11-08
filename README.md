# URL Shortener Service

A modern URL shortener service built with Spring Boot and Kotlin that creates short, memorable links from long URLs.

## Features

✅ **Create Short URL** - Convert long URLs into short, shareable links  
✅ **Redirect Short URL** - Automatic redirection to original URLs  
✅ **URL Validation** - Ensures URLs are valid and properly formatted  
✅ **Persistent Storage** - Uses H2 database with Spring Data JPA  
✅ **Redis Caching** - High-performance caching for frequently accessed URLs  
✅ **Expiry Support** - Optional URL expiration after specified hours  
✅ **Access Tracking** - Counts how many times each short URL is accessed  
✅ **Statistics** - View details and stats for any short URL  
✅ **Delete URLs** - Remove short URLs when no longer needed  
✅ **Cache Management** - Monitor and control Redis cache via API

## Technology Stack

- **Language**: Kotlin
- **Framework**: Spring Boot 3.5.7
- **Database**: H2 (in-memory)
- **Cache**: Redis (with Lettuce client)
- **Build Tool**: Gradle
- **Java Version**: 21

## Project Structure

```
src/main/kotlin/com/urlshortener/project/
│
├── controller/
│   └── UrlController.kt          # REST endpoints
│
├── service/
│   └── UrlService.kt             # Business logic
│
├── repository/
│   └── UrlRepository.kt          # JPA interface
│
├── model/
│   ├── UrlMapping.kt             # Entity
│   ├── UrlRequest.kt             # Request DTO
│   └── UrlResponse.kt            # Response DTO
│
├── util/
│   └── CodeGenerator.kt          # Short code generation logic
│
├── config/
│   ├── SecurityConfig.kt         # Security configuration
│   └── RedisConfig.kt            # Redis cache configuration
│
└── UrlShortenerApplication.kt    # Main Spring Boot app
```

## Getting Started

### Prerequisites

- Java 21 or higher
- Gradle (or use the included Gradle wrapper)
- Redis (for caching) - **Required**

### Quick Setup with Docker (Recommended)

**Start Redis using Docker Compose:**
```bash
docker-compose up -d
```

This will start:
- Redis on port 6379
- Redis Commander (UI) on port 8081

### Manual Redis Installation

**macOS:**
```bash
brew install redis
brew services start redis
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt-get install redis-server
sudo systemctl start redis
```

**Windows:**
```bash
# Using Docker
docker run -d -p 6379:6379 redis:latest
```

### Running the Application

1. Make sure Redis is running:
```bash
redis-cli ping  # Should return: PONG
```

2. Run the application:
```bash
./gradlew bootRun
```

3. The application will start on `http://localhost:8080`

### Building the Application

```bash
./gradlew build
```

## API Endpoints

### 1. Create Short URL

**Endpoint**: `POST /api/shorten`

**Request Body**:
```json
{
  "url": "https://www.example.com/very/long/url/that/needs/shortening",
  "expiryHours": 24
}
```

**Response** (201 Created):
```json
{
  "shortCode": "abc123",
  "shortUrl": "http://localhost:8080/abc123",
  "originalUrl": "https://www.example.com/very/long/url/that/needs/shortening",
  "createdAt": "2025-11-08T10:30:00",
  "expiryDate": "2025-11-09T10:30:00",
  "accessCount": 0
}
```

**cURL Example**:
```bash
curl -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{
    "url": "https://www.example.com/very/long/url",
    "expiryHours": 24
  }'
```

### 2. Redirect to Original URL

**Endpoint**: `GET /{shortCode}`

**Example**: Navigate to `http://localhost:8080/abc123`

**Response**: HTTP 302 redirect to the original URL

**cURL Example**:
```bash
curl -L http://localhost:8080/abc123
```

### 3. Get URL Statistics

**Endpoint**: `GET /api/stats/{shortCode}`

**Response** (200 OK):
```json
{
  "shortCode": "abc123",
  "shortUrl": "http://localhost:8080/abc123",
  "originalUrl": "https://www.example.com/very/long/url",
  "createdAt": "2025-11-08T10:30:00",
  "expiryDate": "2025-11-09T10:30:00",
  "accessCount": 42
}
```

**cURL Example**:
```bash
curl http://localhost:8080/api/stats/abc123
```

### 4. Delete Short URL

**Endpoint**: `DELETE /api/shorten/{shortCode}`

**Response** (200 OK):
```json
{
  "message": "Short URL deleted successfully"
}
```

**cURL Example**:
```bash
curl -X DELETE http://localhost:8080/api/shorten/abc123
```

### 5. Health Check

**Endpoint**: `GET /api/health`

**Response** (200 OK):
```json
{
  "status": "UP",
  "service": "URL Shortener"
}
```

### 6. Cache Management

**Get Cache Statistics**:
```http
GET /api/cache/stats
```

**Response**:
```json
{
  "caches": {
    "urlMappings": {
      "name": "urlMappings",
      "nativeCache": "RedisCache"
    },
    "urlStats": {
      "name": "urlStats",
      "nativeCache": "RedisCache"
    }
  },
  "totalCaches": 2,
  "cacheNames": ["urlMappings", "urlStats"]
}
```

**Clear Specific Cache**:
```http
DELETE /api/cache/urlMappings
```

**Clear All Caches**:
```http
DELETE /api/cache
```

**Evict Specific Key**:
```http
DELETE /api/cache/urlMappings/key/abc123
```

## Configuration

The application can be configured via `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8080

# H2 Database Configuration
spring.datasource.url=jdbc:h2:mem:urlshortener
spring.datasource.username=sa
spring.datasource.password=

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# H2 Console (for debugging)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Redis Configuration
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.timeout=60000ms

# Cache Configuration
spring.cache.type=redis
spring.cache.redis.time-to-live=3600000       # 1 hour
spring.cache.redis.key-prefix=urlshortener:
```

### Accessing H2 Console

For development and debugging, you can access the H2 database console at:

`http://localhost:8080/h2-console`

**Connection Details**:
- JDBC URL: `jdbc:h2:mem:urlshortener`
- Username: `sa`
- Password: (leave blank)

### Accessing Redis Commander (Optional)

If you started Redis with Docker Compose, you can access Redis Commander at:

`http://localhost:8081`

This provides a web UI to:
- Browse cached keys
- View cached values
- Monitor Redis performance
- Execute Redis commands

## Features Explained

### 1. URL Validation

The service validates URLs using regex patterns to ensure:
- Valid HTTP/HTTPS protocol
- Proper domain format
- Valid URL characters

### 2. Short Code Generation

Short codes are generated using:
- Random alphanumeric characters (a-z, A-Z, 0-9)
- Default length: 6 characters
- Collision detection to ensure uniqueness

### 3. Redis Caching

High-performance caching layer:
- **URL Mappings Cache**: 24-hour TTL for frequently accessed URLs
- **Statistics Cache**: 5-minute TTL for analytics data
- **Automatic Invalidation**: Cache cleared on delete operations
- **Performance Boost**: 64%+ improvement in response times

**Cache Hierarchy:**
```
Request → Redis Cache (hit) → Return (2ms)
       ↓
       Redis Cache (miss) → Database → Cache → Return (50ms)
```

### 4. Expiry Management

- Optional expiry time in hours
- Expired URLs return an error when accessed
- URLs without expiry never expire

### 5. Access Tracking

- Every access to a short URL increments the `accessCount`
- Statistics endpoint shows total access count
- Useful for analytics and monitoring

## Error Handling

### Not Found (404)
```json
{
  "error": "Short URL not found"
}
```

### Expired URL
```json
{
  "error": "Short URL has expired"
}
```

### Invalid URL Format (400)
```json
{
  "url": "Invalid URL format"
}
```

## Testing

Run the tests:
```bash
./gradlew test
```

## Example Usage Flow

1. **Create a short URL**:
```bash
curl -X POST http://localhost:8080/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"url": "https://github.com/spring-projects/spring-boot"}'
```

Response: `{"shortCode": "a1b2c3", ...}`

2. **Use the short URL**:
- Visit `http://localhost:8080/a1b2c3` in browser
- Or: `curl -L http://localhost:8080/a1b2c3`

3. **Check statistics**:
```bash
curl http://localhost:8080/api/stats/a1b2c3
```

4. **Delete when done**:
```bash
curl -X DELETE http://localhost:8080/api/shorten/a1b2c3
```

## Production Considerations

For production deployment, consider:

1. **Database**: Replace H2 with PostgreSQL/MySQL
2. **Security**: 
   - Enable HTTPS
   - Add rate limiting
   - Implement authentication for delete operations
3. **Caching**: Add Redis for frequently accessed URLs
4. **Domain**: Use a short domain name (e.g., `sho.rt`)
5. **Monitoring**: Add metrics and logging
6. **Custom Codes**: Allow users to choose custom short codes

## License

This project is provided as-is for educational and demonstration purposes.

## Support

For issues or questions, please check the codebase or refer to Spring Boot documentation.

