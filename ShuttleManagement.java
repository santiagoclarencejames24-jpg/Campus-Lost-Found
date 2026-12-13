
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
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

    public DestinationRequest(Student student, String destination) {
        this.student = student;
        this.destination = destination;
    }

    public Student getStudent() {
        return student;
    }

    public String getDestination() {
        return destination;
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

    // REMOVE STUDENT AFTER DROP-OFF
    public static void removeRequest(int index) {

        if (index >= 0 && index < count) {

            for (int i = index; i < count - 1; i++) {
                requests[i] = requests[i + 1];
            }

            requests[count - 1] = null;
            count--;
        }
    }
}

// ===============================
// STUDENT WINDOW
// ===============================
class StudentWindow extends JFrame {

    private JTextField idField;
    private JTextField nameField;
    private JComboBox<String> destinationBox;

    Color blue = new Color(37, 99, 235);
    Color navy = new Color(30, 58, 100);
    Color lightBlue = new Color(219, 234, 254);
    Color background = new Color(241, 245, 249);

    public StudentWindow() {

        setTitle("University Shuttle - Student");
        setSize(450, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(100, 150);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(background);

        // HEADER
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(navy);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("UNIVERSITY SHUTTLE");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 23));

        JLabel subtitle = new JLabel("Student Destination Registration");
        subtitle.setForeground(lightBlue);

        header.add(title);
        header.add(subtitle);

        // FORM
        JPanel form = new JPanel(new GridLayout(0, 1, 8, 8));
        form.setBackground(background);
        form.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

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
        submitButton.setBackground(blue);
        submitButton.setForeground(Color.WHITE);
        submitButton.setFont(new Font("Arial", Font.BOLD, 14));
        submitButton.setFocusPainted(false);

        form.add(new JLabel("Student ID:"));
        form.add(idField);

        form.add(new JLabel("Student Name:"));
        form.add(nameField);

        form.add(new JLabel("Select Destination:"));
        form.add(destinationBox);

        form.add(new JLabel(""));
        form.add(submitButton);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(form, BorderLayout.CENTER);

        add(mainPanel);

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
                "Please complete all fields!",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Student student = new Student(id, name);

        DestinationRequest request =
                new DestinationRequest(student, destination);

        if (ShuttleSystem.addRequest(request)) {

            JOptionPane.showMessageDialog(
                this,
                "Destination successfully submitted!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

            DriverWindow.refreshTable();

            idField.setText("");
            nameField.setText("");

        } else {

            JOptionPane.showMessageDialog(
                this,
                "The request list is full!",
                "Error",
                JOptionPane.ERROR_MESSAGE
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
    private JLabel countLabel;

    static Color blue = new Color(37, 99, 235);
    static Color navy = new Color(30, 58, 100);
    static Color green = new Color(22, 163, 74);
    static Color orange = new Color(234, 139, 22);
    static Color background = new Color(241, 245, 249);

    public DriverWindow() {

        setTitle("University Shuttle - Driver");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(580, 150);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBackground(background);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("DRIVER DASHBOARD");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(Color.WHITE);

        countLabel = new JLabel("Waiting Students: 0");
        countLabel.setForeground(Color.WHITE);
        countLabel.setFont(new Font("Arial", Font.BOLD, 14));

        header.add(title, BorderLayout.NORTH);
        header.add(countLabel, BorderLayout.SOUTH);

        // TABLE
        String[] columns = {
            "Student ID",
            "Student Name",
            "Destination"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(191, 219, 254));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setBackground(blue);
        tableHeader.setForeground(Color.WHITE);
        tableHeader.setFont(new Font("Arial", Font.BOLD, 14));
        tableHeader.setPreferredSize(new Dimension(100, 35));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);

        // BUTTONS
        JButton refreshButton = new JButton("REFRESH");
        JButton droppedButton = new JButton("MARK AS DROPPED OFF");

        refreshButton.setBackground(blue);
        refreshButton.setForeground(Color.WHITE);

        droppedButton.setBackground(green);
        droppedButton.setForeground(Color.WHITE);

        refreshButton.setFocusPainted(false);
        droppedButton.setFocusPainted(false);

        refreshButton.setFont(new Font("Arial", Font.BOLD, 13));
        droppedButton.setFont(new Font("Arial", Font.BOLD, 13));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(background);
        buttonPanel.add(refreshButton);
        buttonPanel.add(droppedButton);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshButton.addActionListener(e -> refreshTable());

        droppedButton.addActionListener(e -> markDroppedOff());

        refreshTable();

        setVisible(true);
    }

    // REFRESH TABLE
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
                requests[i].getDestination()
            };

            model.addRow(row);
        }

        // UPDATE WAITING COUNT
        // The count label is updated separately below.
        if (table != null && table.getParent() != null) {
            Container parent = table.getTopLevelAncestor();
            if (parent instanceof DriverWindow) {
                ((DriverWindow) parent).countLabel.setText(
                    "Waiting Students: " + ShuttleSystem.getCount()
                );
            }
        }
    }

    // MARK STUDENT AS DROPPED OFF
    private void markDroppedOff() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a student first!",
                "No Student Selected",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Has this student been dropped off?",
            "Confirm Drop-off",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            // REMOVE STUDENT FROM THE ARRAY
            ShuttleSystem.removeRequest(selectedRow);

            // UPDATE DRIVER TABLE
            refreshTable();

            JOptionPane.showMessageDialog(
                this,
                "Student successfully dropped off!\n"
                + "Removed from the waiting list.",
                "Drop-off Complete",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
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
