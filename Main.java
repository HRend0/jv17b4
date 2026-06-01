package shop;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final OrderManager manager = new OrderManager();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.setProperty("file.encoding", "UTF-8");

        while (true) {
            System.out.println("\n========= HỆ THỐNG QUẢN LÝ CỬA HÀNG SP =========");
            System.out.println("1. Thêm sản phẩm mới");
            System.out.println("2. Cập nhật thông tin khách hàng");
            System.out.println("3. Tạo đơn hàng mới (Auto tính tiền)");
            System.out.println("4. Hiển thị toàn bộ danh sách đơn hàng");
            System.out.println("5. Tìm kiếm đơn hàng theo ID khách hàng");
            System.out.println("0. Thoát chương trình");
            System.out.print("Mời bạn chọn chức năng (0-5): ");

            int choice = readIntInput();

            switch (choice) {
                case 1:
                    handleAddProduct();
                    break;
                case 2:
                    handleUpdateCustomer();
                    break;
                case 3:
                    handleCreateOrder();
                    break;
                case 4:
                    handleListAllOrders();
                    break;
                case 5:
                    handleSearchOrdersByCustomer();
                    break;
                case 0:
                    System.out.println("Đang đóng kết nối. Tạm biệt quý khách!");
                    System.exit(0);
                default:
                    System.out.println("Lựa chọn ngoài vùng menu. Vui lòng nhập lại số từ 0 - 5.");
            }
        }
    }

    private static void handleAddProduct() {
        System.out.println("\n--- 1. THÊM SẢN PHẨM MỚI ---");
        String name = readStringInput("Nhập tên sản phẩm: ");
        System.out.print("Nhập giá sản phẩm: ");
        double price = readDoubleInput();

        Product product = new Product(name, price);
        manager.addProduct(product);
    }

    private static void handleUpdateCustomer() {
        System.out.println("\n--- 2. CẬP NHẬT THÔNG TIN KHÁCH HÀNG ---");
        System.out.print("Nhập mã ID khách hàng cần sửa thông tin: ");
        int id = readIntInput();

        String name = readStringInput("Nhập tên mới của khách hàng: ");
        String email = readStringInput("Nhập email mới: ");

        Customer customer = new Customer(name, email);
        manager.updateCustomer(id, customer);
    }

    private static void handleCreateOrder() {
        System.out.println("\n--- 3. TẠO ĐƠN HÀNG MỚI ---");
        System.out.print("Nhập mã ID khách hàng mua: ");
        int customerId = readIntInput();
        System.out.print("Nhập mã ID sản phẩm chọn mua: ");
        int productId = readIntInput();
        System.out.print("Nhập số lượng mua: ");
        int quantity = readIntInput();

        if (quantity <= 0) {
            System.out.println("Số lượng mặt hàng mua phải tối thiểu từ 1 trở lên.");
            return;
        }

        manager.createOrder(customerId, productId, quantity);
    }

    private static void handleListAllOrders() {
        System.out.println("\n--- 4. DANH SÁCH TẤT CẢ ĐƠN HÀNG TRÊN HỆ THỐNG ---");
        List<Order> orders = manager.listAllOrders();
        if (orders.isEmpty()) {
            System.out.println("Chưa có dữ liệu đơn hàng nào được tạo lập.");
        } else {
            for (Order o : orders) {
                System.out.println(o);
            }
        }
    }

    private static void handleSearchOrdersByCustomer() {
        System.out.println("\n--- 5. TRA CỨU ĐƠN HÀNG THEO MÃ KHÁCH HÀNG ---");
        System.out.print("Nhập mã ID khách hàng cần xem lịch sử mua: ");
        int customerId = readIntInput();

        List<Order> orders = manager.getOrdersByCustomer(customerId);
        if (orders.isEmpty()) {
            System.out.println("Không tìm thấy lịch sử đơn hàng nào thuộc về khách hàng có ID = " + customerId);
        } else {
            System.out.println("Đã tìm thấy " + orders.size() + " đơn hàng hợp lệ:");
            for (Order o : orders) {
                System.out.println(o);
            }
        }
    }


    private static String readStringInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("⚠️ Lỗi: Không được bỏ trống trường này!");
            } else {
                return input;
            }
        }
    }

    private static int readIntInput() {
        while (true) {
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val < 0) {
                    System.out.print("Dữ liệu số không được âm. Nhập lại: ");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.print("Lỗi kiểu dữ liệu! Vui lòng nhập số nguyên hợp lệ: ");
            }
        }
    }

    private static double readDoubleInput() {
        while (true) {
            try {
                double val = Double.parseDouble(scanner.nextLine().trim());
                if (val < 0) {
                    System.out.print("Số tiền/Giá trị không được âm. Nhập lại: ");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.print("Lỗi kiểu dữ liệu! Vui lòng nhập số thập phân hợp lệ: ");
            }
        }
    }
}