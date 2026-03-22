package skill3.Hibernateskill3;

import org.hibernate.*;
import org.hibernate.cfg.Configuration;

import javax.persistence.*;
import java.util.List;

@Entity
@Table(name = "product")
class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String description;
    private double price;
    private int quantity;

    public Product() {}

    public Product(String name, String description, double price, int quantity) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
}

public class App {

    public static void main(String[] args) {

        SessionFactory factory = new Configuration()
                .configure()
                .addAnnotatedClass(Product.class)
                .buildSessionFactory();

        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();

        // INSERT DATA (run once)
        session.save(new Product("Laptop", "Electronics", 75000, 10));
        session.save(new Product("Mouse", "Electronics", 1200, 50));
        session.save(new Product("Keyboard", "Electronics", 2500, 30));
        session.save(new Product("Chair", "Furniture", 5000, 15));
        session.save(new Product("Table", "Furniture", 8000, 5));
        session.save(new Product("Bottle", "Accessories", 500, 100));
        session.save(new Product("Bag", "Accessories", 3000, 20));

        tx.commit();

        // ---------------- HQL OUTPUT STARTS ----------------

        // 1. Sort by price ASC
        List<Product> priceAsc =
                session.createQuery("FROM Product p ORDER BY p.price ASC", Product.class).list();

        System.out.println("\n--- PRICE ASC ---");
        for (Product p : priceAsc) {
            System.out.println(p.getName() + " : " + p.getPrice());
        }

        // 2. Sort by price DESC
        List<Product> priceDesc =
                session.createQuery("FROM Product p ORDER BY p.price DESC", Product.class).list();

        System.out.println("\n--- PRICE DESC ---");
        for (Product p : priceDesc) {
            System.out.println(p.getName() + " : " + p.getPrice());
        }

        // 3. Sort by quantity (highest first)
        List<Product> qtyDesc =
                session.createQuery("FROM Product p ORDER BY p.quantity DESC", Product.class).list();

        System.out.println("\n--- QUANTITY DESC ---");
        for (Product p : qtyDesc) {
            System.out.println(p.getName() + " : " + p.getQuantity());
        }

        // 4. Pagination
        List<Product> first3 =
                session.createQuery("FROM Product", Product.class)
                        .setFirstResult(0)
                        .setMaxResults(3)
                        .list();

        System.out.println("\n--- FIRST 3 PRODUCTS ---");
        first3.forEach(p -> System.out.println(p.getName()));

        List<Product> next3 =
                session.createQuery("FROM Product", Product.class)
                        .setFirstResult(3)
                        .setMaxResults(3)
                        .list();

        System.out.println("\n--- NEXT 3 PRODUCTS ---");
        next3.forEach(p -> System.out.println(p.getName()));

        // 5. Aggregate functions
        Long total =
                session.createQuery("SELECT COUNT(p) FROM Product p", Long.class).getSingleResult();

        System.out.println("\nTotal products: " + total);

        Long available =
                session.createQuery(
                        "SELECT COUNT(p) FROM Product p WHERE p.quantity > 0",
                        Long.class).getSingleResult();

        System.out.println("Available products (qty > 0): " + available);

        Object[] minMax =
                session.createQuery(
                        "SELECT MIN(p.price), MAX(p.price) FROM Product p",
                        Object[].class).getSingleResult();

        System.out.println("Min price: " + minMax[0]);
        System.out.println("Max price: " + minMax[1]);

        // 6. Group by description
        List<Object[]> grouped =
                session.createQuery(
                        "SELECT p.description, COUNT(p) FROM Product p GROUP BY p.description",
                        Object[].class).list();

        System.out.println("\n--- GROUP BY DESCRIPTION ---");
        for (Object[] row : grouped) {
            System.out.println(row[0] + " -> " + row[1]);
        }

        // 7. Price range filter
        List<Product> range =
                session.createQuery(
                        "FROM Product p WHERE p.price BETWEEN 2000 AND 10000",
                        Product.class).list();

        System.out.println("\n--- PRICE BETWEEN 2000 AND 10000 ---");
        range.forEach(p -> System.out.println(p.getName() + " : " + p.getPrice()));

        // 8. LIKE queries
        System.out.println("\n--- NAMES STARTING WITH L ---");
        session.createQuery("FROM Product p WHERE p.name LIKE 'L%'", Product.class)
                .list()
                .forEach(p -> System.out.println(p.getName()));

        System.out.println("\n--- NAMES ENDING WITH r ---");
        session.createQuery("FROM Product p WHERE p.name LIKE '%r'", Product.class)
                .list()
                .forEach(p -> System.out.println(p.getName()));

        System.out.println("\n--- NAMES CONTAINING 'top' ---");
        session.createQuery("FROM Product p WHERE p.name LIKE '%top%'", Product.class)
                .list()
                .forEach(p -> System.out.println(p.getName()));

        System.out.println("\n--- NAMES WITH LENGTH 5 ---");
        session.createQuery("FROM Product p WHERE LENGTH(p.name) = 5", Product.class)
                .list()
                .forEach(p -> System.out.println(p.getName()));

        session.close();
        factory.close();
    }
}
