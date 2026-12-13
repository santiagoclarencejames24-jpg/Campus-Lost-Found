
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// ===============================
// PARENT CLASS
// ===============================
class Person {
    private String id;
    private String name;

    public Person(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void displayInfo() {
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
    }
}

// ===============================
// STUDENT CLASS
// ===============================
class Student extends Person {

    public Student(String id, String name) {
        super(id, name);
    }

    @Override
    public void displayInfo() {
        System.out.println("Student: " + getName());
        System.out.println("Student ID: " + getId());
    }
}

// ===============================
// DRIVER CLASS
// ===============================
class Driver extends Person {

    public Driver(String id, String name) {
        super(id, name);
    }

    @Override
    public void displayInfo() {
        System.out.println("Driver: " + getName());
        System.out.println("Driver ID: " + getId());
    }
}

// ===============================
// DESTINATION REQUEST CLASS
// ===============================
class DestinationRequest {
    private Student student;
    private String destination;
    private String status;

    public DestinationRequest(Student student, String destination) {
        this.student = student;
        this.destination = destination;
        this.status = "Waiting";
    }

    public Student getStudent() {
        return student;
    }

    public String getDestination() {
        return destination;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

// ===============================
// TRANSPORTATION SYSTEM
// ===============================
class ShuttleSystem {

    private static DestinationRequest[] requests =
            new DestinationRequest[100];

    private static int count = 0;

    public static boolean addRequest(DestinationRequest request) {

        if (count < requests.length) {
            requests[count] = request;
            count++;
            return true;
        }

        return false;
    }

    public static DestinationRequest[] getRequests() {
        return requests;
    }

    public static int getCount() {
        return count;
    }
}

// ===============================
// STUDENT WINDOW
// ===============================
class StudentWindow extends JFrame {

    private JTextField idField;
    private JTextField nameField;
    private JComboBox<String> destinationBox;

    public StudentWindow() {

        setTitle("University Shuttle - Student");
        setSize(450, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(150, 150);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        panel.setLayout(new GridLayout(0, 1, 8, 8));

        JLabel title = new JLabel("UNIVERSITY SHUTTLE");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(new Color(37, 99, 235));

        JLabel subtitle = new JLabel("Student Destination Registration");

        idField = new JTextField();
        nameField = new JTextField();

        String[] destinations = {
            "Main Gate",
            "Library",
            "Administration Building",
            "Engineering Building",
            "Cafeteria",
            "Gymnasium"
        };

        destinationBox = new JComboBox<>(destinations);

        JButton submitButton = new JButton("SUBMIT DESTINATION");
        submitButton.setBackground(new Color(37, 99, 235));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);

        panel.add(title);
        panel.add(subtitle);

        panel.add(new JLabel("Student ID:"));
        panel.add(idField);

        panel.add(new JLabel("Student Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Select Destination:"));
        panel.add(destinationBox);

        panel.add(submitButton);

        add(panel);

        submitButton.addActionListener(e -> submitDestination());

        setVisible(true);
    }

    private void submitDestination() {

        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String destination = (String) destinationBox.getSelectedItem();

        if (id.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please complete all fields!"
            );
            return;
        }

        Student student = new Student(id, name);

        DestinationRequest request =
                new DestinationRequest(student, destination);

        if (ShuttleSystem.addRequest(request)) {

            JOptionPane.showMessageDialog(
                this,
                "Destination successfully submitted!"
            );

            DriverWindow.refreshTable();

            idField.setText("");
            nameField.setText("");

        } else {

            JOptionPane.showMessageDialog(
                this,
                "The request list is full!"
            );
        }
    }
}

// ===============================
// DRIVER WINDOW
// ===============================
class DriverWindow extends JFrame {

    private static DefaultTableModel model;
    private static JTable table;

    public DriverWindow() {

        setTitle("University Shuttle - Driver");
        setSize(750, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(620, 150);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel title = new JLabel("DRIVER DASHBOARD");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(new Color(37, 99, 235));

        String[] columns = {
            "Student ID",
            "Student Name",
            "Destination",
            "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);

        JScrollPane scrollPane = new JScrollPane(table);

        JButton refreshButton = new JButton("REFRESH");
        JButton droppedButton = new JButton("MARK AS DROPPED OFF");

        refreshButton.setBackground(new Color(37, 99, 235));
        refreshButton.setForeground(Color.WHITE);

        droppedButton.setBackground(new Color(22, 163, 74));
        droppedButton.setForeground(Color.WHITE);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);
        buttonPanel.add(droppedButton);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshButton.addActionListener(e -> refreshTable());

        droppedButton.addActionListener(e -> markDroppedOff());

        refreshTable();

        setVisible(true);
    }

    public static void refreshTable() {

        if (model == null) {
            return;
        }

        model.setRowCount(0);

        DestinationRequest[] requests =
                ShuttleSystem.getRequests();

        for (int i = 0; i < ShuttleSystem.getCount(); i++) {

            Student student = requests[i].getStudent();

            Object[] row = {
                student.getId(),
                student.getName(),
                requests[i].getDestination(),
                requests[i].getStatus()
            };

            model.addRow(row);
        }
    }

    private void markDroppedOff() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a student first!"
            );

            return;
        }

        DestinationRequest[] requests =
                ShuttleSystem.getRequests();

        if (requests[selectedRow].getStatus().equals("Dropped Off")) {

            JOptionPane.showMessageDialog(
                this,
                "This student has already been dropped off!"
            );

            return;
        }

        requests[selectedRow].setStatus("Dropped Off");

        refreshTable();

        JOptionPane.showMessageDialog(
            this,
            "Student successfully marked as dropped off!"
        );
    }
}

// ===============================
// MAIN CLASS
// ===============================
public class ShuttleManagement {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new StudentWindow();
            new DriverWindow();

        });
    }
}
