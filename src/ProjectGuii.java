package newproject.src;

import javax.swing.*;
import javax.swing.table.*;

import com.github.lgooddatepicker.components.DatePicker;

import java.awt.*;
import java.time.*;
import java.util.ArrayList;
import java.util.Date;

public class ProjectGuii extends JFrame {

    private JTextField titleField;
    private JTextArea descArea;
    private DatePicker datePicker;
    private JSpinner timeSpinner;
    private JComboBox<String> priorityBox;
    private JComboBox<String> statusBox;

    private JTable table;
    private DefaultTableModel model;

    private ArrayList<Task> taskList = new ArrayList<>();

    public ProjectGuii() {

        setTitle("Todo List with Reminder ");
        setSize(600, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
       

       
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Task Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        titleField = new JTextField();
        descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        datePicker = new DatePicker();

        timeSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(timeSpinner, "HH:mm");
        timeSpinner.setEditor(timeEditor);

        priorityBox = new JComboBox<>(new String[]{"High","Medium","Low"});
        statusBox = new JComboBox<>(new String[]{"Pending","In-progress","Done"});

        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Title"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        formPanel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Description"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(new JScrollPane(descArea), gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Date"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
         gbc.gridx=1;
        formPanel.add(datePicker,gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Time"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        formPanel.add(timeSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Priority"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        formPanel.add(priorityBox, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Status"), gbc);
        gbc.gridx = 1; gbc.gridy = 5;
        formPanel.add(statusBox, gbc);

        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton addBtn = new JButton("Add Task");
        JButton deleteBtn = new JButton("Delete Task");
        JButton updateBtn = new JButton("Update Task");
        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(updateBtn);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

      
        model = new DefaultTableModel(
                new String[]{"Title","Description","Priority","Status","Due Date"},0);

        table = new JTable(model);
        table.setRowHeight(28);
        table.setAutoCreateRowSorter(true);

     
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                String status = table.getValueAt(row, 3).toString();

                if(!isSelected) {
                    switch(status) {
                        case "Pending": c.setBackground(Color.WHITE); break;
                        case "In-progress": c.setBackground(new Color(255, 255, 180)); break;
                        case "Done": c.setBackground(new Color(180, 255, 180)); break;
                        case "OVERDUE": c.setBackground(new Color(255, 200, 200)); break;
                        default: c.setBackground(Color.WHITE);
                    }
                }

                return c;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

      
        addBtn.addActionListener(e -> addTask());
        deleteBtn.addActionListener(e -> deleteTask());
        updateBtn.addActionListener(e -> updateTask());
        table.getSelectionModel().addListSelectionListener(e -> loadSelectedTask());

        
        new javax.swing.Timer(60000, e -> checkOverdue()).start();

        setVisible(true);
    }

   private LocalDateTime getSelectedDateTime() {
  
    LocalDate localDate = datePicker.getDate(); 
    Date timeValue = (Date) timeSpinner.getValue();
    
    
    LocalTime localTime = timeValue.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalTime()
            .withSecond(0)
            .withNano(0);

    return LocalDateTime.of(localDate, localTime);
}

    private void addTask() {
        LocalDateTime dateTime = getSelectedDateTime();
          
    
        if(dateTime == null) return;

        Task task = new Task(
                titleField.getText(),
                descArea.getText(),
                dateTime,
                priorityBox.getSelectedItem().toString(),
                statusBox.getSelectedItem().toString()
        );

        taskList.add(task);
        model.addRow(new Object[]{
                task.getTitle(),
                task.getDescription(),
                task.getPriority(),
                task.getStatus(),
                task.getDueDateTime()
        });

        clearFields();
    }

    private void deleteTask() {
        int row = table.getSelectedRow();
        if(row != -1) {
            int modelRow = table.convertRowIndexToModel(row);
            taskList.remove(modelRow);
            model.removeRow(modelRow);
        }
    }

    private void updateTask() {
        int row = table.getSelectedRow();
        if(row == -1) return;

        int modelRow = table.convertRowIndexToModel(row);
        Task task = taskList.get(modelRow);

        LocalDateTime dateTime = getSelectedDateTime();
        if(dateTime == null) return;

        task.setTitle(titleField.getText());
        task.setDescription(descArea.getText());
        task.setDueDateTime(dateTime);
        task.setPriority(priorityBox.getSelectedItem().toString());
        task.setStatus(statusBox.getSelectedItem().toString());

        model.setValueAt(task.getTitle(), modelRow, 0);
        model.setValueAt(task.getDescription(), modelRow, 1);
        model.setValueAt(task.getPriority(), modelRow, 2);
        model.setValueAt(task.getStatus(), modelRow, 3);
        model.setValueAt(task.getDueDateTime(), modelRow, 4);
    }

    private void loadSelectedTask() {
        int row = table.getSelectedRow();
        if(row == -1) return;

        int modelRow = table.convertRowIndexToModel(row);
        Task task = taskList.get(modelRow);

        titleField.setText(task.getTitle());
        descArea.setText(task.getDescription());

        Date date = Date.from(task.getDueDateTime()
                .atZone(ZoneId.systemDefault()).toInstant());

       datePicker.setDate(task.getDueDateTime().toLocalDate());
        timeSpinner.setValue(date);

        priorityBox.setSelectedItem(task.getPriority());
        statusBox.setSelectedItem(task.getStatus());
    }

    private void checkOverdue() {
        for(int i=0;i<taskList.size();i++) {
            Task task = taskList.get(i);
            if(!task.getStatus().equals("Done") &&
               !task.getStatus().equals("OVERDUE") &&
               task.getDueDateTime().isBefore(LocalDateTime.now())) {

                task.setStatus("OVERDUE");
                model.setValueAt("OVERDUE", i, 3);
            }
        }
        table.repaint();
    }

    private void clearFields() {
        titleField.setText("");
        descArea.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ProjectGuii::new);
    }
}