# Product Cart Management Application

A Java web application built with MVC Model 2 architecture using Servlets, JSP, JavaBeans, and DAO pattern with MySQL database.

## Features

- **Product Management**: CRUD operations for products
- **Shopping Cart**: Add products to cart, update quantities, remove items
- **Performance Optimization**: ConcurrentHashMap caching in DAO layer
- **MVC Architecture**: Clean separation of concerns

## Technology Stack

- Java 11
- Servlet API 4.0
- JSP 2.3
- JSTL 1.2
- MySQL 8.0
- Maven

## Prerequisites

- Java 11 or higher
- MySQL 8.0 or higher
- Apache Tomcat 9.0 or higher
- Maven 3.6 or higher

## Setup Instructions

### 1. Database Setup

1. Install MySQL and start the service
2. Create database and tables using the provided SQL script:

```bash
mysql -u root -p < database.sql
```

This will create:
- Database: `product_cart_app`
- Table: `products` with sample data

### 2. Database Configuration

Update the database connection settings in `src/main/java/com/example/dao/ProductDAO.java`:

```java
private static final String JDBC_URL = "jdbc:mysql://localhost:3306/product_cart_app";
private static final String JDBC_USER = "your_username";
private static final String JDBC_PASSWORD = "your_password";
```

### 3. Build the Application

```bash
mvn clean compile
```

### 4. Package the Application

```bash
mvn clean package
```

This creates a WAR file in the `target/` directory.

### 5. Deploy to Tomcat

1. Copy the generated WAR file to Tomcat's `webapps/` directory
2. Start Tomcat server
3. Access the application at: `http://localhost:8080/product-cart-app/`

## Application Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/example/
│   │       ├── controller/     # Servlets (ProductServlet, CartServlet)
│   │       ├── dao/           # Data Access Objects (ProductDAO)
│   │       ├── model/         # JavaBeans (Product)
│   │       └── cart/          # Cart classes (Cart, CartItem)
│   ├── resources/             # Configuration files
│   └── webapp/
│       ├── WEB-INF/
│       │   └── web.xml        # Servlet configuration
│       ├── index.jsp          # Welcome page
│       ├── product-list.jsp   # Product listing page
│       ├── product-form.jsp   # Product add/edit form
│       └── cart.jsp           # Shopping cart page
└── test/                      # Unit tests
```

## Data Structure Analysis

### ConcurrentHashMap for Product Cache
- **Why ConcurrentHashMap?**: Thread-safe, high-performance caching
- **Cache Strategy**:
  - Read from cache first (O(1))
  - If not found, read from DB and cache
  - Update cache on insert/update/delete
- **Benefits**: Reduces database queries for frequently accessed products

### Map<Integer, CartItem> for Shopping Cart
- **Why Map over List?**:
  - O(1) lookup by productId vs O(n) search in List
  - Prevents duplicate products automatically
  - Fast updates and removals
- **LinkedHashMap**: Maintains insertion order for consistent display

### ArrayList for Product Lists
- **Why ArrayList?**: Fast random access (O(1)), good for read-heavy operations
- **Maintains insertion order** from database queries

## Big-O Complexity Analysis

| Operation | Time Complexity | Explanation |
|-----------|----------------|-------------|
| Find product by ID (with cache) | O(1) | ConcurrentHashMap lookup |
| Add product to cart | O(1) | Map put operation |
| Update cart quantity | O(1) | Map get + update |
| Remove from cart | O(1) | Map remove |
| Get all products | O(n) | Database query + cache population |

## Usage

1. **Product Management**:
   - View all products: `http://localhost:8080/product-cart-app/products`
   - Add new product: Click "Add New Product"
   - Edit product: Click "Edit" on any product row
   - Delete product: Click "Delete" on any product row

2. **Shopping Cart**:
   - Add to cart: Use "Add to Cart" button on product list
   - View cart: Click "View Cart" link
   - Update quantity: Modify quantity in cart and click "Update"
   - Remove item: Click "Remove" for individual items
   - Clear cart: Click "Clear Cart"

## Development Notes

- The application uses session-based cart storage
- ProductDAO implements caching to improve performance
- All JSP pages use JSTL and EL (no scriptlets)
- Clean MVC separation: Controller → Model → View

## Troubleshooting

1. **Database Connection Issues**: Verify MySQL is running and credentials are correct
2. **Tomcat Deployment Issues**: Ensure WAR file is properly built and Tomcat has proper permissions
3. **Port Conflicts**: Default Tomcat port is 8080; change if needed

## License

This project is for educational purposes demonstrating MVC architecture and data structures in Java web applications.
