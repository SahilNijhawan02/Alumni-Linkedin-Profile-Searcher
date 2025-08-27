# Alumni LinkedIn Profile Searcher

A Spring Boot web application that allows users to search for LinkedIn profiles of alumni from specified educational institutions using the PhantomBuster API. The application retrieves alumni data and stores it in a PostgreSQL database for future use.

## Features

- **Alumni Profile Search**: Search for alumni profiles by university, current designation, and optional pass-out year
- **PhantomBuster Integration**: Utilizes PhantomBuster API to scrape LinkedIn data
- **Real LinkedIn Data**: Fetches live LinkedIn profiles via PhantomBuster agents
- **Database Storage**: PostgreSQL database to store and retrieve alumni information
- **RESTful API**: Clean, REST-compliant API endpoints
- **Comprehensive Testing**: Unit tests, integration tests, and TestContainers for database testing
- **Error Handling**: Robust error handling with consistent API responses
- **Validation**: Input validation and error messages

## Technology Stack

- **Backend**: Spring Boot 3.2.0, Java 17
- **Database**: PostgreSQL
- **Testing**: JUnit 5, Mockito, TestContainers
- **Build Tool**: Maven
- **HTTP Client**: WebClient (WebFlux)
- **Validation**: Bean Validation (Jakarta)
- **Logging**: SLF4J with Logback
- **External API**: PhantomBuster for LinkedIn data scraping

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- PostgreSQL database
- PhantomBuster account with API key
- PhantomBuster agent configured for LinkedIn search

## Setup Instructions

### 1. Database Setup

1. Install PostgreSQL on your system
2. Create a new database:
   ```sql
   CREATE DATABASE alumni_db;
   CREATE USER postgres WITH PASSWORD 'password';
   GRANT ALL PRIVILEGES ON DATABASE alumni_db TO postgres;
   ```

### 2. PhantomBuster Setup

1. **Create a PhantomBuster Account**:
   - Go to [phantom-buster.com](https://phantom-buster.com)
   - Sign up and verify your account

2. **Create a LinkedIn Search Agent**:
   - Click "New Phantom"
   - Choose "LinkedIn Search Export" or similar LinkedIn scraping agent
   - Configure the agent to accept search queries
   - Note down the Agent ID from the agent settings

3. **Get Your API Key**:
   - Go to Settings → API Key
   - Copy your API key

### 3. Configuration

1. Set your PhantomBuster credentials as environment variables:
   ```bash
   # Windows (PowerShell)
   $env:PHANTOM_BUSTER_API_KEY="your_actual_api_key_here"
   $env:PHANTOM_BUSTER_AGENT_ID="your_actual_agent_id_here"
   
   # Windows (Command Prompt)
   set PHANTOM_BUSTER_API_KEY=your_actual_api_key_here
   set PHANTOM_BUSTER_AGENT_ID=your_actual_agent_id_here
   
   # Unix/Linux/Mac
   export PHANTOM_BUSTER_API_KEY=your_actual_api_key_here
   export PHANTOM_BUSTER_AGENT_ID=your_actual_agent_id_here
   ```

2. Update `src/main/resources/application.yml` with your database credentials if different from defaults.

### 4. Build and Run

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd alumni-linkedin-searcher
   ```

2. Build the project:
   ```bash
   mvn clean install
   ```

3. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The application will start on `http://localhost:8080`

## API Documentation

### Base URL
```
http://localhost:8080/api/alumni
```

### 1. Search Alumni Profiles

**Endpoint**: `POST /api/alumni/search`

**Request Body**:
```json
{
  "university": "University of XYZ",
  "designation": "Software Engineer",
  "passoutYear": "2020"
}
```

**Response**:
```json
{
  "status": "success",
  "data": [
    {
      "id": 1,
      "name": "John Doe",
      "currentRole": "Software Engineer",
      "university": "University of XYZ",
      "location": "New York, NY",
      "linkedinHeadline": "Passionate Software Engineer at XYZ Corp",
      "passoutYear": 2020,
      "linkedinProfileUrl": "https://linkedin.com/in/johndoe",
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    }
  ],
  "timestamp": 1704110400000
}
```

### 2. Get All Alumni Profiles

**Endpoint**: `GET /api/alumni/all`

**Response**: Same structure as above, but returns all stored profiles.

### 3. Get Alumni Profiles by University

**Endpoint**: `GET /api/alumni/university/{university}`

**Response**: Same structure as above, but filtered by university.

### 4. Health Check

**Endpoint**: `GET /api/alumni/health`

**Response**:
```json
{
  "status": "success",
  "data": "Alumni LinkedIn Profile Searcher is running",
  "timestamp": 1704110400000
}
```

## How It Works

1. **Search Request**: User sends search criteria (university, designation, year)
2. **PhantomBuster Integration**: 
   - Launches configured LinkedIn search agent
   - Builds search query: `site:linkedin.com/in "University" "Designation" Year`
   - Polls for results until data is available
3. **Data Processing**: Maps LinkedIn profile data to `AlumniProfile` entities
4. **Storage**: Saves profiles to PostgreSQL database
5. **Response**: Returns found profiles via REST API

## Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify
```

### Run All Tests
```bash
mvn clean test verify
```

### Test with Postman
1. Import the provided Postman collection
2. Set your environment variables
3. Test all endpoints with real data

## Project Structure

```
src/
├── main/
│   ├── java/com/alumni/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── exception/      # Exception handlers
│   │   ├── model/          # Entity classes
│   │   ├── repository/     # Data access layer
│   │   ├── service/        # Business logic
│   │   └── AlumniLinkedinSearcherApplication.java
│   └── resources/
│       ├── application.yml # Configuration
│       └── schema.sql     # Database schema
└── test/
    └── java/com/alumni/
        ├── controller/      # Controller tests
        ├── integration/     # Integration tests
        └── service/         # Service tests
```

## Design Patterns Used

- **Repository Pattern**: For data access abstraction
- **Service Layer Pattern**: For business logic separation
- **DTO Pattern**: For data transfer between layers
- **Builder Pattern**: For object construction
- **Strategy Pattern**: For different search strategies
- **Factory Pattern**: For object creation

## Error Handling

The application includes comprehensive error handling:

- **Validation Errors**: Returns 400 Bad Request with field-specific error messages
- **Runtime Errors**: Returns 500 Internal Server Error with descriptive messages
- **Global Exception Handler**: Consistent error response format across all endpoints
- **PhantomBuster Failures**: Graceful fallback and detailed logging

## Database Schema

The `alumni_profiles` table includes:

- `id`: Primary key
- `name`: Alumni name
- `current_role`: Current job designation
- `university`: Educational institution
- `location`: Current location
- `linkedin_headline`: LinkedIn profile headline
- `passout_year`: Year of graduation
- `linkedin_profile_url`: LinkedIn profile URL
- `created_at`: Record creation timestamp
- `updated_at`: Record update timestamp

## Testing with Postman

1. **Search Alumni Profiles**:
   - Method: POST
   - URL: `http://localhost:8080/api/alumni/search`
   - Headers: `Content-Type: application/json`
   - Body: Use the JSON request format shown above

2. **Get All Profiles**:
   - Method: GET
   - URL: `http://localhost:8080/api/alumni/all`

3. **Health Check**:
   - Method: GET
   - URL: `http://localhost:8080/api/alumni/health`

## Troubleshooting

### Common Issues

1. **"PhantomBuster API errors"**:
   - Verify your API key and agent ID are set correctly
   - Check if your PhantomBuster account has sufficient credits
   - Ensure your agent is properly configured

2. **"No data returned"**:
   - Check PhantomBuster agent logs for errors
   - Verify search query format
   - Ensure LinkedIn session cookies are valid (if required)

3. **"Database connection failed"**:
   - Ensure PostgreSQL is running
   - Check database credentials in `application.yml`
   - Verify database exists and is accessible

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## License

This project is licensed under the MIT License.

## Support

For questions or issues, please create an issue in the repository or contact the development team. 