# Money Transfer System - Setup Guide

## Prerequisites
- Java 17+
- Maven 3.9+
- MySQL 8.0+
- Node.js 18+ (for Angular frontend)

## Backend Setup

### 1. Build the Backend
```bash
cd c:\Users\91908\OneDrive\Documents\Aashifa
mvn clean install -DskipTests
```

The built JAR will be at: `target/money-transfer-0.0.1-SNAPSHOT.jar`

### 2. Create MySQL Database

#### Option A: Using MySQL Command Line
```bash
mysql -u root -p < src/main/resources/db-init.sql
```

#### Option B: Using MySQL Workbench
1. Open MySQL Workbench
2. Create a new connection to your MySQL server
3. Open a new SQL tab
4. Copy and paste the contents of `src/main/resources/db-init.sql`
5. Execute the SQL script

#### Option C: Manual Database Creation
If the script doesn't work, create the database manually:
1. Connect to MySQL
2. Run: `CREATE DATABASE money_transfer;`
3. Run: `USE money_transfer;`
4. Copy the CREATE TABLE statements from `db-init.sql` and execute them

### 3. Configure Database Connection
The application is configured to connect to MySQL on localhost:3306 with:
- Database: `money_transfer`
- User: `root`
- Password: `password`

To change these, edit `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/money_transfer
    username: root
    password: password
```

### 4. Run the Backend Server
```bash
java -jar target/money-transfer-0.0.1-SNAPSHOT.jar
```

Or run from Maven:
```bash
mvn spring-boot:run
```

The server will start on `http://localhost:8080`

## Test Users

The database includes three seed users:

| Username | Password | Role  | Account 1          | Balance    |
|----------|----------|-------|-------------------|-----------|
| alice    | alice123 | USER  | ACC-0001-ALICE-001| 10,000.00 |
| bob      | bob123   | USER  | ACC-0003-BOB-001  | 8,000.00  |
| admin    | admin123 | ADMIN | -                 | -         |

**Note:** The passwords are hashed in the database. These plaintext passwords are only provided for reference when testing the `/api/auth/login` endpoint.

## API Endpoints

### Authentication
- `POST /api/auth/login` - Login and receive JWT token

### Accounts
- `GET /api/accounts` - List user's accounts
- `GET /api/accounts/{accountId}` - Get account details
- `GET /api/accounts/{accountId}/balance` - Get account balance

### Transfers
- `POST /api/transfers` - Initiate a transfer (requires idempotency key)

### Transactions
- `GET /api/transactions?accountId={id}&page={page}&size={size}` - Get transaction history

## Example: Login Request
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"alice123"}'
```

Response:
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "userId": 1,
  "username": "alice",
  "roles": ["ROLE_USER"]
}
```

## Example: Get Accounts
```bash
curl -X GET http://localhost:8080/api/accounts \
  -H "Authorization: Bearer <token>"
```

## Docker (Optional)
To run MySQL in Docker:
```bash
docker run -d --name mysql-server \
  -e MYSQL_ROOT_PASSWORD=password \
  -e MYSQL_DATABASE=money_transfer \
  -p 3306:3306 \
  mysql:8.0
```

Then initialize the database:
```bash
mysql -h localhost -u root -p < src/main/resources/db-init.sql
```

## Troubleshooting

### Connection Refused
- Ensure MySQL is running: `mysql -u root -p`
- Check if port 3306 is accessible
- Verify database name and credentials in `application.yml`

### 401 Unauthorized
- Ensure you're sending the JWT token in the Authorization header
- Token format: `Authorization: Bearer <token>`
- Tokens expire after 1 hour by default

### 403 Forbidden
- Ensure you own the accounts you're trying to access
- Verify the account status is ACTIVE
