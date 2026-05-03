import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Custom Exception Classes
class EventManagementException extends Exception {
    public EventManagementException(String message) {
        super(message);
    }
}

class EventNotFoundException extends EventManagementException {
    public EventNotFoundException(String message) {
        super(message);
    }
}

class EventNotApprovedException extends EventManagementException {
    public EventNotApprovedException(String message) {
        super(message);
    }
}

class NoSeatsAvailableException extends EventManagementException {
    public NoSeatsAvailableException(String message) {
        super(message);
    }
}

class AlreadyRegisteredException extends EventManagementException {
    public AlreadyRegisteredException(String message) {
        super(message);
    }
}

class InvalidInputException extends EventManagementException {
    public InvalidInputException(String message) {
        super(message);
    }
}

class DuplicateEventException extends EventManagementException {
    public DuplicateEventException(String message) {
        super(message);
    }
}

class ConflictException extends EventManagementException {
    public ConflictException(String message) {
        super(message);
    }
}

class PaymentFailedException extends EventManagementException {
    public PaymentFailedException(String message) {
        super(message);
    }
}

// Entity Classes
class Student {
    int id;
    String name;
    String department;
    List<Payment> paymentHistory;
    
    public Student(int id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.paymentHistory = new ArrayList<>();
    }
}

class Faculty {
    int id;
    String name;
    String department;
    double totalEarnings;
    
    public Faculty(int id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.totalEarnings = 0.0;
    }
}

class Event {
    int id;
    String name;
    String time;
    String venue;
    int totalSeats;
    int availableSeats;
    String status;
    int facultyId;
    String approvedBy;
    double registrationFee;
    
    public Event(int id, String name, String time, String venue, 
        int totalSeats, int facultyId, double registrationFee) {
        this.id = id;
        this.name = name;
        this.time = time;
        this.venue = venue;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
        this.status = "PENDING";
        this.facultyId = facultyId;
        this.registrationFee = registrationFee;
    }
}

class Registration {
    String registrationId;
    int eventId;
    int studentId;
    String feedback;
    int rating;
    double amountPaid;
    String paymentStatus;
    String paymentMethod;
    LocalDateTime registrationDate;
    
    public Registration(String registrationId, int eventId, 
        int studentId, double amountPaid, String paymentMethod) {
        this.registrationId = registrationId;
        this.eventId = eventId;
        this.studentId = studentId;
        this.amountPaid = amountPaid;
        this.paymentStatus = "COMPLETED";
        this.paymentMethod = paymentMethod;
        this.registrationDate = LocalDateTime.now();
    }
}

class Payment {
    String paymentId;
    int studentId;
    int eventId;
    double amount;
    LocalDateTime paymentDate;
    String paymentMethod;
    String transactionId;
    
    public Payment(String paymentId, int studentId, int eventId, 
        double amount, String paymentMethod) {
        this.paymentId = paymentId;
        this.studentId = studentId;
        this.eventId = eventId;
        this.amount = amount;
        this.paymentDate = LocalDateTime.now();
        this.paymentMethod = paymentMethod;
        this.transactionId = "TXN" + System.currentTimeMillis();
    }
}

class ChatMessage {
    String message;
    String sender;
    LocalDateTime timestamp;
    
    public ChatMessage(String message, String sender) {
        this.message = message;
        this.sender = sender;
        this.timestamp = LocalDateTime.now();
    }
}

// Main System Class
public class EventManagementSystem {
    private static Map<Integer, Student> students = new HashMap<>();
    private static Map<Integer, Faculty> faculties = new HashMap<>();
    private static Map<Integer, Event> events = new HashMap<>();
    private static List<Registration> registrations = new ArrayList<>();
    private static List<Payment> payments = new ArrayList<>();
    private static List<ChatMessage> chatHistory = new ArrayList<>();
    private static Scanner sc = new Scanner(System.in);
    private static int registrationCounter = 100;
    private static int paymentCounter = 1000;
    
    // Predefined venues and coordinators for conflict checking
    private static final List<String> AVAILABLE_VENUES = Arrays.asList(
        "Main Auditorium", "Seminar Hall", "Conference Room", 
        "Open Ground", "Lecture Hall", "Lab Complex"
    );
    
    private static final List<String> AVAILABLE_COORDINATORS = Arrays.asList(
        "Dr. Sharma", "Dr. Patel", "Dr. Kumar", "Dr. Singh", 
        "Dr. Reddy", "Dr. Gupta", "Dr. Mehta"
    );
    
    // Payment methods
    private static final List<String> PAYMENT_METHODS = Arrays.asList(
        "Credit Card", "Debit Card", "UPI", "Net Banking", "Cash"
    );

    public static void main(String[] args) {
        while (true) {
            try {
                System.out.println("\n╔═══════════════════════════════════════╗");
                System.out.println("║     EVENT MANAGEMENT SYSTEM          ║");
                System.out.println("╚═══════════════════════════════════════╝");
                System.out.println("1. Student Login");
                System.out.println("2. Faculty Login");
                System.out.println("3. Admin Login");
                System.out.println("4. Exit");
                System.out.print("Choose option: ");
                
                int choice = getValidatedIntInput();
                
                switch (choice) {
                    case 1:
                        studentLogin();
                        break;
                    case 2:
                        facultyLogin();
                        break;
                    case 3:
                        adminLogin();
                        break;
                    case 4:
                        System.out.println("Thank you for using the system!");
                        System.exit(0);
                        break;
                    default:
                        System.out.println("Invalid option! Please choose 1-4.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Please enter a valid number!");
                sc.nextLine();
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
                sc.nextLine();
            }
        }
    }

    private static int getValidatedIntInput() {
        while (true) {
            try {
                int value = sc.nextInt();
                sc.nextLine();
                return value;
            } catch (InputMismatchException e) {
                System.out.print("Invalid input! Please enter a number: ");
                sc.nextLine();
            }
        }
    }

    private static int getValidatedIntInput(String prompt, int min, int max) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = sc.nextInt();
                sc.nextLine();
                if (value < min || value > max) {
                    System.out.println("Please enter a number between " + min + " and " + max);
                    continue;
                }
                return value;
            } catch (InputMismatchException e) {
                System.out.print("Invalid input! Please enter a number: ");
                sc.nextLine();
            }
        }
    }

    private static double getValidatedDoubleInput(String prompt, double min, double max) {
        while (true) {
            try {
                System.out.print(prompt);
                double value = sc.nextDouble();
                sc.nextLine();
                if (value < min || value > max) {
                    System.out.println("Please enter an amount between ₹" + min + " and ₹" + max);
                    continue;
                }
                return value;
            } catch (InputMismatchException e) {
                System.out.print("Invalid input! Please enter a valid amount: ");
                sc.nextLine();
            }
        }
    }

    private static void studentLogin() {
        try {
            System.out.print("Enter Student ID: ");
            int id = getValidatedIntInput();
            
            Student student = students.get(id);
            
            if (student == null) {
                System.out.print("Enter Student Name: ");
                String name = sc.nextLine();
                if (name.trim().isEmpty()) {
                    throw new InvalidInputException("Name cannot be empty!");
                }
                System.out.print("Enter Department: ");
                String dept = sc.nextLine();
                if (dept.trim().isEmpty()) {
                    throw new InvalidInputException("Department cannot be empty!");
                }
                student = new Student(id, name, dept);
                students.put(id, student);
                System.out.println("✓ New student account created successfully!");
            }
            
            studentDashboard(student);
        } catch (InvalidInputException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error during student login: " + e.getMessage());
        }
    }

    private static void studentDashboard(Student student) {
        while (true) {
            try {
                System.out.println("\n╔═══════════════════════════════════════╗");
                System.out.println("║        STUDENT DASHBOARD             ║");
                System.out.println("╚═══════════════════════════════════════╝");
                System.out.println("Welcome: " + student.name + " (" + student.department + " Department)");
                System.out.println("─────────────────────────────────────────");
                System.out.println("1. View Available Events");
                System.out.println("2. Register for Event (with Payment)");
                System.out.println("3. Provide Feedback");
                System.out.println("4. View My Registrations");
                System.out.println("5. View Payment History");
                System.out.println("6. AI Assistant Chatbot");
                System.out.println("7. Logout");
                System.out.print("Choose option: ");
                
                int choice = getValidatedIntInput();
                
                switch (choice) {
                    case 1:
                        viewAvailableEvents();
                        break;
                    case 2:
                        registerForEventWithPayment(student);
                        break;
                    case 3:
                        provideFeedback(student);
                        break;
                    case 4:
                        viewMyRegistrations(student);
                        break;
                    case 5:
                        viewPaymentHistory(student);
                        break;
                    case 6:
                        aiAssistantChatbot(student);
                        break;
                    case 7:
                        return;
                    default:
                        System.out.println("Invalid option! Please choose 1-7.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void viewAvailableEvents() {
        try {
            System.out.println("\n╔═══════════════════════════════════════╗");
            System.out.println("║        AVAILABLE EVENTS              ║");
            System.out.println("╚═══════════════════════════════════════╝");
            boolean found = false;
            for (Event event : events.values()) {
                if ("APPROVED".equals(event.status) && event.availableSeats > 0) {
                    System.out.println("Event ID: " + event.id);
                    System.out.println("Event Name: " + event.name);
                    System.out.println("Venue: " + event.venue);
                    System.out.println("Time: " + event.time);
                    System.out.println("Seats Available: " + event.availableSeats + "/" + event.totalSeats);
                    System.out.println("Registration Fee: ₹" + String.format("%.2f", event.registrationFee));
                    System.out.println("─────────────────────────────────────────");
                    found = true;
                }
            }
            if (!found) {
                System.out.println("No events available at the moment.");
            }
        } catch (Exception e) {
            System.out.println("Error viewing events: " + e.getMessage());
        }
    }

    private static void registerForEventWithPayment(Student student) {
        try {
            System.out.print("Enter Event ID to Register: ");
            int eventId = getValidatedIntInput();
            
            Event event = events.get(eventId);
            
            if (event == null) {
                throw new EventNotFoundException("Event not found with ID: "+eventId);
            }
            
            if (!"APPROVED".equals(event.status)) {
                throw new EventNotApprovedException("Event is not approved yet! Please wait for admin approval.");
            }
            
            if (event.availableSeats <= 0) {
                throw new NoSeatsAvailableException("No seats available for this event!");
            }
            
            // Check if already registered
            for (Registration reg : registrations) {
                if (reg.eventId == eventId && reg.studentId == student.id) {
                    throw new AlreadyRegisteredException("You are already registered for this event!");
                }
            }
            
            // Display event details
            System.out.println("\n╔═══════════════════════════════════════╗");
            System.out.println("║        EVENT DETAILS                 ║");
            System.out.println("╚═══════════════════════════════════════╝");
            System.out.println("Event Name: " + event.name);
            System.out.println("Venue: " + event.venue);
            System.out.println("Time: " + event.time);
            System.out.println("Registration Fee: ₹" + String.format("%.2f", event.registrationFee));
            System.out.println("─────────────────────────────────────────");
            
            // Select payment method
            System.out.println("\nSelect Payment Method:");
            for (int i = 0; i < PAYMENT_METHODS.size(); i++) {
                System.out.println((i+1) + ". " + PAYMENT_METHODS.get(i));
            }
            int paymentChoice = getValidatedIntInput("Choose payment method (1-" + PAYMENT_METHODS.size() + "): ", 
                                                      1, PAYMENT_METHODS.size());
            String paymentMethod = PAYMENT_METHODS.get(paymentChoice - 1);
            
            // Process payment
            System.out.println("\n╔═══════════════════════════════════════╗");
            System.out.println("║        PAYMENT PROCESSING            ║");
            System.out.println("╚═══════════════════════════════════════╝");
            System.out.print("Processing payment of ₹" + String.format("%.2f", event.registrationFee) + "...");
            Thread.sleep(1000); // Simulate payment processing
            System.out.println(" ✓");
            
            // Create payment record
            paymentCounter++;
            String paymentId = "PAY" + paymentCounter;
            Payment payment = new Payment(paymentId, student.id, eventId, event.registrationFee, paymentMethod);
            payments.add(payment);
            student.paymentHistory.add(payment);
            
            // Update faculty earnings
            Faculty faculty = faculties.get(event.facultyId);
            if (faculty != null) {
                faculty.totalEarnings += event.registrationFee;
            }
            
            // Create registration
            registrationCounter++;
            String regId = "REG" + registrationCounter;
            Registration registration = new Registration(regId, eventId, student.id, event.registrationFee, paymentMethod);
            registrations.add(registration);
            
            // Update seats
            event.availableSeats--;
            
            // Generate receipt
            System.out.println("\n╔═══════════════════════════════════════╗");
            System.out.println("║     ✓ REGISTRATION SUCCESSFUL!       ║");
            System.out.println("╚═══════════════════════════════════════╝");
            System.out.println("Registration ID: " + regId);
            System.out.println("Payment ID: " + paymentId);
            System.out.println("Transaction ID: " + payment.transactionId);
            System.out.println("Amount Paid: ₹" + String.format("%.2f", event.registrationFee));
            System.out.println("Payment Method: " + paymentMethod);
            System.out.println("Payment Date: " + payment.paymentDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
            System.out.println("\nEvent Details:");
            System.out.println("  Event: " + event.name);
            System.out.println("  Venue: " + event.venue);
            System.out.println("  Time: " + event.time);
            System.out.println("\nThank you for registering! A confirmation has been sent to your email.");
            System.out.println("═══════════════════════════════════════════");
            
        } catch (EventNotFoundException | EventNotApprovedException | NoSeatsAvailableException | AlreadyRegisteredException e) {
            System.out.println("\n❌ Registration Failed: " + e.getMessage());
        } catch (InterruptedException e) {
            System.out.println("\n❌ Payment processing interrupted!");
        } catch (Exception e) {
            System.out.println("\n❌ Unexpected error during registration: " + e.getMessage());
        }
    }

    private static void viewPaymentHistory(Student student) {
        try {
            System.out.println("\n╔═══════════════════════════════════════╗");
            System.out.println("║        PAYMENT HISTORY               ║");
            System.out.println("╚═══════════════════════════════════════╝");
            
            if (student.paymentHistory.isEmpty()) {
                System.out.println("No payment records found.");
                return;
            }
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            double totalSpent = 0;
            
            System.out.println("Payment History for: " + student.name + " (ID: " + student.id + ")");
            System.out.println("─────────────────────────────────────────");
            
            for (Payment payment : student.paymentHistory) {
                Event event = events.get(payment.eventId);
                System.out.println("Payment ID: " + payment.paymentId);
                System.out.println("Transaction ID: " + payment.transactionId);
                System.out.println("Event: " + (event != null ? event.name : "Unknown"));
                System.out.println("Amount: ₹" + String.format("%.2f", payment.amount));
                System.out.println("Date: " + payment.paymentDate.format(formatter));
                System.out.println("Method: " + payment.paymentMethod);
                System.out.println("─────────────────────────────────────────");
                totalSpent += payment.amount;
            }
            
            System.out.println("Total Amount Spent: ₹" + String.format("%.2f", totalSpent));
            System.out.println("Total Payments Made: " + student.paymentHistory.size());
            
        } catch (Exception e) {
            System.out.println("Error viewing payment history: " + e.getMessage());
        }
    }

    private static void aiAssistantChatbot(Student student) {
        System.out.println("\n╔═══════════════════════════════════════╗");
        System.out.println("║     🤖 AI ASSISTANT CHATBOT          ║");
        System.out.println("╚═══════════════════════════════════════╝");
        System.out.println("Hello " + student.name + "! I'm your AI Assistant.");
        System.out.println("Ask me anything about events, registration, or payments.");
        System.out.println("Type 'exit' to end chat.\n");
        
        while (true) {
            System.out.print("You: ");
            String query = sc.nextLine().toLowerCase();
            
            if (query.equals("exit")) {
                System.out.println("🤖 Assistant: Goodbye! Have a great day!");
                break;
            }
            
            String response = getAIResponse(query, student);
            System.out.println("🤖 Assistant: " + response);
            
            // Store chat history
            chatHistory.add(new ChatMessage(query, "Student"));
            chatHistory.add(new ChatMessage(response, "Assistant"));
        }
    }

    private static String getAIResponse(String query, Student student) {
        // Event-related queries
        if (query.contains("event") && (query.contains("available") || query.contains("list"))) {
            long availableEvents = events.values().stream()
                .filter(e -> "APPROVED".equals(e.status) && e.availableSeats > 0)
                .count();
            return "There are " + availableEvents + " events currently available. Use option 1 to view details!";
        }
        
        if (query.contains("register") || query.contains("registration")) {
            return "To register for an event:\n1. View available events (option 1)\n2. Note the Event ID\n3. Select register (option 2)\n4. Enter Event ID\n5. Choose payment method\n6. Complete payment";
        }
        
        if (query.contains("fee") || query.contains("price") || query.contains("cost")) {
            return "Registration fees vary by event (₹0 - ₹5000). Check event details using option 1 to see the fee for each event.";
        }
        
        if (query.contains("payment") || query.contains("paid")) {
            long paidEvents = student.paymentHistory.size();
            double totalSpent = student.paymentHistory.stream().mapToDouble(p -> p.amount).sum();
            return "You have made " + paidEvents + " payment(s). Total spent: ₹" + 
                   String.format("%.2f", totalSpent) + ". Use option 5 to view detailed payment history.";
        }
        
        if (query.contains("feedback")) {
            return "You can provide feedback for events you've registered for using option 3. Your feedback helps improve future events!";
        }
        
        if (query.contains("how") && query.contains("pay")) {
            return "We accept multiple payment methods:\n- Credit Card\n- Debit Card\n- UPI\n- Net Banking\n- Cash (at venue)";
        }
        
        if (query.contains("receipt")) {
            return "After successful registration, you'll receive a receipt with Registration ID, Payment ID, and Transaction ID. You can view all registrations using option 4.";
        }
        
        if (query.contains("help")) {
            return "I can help you with:\n- Event availability\n- Registration process\n- Payment methods\n- Feedback submission\n- Your registration status\n- Payment history\nJust ask me anything!";
        }
        
        if (query.contains("hello") || query.contains("hi")) {
            return "Hello! How can I help you with events today?";
        }
        
        if (query.contains("thank")) {
            return "You're welcome! Is there anything else I can help you with?";
        }
        
        // Default response
        return "I'm not sure about that. Try asking about events, registration, payments, or feedback!";
    }

    private static void provideFeedback(Student student) {
        try {
            System.out.print("Enter Event ID for feedback: ");
            int eventId = getValidatedIntInput();
            
            // Check if student registered for this event
            Registration studentReg = null;
            for (Registration reg : registrations) {
                if (reg.eventId == eventId && reg.studentId == student.id) {
                    studentReg = reg;
                    break;
                }
            }
            
            if (studentReg == null) {
                throw new EventNotFoundException("You haven't registered for this event!");
            }
            
            if (studentReg.feedback != null) {
                throw new AlreadyRegisteredException("You have already provided feedback for this event!");
            }
            
            System.out.println("\nEVENT COMPLETED");
            int rating = getValidatedIntInput("Rating (1-5): ", 1, 5);
            System.out.print("Comments: ");
            String comments = sc.nextLine();
            
            if (comments.trim().isEmpty()) {
                throw new InvalidInputException("Feedback comments cannot be empty!");
            }
            
            studentReg.rating = rating;
            studentReg.feedback = comments;
            
            System.out.println("\n✓ Feedback submitted successfully!");
            System.out.println("Thank you for your participation.");
            
        } catch (EventNotFoundException e) {
            System.out.println("Feedback Failed: " + e.getMessage());
        } catch (AlreadyRegisteredException e) {
            System.out.println("Feedback Failed: " + e.getMessage());
        } catch (InvalidInputException e) {
            System.out.println("Feedback Failed: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
        }
    }

    private static void viewMyRegistrations(Student student) {
        try {
            System.out.println("\n╔═══════════════════════════════════════╗");
            System.out.println("║        MY REGISTRATIONS              ║");
            System.out.println("╚═══════════════════════════════════════╝");
            boolean found = false;
            
            for (Registration reg : registrations) {
                if (reg.studentId == student.id) {
                    Event event = events.get(reg.eventId);
                    if (event == null) {
                        continue;
                    }
                    System.out.println("Registration ID: " + reg.registrationId);
                    System.out.println("Event: " + event.name + " (ID: " + event.id + ")");
                    System.out.println("Venue: " + event.venue);
                    System.out.println("Time: " + event.time);
                    System.out.println("Amount Paid: ₹" + String.format("%.2f", reg.amountPaid));
                    System.out.println("Payment Method: " + reg.paymentMethod);
                    System.out.println("Registration Date: " + reg.registrationDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
                    if (reg.feedback != null) {
                        System.out.println("Feedback: Given (Rating: " + reg.rating + "/5)");
                        System.out.println("Comments: " + reg.feedback);
                    } else {
                        System.out.println("Feedback: Pending");
                    }
                    System.out.println("─────────────────────────────────────────");
                    found = true;
                }
            }
            if (!found) {
                System.out.println("You haven't registered for any events yet.");
            }
        } catch (Exception e) {
            System.out.println("Error viewing registrations: " + e.getMessage());
        }
    }

    private static void facultyLogin() {
        try {
            System.out.print("Enter Faculty ID: ");
            int id = getValidatedIntInput();
            
            Faculty faculty = faculties.get(id);
            
            if (faculty == null) {
                System.out.print("Enter Faculty Name: ");
                String name = sc.nextLine();
                if (name.trim().isEmpty()) {
                    throw new InvalidInputException("Name cannot be empty!");
                }
                System.out.print("Enter Department: ");
                String dept = sc.nextLine();
                if (dept.trim().isEmpty()) {
                    throw new InvalidInputException("Department cannot be empty!");
                }
                faculty = new Faculty(id, name, dept);
                faculties.put(id, faculty);
                System.out.println("New faculty account created successfully!");
            }
            
            facultyDashboard(faculty);
        } catch (InvalidInputException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error during faculty login: " + e.getMessage());
        }
    }

    private static void facultyDashboard(Faculty faculty) {
        while (true) {
            try {
                System.out.println("\n╔═══════════════════════════════════════╗");
                System.out.println("║        FACULTY DASHBOARD             ║");
                System.out.println("╚═══════════════════════════════════════╝");
                System.out.println("Welcome: Dr. " + faculty.name + " (" + faculty.department + " Department)");
                System.out.println("💰 Total Earnings: ₹" + String.format("%.2f", faculty.totalEarnings));
                System.out.println("─────────────────────────────────────────");
                System.out.println("1. Create Event (with Registration Fee)");
                System.out.println("2. View My Events");
                System.out.println("3. View Registered Students");
                System.out.println("4. View Earnings Report");
                System.out.println("5. Logout");
                System.out.print("Choose option: ");
                
                int choice = getValidatedIntInput();
                
                switch (choice) {
                    case 1:
                        createEventWithConflictCheck(faculty);
                        break;
                    case 2:
                        viewFacultyEvents(faculty);
                        break;
                    case 3:
                        viewRegisteredStudents(faculty);
                        break;
                    case 4:
                        viewEarningsReport(faculty);
                        break;
                    case 5:
                        return;
                    default:
                        System.out.println("Invalid option! Please choose 1-5.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void createEventWithConflictCheck(Faculty faculty) {
        try {
            System.out.print("Enter Event ID: ");
            int id = getValidatedIntInput();
            
            // Check if event ID already exists
            if (events.containsKey(id)) {
                throw new DuplicateEventException("Event ID already exists! ID: " + id);
            }
            
            System.out.print("Enter Event Name: ");
            String name = sc.nextLine();
            if (name.trim().isEmpty()) {
                throw new InvalidInputException("Event name cannot be empty!");
            }
            
            System.out.print("Enter Event Time (e.g., 10:00 AM - 1:00 PM): ");
            String time = sc.nextLine();
            if (time.trim().isEmpty()) {
                throw new InvalidInputException("Event time cannot be empty!");
            }
            
            // Show available venues
            System.out.println("\nAvailable Venues:");
            for (int i = 0; i < AVAILABLE_VENUES.size(); i++) {
                System.out.println((i+1) + ". " + AVAILABLE_VENUES.get(i));
            }
            int venueChoice = getValidatedIntInput("Select Venue (1-" + AVAILABLE_VENUES.size() + "): ", 1, AVAILABLE_VENUES.size());
            String venue = AVAILABLE_VENUES.get(venueChoice - 1);
            
            int seats = getValidatedIntInput("Enter Total Seats: ", 1, 1000);
            
            // Set registration fee
            double registrationFee = getValidatedDoubleInput("Enter Registration Fee (₹0 - ₹5000): ", 0, 5000);
            
            // Perform conflict checking
            System.out.println("\n=========================================");
            System.out.println("Checking for scheduling conflicts...");
            System.out.println("=========================================");
            
            List<String> conflicts = new ArrayList<>();
            List<String> suggestions = new ArrayList<>();
            
            // Check venue conflicts
            boolean venueConflict = checkVenueConflict(venue, time);
            if (venueConflict) {
                conflicts.add("Venue Conflict Detected!");
                System.out.println("❌ " + venue + " is already booked during this time slot.");
                suggestAlternativeVenues(time, suggestions);
            } else {
                System.out.println("✓ Venue available: " + venue);
            }
            
            // Check faculty coordinator conflict
            boolean coordinatorConflict = checkCoordinatorConflict(faculty.name, time);
            if (coordinatorConflict) {
                conflicts.add("Coordinator Conflict Detected!");
                System.out.println("❌ Dr. " + faculty.name + " is already managing another event.");
                suggestCoCoordinator(suggestions);
            } else {
                System.out.println("✓ Dr. " + faculty.name + " is available");
            }
            
            // If conflicts found, show suggestions
            if (!conflicts.isEmpty()) {
                System.out.println("\n=========================================");
                System.out.println("Suggested Alternatives:");
                System.out.println("=========================================");
                for (String suggestion : suggestions) {
                    System.out.println("✓ " + suggestion);
                }
                
                System.out.print("\nDo you still want to create this event with conflicts? (yes/no): ");
                String proceed = sc.nextLine();
                
                if (!proceed.equalsIgnoreCase("yes")) {
                    System.out.println("Event creation cancelled.");
                    return;
                }
                System.out.println("\n⚠️  Event created with conflicts. Admin approval required.");
            } else {
                System.out.println("\n✓ No conflicts detected! Event can be created.");
            }
            
            // Create the event
            Event event = new Event(id, name, time, venue, seats, faculty.id, registrationFee);
            events.put(id, event);
            
            System.out.println("\n╔═══════════════════════════════════════╗");
            System.out.println("║     EVENT CREATED SUCCESSFULLY!      ║");
            System.out.println("╚═══════════════════════════════════════╝");
            System.out.println("Event ID: " + id);
            System.out.println("Event Name: " + name);
            System.out.println("Venue: " + venue);
            System.out.println("Time: " + time);
            System.out.println("Registration Fee: ₹" + String.format("%.2f", registrationFee));
            System.out.println("Status: PENDING (Waiting for admin approval)");
            System.out.println("=========================================");
            
            if (!conflicts.isEmpty()) {
                System.out.println("⚠️  Note: Conflicts detected! Admin will review this event.");
            }
            
        } catch (DuplicateEventException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (InvalidInputException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error creating event: " + e.getMessage());
        }
    }

    private static boolean checkVenueConflict(String venue, String time) {
        try {
            for (Event event : events.values()) {
                if ("APPROVED".equals(event.status) || "PENDING".equals(event.status)) {
                    if (event.venue.equals(venue) && event.time.equals(time)) {
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error checking venue conflict: " + e.getMessage());
        }
        return false;
    }

    private static boolean checkCoordinatorConflict(String facultyName, String time) {
        try {
            for (Event event : events.values()) {
                if ("APPROVED".equals(event.status) || "PENDING".equals(event.status)) {
                    Faculty faculty = faculties.get(event.facultyId);
                    if (faculty != null && faculty.name.equals(facultyName) && event.time.equals(time)) {
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error checking coordinator conflict: " + e.getMessage());
        }
        return false;
    }

    private static void suggestAlternativeVenues(String time, List<String> suggestions) {
        try {
            suggestions.add("Alternative Venues available at " + time + ":");
            int count = 0;
            for (String venue : AVAILABLE_VENUES) {
                if (!checkVenueConflict(venue, time) && count < 3) {
                    suggestions.add("  • " + venue);
                    count++;
                }
            }
            if (count == 0) {
                suggestions.add("  • Try a different time slot for better venue availability");
            }
        } catch (Exception e) {
            suggestions.add("Unable to suggest alternative venues at this time.");
        }
    }

    private static void suggestCoCoordinator(List<String> suggestions) {
        try {
            suggestions.add("Assign a co-coordinator to manage the event");
            suggestions.add("Available co-coordinators:");
            int count = 0;
            for (String coordinator : AVAILABLE_COORDINATORS) {
                if (count < 3) {
                    suggestions.add("  • " + coordinator);
                    count++;
                }
            }
            suggestions.add("  • Consider changing the event time");
        } catch (Exception e) {
            suggestions.add("Unable to suggest co-coordinators at this time.");
        }
    }

    private static void viewRegisteredStudents(Faculty faculty) {
        try {
            System.out.println("\n╔═══════════════════════════════════════╗");
            System.out.println("║     REGISTERED STUDENTS              ║");
            System.out.println("╚═══════════════════════════════════════╝");
            
            // First, get all events created by this faculty
            List<Event> facultyEvents = new ArrayList<>();
            for (Event event : events.values()) {
                if (event.facultyId == faculty.id) {
                    facultyEvents.add(event);
                }
            }
            
            if (facultyEvents.isEmpty()) {
                System.out.println("You haven't created any events yet.");
                return;
            }
            
            boolean foundAny = false;
            
            // For each event, find registered students
            for (Event event : facultyEvents) {
                System.out.println("\nEvent ID: " + event.id + " - " + event.name);
                System.out.println("Venue: " + event.venue);
                System.out.println("Time: " + event.time);
                System.out.println("Registration Fee: ₹" + String.format("%.2f", event.registrationFee));
                System.out.println("Total Seats: " + event.totalSeats);
                System.out.println("Seats Booked: " + (event.totalSeats - event.availableSeats));
                System.out.println("Seats Available: " + event.availableSeats);
                System.out.println("Total Revenue: ₹" + String.format("%.2f", (event.totalSeats - event.availableSeats) * event.registrationFee));
                System.out.println("----------------------------------------");
                
                // Find all registrations for this event
                boolean foundForEvent = false;
                for (Registration reg : registrations) {
                    if (reg.eventId == event.id) {
                        Student student = students.get(reg.studentId);
                        if (student != null) {
                            System.out.println("  Registration ID: " + reg.registrationId);
                            System.out.println("  Student ID: " + student.id);
                            System.out.println("  Student Name: " + student.name);
                            System.out.println("  Student Department: " + student.department);
                            System.out.println("  Amount Paid: ₹" + String.format("%.2f", reg.amountPaid));
                            System.out.println("  Payment Method: " + reg.paymentMethod);
                            System.out.println("  Registration Date: " + reg.registrationDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
                            if (reg.feedback != null) {
                                System.out.println("  Feedback: Given (Rating: " + reg.rating + "/5)");
                                System.out.println("  Comments: \"" + reg.feedback + "\"");
                            } else {
                                System.out.println("  Feedback: Not submitted yet");
                            }
                            System.out.println("  --------------------");
                            foundForEvent = true;
                            foundAny = true;
                        }
                    }
                }
                
                if (!foundForEvent) {
                    System.out.println("  No students registered for this event yet.");
                }
            }
            
            if (!foundAny) {
                System.out.println("\nNo students have registered for any of your events yet.");
            }
            
            // Show summary statistics
            System.out.println("\n╔═══════════════════════════════════════╗");
            System.out.println("║        SUMMARY STATISTICS            ║");
            System.out.println("╚═══════════════════════════════════════╝");
            int totalRegistrations = 0;
            int totalFeedback = 0;
            double totalRating = 0;
            double totalRevenue = 0;
            
            for (Event event : facultyEvents) {
                for (Registration reg : registrations) {
                    if (reg.eventId == event.id) {
                        totalRegistrations++;
                        totalRevenue += reg.amountPaid;
                        if (reg.feedback != null) {
                            totalFeedback++;
                            totalRating += reg.rating;
                        }
                    }
                }
            }
            
            System.out.println("Total Events Created: " + facultyEvents.size());
            System.out.println("Total Registrations: " + totalRegistrations);
            System.out.println("Total Revenue Generated: ₹" + String.format("%.2f", totalRevenue));
            if (totalFeedback > 0) {
                System.out.println("Total Feedback Received: " + totalFeedback);
                System.out.println("Average Rating: " + String.format("%.2f", totalRating/totalFeedback) + "/5");
            } else {
                System.out.println("No feedback received yet.");
            }
            
        } catch (Exception e) {
            System.out.println("Error viewing registered students: " + e.getMessage());
        }
    }

    private static void viewFacultyEvents(Faculty faculty) {
        try {
            System.out.println("\nYour Events:");
            boolean found = false;
            for (Event event : events.values()) {
                if (event.facultyId == faculty.id) {
                    int registrationsCount = 0;
                    for (Registration reg : registrations) {
                        if (reg.eventId == event.id) {
                            registrationsCount++;
                        }
                    }
                    System.out.println("Event ID: " + event.id);
                    System.out.println("Event Name: " + event.name);
                    System.out.println("Venue: " + event.venue);
                    System.out.println("Time: " + event.time);
                    System.out.println("Registration Fee: ₹" + String.format("%.2f", event.registrationFee));
                    System.out.println("Seats Remaining: " + event.availableSeats + "/" + event.totalSeats);
                    System.out.println("Registrations: " + registrationsCount);
                    System.out.println("Revenue: ₹" + String.format("%.2f", registrationsCount * event.registrationFee));
                    System.out.println("Status: " + event.status);
                    System.out.println("-------------------");
                    found = true;
                }
            }
            if (!found) {
                System.out.println("You haven't created any events yet.");
            }
        } catch (Exception e) {
            System.out.println("Error viewing events: " + e.getMessage());
        }
    }

    private static void viewEarningsReport(Faculty faculty) {
        try {
            System.out.println("\n╔═══════════════════════════════════════╗");
            System.out.println("║        EARNINGS REPORT               ║");
            System.out.println("╚═══════════════════════════════════════╝");
            System.out.println("Faculty: Dr. " + faculty.name);
            System.out.println("Department: " + faculty.department);
            System.out.println("Total Earnings: ₹" + String.format("%.2f", faculty.totalEarnings));
            System.out.println("\nEvent-wise Breakdown:");
            System.out.println("─────────────────────────────────────────");
            
            double eventTotal = 0;
            for (Event event : events.values()) {
                if (event.facultyId == faculty.id) {
                    int registrationsCount = 0;
                    for (Registration reg : registrations) {
                        if (reg.eventId == event.id) {
                            registrationsCount++;
                        }
                    }
                    double earnings = registrationsCount * event.registrationFee;
                    eventTotal += earnings;
                    if (registrationsCount > 0) {
                        System.out.println("Event: " + event.name);
                        System.out.println("  Registrations: " + registrationsCount);
                        System.out.println("  Fee per registration: ₹" + String.format("%.2f", event.registrationFee));
                        System.out.println("  Total Earnings: ₹" + String.format("%.2f", earnings));
                        System.out.println("  ─────────────────");
                    }
                }
            }
            
            if (eventTotal == 0) {
                System.out.println("No earnings yet. Registrations will appear here once students register.");
            }
            
            System.out.println("\nTotal Earnings from All Events: ₹" + String.format("%.2f", eventTotal));
            
        } catch (Exception e) {
            System.out.println("Error viewing earnings: " + e.getMessage());
        }
    }

    private static void adminLogin() {
        try {
            System.out.println("\nADMIN DASHBOARD");
            System.out.println("Welcome: Admin User");
            
            while (true) {
                System.out.println("\n1. View Pending Events");
                System.out.println("2. Approve Event");
                System.out.println("3. View All Events");
                System.out.println("4. View All Registrations");
                System.out.println("5. View Financial Summary");
                System.out.println("6. Logout");
                System.out.print("Choose option: ");
                
                int choice = getValidatedIntInput();
                
                switch (choice) {
                    case 1:
                        viewPendingEvents();
                        break;
                    case 2:
                        approveEvent();
                        break;
                    case 3:
                        viewAllEvents();
                        break;
                    case 4:
                        viewAllRegistrations();
                        break;
                    case 5:
                        viewFinancialSummary();
                        break;
                    case 6:
                        return;
                    default:
                        System.out.println("Invalid option! Please choose 1-6.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error in admin panel: " + e.getMessage());
        }
    }

    private static void viewFinancialSummary() {
        try {
            System.out.println("\n╔═══════════════════════════════════════╗");
            System.out.println("║        FINANCIAL SUMMARY            ║");
            System.out.println("╚═══════════════════════════════════════╝");
            
            double totalRevenue = 0;
            Map<Integer, Double> facultyEarnings = new HashMap<>();
            Map<Integer, Integer> eventRegistrations = new HashMap<>();
            
            for (Registration reg : registrations) {
                totalRevenue += reg.amountPaid;
                Event event = events.get(reg.eventId);
                if (event != null) {
                    facultyEarnings.put(event.facultyId, 
                        facultyEarnings.getOrDefault(event.facultyId, 0.0) + reg.amountPaid);
                    eventRegistrations.put(event.id, 
                        eventRegistrations.getOrDefault(event.id, 0) + 1);
                }
            }
            
            System.out.println("Total Revenue from Registrations: ₹" + String.format("%.2f", totalRevenue));
            System.out.println("Total Registrations: " + registrations.size());
            
            if (!facultyEarnings.isEmpty()) {
                System.out.println("\nFaculty-wise Earnings:");
                System.out.println("─────────────────────────────────────────");
                for (Map.Entry<Integer, Double> entry : facultyEarnings.entrySet()) {
                    Faculty faculty = faculties.get(entry.getKey());
                    if (faculty != null) {
                        System.out.println("Dr. " + faculty.name + " (" + faculty.department + "): ₹" + 
                                         String.format("%.2f", entry.getValue()));
                    }
                }
            }
            
            if (!eventRegistrations.isEmpty()) {
                System.out.println("\nTop Events by Registrations:");
                System.out.println("─────────────────────────────────────────");
                eventRegistrations.entrySet().stream()
                    .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                    .limit(3)
                    .forEach(entry -> {
                        Event event = events.get(entry.getKey());
                        if (event != null) {
                            System.out.println(event.name + ": " + entry.getValue() + " registrations");
                        }
                    });
            }
            
        } catch (Exception e) {
            System.out.println("Error viewing financial summary: " + e.getMessage());
        }
    }

    private static void viewPendingEvents() {
        try {
            System.out.println("\nPending Event Requests:");
            boolean found = false;
            for (Event event : events.values()) {
                if ("PENDING".equals(event.status)) {
                    Faculty faculty = faculties.get(event.facultyId);
                    System.out.println("Event ID: " + event.id);
                    System.out.println("Event Name: " + event.name);
                    System.out.println("Venue: " + event.venue);
                    System.out.println("Time: " + event.time);
                    System.out.println("Registration Fee: ₹" + String.format("%.2f", event.registrationFee));
                    System.out.println("Requested By: Dr. " + (faculty != null ? faculty.name : "Unknown"));
                    System.out.println("-------------------");
                    found = true;
                }
            }
            if (!found) {
                System.out.println("No pending events.");
            }
        } catch (Exception e) {
            System.out.println("Error viewing pending events: " + e.getMessage());
        }
    }

    private static void approveEvent() {
        try {
            System.out.print("Enter Event ID to approve: ");
            int eventId = getValidatedIntInput();
            Event event = events.get(eventId);
            if (event == null) {
                throw new EventNotFoundException("Event not found with ID: "+eventId);
            }
            if (!"PENDING".equals(event.status)) {
                throw new EventManagementException("Event is already "+event.status);}
            event.status = "APPROVED";
            event.approvedBy = "Admin"; 
            Faculty faculty = faculties.get(event.facultyId);
            System.out.println("\nPending Event Request:");
            System.out.println("Event ID: " + event.id);
            System.out.println("Event Name: " + event.name);
            System.out.println("Venue: " + event.venue);
            System.out.println("Time: " + event.time);
            System.out.println("Registration Fee: ₹" + 
            String.format("%.2f", event.registrationFee));
            System.out.println("Requested By: Dr. " + 
            (faculty != null ? faculty.name : "Unknown"));
            System.out.println("Status: " + event.status);
            System.out.println("Approved By: " + event.approvedBy);
            System.out.println("\nEvent approved successfully!");    
        } catch (EventNotFoundException e) {
            System.out.println("Approval Failed: " + e.getMessage());
        } catch (EventManagementException e) {
            System.out.println("Approval Failed: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
        }
    }

    private static void viewAllEvents() {
        try {
            System.out.println("\nAll Events:");
            if (events.isEmpty()) {
                System.out.println("No events created yet.");
                return;
            }
            
            for (Event event : events.values()) {
                Faculty faculty = faculties.get(event.facultyId);
                int registrationsCount = 0;
                for (Registration reg : registrations) {
                    if (reg.eventId == event.id) {
                        registrationsCount++;
                    }
                }
                System.out.println("Event ID: " + event.id);
                System.out.println("Event Name: " + event.name);
                System.out.println("Venue: " + event.venue);
                System.out.println("Time: " + event.time);
                System.out.println("Registration Fee: ₹" + String.format("%.2f", event.registrationFee));
                System.out.println("Status: " + event.status);
                System.out.println("Created By: Dr. " + (faculty != null ? faculty.name : "Unknown"));
                System.out.println("Available Seats: " + event.availableSeats + "/" + event.totalSeats);
                System.out.println("Total Registrations: " + registrationsCount);
                System.out.println("Revenue Generated: ₹" + String.format("%.2f", registrationsCount * event.registrationFee));
                System.out.println("-------------------");
            }
        } catch (Exception e) {
            System.out.println("Error viewing all events: " + e.getMessage());
        }
    }

    private static void viewAllRegistrations() {
        try {
            System.out.println("\nAll Registrations:");
            if (registrations.isEmpty()) {
                System.out.println("No registrations yet.");
                return;
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            for (Registration reg : registrations) {
                Student student = students.get(reg.studentId);
                Event event = events.get(reg.eventId);
                System.out.println("Registration ID: " + reg.registrationId);
                System.out.println("Student: " + (student != null ? student.name : "Unknown") + 
                " (ID: " + reg.studentId + ")");
                System.out.println("Event: " + (event != null ? event.name : "Unknown") + 
                " (ID: " + reg.eventId + ")");
                System.out.println("Amount Paid: ₹" + String.format("%.2f", reg.amountPaid));
                System.out.println("Payment Method: " + reg.paymentMethod);
                System.out.println("Registration Date: " + reg.registrationDate.format(formatter));
                if (reg.feedback != null) {
                    System.out.println("Feedback: " + reg.feedback + " (Rating: " + reg.rating + "/5)");
                } else {
                    System.out.println("Feedback: Not submitted");
                }
                System.out.println("-------------------");
            }
        } catch (Exception e) {
            System.out.println("Error viewing registrations: " + e.getMessage());
        }
    }
}