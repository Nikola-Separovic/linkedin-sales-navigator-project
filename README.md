# LinkedIn Sales Navigator Data Management System

A comprehensive backend and frontend system for managing LinkedIn Sales Navigator data with XML validation, SOAP services, and XML-RPC functionality.

## 🚀 Features

### Backend (Spring Boot)
- **REST API with JWT Authentication**: Full CRUD operations for LinkedIn profiles, jobs, and leads
- **XML Validation**: XSD and RelaxNG schema validation for incoming XML data
- **SOAP Service**: XPath-based filtering of LinkedIn profile data
- **XML-RPC Server**: Temperature data retrieval from DHMZ (Croatian Meteorological Service)
- **JAXB Integration**: XML binding and validation capabilities
- **PostgreSQL Database**: Persistent storage with Liquibase migrations

### Frontend (Angular)
- **Modern UI**: Professional interface for LinkedIn data management
- **XML Upload**: File upload with real-time validation
- **Data Visualization**: Charts and tables for data analysis
- **Responsive Design**: Mobile-friendly interface

## 🏗️ Architecture

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   Angular       │    │   Spring Boot    │    │   PostgreSQL    │
│   Frontend      │◄──►│   Backend        │◄──►│   Database      │
└─────────────────┘    └──────────────────┘    └─────────────────┘
                                │
                                ▼
                       ┌──────────────────┐
                       │   XML-RPC        │
                       │   Temperature    │
                       │   Server         │
                       └──────────────────┘
```

## 🛠️ Technology Stack

### Backend
- **Java 21** with **Spring Boot 3.4.3**
- **Spring Security** with JWT authentication
- **Spring Data JPA** for data persistence
- **Spring Web Services** for SOAP endpoints
- **Apache XML-RPC** for RPC functionality
- **PostgreSQL** database
- **Liquibase** for database migrations
- **JAXB** for XML binding

### Frontend
- **Angular 17** with TypeScript
- **Angular Material** for UI components
- **RxJS** for reactive programming
- **Chart.js** for data visualization

## 📋 Prerequisites

- Java 21 or higher
- Node.js 18 or higher
- PostgreSQL 12 or higher
- Maven 3.6 or higher

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone https://github.com/myproject/linkedin-sales-navigator.git
cd linkedin-sales-navigator
```

### 2. Database Setup
```bash
# Create PostgreSQL database
createdb linkedin_sales_navigator

# Update database credentials in application.yml if needed
```

### 3. Backend Setup
```bash
cd spring-backend
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 4. Frontend Setup
```bash
cd angular-frontend
npm install
ng serve
```

The frontend will start on `http://localhost:4200`

## 📚 API Documentation

### REST Endpoints

#### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh` - Refresh JWT token

#### LinkedIn Profiles
- `GET /api/v1/profiles` - Get all profiles
- `GET /api/v1/profiles/{id}` - Get profile by ID
- `POST /api/v1/profiles/xsd-validation` - Create profile with XSD validation
- `POST /api/v1/profiles/rng-validation` - Create profile with RNG validation
- `PUT /api/v1/profiles/{id}` - Update profile
- `DELETE /api/v1/profiles/{id}` - Delete profile
- `GET /api/v1/profiles/search` - Search profiles by criteria

#### LinkedIn Jobs
- `GET /api/v1/jobs` - Get all jobs
- `GET /api/v1/jobs/{id}` - Get job by ID
- `POST /api/v1/jobs/xsd-validation` - Create job with XSD validation
- `POST /api/v1/jobs/rng-validation` - Create job with RNG validation
- `PUT /api/v1/jobs/{id}` - Update job
- `DELETE /api/v1/jobs/{id}` - Delete job

#### LinkedIn Leads
- `GET /api/v1/leads` - Get all leads
- `GET /api/v1/leads/{id}` - Get lead by ID
- `POST /api/v1/leads/xsd-validation` - Create lead with XSD validation
- `POST /api/v1/leads/rng-validation` - Create lead with RNG validation
- `PUT /api/v1/leads/{id}` - Update lead
- `DELETE /api/v1/leads/{id}` - Delete lead

### SOAP Endpoints

#### Profile Search
- **Endpoint**: `/ws`
- **Namespace**: `http://myproject.com/linkedin/soap`
- **Method**: `searchProfiles`
- **Input**: Search term for filtering profiles
- **Output**: Filtered profile list using XPath

### XML-RPC Endpoints

#### Temperature Service
- **Port**: 8081
- **Methods**:
  - `getTemperatureByCity(cityName)` - Get temperature by city name
  - `getAllTemperatures()` - Get all available temperatures

## 🔐 Authentication

The system uses JWT (JSON Web Tokens) for authentication:

1. **Login** to get access and refresh tokens
2. **Include** `Authorization: Bearer <token>` header in requests
3. **Refresh** tokens when they expire

## 📊 XML Validation

### XSD Schema
Located at `src/main/resources/schemas/linkedin-profile.xsd`

### RelaxNG Schema
Located at `src/main/resources/schemas/linkedin-profile.rng`

### Sample XML
```xml
<?xml version="1.0" encoding="UTF-8"?>
<linkedinProfile xmlns="http://myproject.com/linkedin/schema">
    <fullName>John Doe</fullName>
    <headline>Senior Software Engineer</headline>
    <company>Tech Corp</company>
    <location>San Francisco, CA</location>
    <industry>Technology</industry>
    <profileUrl>https://linkedin.com/in/johndoe</profileUrl>
</linkedinProfile>
```

## 🌡️ Temperature Service

The XML-RPC server fetches real-time temperature data from DHMZ (Croatian Meteorological Service):
- **URL**: https://vrijeme.hr/hrvatska_n.xml
- **Port**: 8081
- **Protocol**: XML-RPC

## 🧪 Testing

### Backend Tests
```bash
cd spring-backend
mvn test
```

### Frontend Tests
```bash
cd angular-frontend
ng test
```

## 📁 Project Structure

```
linkedin-sales-navigator-project/
├── spring-backend/                 # Spring Boot backend
│   ├── src/main/java/
│   │   └── com/myproject/linkedin/
│   │       ├── config/             # Configuration classes
│   │       ├── controller/         # REST controllers
│   │       ├── model/              # Entity models
│   │       ├── repository/         # Data access layer
│   │       ├── service/            # Business logic
│   │       ├── soap/               # SOAP services
│   │       ├── security/           # JWT security
│   │       ├── validation/         # XML validation
│   │       └── xmlrpc/             # XML-RPC server
│   └── src/main/resources/
│       ├── schemas/                # XSD and RNG schemas
│       └── application.yml         # Configuration
├── angular-frontend/               # Angular frontend
├── xml-rpc/                        # XML-RPC client examples
└── README.md                       # This file
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Authors

- **My Project Team** - *Initial work* - [MyProject](https://github.com/myproject)

## 🙏 Acknowledgments

- LinkedIn Sales Navigator API for data access
- DHMZ for weather data
- Spring Boot and Angular communities for excellent frameworks

## 📞 Support

For support and questions:
- Email: team@myproject.com
- Issues: [GitHub Issues](https://github.com/myproject/linkedin-sales-navigator/issues)

---

**Note**: This project is designed for educational and demonstration purposes. Please ensure compliance with LinkedIn's terms of service when using their data. 