import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Abstract Employee class
abstract class Employee {
    private String name;
    private int id;
    private int leavesTaken;

    public Employee(String name, int id, int leavesTaken) {
        this.name = name;
        this.id = id;
        this.leavesTaken = leavesTaken;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public int getLeavesTaken() {
        return leavesTaken;
    }

    public abstract double calculateSalary();

    public String getSalaryBreakdown() {
        double basicSalary = calculateSalary();
        double hra = basicSalary * 0.50;
        double ta = basicSalary * 0.40;
        double ma = basicSalary * 0.25;
        double da = basicSalary * 0.20;
        double pf = basicSalary * 0.05;
        double gs = basicSalary + hra + ta + ma + da;
        double tax = computeTax(gs);
        double ns = gs - pf - (tax / 12);

        double leavePenalty = ns * (leavesTaken / 100.0);
        double finalSalary = ns - leavePenalty;

        return String.format(
                "Salary Breakdown for %s (ID: %d)\n" +
                        "--------------------------------------------------\n" +
                        "Basic Salary : %.2f\n" +
                        "HRA          : %.2f\n" +
                        "TA           : %.2f\n" +
                        "MA           : %.2f\n" +
                        "DA           : %.2f\n" +
                        "PF (Deduct)  : %.2f\n" +
                        "Gross Salary : %.2f\n" +
                        "Tax (Monthly): %.2f\n" +
                        "Net Salary   : %.2f\n" +
                        "Leaves Taken : %d\n" +
                        "Leave Penalty: %.2f\n" +
                        "Final Salary : %.2f\n" +
                        "--------------------------------------------------",
                name, id, basicSalary, hra, ta, ma, da, pf, gs, (tax / 12), ns, leavesTaken, leavePenalty, finalSalary);
    }

    private double computeTax(double gs) {
        double annual = gs * 12;
        if (annual >= 500000 && annual <= 700000) {
            return annual * 0.10;
        } else if (annual > 700000) {
            return annual * 0.20;
        } else {
            return 0.0;
        }
    }

    @Override
    public String toString() {
        return "Employee [Name: " + name + ", ID: " + id + ", Basic Salary: " + calculateSalary() + ", Leaves: "
                + leavesTaken + "]";
    }
}

// Full-time employee
class FullTimeEmployee extends Employee {
    private double monthlySalary;

    public FullTimeEmployee(String name, int id, double monthlySalary, int leavesTaken) {
        super(name, id, leavesTaken);
        this.monthlySalary = monthlySalary;
    }

    @Override
    public double calculateSalary() {
        return monthlySalary;
    }
}

// Part-time employee
class PartTimeEmployee extends Employee {
    private double hourlyRate;
    private int hoursWorked;

    public PartTimeEmployee(String name, int id, double hourlyRate, int hoursWorked, int leavesTaken) {
        super(name, id, leavesTaken);
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
    }

    @Override
    public double calculateSalary() {
        return hourlyRate * hoursWorked;
    }
}

// Payroll system
class PayrollSystem {
    ArrayList<Employee> employeeList;

    public PayrollSystem() {
        employeeList = new ArrayList<>();
    }

    public boolean isDuplicateId(int id) {
        for (Employee emp : employeeList) {
            if (emp.getId() == id)
                return true;
        }
        return false;
    }

    public void addEmployee(Employee employee) {
        if (isDuplicateId(employee.getId())) {
            JOptionPane.showMessageDialog(null, "Error: Employee ID already exists.");
        } else {
            employeeList.add(employee);
            JOptionPane.showMessageDialog(null, "Employee added successfully.");
        }
    }

    public void removeEmployee(int id) {
        Employee toRemove = null;
        for (Employee emp : employeeList) {
            if (emp.getId() == id) {
                toRemove = emp;
                break;
            }
        }
        if (toRemove != null) {
            employeeList.remove(toRemove);
            JOptionPane.showMessageDialog(null, "Removed employee with ID: " + id);
        } else {
            JOptionPane.showMessageDialog(null, "Employee ID not found.");
        }
    }

    public Employee searchEmployeeById(int id) {
        for (Employee emp : employeeList) {
            if (emp.getId() == id)
                return emp;
        }
        return null;
    }

    public void displayTotalPayroll() {
        double total = 0;
        for (Employee emp : employeeList) {
            total += emp.calculateSalary();
        }
        JOptionPane.showMessageDialog(null,
                String.format("Total Monthly Payroll Cost (before leave deductions): %.2f", total));
    }
}

// Swing UI
class PayrollUI extends JFrame {
    private PayrollSystem payrollSystem;
    private JTable employeeTable;
    private DefaultTableModel tableModel;

    public PayrollUI() {
        payrollSystem = new PayrollSystem();

        setTitle("Payroll Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Table
        tableModel = new DefaultTableModel(new Object[] { "ID", "Name", "Type", "Basic Salary", "Leaves" }, 0);
        employeeTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(employeeTable);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton addBtn = new JButton("Add Employee");
        JButton removeBtn = new JButton("Remove Employee");
        JButton searchBtn = new JButton("Search Employee");
        JButton payrollBtn = new JButton("Show Total Payroll");
        JButton detailsBtn = new JButton("Employee Full Details"); // NEW BUTTON

        buttonPanel.add(addBtn);
        buttonPanel.add(removeBtn);
        buttonPanel.add(searchBtn);
        buttonPanel.add(payrollBtn);
        buttonPanel.add(detailsBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        // Actions
        addBtn.addActionListener(e -> addEmployeeDialog());
        removeBtn.addActionListener(e -> removeEmployeeDialog());
        searchBtn.addActionListener(e -> searchEmployeeDialog());
        payrollBtn.addActionListener(e -> payrollSystem.displayTotalPayroll());
        detailsBtn.addActionListener(e -> showEmployeeDetails()); // NEW ACTION

        setVisible(true);
    }

    private void addEmployeeDialog() {
        JTextField nameField = new JTextField();
        JTextField idField = new JTextField();
        JTextField leavesField = new JTextField();
        JTextField salaryOrRateField = new JTextField();
        JTextField hoursField = new JTextField();

        Object[] message = {
                "Name:", nameField,
                "ID:", idField,
                "Leaves Taken:", leavesField,
                "Monthly Salary (Full-time) or Hourly Rate (Part-time):", salaryOrRateField,
                "Hours Worked (Part-time only):", hoursField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add Employee", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText();
                int id = Integer.parseInt(idField.getText());
                int leaves = Integer.parseInt(leavesField.getText());
                double salaryOrRate = Double.parseDouble(salaryOrRateField.getText());

                String[] choices = { "Full-time", "Part-time" };
                String type = (String) JOptionPane.showInputDialog(this, "Select Employee Type:",
                        "Type", JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);

                if (type.equals("Full-time")) {
                    payrollSystem.addEmployee(new FullTimeEmployee(name, id, salaryOrRate, leaves));
                } else {
                    int hours = Integer.parseInt(hoursField.getText());
                    payrollSystem.addEmployee(new PartTimeEmployee(name, id, salaryOrRate, hours, leaves));
                }
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input. Please try again.");
            }
        }
    }

    private void removeEmployeeDialog() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Employee ID to remove:");
        if (idStr != null) {
            int id = Integer.parseInt(idStr);
            payrollSystem.removeEmployee(id);
            refreshTable();
        }
    }

    private void searchEmployeeDialog() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Employee ID to search:");
        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr);
                Employee emp = payrollSystem.searchEmployeeById(id);
                if (emp != null) {
                    JOptionPane.showMessageDialog(this,
                            emp.toString(),
                            "Employee Found",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Employee not found.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid ID format.");
            }
        }
    }

    // NEW: Show full salary breakdown for an employee
    private void showEmployeeDetails() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Employee ID to view full details:");
        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr);
                Employee emp = payrollSystem.searchEmployeeById(id);
                if (emp != null) {
                    JOptionPane.showMessageDialog(this,
                            emp.getSalaryBreakdown(),
                            "Employee Salary Details",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Employee not found.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid ID format.");
            }
        }
    }

    // Helper: refresh table contents
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Employee emp : payrollSystem.employeeList) {
            String type = (emp instanceof FullTimeEmployee) ? "Full-time" : "Part-time";
            tableModel.addRow(new Object[] {
                    emp.getId(),
                    emp.getName(),
                    type,
                    emp.calculateSalary(),
                    emp.getLeavesTaken()
            });
        }
    }

    // Main entry point
    public static void main(String[] args) {
        SwingUtilities.invokeLater(PayrollUI::new);
    }
}