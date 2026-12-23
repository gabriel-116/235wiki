# BIT Wiki - Java Wiki Application

BIT235 Object Oriented Programming - Assessment 2 Part B
Student: Yu Yilu (S1580508)

A small Spring Boot MVC wiki application using Thymeleaf.
Visitors and registered readers can read articles and browse categories; only
administrator (developer) accounts can create, edit and delete articles and
create categories in the Admin Console.

## How to run

Requirements: Java 17 or newer (the project was built with Maven Wrapper).

```bash
# Windows
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

Then open <http://localhost:8080>.

No database setup is needed. The repository layer uses in-memory collections
(HashMap) and the sample data is loaded at startup by `DataInitializer`.

## Accounts and roles

| Username | Password | Role | Note |
|----------|----------|------|------|
| `1`      | `1`      | ADMIN | Test account required by the assignment brief (administrator) |
| `admin`  | `admin123` | ADMIN | Normal administrator (developer) demo account |

Passwords are stored as SHA-256 hashes (with a fixed salt), never as plain text.

New **reader** accounts can sign up on the Register page (`/register`, linked
from the navigation bar and the login page). A username must be 3-50 characters
and not already taken, the password at least 4 characters, and both password
fields must match; the new password is hashed before it is saved.

Roles are stored on the account (`Admin.role`) and in the session on login:
`AdminAuthInterceptor` only lets `ADMIN` accounts into `/admin/**`. Guests are
redirected to the login page, and logged-in reader accounts are redirected to
`/access-denied`, so readers cannot create, edit or delete any content.

## Run the tests

```bash
mvnw.cmd test
```

## Project structure

```
src/main/java/com/bit235/wiki
├── WikiApplication.java          entry point
├── config/                       WebConfig (interceptor), DataInitializer (seed data)
├── controller/                   Home, Article, Category, Auth, Admin controllers
├── form/                         ArticleForm (create/edit article form object)
├── interceptor/                  AdminAuthInterceptor (protects /admin/**)
├── model/                        Admin, Category, Article
├── repository/                   repository interfaces
│   └── inmemory/                 HashMap-based implementations
├── service/                      AdminService, ArticleService, CategoryService
└── util/                         PasswordHasher, SessionKeys

src/main/resources
├── templates/                    Thymeleaf pages (fragments, home, articles, ..., admin/)
└── static/                       css/style.css, js/validation.js, images/logo.svg
```

## Request flow (short version)

1. Browser requests a URL, e.g. `GET /articles`.
2. `AdminAuthInterceptor` only checks `/admin/**`; public pages pass straight through.
3. The matching controller calls a service.
4. The service applies validation/business rules and calls a repository.
5. The repository reads or changes the HashMap data.
6. The controller puts the result into the `Model` and returns a Thymeleaf view name.
7. Thymeleaf renders the HTML template and sends the page back to the browser.
