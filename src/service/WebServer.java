package service;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import model.*;
import datastructures.Node;
import datastructures.BinarySearchTree.SearchResult;
import algorithms.LinearSearch;
import algorithms.BinarySearch;
import algorithms.InsertionSort;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Full-Stack Local HTTP Server & REST API.
 * 
 * Serves the multi-page web frontend from 'web/' and exposes REST API endpoints
 * connecting web views directly to the in-memory Custom Data Structures and MySQL database.
 */
public class WebServer {
    private static final int PORT = 8080;
    private static final String WEB_ROOT = "web";
    private static CarServiceManager manager;

    public static void main(String[] args) {
        manager = new CarServiceManager();
        startServer(PORT);
    }

    public static void startServer(int port) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

            // Static multi-page file server
            server.createContext("/", new StaticFileHandler());

            // REST API Endpoints
            server.createContext("/api/dashboard", new DashboardApiHandler());
            server.createContext("/api/customers", new CustomersApiHandler());
            server.createContext("/api/vehicles", new VehiclesApiHandler());
            server.createContext("/api/requests", new RequestsApiHandler());
            server.createContext("/api/dispatch", new DispatchApiHandler());
            server.createContext("/api/complete", new CompleteServiceApiHandler());
            server.createContext("/api/mechanics", new MechanicsApiHandler());
            server.createContext("/api/bills", new BillsApiHandler());
            server.createContext("/api/stack", new StackApiHandler());
            server.createContext("/api/search/linear", new LinearSearchApiHandler());
            server.createContext("/api/search/binary", new BinarySearchApiHandler());
            server.createContext("/api/search/bst", new BSTSearchApiHandler());
            server.createContext("/api/sort", new SortApiHandler());
            server.createContext("/api/db/status", new DbStatusApiHandler());
            server.createContext("/api/login", new LoginApiHandler());

            server.setExecutor(null);
            server.start();

            System.out.println("=========================================================");
            System.out.println("     SMART CAR SERVICE MANAGEMENT - SERVER RUNNING       ");
            System.out.println("=========================================================");
            System.out.printf("  Web Portal URL: http://localhost:%d/%n", port);
            System.out.println("  Pages: Dashboard, Customers, Vehicles, Queues, Mechanics,");
            System.out.println("         Billing, Facility Map, Viva Guide.");
            System.out.println("  Connected to MySQL & Custom Data Structures Engine.");
            System.out.println("=========================================================");
        } catch (IOException e) {
            System.err.println("Failed to start WebServer: " + e.getMessage());
        }
    }

    // ==========================================
    // 1. STATIC FILE HANDLER (MULTI-PAGE)
    // ==========================================

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path == null || path.equals("/")) {
                path = "/login.html";
            }

            File file = new File(WEB_ROOT + path).getCanonicalFile();
            File root = new File(WEB_ROOT).getCanonicalFile();

            if (!file.getPath().startsWith(root.getPath()) || !file.exists() || file.isDirectory()) {
                String response = "404 Page Not Found";
                exchange.sendResponseHeaders(404, response.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes());
                }
                return;
            }

            String contentType = getContentType(file.getName());
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, file.length());

            try (OutputStream os = exchange.getResponseBody(); FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = fis.read(buffer)) > 0) {
                    os.write(buffer, 0, count);
                }
            }
        }

        private String getContentType(String filename) {
            if (filename.endsWith(".html")) return "text/html; charset=utf-8";
            if (filename.endsWith(".css")) return "text/css; charset=utf-8";
            if (filename.endsWith(".js")) return "application/javascript; charset=utf-8";
            if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) return "image/jpeg";
            if (filename.endsWith(".png")) return "image/png";
            if (filename.endsWith(".svg")) return "image/svg+xml";
            if (filename.endsWith(".json")) return "application/json; charset=utf-8";
            return "application/octet-stream";
        }
    }

    // ==========================================
    // 2. REST API HANDLERS
    // ==========================================

    static class DashboardApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 204, "");
                return;
            }

            int waitingCount = manager.getNormalQueue().size() + manager.getPriorityQueue().size();
            int emergencyCount = 0;
            ServiceRequest[] pArr = manager.getPriorityQueue().toArray(ServiceRequest.class);
            for (ServiceRequest r : pArr) {
                if (r.getPriority() == PriorityLevel.EMERGENCY) emergencyCount++;
            }

            int inServiceCount = 0;
            Node<ServiceRequest> rNode = manager.getAllRequests().getHead();
            while (rNode != null) {
                if (rNode.data.getStatus() == ServiceStatus.IN_SERVICE) inServiceCount++;
                rNode = rNode.next;
            }

            int availableMech = 0, busyMech = 0;
            Mechanic[] mechs = manager.getActiveMechanicsArray();
            for (Mechanic m : mechs) {
                if (m.isAvailable()) availableMech++;
                else busyMech++;
            }

            boolean dbConnected = manager.getDatabaseManager().isConnected();

            StringBuilder json = new StringBuilder();
            json.append("{")
                .append("\"totalCustomers\":").append(manager.getCustomerList().size()).append(",")
                .append("\"totalVehicles\":").append(manager.getVehicleList().size()).append(",")
                .append("\"waitingVehicles\":").append(waitingCount).append(",")
                .append("\"normalQueueCount\":").append(manager.getNormalQueue().size()).append(",")
                .append("\"priorityQueueCount\":").append(manager.getPriorityQueue().size()).append(",")
                .append("\"emergencyCount\":").append(emergencyCount).append(",")
                .append("\"inServiceCount\":").append(inServiceCount).append(",")
                .append("\"completedToday\":").append(manager.getCompletedTodayCount()).append(",")
                .append("\"revenue\":").append(manager.getTodaysRevenue()).append(",")
                .append("\"availableMechanics\":").append(availableMech).append(",")
                .append("\"busyMechanics\":").append(busyMech).append(",")
                .append("\"databaseConnected\":").append(dbConnected)
                .append("}");

            sendJsonResponse(exchange, 200, json.toString());
        }
    }

    static class CustomersApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method)) {
                StringBuilder json = new StringBuilder("[");
                Node<Customer> curr = manager.getCustomerList().getHead();
                boolean first = true;
                while (curr != null) {
                    if (!first) json.append(",");
                    Customer c = curr.data;
                    json.append("{")
                        .append("\"customerId\":\"").append(escapeJson(c.getCustomerId())).append("\",")
                        .append("\"name\":\"").append(escapeJson(c.getName())).append("\",")
                        .append("\"phone\":\"").append(escapeJson(c.getPhone())).append("\",")
                        .append("\"email\":\"").append(escapeJson(c.getEmail())).append("\"")
                        .append("}");
                    first = false;
                    curr = curr.next;
                }
                json.append("]");
                sendJsonResponse(exchange, 200, json.toString());

            } else if ("POST".equalsIgnoreCase(method)) {
                Map<String, String> body = parseFormData(exchange);
                String id = body.get("customerId");
                String name = body.get("name");
                String phone = body.get("phone");
                String email = body.get("email");

                if (id == null || id.isEmpty() || name == null || name.isEmpty()) {
                    sendJsonResponse(exchange, 400, "{\"success\":false,\"error\":\"Customer ID and Name are required.\"}");
                    return;
                }

                manager.addCustomer(id, name, phone != null ? phone : "", email != null ? email : "");
                sendJsonResponse(exchange, 201, "{\"success\":true,\"message\":\"Customer registered successfully.\"}");
            }
        }
    }

    static class VehiclesApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method)) {
                StringBuilder json = new StringBuilder("[");
                Node<Vehicle> curr = manager.getVehicleList().getHead();
                boolean first = true;
                while (curr != null) {
                    if (!first) json.append(",");
                    Vehicle v = curr.data;
                    json.append("{")
                        .append("\"registrationNumber\":\"").append(escapeJson(v.getRegistrationNumber())).append("\",")
                        .append("\"customerId\":\"").append(escapeJson(v.getCustomerId())).append("\",")
                        .append("\"brand\":\"").append(escapeJson(v.getBrand())).append("\",")
                        .append("\"model\":\"").append(escapeJson(v.getModel())).append("\",")
                        .append("\"year\":").append(v.getYear()).append(",")
                        .append("\"fuelType\":\"").append(escapeJson(v.getFuelType())).append("\",")
                        .append("\"mileage\":").append(v.getMileage()).append(",")
                        .append("\"historyCount\":").append(v.getServiceHistory().size())
                        .append("}");
                    first = false;
                    curr = curr.next;
                }
                json.append("]");
                sendJsonResponse(exchange, 200, json.toString());

            } else if ("POST".equalsIgnoreCase(method)) {
                Map<String, String> body = parseFormData(exchange);
                String reg = body.get("registrationNumber");
                String custId = body.get("customerId");
                String brand = body.get("brand");
                String model = body.get("model");
                int year = parseInt(body.get("year"), 2022);
                String fuel = body.get("fuelType");
                int mileage = parseInt(body.get("mileage"), 20000);

                if (reg == null || custId == null || brand == null) {
                    sendJsonResponse(exchange, 400, "{\"success\":false,\"error\":\"Missing vehicle parameters.\"}");
                    return;
                }

                boolean registered = manager.registerVehicle(reg, custId, brand, model, year, fuel, mileage);
                if (registered) {
                    sendJsonResponse(exchange, 201, "{\"success\":true,\"message\":\"Vehicle registered in Linked List, BST, and MySQL!\"}");
                } else {
                    sendJsonResponse(exchange, 400, "{\"success\":false,\"error\":\"Vehicle registration failed (duplicate registration or unknown customer).\"}");
                }
            }
        }
    }

    static class RequestsApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method)) {
                StringBuilder json = new StringBuilder("[");
                Node<ServiceRequest> curr = manager.getAllRequests().getHead();
                boolean first = true;
                while (curr != null) {
                    if (!first) json.append(",");
                    ServiceRequest r = curr.data;
                    String mechName = r.getAssignedMechanic() != null ? r.getAssignedMechanic().getName() : "Unassigned";
                    json.append("{")
                        .append("\"serviceId\":\"").append(escapeJson(r.getServiceId())).append("\",")
                        .append("\"vehicleNumber\":\"").append(escapeJson(r.getVehicleNumber())).append("\",")
                        .append("\"serviceType\":\"").append(escapeJson(r.getServiceType())).append("\",")
                        .append("\"priority\":\"").append(escapeJson(r.getPriority().name())).append("\",")
                        .append("\"priorityRank\":").append(r.getPriority().getRank()).append(",")
                        .append("\"estimatedCost\":").append(r.getEstimatedCost()).append(",")
                        .append("\"status\":\"").append(escapeJson(r.getStatus().name())).append("\",")
                        .append("\"assignedMechanic\":\"").append(escapeJson(mechName)).append("\"")
                        .append("}");
                    first = false;
                    curr = curr.next;
                }
                json.append("]");
                sendJsonResponse(exchange, 200, json.toString());

            } else if ("POST".equalsIgnoreCase(method)) {
                Map<String, String> body = parseFormData(exchange);
                String reg = body.get("vehicleNumber");
                String serviceType = body.get("serviceType");
                String priorityStr = body.get("priority");
                double estCost = parseDouble(body.get("estimatedCost"), 2500.0);

                PriorityLevel priority = PriorityLevel.fromString(priorityStr);
                ServiceRequest req = manager.createServiceRequest(reg, serviceType, priority, estCost);

                if (req != null) {
                    sendJsonResponse(exchange, 201, "{\"success\":true,\"serviceId\":\"" + req.getServiceId() + "\",\"priority\":\"" + priority.name() + "\"}");
                } else {
                    sendJsonResponse(exchange, 400, "{\"success\":false,\"error\":\"Vehicle not found. Register vehicle first.\"}");
                }
            }
        }
    }

    static class DispatchApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }

            ServiceRequest dispatched = manager.processNextVehicle();
            if (dispatched == null) {
                sendJsonResponse(exchange, 200, "{\"success\":false,\"message\":\"No waiting vehicles in Priority or Normal queue.\"}");
                return;
            }

            String mech = dispatched.getAssignedMechanic() != null ? dispatched.getAssignedMechanic().getName() : "Pending";
            StringBuilder json = new StringBuilder();
            json.append("{")
                .append("\"success\":true,")
                .append("\"serviceId\":\"").append(escapeJson(dispatched.getServiceId())).append("\",")
                .append("\"vehicleNumber\":\"").append(escapeJson(dispatched.getVehicleNumber())).append("\",")
                .append("\"serviceType\":\"").append(escapeJson(dispatched.getServiceType())).append("\",")
                .append("\"priority\":\"").append(escapeJson(dispatched.getPriority().name())).append("\",")
                .append("\"status\":\"").append(escapeJson(dispatched.getStatus().name())).append("\",")
                .append("\"assignedMechanic\":\"").append(escapeJson(mech)).append("\"")
                .append("}");

            sendJsonResponse(exchange, 200, json.toString());
        }
    }

    static class CompleteServiceApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }

            Map<String, String> body = parseFormData(exchange);
            String serviceId = body.get("serviceId");
            double parts = parseDouble(body.get("partsCost"), 1000.0);
            double labour = parseDouble(body.get("labourCost"), 800.0);
            double discount = parseDouble(body.get("discount"), 0.0);

            Bill bill = manager.completeService(serviceId, parts, labour, discount);
            if (bill == null) {
                sendJsonResponse(exchange, 400, "{\"success\":false,\"error\":\"Service request not found or invalid.\"}");
                return;
            }

            StringBuilder json = new StringBuilder();
            json.append("{")
                .append("\"success\":true,")
                .append("\"invoiceId\":\"").append(escapeJson(bill.getInvoiceId())).append("\",")
                .append("\"vehicleNumber\":\"").append(escapeJson(bill.getVehicleNumber())).append("\",")
                .append("\"serviceId\":\"").append(escapeJson(bill.getServiceId())).append("\",")
                .append("\"totalAmount\":").append(bill.getTotalAmount()).append(",")
                .append("\"tax\":").append(bill.getTax())
                .append("}");

            sendJsonResponse(exchange, 200, json.toString());
        }
    }

    static class MechanicsApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method)) {
                StringBuilder json = new StringBuilder("[");
                Mechanic[] mechs = manager.getActiveMechanicsArray();
                for (int i = 0; i < mechs.length; i++) {
                    if (i > 0) json.append(",");
                    Mechanic m = mechs[i];
                    json.append("{")
                        .append("\"mechanicId\":\"").append(escapeJson(m.getMechanicId())).append("\",")
                        .append("\"name\":\"").append(escapeJson(m.getName())).append("\",")
                        .append("\"specialization\":\"").append(escapeJson(m.getSpecialization())).append("\",")
                        .append("\"available\":").append(m.isAvailable()).append(",")
                        .append("\"currentWorkload\":").append(m.getCurrentWorkload())
                        .append("}");
                }
                json.append("]");
                sendJsonResponse(exchange, 200, json.toString());

            } else if ("POST".equalsIgnoreCase(method)) {
                Map<String, String> body = parseFormData(exchange);
                String id = body.get("mechanicId");
                String name = body.get("name");
                String spec = body.get("specialization");

                if (id == null || name == null) {
                    sendJsonResponse(exchange, 400, "{\"success\":false,\"error\":\"Mechanic ID and name required.\"}");
                    return;
                }

                manager.addMechanic(new Mechanic(id, name, spec != null ? spec : "General", true, 0));
                sendJsonResponse(exchange, 201, "{\"success\":true,\"message\":\"Mechanic added successfully.\"}");
            }
        }
    }

    static class BillsApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            StringBuilder json = new StringBuilder("[");
            Node<Bill> curr = manager.getAllBills().getHead();
            boolean first = true;
            while (curr != null) {
                if (!first) json.append(",");
                Bill b = curr.data;
                json.append("{")
                    .append("\"invoiceId\":\"").append(escapeJson(b.getInvoiceId())).append("\",")
                    .append("\"vehicleNumber\":\"").append(escapeJson(b.getVehicleNumber())).append("\",")
                    .append("\"serviceId\":\"").append(escapeJson(b.getServiceId())).append("\",")
                    .append("\"serviceType\":\"").append(escapeJson(b.getServiceType())).append("\",")
                    .append("\"serviceCharge\":").append(b.getServiceCharge()).append(",")
                    .append("\"partsCost\":").append(b.getPartsCost()).append(",")
                    .append("\"labourCost\":").append(b.getLabourCost()).append(",")
                    .append("\"discount\":").append(b.getDiscount()).append(",")
                    .append("\"tax\":").append(b.getTax()).append(",")
                    .append("\"totalAmount\":").append(b.getTotalAmount())
                    .append("}");
                first = false;
                curr = curr.next;
            }
            json.append("]");
            sendJsonResponse(exchange, 200, json.toString());
        }
    }

    static class StackApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            ServiceRecord[] records = manager.getCompletedServiceStack().toArray(ServiceRecord.class);
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < records.length; i++) {
                if (i > 0) json.append(",");
                ServiceRecord r = records[i];
                json.append("{")
                    .append("\"serviceId\":\"").append(escapeJson(r.getServiceId())).append("\",")
                    .append("\"date\":\"").append(escapeJson(r.getDate())).append("\",")
                    .append("\"serviceType\":\"").append(escapeJson(r.getServiceType())).append("\",")
                    .append("\"mechanicName\":\"").append(escapeJson(r.getMechanicName())).append("\",")
                    .append("\"cost\":").append(r.getCost()).append(",")
                    .append("\"status\":\"").append(escapeJson(r.getStatus())).append("\"")
                    .append("}");
            }
            json.append("]");
            sendJsonResponse(exchange, 200, json.toString());
        }
    }

    static class LinearSearchApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            String query = getQueryParam(exchange.getRequestURI().getQuery(), "q");
            LinearSearch.SearchResult<Vehicle> res = manager.searchVehicleLinear(query);
            StringBuilder json = new StringBuilder();
            json.append("{")
                .append("\"query\":\"").append(escapeJson(query != null ? query : "")).append("\",")
                .append("\"found\":").append(res.found).append(",")
                .append("\"comparisons\":").append(res.comparisons).append(",")
                .append("\"index\":").append(res.index);
            if (res.found && res.item != null) {
                json.append(",\"vehicle\":{")
                    .append("\"reg\":\"").append(escapeJson(res.item.getRegistrationNumber())).append("\",")
                    .append("\"brand\":\"").append(escapeJson(res.item.getBrand())).append("\",")
                    .append("\"model\":\"").append(escapeJson(res.item.getModel())).append("\"")
                    .append("}");
            }
            json.append("}");
            sendJsonResponse(exchange, 200, json.toString());
        }
    }

    static class BinarySearchApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            String query = getQueryParam(exchange.getRequestURI().getQuery(), "q");
            BinarySearch.SearchResult res = manager.searchVehicleBinary(query);
            StringBuilder json = new StringBuilder();
            json.append("{")
                .append("\"query\":\"").append(escapeJson(query != null ? query : "")).append("\",")
                .append("\"found\":").append(res.found).append(",")
                .append("\"probes\":").append(res.comparisons).append(",")
                .append("\"index\":").append(res.index);
            if (res.found && res.vehicle != null) {
                json.append(",\"vehicle\":{")
                    .append("\"reg\":\"").append(escapeJson(res.vehicle.getRegistrationNumber())).append("\",")
                    .append("\"brand\":\"").append(escapeJson(res.vehicle.getBrand())).append("\",")
                    .append("\"model\":\"").append(escapeJson(res.vehicle.getModel())).append("\"")
                    .append("}");
            }
            json.append("}");
            sendJsonResponse(exchange, 200, json.toString());
        }
    }

    static class BSTSearchApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            String query = getQueryParam(exchange.getRequestURI().getQuery(), "q");
            SearchResult res = manager.searchVehicleBST(query);
            StringBuilder json = new StringBuilder();
            boolean found = res.vehicle != null;
            json.append("{")
                .append("\"query\":\"").append(escapeJson(query != null ? query : "")).append("\",")
                .append("\"found\":").append(found).append(",")
                .append("\"comparisons\":").append(res.comparisons);
            if (found) {
                json.append(",\"vehicle\":{")
                    .append("\"reg\":\"").append(escapeJson(res.vehicle.getRegistrationNumber())).append("\",")
                    .append("\"brand\":\"").append(escapeJson(res.vehicle.getBrand())).append("\",")
                    .append("\"model\":\"").append(escapeJson(res.vehicle.getModel())).append("\"")
                    .append("}");
            }
            json.append("}");
            sendJsonResponse(exchange, 200, json.toString());
        }
    }

    static class SortApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            Vehicle[] arr = manager.getVehicleList().toArray(Vehicle.class);
            InsertionSort.sortVehiclesByRegNumber(arr, false);
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < arr.length; i++) {
                if (i > 0) json.append(",");
                json.append("{")
                    .append("\"reg\":\"").append(escapeJson(arr[i].getRegistrationNumber())).append("\",")
                    .append("\"brand\":\"").append(escapeJson(arr[i].getBrand())).append("\",")
                    .append("\"model\":\"").append(escapeJson(arr[i].getModel())).append("\"")
                    .append("}");
            }
            json.append("]");
            sendJsonResponse(exchange, 200, json.toString());
        }
    }

    static class DbStatusApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            boolean conn = manager.getDatabaseManager().isConnected();
            String json = "{\"connected\":" + conn + ",\"database\":\"car_service_db\",\"user\":\"root\",\"host\":\"localhost:3306\"}";
            sendJsonResponse(exchange, 200, json);
        }
    }

    static class LoginApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORS(exchange);
            String method = exchange.getRequestMethod();
            if ("OPTIONS".equalsIgnoreCase(method)) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            if (!"POST".equalsIgnoreCase(method)) {
                sendJsonResponse(exchange, 405, "{\"success\":false,\"error\":\"Method not allowed\"}");
                return;
            }

            Map<String, String> params = parseFormData(exchange);
            String username = params.getOrDefault("username", "").trim().toLowerCase();
            String password = params.getOrDefault("password", "").trim();

            if ("admin".equals(username) && "admin123".equals(password)) {
                sendJsonResponse(exchange, 200,
                        "{\"success\":true,\"username\":\"admin\",\"role\":\"Workshop Admin\",\"displayName\":\"Admin\"}");
            } else if ("advisor".equals(username) && "advisor123".equals(password)) {
                sendJsonResponse(exchange, 200,
                        "{\"success\":true,\"username\":\"advisor\",\"role\":\"Service Advisor\",\"displayName\":\"Service Advisor\"}");
            } else {
                sendJsonResponse(exchange, 401,
                        "{\"success\":false,\"error\":\"Invalid username or password.\"}");
            }
        }
    }

    // ==========================================
    // UTILITY METHODS
    // ==========================================

    private static void setCORS(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void sendJsonResponse(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendResponse(HttpExchange exchange, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> parseFormData(HttpExchange exchange) throws IOException {
        Map<String, String> map = new HashMap<>();
        InputStream is = exchange.getRequestBody();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        int len;
        while ((len = is.read(buf)) != -1) {
            baos.write(buf, 0, len);
        }
        String body = baos.toString(StandardCharsets.UTF_8);

        // Check if JSON body
        if (body.trim().startsWith("{") && body.trim().endsWith("}")) {
            return parseSimpleJson(body);
        }

        // Form URL-encoded
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=");
            if (kv.length == 2) {
                String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
                String v = URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }

    private static Map<String, String> parseSimpleJson(String json) {
        Map<String, String> map = new HashMap<>();
        String trimmed = json.trim().replaceAll("[{}\"]", "");
        String[] pairs = trimmed.split(",");
        for (String pair : pairs) {
            String[] kv = pair.split(":");
            if (kv.length == 2) {
                map.put(kv[0].trim(), kv[1].trim());
            }
        }
        return map;
    }

    private static String getQueryParam(String query, String param) {
        if (query == null) return null;
        String[] pairs = query.split("&");
        for (String p : pairs) {
            String[] kv = p.split("=");
            if (kv.length == 2 && kv[0].equalsIgnoreCase(param)) {
                return URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    private static double parseDouble(String s, double def) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return def;
        }
    }
}
