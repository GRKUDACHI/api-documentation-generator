# API Documentation Generator

A full-stack web application that transforms curl commands and HTTP requests into beautiful markdown documentation and interactive HTML presentations.

## 🚀 Features

- **Curl Parser**: Intelligently parses curl commands and HTTP requests
- **Markdown Generation**: Creates clean, professional markdown documentation
- **Interactive Presentations**: Generates beautiful HTML slide presentations
- **JWT Authentication**: Secure user authentication and protected routes
- **Modern UI**: Beautiful gradient design with no frontend frameworks
- **Download Support**: Download generated documentation as MD or HTML files
- **History**: Saves all generated documentation for future reference

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        Frontend                             │
│  (HTML/CSS/JS - No Frameworks)                              │
│                                                             │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐     │
│  │ index    │  │ login    │  │ register │  │ generator│     │
│  │ .html    │  │ .html    │  │ .html    │  │ .html    │     │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘     │
│                                                             │
│  ┌──────────┐  ┌──────────┐                                 │
│  │ style.css│  │ auth.js  │  generator.js                   │
│  └──────────┘  └──────────┘                                 │
└─────────────────────────────────────────────────────────────┘
                            │
                            │ HTTP/REST API
                            │
┌─────────────────────────────────────────────────────────────┐
│                    Spring Boot Backend                       │
│                                                              │
│  ┌────────────────────────────────────────────────────┐    │
│  │              Controllers                            │    │
│  │  ┌──────────────┐  ┌──────────────┐               │    │
│  │  │ AuthController│  │ DocController│               │    │
│  │  └──────────────┘  └──────────────┘               │    │
│  └────────────────────────────────────────────────────┘    │
│                            │                                │
│  ┌────────────────────────────────────────────────────┐    │
│  │              Services                               │    │
│  │  ┌──────┐ ┌──────┐ ┌──────┐ ┌──────┐ ┌──────┐    │    │
│  │  │ JWT  │ │ Curl │ │ Mark │ │ Pres │ │ Auth│    │    │
│  │  │ Svc  │ │Parser│ │ down │ │ ent  │ │ Svc │    │    │
│  │  └──────┘ └──────┘ └──────┘ └──────┘ └──────┘    │    │
│  └────────────────────────────────────────────────────┘    │
│                            │                                │
│  ┌────────────────────────────────────────────────────┐    │
│  │              Security                                │    │
│  │  ┌──────────────────────────────────────────────┐  │    │
│  │  │ JwtAuthenticationFilter + SecurityConfig      │  │    │
│  │  └──────────────────────────────────────────────┘  │    │
│  └────────────────────────────────────────────────────┘    │
│                            │                                │
│  ┌────────────────────────────────────────────────────┐    │
│  │              Repositories                           │    │
│  │  ┌──────────────┐  ┌──────────────┐               │    │
│  │  │UserRepository│  │ DocRepository│               │    │
│  │  └──────────────┘  └──────────────┘               │    │
│  └────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
                            │
                            │ JPA/Hibernate
                            │
┌─────────────────────────────────────────────────────────────┐
│                    PostgreSQL Database                        │
│                                                              │
│  ┌──────────────┐  ┌──────────────┐                        │
│  │    users     │  │     docs     │                        │
│  │              │  │              │                        │
│  │ - id         │  │ - id         │                        │
│  │ - username   │  │ - user_id    │                        │
│  │ - email      │  │ - raw_text   │                        │
│  │ - password   │  │ - markdown   │                        │
│  │ - created_at │  │ - pres_html  │                        │
│  └──────────────┘  │ - created_at │                        │
│                    └──────────────┘                        │
└─────────────────────────────────────────────────────────────┘
```

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- Modern web browser (Chrome, Firefox, Edge, Safari)

## 🛠️ Setup Instructions

### 1. Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE api_documentation;
```

Update `src/main/resources/application.properties` if needed (already configured):
```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/api_documentation
spring.datasource.username=postgres
spring.datasource.password=Admin09
```

### 2. Build and Run

```bash
# Navigate to project root
cd generate

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 3. Access the Application

Open your browser and navigate to:
- **Landing Page**: http://localhost:8080/
- **Login**: http://localhost:8080/login.html
- **Register**: http://localhost:8080/register.html
- **Generator**: http://localhost:8080/generator.html (requires login)

## 📖 Usage Guide

### 1. Register a New Account

1. Navigate to the registration page
2. Enter your username, email, and password
3. Click "Sign Up"
4. You'll be automatically logged in and redirected to the generator

### 2. Generate Documentation

1. Login to your account
2. Paste a curl command or HTTP request in the textarea
3. Click "Generate Documentation"
4. View the results in two tabs:
   - **Documentation**: Rendered markdown with syntax highlighting
   - **Presentation**: Interactive HTML slides

### 3. Download Documentation

- Click "Download Markdown" to save the markdown file
- Click "Download HTML" to save the presentation file

## 📝 Example Input

### Curl Command Example

```bash
curl -X POST https://api.example.com/users \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "age": 30
  }'
```

### Generated Markdown Output

```markdown
# API Documentation

## Endpoint

**POST** `https://api.example.com/users`

## Headers

| Header | Value |
|--------|-------|
| Content-Type | application/json |
| Authorization | Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9 |

## Request Body

```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "age": 30
}
```

## cURL Example

```bash
curl -X POST \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9" \
  -d '{"name":"John Doe","email":"john@example.com","age":30}' \
  "https://api.example.com/users"
```

## Notes

- This endpoint uses the **POST** HTTP method.
- Make sure to include all required headers in your request.
- The request body should be sent as JSON.
```

## 🔐 API Endpoints

### Authentication Endpoints

#### Register
```
POST /api/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "securepassword"
}
```

#### Login
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "johndoe",
  "password": "securepassword"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "johndoe",
  "message": "Login successful"
}
```

### Documentation Endpoints

#### Generate Documentation
```
POST /api/docs/generate
Authorization: Bearer <token>
Content-Type: application/json

{
  "rawText": "curl -X POST https://api.example.com/users ..."
}

Response:
{
  "markdown": "# API Documentation\n\n...",
  "presentationHtml": "<!DOCTYPE html>...",
  "meta": {
    "method": "POST",
    "endpoint": "https://api.example.com/users",
    "url": "https://api.example.com/users",
    "hasHeaders": true,
    "hasBody": true,
    "hasQueryParams": false
  }
}
```

## 🗂️ Project Structure

```
generate/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── ApiDocumention/
│   │   │       └── com/
│   │   │           └── generate/
│   │   │               ├── GenerateApplication.java
│   │   │               ├── config/
│   │   │               │   ├── SecurityConfig.java
│   │   │               │   └── WebConfig.java
│   │   │               ├── controller/
│   │   │               │   ├── AuthController.java
│   │   │               │   └── DocController.java
│   │   │               ├── dto/
│   │   │               │   ├── AuthResponse.java
│   │   │               │   ├── GenerateDocRequest.java
│   │   │               │   ├── GenerateDocResponse.java
│   │   │               │   ├── LoginRequest.java
│   │   │               │   └── RegisterRequest.java
│   │   │               ├── entity/
│   │   │               │   ├── Doc.java
│   │   │               │   └── User.java
│   │   │               ├── model/
│   │   │               │   └── ApiSpec.java
│   │   │               ├── repository/
│   │   │               │   ├── DocRepository.java
│   │   │               │   └── UserRepository.java
│   │   │               ├── security/
│   │   │               │   ├── CustomUserDetailsService.java
│   │   │               │   └── JwtAuthenticationFilter.java
│   │   │               └── service/
│   │   │                   ├── AuthService.java
│   │   │                   ├── CurlParserService.java
│   │   │                   ├── JwtService.java
│   │   │                   ├── MarkdownService.java
│   │   │                   └── PresentationService.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── css/
│   │           │   └── style.css
│   │           ├── js/
│   │           │   ├── auth.js
│   │           │   └── generator.js
│   │           ├── index.html
│   │           ├── login.html
│   │           ├── register.html
│   │           └── generator.html
│   └── test/
│       └── java/
│           └── ApiDocumention/
│               └── com/
│                   └── generate/
│                       └── GenerateApplicationTests.java
├── pom.xml
└── README.md
```

## 🔧 Configuration

### JWT Configuration

Edit `src/main/resources/application.properties`:

```properties
jwt.secret=your-secret-key-change-this-in-production-to-a-very-long-random-string
jwt.expiration=86400000  # 24 hours in milliseconds
```

**Important**: Change the JWT secret to a secure random string in production!

### Database Configuration

The database configuration is already set in `application.properties`. Make sure PostgreSQL is running on port 5433.

## 🧪 Testing

Run the test suite:

```bash
mvn test
```

## 🚀 Deployment

### Production Considerations

1. **Change JWT Secret**: Update `jwt.secret` in `application.properties` to a secure random string
2. **Database Security**: Use strong database credentials
3. **HTTPS**: Configure HTTPS for production
4. **CORS**: Update CORS configuration in `SecurityConfig.java` to restrict origins
5. **Environment Variables**: Move sensitive configuration to environment variables

### Build JAR

```bash
mvn clean package
java -jar target/generate-0.0.1-SNAPSHOT.jar
```

## 🐛 Troubleshooting

### Database Connection Issues

- Ensure PostgreSQL is running
- Verify database credentials in `application.properties`
- Check if the database `api_documentation` exists

### JWT Token Issues

- Clear browser localStorage and login again
- Check JWT secret configuration
- Verify token expiration settings

### Frontend Not Loading

- Ensure Spring Boot is running on port 8080
- Check browser console for errors
- Verify static resources are in `src/main/resources/static/`

## 📚 Technologies Used

### Backend
- **Spring Boot 3.2.0**: Application framework
- **Spring Security**: Authentication and authorization
- **Spring Data JPA**: Database access
- **PostgreSQL**: Database
- **JJWT 0.12.3**: JWT token handling
- **BCrypt**: Password hashing

### Frontend
- **HTML5**: Structure
- **CSS3**: Styling with gradients and animations
- **Vanilla JavaScript**: No frameworks
- **Marked.js**: Markdown parsing
- **Highlight.js**: Code syntax highlighting

## 📄 License

This project is open source and available for educational purposes.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📧 Support

For issues and questions, please open an issue on the repository.

---

**Built with ❤️ using Spring Boot and Vanilla JavaScript**

