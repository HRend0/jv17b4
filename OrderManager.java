package shop;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderManager {
    private static final String URL = "jdbc:mysql://localhost:3306/shop_db";
    private static final String USER = "root";
    private static final String PASSWORD = "025689Rend";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void addProduct(Product product) {
        String checkSql = "SELECT COUNT(*) FROM Product WHERE name = ?";
        String insertSql = "INSERT INTO Product (name, price) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

            checkStmt.setString(1, product.getName());
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("Lỗi: Tên sản phẩm '" + product.getName() + "' đã tồn tại!");
                    return;
                }
            }

            insertStmt.setString(1, product.getName());
            insertStmt.setDouble(2, product.getPrice());
            insertStmt.executeUpdate();
            System.out.println("Thêm sản phẩm mới thành công!");

        } catch (SQLException e) {
            System.out.println("Lỗi hệ thống khi thêm sản phẩm: " + e.getMessage());
        }
    }

    public boolean isCustomerExists(int customerId) {
        String sql = "SELECT COUNT(*) FROM Customer WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi kiểm tra khách hàng: " + e.getMessage());
        }
        return false;
    }

    public boolean isEmailDuplicate(String email, int excludeId) {
        String sql = "SELECT COUNT(*) FROM Customer WHERE email = ? AND id != ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setInt(2, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi kiểm tra trùng lặp email: " + e.getMessage());
        }
        return false;
    }

    public void updateCustomer(int customerId, Customer customer) {
        if (!isCustomerExists(customerId)) {
            System.out.println("Lỗi: Không tìm thấy khách hàng với mã ID = " + customerId);
            return;
        }

        if (isEmailDuplicate(customer.getEmail(), customerId)) {
            System.out.println("Lỗi: Email '" + customer.getEmail() + "' đã được sử dụng bởi khách hàng khác!");
            return;
        }

        String sql = "UPDATE Customer SET name = ?, email = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail());
            stmt.setInt(3, customerId);
            stmt.executeUpdate();
            System.out.println("Cập nhật thông tin khách hàng thành công!");

        } catch (SQLException e) {
            System.out.println("Lỗi hệ thống khi cập nhật: " + e.getMessage());
        }
    }

    public double getProductPrice(int productId) {
        String sql = "SELECT price FROM Product WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("price");
            }
        } catch (SQLException e) {
            System.out.println("Lỗi lấy giá sản phẩm: " + e.getMessage());
        }
        return -1;
    }

    public void createOrder(int customerId, int productId, int quantity) {
        if (!isCustomerExists(customerId)) {
            System.out.println("Lỗi: Không thể tạo đơn hàng. Mã khách hàng không tồn tại!");
            return;
        }

        double price = getProductPrice(productId);
        if (price == -1) {
            System.out.println("Lỗi: Mã sản phẩm không hợp lệ hoặc không tồn tại!");
            return;
        }

        double totalAmount = price * quantity;
        String sql = "INSERT INTO `Order` (customer_id, order_date, total_amount) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, customerId);
            stmt.setDate(2, new Date(System.currentTimeMillis()));
            stmt.setDouble(3, totalAmount);
            stmt.executeUpdate();
            System.out.printf("Tạo thành công đơn hàng! Tổng thanh toán (Giá: %,.2f x %d): %,.2f VNĐ\n", price, quantity, totalAmount);

        } catch (SQLException e) {
            System.out.println("Lỗi hệ thống khi tạo đơn hàng: " + e.getMessage());
        }
    }

    public List<Order> listAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.id, o.customer_id, o.order_date, o.total_amount, c.name AS customer_name " +
                "FROM `Order` o INNER JOIN Customer c ON o.customer_id = c.id";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("customer_id"),
                        rs.getDate("order_date"),
                        rs.getDouble("total_amount")
                );
                order.setCustomerName(rs.getString("customer_name"));
                list.add(order);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi lấy danh sách đơn hàng: " + e.getMessage());
        }
        return list;
    }

    public List<Order> getOrdersByCustomer(int customerId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.id, o.customer_id, o.order_date, o.total_amount, c.name AS customer_name " +
                "FROM `Order` o INNER JOIN Customer c ON o.customer_id = c.id WHERE o.customer_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order(
                            rs.getInt("id"),
                            rs.getInt("customer_id"),
                            rs.getDate("order_date"),
                            rs.getDouble("total_amount")
                    );
                    order.setCustomerName(rs.getString("customer_name"));
                    list.add(order);
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi tìm kiếm đơn hàng: " + e.getMessage());
        }
        return list;
    }
}