// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.config;

import com.bit235.wiki.model.Category;
import com.bit235.wiki.service.AdminService;
import com.bit235.wiki.service.ArticleService;
import com.bit235.wiki.service.CategoryService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Fills the in-memory repositories with starting data when the application boots:
 * two admin accounts and a few sample categories and articles.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AdminService adminService;
    private final CategoryService categoryService;
    private final ArticleService articleService;

    public DataInitializer(AdminService adminService,
                           CategoryService categoryService,
                           ArticleService articleService) {
        this.adminService = adminService;
        this.categoryService = categoryService;
        this.articleService = articleService;
    }

    @Override
    public void run(String... args) {
        // The repositories are empty on startup, so only seed once
        if (!adminService.getAllAdmins().isEmpty()) {
            return;
        }

        // Normal admin account: username "admin", password "admin123"
        adminService.createAdmin("admin", "admin123");

        // Test record required by the assignment brief: username "1", password "1".
        // The password is hashed with the same method as every other admin record.
        adminService.createAdmin("1", "1");

        Category javaBasics = categoryService.createCategory("Java Basics");
        Category springBoot = categoryService.createCategory("Spring Boot");
        Category webDevelopment = categoryService.createCategory("Web Development");

        articleService.createArticle(
                "What is Object-Oriented Programming?",
                """
                Object-oriented programming (OOP) is a way of writing programs by grouping data and behaviour into objects. Instead of a long list of separate variables and functions, an OOP program is built from classes that describe what an object knows and what it can do.

                Java is an object-oriented language. It supports the four main OOP ideas: encapsulation, inheritance, polymorphism and abstraction. Encapsulation keeps the data of an object private and lets other code use it only through methods. Inheritance lets one class reuse the fields and methods of another class.

                For example, think about a library system. A Book class can hold the title, author and borrow status, and a method can change that status. The rest of the program only talks to the Book object instead of changing its fields directly. This makes the code easier to understand and easier to fix when requirements change.
                """,
                javaBasics.getId());

        articleService.createArticle(
                "Classes and Objects in Java",
                """
                A class is a blueprint, and an object is a real thing created from that blueprint. For example, Car could be a class, and the car parked outside is an object of that class with its own colour and speed.

                A class normally contains fields (the data each object has) and methods (the actions each object can perform). A constructor is a special method that runs when an object is created with the new keyword. It is the usual place to set the starting values of the fields.

                In this wiki project we use the same idea. The Article class holds a title, content and category, and the Category class holds a name. The controller and service classes create and use these objects instead of passing many unrelated values around the program.
                """,
                javaBasics.getId());

        articleService.createArticle(
                "Getting Started with Spring Boot",
                """
                Spring Boot is a framework that makes it quick to build Java web applications. A project starts from a single main class annotated with @SpringBootApplication, and Spring Boot creates an embedded Tomcat server so the app can run with a normal Java main method.

                Dependencies are listed in pom.xml. For this project we use spring-boot-starter-webmvc to handle HTTP requests and spring-boot-starter-thymeleaf to render HTML pages. Building and running the project is done with Maven.

                Spring Boot also scans the project package for classes annotated with @Controller, @Service, @Repository and @Component. It creates these objects for us and injects them where they are needed, which is why the constructors in this project can simply ask for the services or repositories they depend on.
                """,
                springBoot.getId());

        articleService.createArticle(
                "How Spring MVC Handles a Request",
                """
                Spring MVC follows the Model-View-Controller pattern. When a user opens a URL such as /articles in the browser, the request first reaches the DispatcherServlet. The DispatcherServlet looks for a controller method mapped to that URL and calls it.

                The controller asks a service for the data it needs, and the service uses a repository. The controller then puts the data into the Model so that the view can use it. In this project the view is a Thymeleaf HTML template, and the controller returns its name, for example "articles".

                Finally, Thymeleaf combines the template with the model data and sends the finished HTML back to the browser. Keeping controllers thin, putting rules in services and storing data in repositories makes the application easier to test and explain.
                """,
                springBoot.getId());

        articleService.createArticle(
                "HTML Forms and Client-Side Validation",
                """
                An HTML form collects input from the user and sends it to the server. The action attribute says which URL receives the data, and the method attribute says how it is sent. This project uses method="post" for forms that change data, such as creating an article or logging in.

                HTML5 offers built-in validation through attributes like required, minlength and maxlength. The browser checks these rules before the form is submitted, so simple mistakes never reach the server.

                JavaScript validation adds checks that HTML attributes cannot express easily, such as comparing trimmed values or asking the user to confirm a save or delete action. In this project validation.js stops the form submission and shows a message when the input is not valid. The server side also checks the input again in the service layer.
                """,
                webDevelopment.getId());

        articleService.createArticle(
                "Introduction to Thymeleaf",
                """
                Thymeleaf is a server-side template engine for Java. It reads normal HTML files and replaces special th: attributes with real values before the page is sent to the browser. Because the templates are valid HTML, they can also be opened in a browser without running the server.

                The th:each attribute loops over a list, for example to display every article. The th:text attribute outputs text safely by escaping HTML characters, which helps reduce cross-site scripting (XSS) risks. Links are written with th:href and URLs like @{/articles/{id}(id=${article.id})}.

                Repeating parts of a page are placed in fragments. This project keeps the header/navigation and the footer in fragments/layout.html and includes them on every page, so the navigation stays consistent across the whole site.
                """,
                webDevelopment.getId());
    }
}
