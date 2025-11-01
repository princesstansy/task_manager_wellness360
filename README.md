# Task Manager Application

A modern, RESTful task management system built with Spring Boot, featuring a Todoist-like user interface. This application allows users to create, read, update, and delete tasks, as well as mark them as complete.

## Features

- ✅ Full CRUD operations for tasks
- 🔐 User registration and authentication with Spring Security
- 🎨 Modern, responsive UI with jQuery UI components (Todoist-like design)
- 📱 Mobile-friendly design
- 🔄 Real-time task updates with jQuery and AJAX
- ✅ Task status management (Pending, In Progress, Completed)
- 📅 Due date tracking with IST timezone validation
- 🔍 Task filtering (All Tasks, Due Today, Completed)
- 👤 User profile management with logout functionality
- 🧪 Comprehensive unit tests for critical functions
- 💾 In-memory data storage
- 🚫 Date validation (prevents past due dates)

## Technology Stack

- **Backend**: Java 17, Spring Boot 3.2.0
- **Frontend**: Thymeleaf, CSS3, jQuery, jQuery UI
- **Security**: Spring Security (in-memory user authentication)
- **Testing**: JUnit 5, Spring Boot Test
- **Build Tool**: Maven
- **Timezone**: Indian Standard Time (IST) for date operations

## Project Structure

```
task_manager/
├── src/
│   ├── main/
│   │   ├── java/com/taskmanager/
│   │   │   ├── TaskManagerApplication.java
│   │   │   ├── config/
│   │   │   │   └── SecurityConfig.java
│   │   │   ├── model/
│   │   │   │   └── Task.java
│   │   │   ├── service/
│   │   │   │   └── TaskService.java
│   │   │   ├── controller/
│   │   │   │   ├── TaskRestController.java
│   │   │   │   ├── TaskViewController.java
│   │   │   │   └── LoginController.java
│   │   │   └── exception/
│   │   │       └── TaskNotFoundException.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── templates/
│   │       │   ├── index.html
│   │       │   └── login.html
│   │       └── static/
│   │           ├── css/
│   │           │   └── style.css
│   │           └── js/
│   │               └── app.js
│   └── test/
│       └── java/com/taskmanager/
│           └── service/
│               └── TaskServiceTest.java
└── pom.xml
```

## API Endpoints

### REST API Endpoints

All REST endpoints are prefixed with `/api/tasks`.

| Method | Endpoint | Description | Status Codes |
|--------|----------|-------------|--------------|
| GET | `/api/tasks` | Retrieve all tasks | 200 OK |
| GET | `/api/tasks/{id}` | Retrieve a specific task by ID | 200 OK, 404 Not Found |
| POST | `/api/tasks` | Create a new task | 201 Created, 400 Bad Request |
| PUT | `/api/tasks/{id}` | Update an existing task | 200 OK, 400 Bad Request, 404 Not Found |
| DELETE | `/api/tasks/{id}` | Delete a task | 204 No Content, 404 Not Found |
| PATCH | `/api/tasks/{id}/complete` | Mark a task as complete | 200 OK, 404 Not Found |

### Web UI Endpoints

| Endpoint | Description |
|----------|-------------|
| `/` | Main task management page |
| `/login` | Login page |
| `/register` | User registration page |
| `/filter?filter=due-today` | Filter tasks due today |
| `/filter?status=COMPLETED` | Filter completed tasks |

## Task Model

Each task has the following properties:

- `id` (Long): Unique identifier (auto-generated)
- `title` (String): Task title (required)
- `description` (String): Task description (optional)
- `dueDate` (LocalDate): Due date (required)
- `status` (enum): Task status - PENDING, IN_PROGRESS, or COMPLETED (default: PENDING)
- `createdAt` (LocalDateTime): Timestamp when task was created (auto-generated)
- `updatedAt` (LocalDateTime): Timestamp when task was last updated (auto-generated)

## Prerequisites

Before running the application, ensure you have the following installed:

- **Java 17 or higher** - Check your Java version:
  ```bash
  java -version
  ```
  If not installed, download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or use [OpenJDK](https://openjdk.org/)

- **Maven 3.6 or higher** - Check your Maven version:
  ```bash
  mvn -version
  ```
  If not installed, download from [Apache Maven](https://maven.apache.org/download.cgi)

- **A modern web browser** (Chrome, Firefox, Edge, Safari)

## Installation and Setup

### Step 1: Navigate to Project Directory

```bash
cd task_manager
```

### Step 2: Build the Project

Build the project and download dependencies:

```bash
mvn clean install
```

This command will:
- Clean previous build artifacts
- Download all required dependencies
- Compile the source code
- Run unit tests
- Package the application

**Expected output:** `BUILD SUCCESS`

### Step 3: Run the Application

You have two options to run the application:

#### Option A: Using Maven (Recommended for Development)

```bash
mvn spring-boot:run
```

#### Option B: Using JAR File (Recommended for Production)

```bash
# First, build the JAR file
mvn clean package

# Then run the JAR
java -jar target/task-manager-1.0.0.jar
```

### Step 4: Verify Application is Running

You should see output similar to:
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.0)

...
Started TaskManagerApplication in X.XXX seconds
```

### Step 5: Access the Application

1. Open your web browser
2. Navigate to: `http://localhost:8080`
3. You will be redirected to the login page

**Note:** If port 8080 is already in use, you can change it in `src/main/resources/application.properties`:
```properties
server.port=8081
```

## Authentication

### User Registration

New users can register by:
1. Navigating to `http://localhost:8080/register`
2. Filling in the registration form:
   - **Username** (required, must be unique)
   - **Email** (required)
   - **Password** (required, minimum 3 characters)
3. Clicking "Register" button
4. After successful registration, you'll be redirected to the login page

### Default Admin Account

A default admin account is automatically created on first startup:

- **Username**: `admin`
- **Password**: `admin123`
- **Email**: `admin@taskmanager.com`

### Login

1. Navigate to the login page (automatically redirected if not authenticated)
2. Enter your username and password
3. Click "Sign In"
4. You'll be redirected to the main task management page

**Note**: Authentication is implemented using Spring Security with in-memory user storage. All user data is lost when the application restarts. For production use, implement a proper database-backed user management system.

## Usage

### Web Interface

#### Navigation

1. **Profile Section** (Top Right):
   - Click on your username to see the logout option
   - Click "Logout" to sign out

2. **Sidebar Navigation**:
   - **All Tasks**: View all tasks regardless of status
   - **Due Today**: View tasks with due date equal to today (IST)
   - **Completed**: View all completed tasks

3. **Main Content Area**:
   - Shows filtered tasks based on sidebar selection
   - Displays task counts for each filter

#### Task Operations

1. **Add Task**:
   - Click the "Add Task" button (top right of content area)
   - Fill in the form:
     - **Title** (required)
     - **Description** (optional)
     - **Due Date** (required, must be today or future date in IST)
     - **Status** (defaults to Pending)
   - Click "Save Task"

2. **Edit Task**:
   - Click the edit icon (✏️) on any task
   - Modify the fields in the modal
   - Click "Save Task"

3. **Complete Task**:
   - Check the checkbox next to a task
   - Task status automatically changes to "Completed"

4. **Delete Task**:
   - Click the delete icon (🗑️) on any task
   - Confirm deletion in the popup

#### Important Notes

- **Date Validation**: Due dates cannot be in the past (based on IST timezone)
- **Time Zone**: All dates are handled in Indian Standard Time (IST)
- **Data Persistence**: All data is stored in memory and will be lost when the application restarts

### REST API Usage

#### Create a Task
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -u admin:admin123 \
  -d '{
    "title": "Complete project documentation",
    "description": "Write comprehensive documentation for the project",
    "dueDate": "2024-12-31",
    "status": "PENDING"
  }'
```

#### Get All Tasks
```bash
curl -X GET http://localhost:8080/api/tasks \
  -u admin:admin123
```

#### Get Task by ID
```bash
curl -X GET http://localhost:8080/api/tasks/1 \
  -u admin:admin123
```

#### Update a Task
```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -u admin:admin123 \
  -d '{
    "title": "Updated task title",
    "status": "IN_PROGRESS"
  }'
```

#### Mark Task as Complete
```bash
curl -X PATCH http://localhost:8080/api/tasks/1/complete \
  -u admin:admin123
```

#### Delete a Task
```bash
curl -X DELETE http://localhost:8080/api/tasks/1 \
  -u admin:admin123
```

## Testing

### Running Unit Tests

Run all unit tests with Maven:

```bash
mvn test
```

To run tests with detailed output:

```bash
mvn test -X
```

To run a specific test class:

```bash
mvn test -Dtest=TaskServiceTest
```

### Test Coverage

The test suite (`TaskServiceTest.java`) includes comprehensive tests for:

- ✅ Task creation with validation
- ✅ Task retrieval by ID
- ✅ Task retrieval - all tasks
- ✅ Task updates (full and partial)
- ✅ Task deletion
- ✅ Marking tasks as complete
- ✅ Task filtering by status
- ✅ Error handling (task not found scenarios)
- ✅ ID generation uniqueness
- ✅ Status filtering accuracy

### Expected Test Results

When tests pass successfully, you should see:

```
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

### Testing REST API Manually

You can test the REST API endpoints using:

1. **curl** (command line)
2. **Postman** (GUI tool)
3. **Browser** (for GET requests with authentication)
4. **Thunder Client** (VS Code extension)

Example using curl with authentication:

```bash
# Test GET all tasks
curl -u admin:admin123 http://localhost:8080/api/tasks

# Test POST create task
curl -X POST http://localhost:8080/api/tasks \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{"title":"Test Task","dueDate":"2024-12-31","description":"Test description"}'
```

### Testing Web Interface

1. **Start the application** (see Installation section)
2. **Open browser** and navigate to `http://localhost:8080`
3. **Register a new user** or use admin credentials
4. **Test each feature**:
   - Create multiple tasks
   - Edit tasks
   - Complete tasks
   - Delete tasks
   - Filter by "Due Today" and "Completed"
   - Verify date validation (try past dates)
   - Test logout and login again

## Configuration

Application settings can be modified in `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8080

# Application Name
spring.application.name=Task Manager

# Thymeleaf Configuration
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html
spring.thymeleaf.mode=HTML
spring.thymeleaf.encoding=UTF-8
spring.thymeleaf.cache=false

# Security Configuration (Default admin user - created automatically)
spring.security.user.name=admin
spring.security.user.password=admin123
spring.security.user.roles=USER
```

### Changing Server Port

If port 8080 is in use, modify `application.properties`:

```properties
server.port=8081
```

Then access the application at `http://localhost:8081`

## Error Handling

The application implements comprehensive error handling:

- **400 Bad Request**: Invalid input data or validation errors (e.g., past due dates, missing required fields)
- **404 Not Found**: Task not found
- **401 Unauthorized**: Authentication required
- **500 Internal Server Error**: Server-side errors

### Common Errors and Solutions

#### Date Validation Error
```
Error: "Due date cannot be in the past. Current date (IST): 2024-11-01"
```
**Solution**: Ensure the due date is today or a future date (in IST timezone)

#### Task Not Found
```
Error: "Task with ID X not found"
```
**Solution**: Verify the task ID exists. Note that task IDs reset when the application restarts.

#### Authentication Required
```
401 Unauthorized
```
**Solution**: Ensure you're logged in. Check credentials or register a new account.

Error responses follow this format:
```json
{
  "error": "Error message description"
}
```

For validation errors, multiple fields may be returned:
```json
{
  "title": "Title is required",
  "dueDate": "Due date is required"
}
```

## Data Storage

The application uses **in-memory storage** (ConcurrentHashMap). This means:

- ✅ Data persists during the application session
- ❌ Data is lost when the application is restarted
- ✅ Suitable for development and testing
- ❌ Not suitable for production (consider using a database)

## Code Quality and Best Practices

- ✅ Follows MVC architecture pattern
- ✅ RESTful API design principles
- ✅ Proper separation of concerns
- ✅ Input validation with Jakarta Validation
- ✅ Exception handling with custom exceptions
- ✅ Comprehensive unit tests
- ✅ Clean, readable code with proper naming conventions
- ✅ Responsive UI design
- ✅ Security best practices with Spring Security

## Troubleshooting

### Application Won't Start

**Issue**: Port already in use
```
Error: Port 8080 is already in use
```
**Solution**: 
- Change port in `application.properties`: `server.port=8081`
- Or kill the process using port 8080

**Issue**: Java version mismatch
```
Error: Unsupported class file major version
```
**Solution**: Ensure Java 17 or higher is installed and being used

### Tests Failing

**Issue**: Tests fail with connection errors
**Solution**: Ensure the application isn't running on the test port. Stop any running instances.

**Issue**: TaskServiceTest fails
**Solution**: Tests are designed to work independently. If tests fail, check that `clearAllTasks()` is working properly.

### UI Issues

**Issue**: Dropdown menus not appearing
**Solution**: 
- Check browser console for JavaScript errors
- Ensure jQuery and jQuery UI are loading correctly
- Clear browser cache and refresh

**Issue**: Date picker not working
**Solution**: 
- Ensure modern browser is being used
- Check that minimum date is set correctly (must be today or future in IST)

### Authentication Issues

**Issue**: Can't login
**Solution**:
- Verify credentials (admin/admin123)
- Try registering a new user
- Check browser console for errors
- Clear browser cookies

## Future Enhancements

Potential improvements for production use:

- [ ] Database integration (PostgreSQL, MySQL, etc.)
- [ ] Persistent user management with database
- [ ] Task categories/tags
- [ ] Task priorities
- [ ] Search functionality
- [ ] Task reminders/notifications
- [ ] Export/import functionality (CSV, JSON)
- [ ] API documentation with Swagger/OpenAPI
- [ ] Docker containerization
- [ ] CI/CD pipeline
- [ ] Email notifications
- [ ] Task attachments
- [ ] Task sharing/collaboration
- [ ] Activity logs
- [ ] Task templates

## Development

### Project Structure Overview

- **Controllers**: Handle HTTP requests and responses
  - `TaskRestController`: REST API endpoints
  - `TaskViewController`: Web page rendering
  - `RegistrationController`: User registration
  - `LoginController`: Login page

- **Services**: Business logic
  - `TaskService`: Task management operations
  - `UserService`: User management and authentication

- **Models**: Data entities
  - `Task`: Task entity with validation
  - `User`: User entity

- **Configuration**: Spring configuration
  - `SecurityConfig`: Security and authentication setup
  - `PasswordEncoderConfig`: Password encoding configuration
  - `CustomUserDetailsService`: Custom user authentication
  - `UserInitializer`: Default user creation

### Building from Source

```bash
# Clean and compile
mvn clean compile

# Package without tests
mvn clean package -DskipTests

# Install to local Maven repository
mvn clean install
```

### Development Tips

1. **Hot Reload**: For faster development, use Spring Boot DevTools (can be added to pom.xml)
2. **Debug Mode**: Run with `mvn spring-boot:run` and attach debugger on port 5005
3. **Logging**: Modify log levels in `application.properties`:
   ```properties
   logging.level.com.taskmanager=DEBUG
   ```

## Support

For issues or questions:
1. Check the Troubleshooting section above
2. Review code comments in the source files
3. Refer to Spring Boot documentation: https://spring.io/projects/spring-boot
4. Check Spring Security documentation: https://spring.io/projects/spring-security

## License

This project is created for educational purposes.

## Author

Task Manager Application - Built with Spring Boot

---

**Last Updated**: November 2024


