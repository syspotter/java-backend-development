# shop-config

Beans, the ApplicationContext and Java-based configuration, without Spring Boot (Spring Framework 7, Java 25).

- Run the demo: `mvn -q compile exec:java`
- Run it with a third payment method: `mvn -q compile exec:java -Dshop.payment-methods=card,upi,wallet`
