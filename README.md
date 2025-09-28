# Weather API

This is a Spring Boot-based Weather API that provides current weather and forecast data for locations. It uses external weather data providers and supports location search functionality.

## Features

- Get current weather for a location
- Get weather forecast
- Search for locations
- RESTful endpoints
- Global exception handling
- Redis caching
- Swagger API documentation

## Technologies Used

- Java 17+
- Spring Boot
- Maven
- Redis
- Swagger (OpenAPI)

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven
- Redis (for caching)

### Setup

1. Clone the repository:
	```sh
	git clone https://github.com/ganeshbabugb/weather-api.git
	```
2. Navigate to the project directory:
	```sh
	cd weather-api
	```
3. Start Redis server (if not already running).
4. Build the project:
	```sh
	./mvnw clean install
	```
5. Run the application:
	```sh
	./mvnw spring-boot:run
	```

### Configuration

Edit `src/main/resources/application.properties` to configure API keys, Redis, and other settings.

## API Endpoints

### Location
- `GET /api/location/search?query={city}`: Search for locations by name.

### Weather
- `GET /api/weather/current?location={locationId}`: Get current weather for a location.
- `GET /api/weather/forecast?location={locationId}`: Get weather forecast for a location.

## Swagger Documentation

Swagger UI is available at:
```
http://localhost:8080/swagger-ui/index.html
```

## Testing

Run tests with:
```sh
./mvnw test
```

## Docker Compose

To run with Docker Compose (Redis + API):
```sh
docker-compose -f compose.yaml up
```

## Contributing

Contributions are welcome! Please open issues or submit pull requests.

## License

This project is licensed under the MIT License.
