# Quick Start Guide

Get the API Documentation Generator up and running in 5 minutes!

## Prerequisites Check

- [ ] Java 17+ installed (`java -version`)
- [ ] Maven installed (`mvn -version`)
- [ ] PostgreSQL running on port 5433
- [ ] Database `api_documentation` created

## Step-by-Step Setup

### 1. Database Setup (2 minutes)

```sql
-- Connect to PostgreSQL
psql -U postgres

-- Create database
CREATE DATABASE api_documentation;

-- Verify
\l
```

### 2. Configure Database (if needed)

Edit `src/main/resources/application.properties` if your PostgreSQL settings differ:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/api_documentation
spring.datasource.username=postgres
spring.datasource.password=Admin09
```

### 3. Build and Run (2 minutes)

```bash
# Navigate to project directory
cd generate

# Build (first time only, or after changes)
mvn clean install

# Run the application
mvn spring-boot:run
```

Wait for: `Started GenerateApplication in X.XXX seconds`

### 4. Access the Application (1 minute)

Open your browser:
- **Home**: http://localhost:8080
- **Register**: http://localhost:8080/register.html
- **Login**: http://localhost:8080/login.html

## First Use

1. **Register** a new account
2. **Login** with your credentials
3. **Paste** a curl command (see EXAMPLES.md)
4. **Click** "Generate Documentation"
5. **View** results in Documentation and Presentation tabs

## Test with Example

Try this curl command:

```bash
curl -X POST https://api.example.com/users \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer token123" \
  -d '{"name": "John", "email": "john@example.com"}'
```

## Troubleshooting

### Port 8080 already in use?
```properties
# Change in application.properties
server.port=8081
```

### Database connection error?
- Check PostgreSQL is running: `pg_isready -p 5433`
- Verify database exists: `psql -U postgres -l`
- Check credentials in `application.properties`

### Frontend not loading?
- Clear browser cache
- Check browser console (F12) for errors
- Verify Spring Boot is running on correct port

## Next Steps

- Read the full [README.md](README.md) for detailed documentation
- Check [EXAMPLES.md](EXAMPLES.md) for more curl examples
- Customize JWT secret in `application.properties` for production

## Common Commands

```bash
# Run application
mvn spring-boot:run

# Build JAR
mvn clean package

# Run tests
mvn test

# Clean build
mvn clean install
```

---

**That's it! You're ready to generate API documentation! 🚀**

