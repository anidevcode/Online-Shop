# ShopEasy – login & registration (Spring Boot)

A Spring Boot 3 web app with user registration, login and logout.

## Tech stack
- Java 17+, Spring Boot 3.4
- Spring Security (form login, BCrypt-hashed passwords, CSRF protection)
- Spring Data JPA + H2 (file database in `./data`)
- Thymeleaf pages + Bean Validation

## Run
```
mvn spring-boot:run
```
Open http://localhost:8080

| URL | What it does |
|---|---|
| `/register` | Sign-up form (name, email, password, confirm password) |
| `/login` | Login with email + password |
| `/` | Welcome page, only for logged-in users |
| `POST /logout` | Logs out |

## Run with Docker
You only need Docker installed (no Java or Maven on your machine).
```
docker compose up -d --build
```
Open http://localhost:8080. Registered users are kept in the `shop-data` volume, so they survive restarts.

| Command | What it does |
|---|---|
| `docker compose logs -f` | Follow the app logs |
| `docker compose down` | Stop the app (data is kept) |
| `docker compose down -v` | Stop and **delete** all users |

Without compose:
```
docker build -t online-shop .
docker run -d -p 8080:8080 -v shop-data:/app/data --name online-shop online-shop
```

## How it works
1. **Register** – `AuthController` checks the form (required fields, valid email, 6–72 char password,
   passwords match, email not already used). `UserService` saves the user with a BCrypt hash.
   You're sent to the login page with a success message.
2. **Login** – Spring Security posts to `/login`; `ShopUserDetailsService` loads the user by email
   and checks the hashed password. Success goes to `/`, failure to `/login?error`.
3. **Protected pages** – every page except login/register needs a login; otherwise you're redirected.

## Project layout
```
src/main/java/com/example/shop/
  config/SecurityConfig.java          security rules, login/logout, password encoder
  controller/AuthController.java      GET/POST /register, GET /login
  controller/HomeController.java      welcome page after login
  dto/RegistrationForm.java           sign-up form + validation rules
  model/User.java                     users table
  repository/UserRepository.java
  service/UserService.java            registration logic
  service/ShopUserDetailsService.java loads users for login
src/main/resources/templates/         login.html, register.html, home.html, fragments.html
```

## Tests
```
mvn test
```

## Switching to MySQL
Add `com.mysql:mysql-connector-j` to `pom.xml` and change `application.properties`:
```
spring.datasource.url=jdbc:mysql://localhost:3306/shopdb
spring.datasource.username=root
spring.datasource.password=yourpassword
```
