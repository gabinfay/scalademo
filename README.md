# Restaurant API - Scala

A REST API built with Scala and Akka HTTP for retrieving restaurants around a specific location.

## Features

- Search restaurants by location (latitude/longitude)
- Filter by radius, cuisine type, and minimum rating
- Calculate distances using Haversine formula
- RESTful endpoints with JSON responses
- CORS support for cross-origin requests
- Integration ready for Google Places API

## Technology Stack

- **Scala 2.13.12**
- **Akka HTTP** - High-performance HTTP server
- **Circe** - JSON serialization
- **STTP Client** - HTTP client for external API calls
- **Logback** - Logging

## API Endpoints

### 1. Search Restaurants (POST)
```
POST /api/v1/restaurants/search
Content-Type: application/json

{
  "location": {
    "latitude": 37.7749,
    "longitude": -122.4194
  },
  "radiusKm": 5.0,
  "cuisine": "Italian",
  "minRating": 4.0,
  "maxResults": 20
}
```

### 2. Get Nearby Restaurants (GET)
```
GET /api/v1/restaurants/nearby?lat=37.7749&lon=-122.4194&radius=5&cuisine=Italian&minRating=4.0
```

### 3. Get Restaurant by ID
```
GET /api/v1/restaurants/{id}
```

### 4. Health Check
```
GET /api/v1/health
```

## Running the Application

1. **Prerequisites**
   - Java 11 or higher
   - SBT (Scala Build Tool)

2. **Clone and Build**
   ```bash
   cd restaurant-api
   sbt compile
   ```

3. **Run the Server**
   ```bash
   sbt run
   ```
   The server will start on `http://localhost:8080`

4. **Optional: Google Places API Integration**
   To enable real Google Places API integration, set the environment variable:
   ```bash
   export GOOGLE_PLACES_API_KEY="your-api-key-here"
   sbt run
   ```

## Example Usage

### Search for Italian restaurants within 3km
```bash
curl -X POST http://localhost:8080/api/v1/restaurants/search \
  -H "Content-Type: application/json" \
  -d '{
    "location": {"latitude": 37.7749, "longitude": -122.4194},
    "radiusKm": 3,
    "cuisine": "Italian"
  }'
```

### Get restaurants near a location
```bash
curl "http://localhost:8080/api/v1/restaurants/nearby?lat=37.7749&lon=-122.4194&radius=2"
```

## Response Format

```json
{
  "restaurants": [
    {
      "id": "1",
      "name": "The Italian Corner",
      "cuisine": "Italian",
      "address": {
        "street": "123 Main St",
        "city": "San Francisco",
        "state": "CA",
        "postalCode": "94102",
        "country": "USA"
      },
      "location": {
        "latitude": 37.7749,
        "longitude": -122.4194
      },
      "rating": 4.5,
      "priceRange": "$$",
      "phoneNumber": "415-555-0001",
      "website": "http://italiancorner.com",
      "hours": {
        "Monday": "11:00-22:00",
        "Tuesday": "11:00-22:00"
      },
      "distance": 0.5
    }
  ],
  "totalResults": 5,
  "searchRadius": 3.0
}
```

## Project Structure

```
src/main/scala/com/restaurant/api/
├── Main.scala                 # Application entry point
├── models/
│   └── Restaurant.scala       # Data models
├── routes/
│   └── RestaurantRoutes.scala # HTTP routes
├── services/
│   └── RestaurantService.scala # Business logic
└── utils/
    └── DistanceCalculator.scala # Utility functions
```

## Configuration

Configuration is managed through `src/main/resources/application.conf`:
- Server host and port
- API keys for external services
- Akka HTTP settings

## Development

The service includes mock data for development. In production, you can integrate with:
- Google Places API
- Yelp API
- OpenStreetMap/Overpass API
- Custom restaurant database