# 📘 Spring Boot Unit Testing Demo (In-Memory Repository)
## 🧩 Overview

* This project is a minimal Spring Boot application that demonstrates:
* How to build a simple REST API (UserController)
* Using an in-memory repository (HashMap) instead of a real database

Writing unit tests for your service layer without needing any external DB, Docker, or test containers

It’s designed for beginners to understand how dependency injection and testing work in Spring Boot.
---

## 🏗️ Project Structure
```bash
springboot-demo/
 ├── pom.xml
 └── src/
     ├── main/
     │   ├── java/com/example/demo/
     │   │   ├── DemoApplication.java
     │   │   ├── model/User.java
     │   │   ├── repository/UserRepository.java
     │   │   ├── service/UserService.java
     │   │   └── controller/UserController.java
     │   └── resources/application.yml
     └── test/java/com/example/demo/
         └── UserServiceTests.java
```

## ⚙️ Technologies Used
Category	Library / Tool
Language	Java 17
Build Tool	Maven
Framework	Spring Boot 3.x
Web Server	Embedded Tomcat
Testing	JUnit 5 (via spring-boot-starter-test)
Database	None — uses in-memory HashMap

## 💡 Design Notes
### 🗄️ In-Memory Repository

Instead of connecting to MySQL or PostgreSQL, this project stores data in a simple Java `HashMap<Long, User>`.
This approach:

* Avoids any external dependency (perfect for unit testing)
* Keeps tests **fast** and **repeatable**
* Makes all repository calls **mockable**

Example:
```java
@Repository
public class UserRepository {
    private final Map<Long, User> users = new HashMap<>();

    public User save(User user) { users.put(user.getId(), user); return user; }
    public List<User> findAll() { return new ArrayList<>(users.values()); }
    public Optional<User> findById(Long id) { return Optional.ofNullable(users.get(id)); }
    public void deleteById(Long id) { users.remove(id); }
}
```

### 🧠 Testability & Mockability

The in-memory repository is automatically **dependency-injected** into your `UserService`:
```java
@Service
public class UserService {
    private final UserRepository repository;
    public UserService(UserRepository repository) {
        this.repository = repository;
    }
}
```

This design allows tests to **inject a real or mock repository** at runtime without changing production code.
Your tests can use the actual `UserRepository` (which uses a `Map`), or a mocked version (via Mockito or manual stubbing).

Example test (`UserServiceTests.java`):
```java
@BeforeEach
void setUp() {
    repository = new UserRepository();   // real in-memory repo
    service = new UserService(repository);
}
```

No database. No config. Just plain objects — true unit testing.
---

## 🧪 Running Tests

Run from command line:
```bash
mvn test
``

Expected output:
```bash
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```
## 🚀 Running the App

Start the Spring Boot app:
```bash
mvn spring-boot:run
```

It runs on:
`http://localhost:8080`

Available endpoints:

Method	URL	Description
GET	/users	Get all users
GET	/users/{id}	Get user by ID
POST	/users	Create new user
DELETE	/users/{id}	Delete user by ID

Example request:
```bash
curl -X POST http://localhost:8080/users \
     -H "Content-Type: application/json" \
     -d '{"id":1,"name":"Alice"}'
```
## 🧱 Why Use an In-Memory DB for Unit Tests?

✅ Fast feedback — tests run instantly
✅ No DB setup or external dependencies
✅ No risk of polluting real data
✅ Works with Spring’s dependency injection — easy to replace or mock
✅ Demonstrates clean architecture (Controller → Service → Repository)

## 🧰 Next Steps (Optional Improvements)

Add MockMvc tests to simulate API calls without running a server

Replace the in-memory repository with H2 or JPA for integration testing

Add @MockBean or @ExtendWith(MockitoExtension.class) for mocking repositories

## ✨ Summary

This project shows how to:

Build a REST API with Spring Boot

Keep your business logic independent of infrastructure

Write lightweight unit tests with no database dependencies

In short:
The in-memory UserRepository makes your application testable, mockable, and portable — an ideal foundation for learning or CI-based testing.


## 🧩 Known Issue: Mockito fails on Java 24

If you see errors like this when running tests:

```
Mockito cannot mock this class: class com.example.demo.repository.UserRepository
Caused by: java.lang.IllegalArgumentException:
Java 24 (68) is not supported by the current version of Byte Buddy
```

### 🧠 Cause

Mockito uses **Byte Buddy** to create runtime mocks.

As of Byte Buddy 1.14.x, Java 24 (class file version 68) is not officially supported yet.

This causes Mockito to fail when mocking any class or interface.

---

### ✅ Fix Option 1 — Enable experimental Java 24 support

Add this JVM property when running tests:

### ▶ On **PowerShell (Windows)**

```powershell
mvn "-Dnet.bytebuddy.experimental=true" test
```

### ▶ On **CMD / macOS / Linux**

```bash
mvn -Dnet.bytebuddy.experimental=true test
```

This enables Byte Buddy’s experimental mode for Java 24 and lets Mockito work normally.

---

### ⚙️ Optional: make it permanent

Add the property to your Maven `pom.xml` so it applies automatically when you run `mvn test`:

```xml
<build>
  <plugins>
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-surefire-plugin</artifactId>
      <version>3.2.5</version>
      <configuration>
        <systemPropertyVariables>
          <net.bytebuddy.experimental>true</net.bytebuddy.experimental>
        </systemPropertyVariables>
      </configuration>
    </plugin>
  </plugins>
</build>
```

---

### ✅ Fix Option 2 — Use Java 23 temporarily

If you want to avoid experimental flags, use **JDK 23**, which is fully supported by Byte Buddy 1.14.x.

---

### 🩵 Future fix

When Byte Buddy ≥ 1.14.18 (or Mockito ≥ 5.14) is released with official Java 24 support, this workaround will no longer be necessary.