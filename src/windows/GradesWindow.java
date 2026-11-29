package windows;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;

import ui.components.MyButton;
import ui.components.MyPanel;
import ui.components.MyTextField;
import ui.themes.BaseTheme;
import ui.components.MyTable;

public class GradesWindow extends JFrame {
    private MyTable table;
    private MyTextField subjectField;
    private MyTextField gradeField;
    private JLabel averageLabel;

    public GradesWindow() {
        setTitle("Grades Window");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 640);
        setMinimumSize(new Dimension(520, 620));

        BaseTheme baseTheme = new BaseTheme();
        getContentPane().setBackground(baseTheme.primaryBase());

        MyPanel panel = new MyPanel(baseTheme, 10, new BorderLayout(0, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(panel);

        // mock data
        String[] columns = { "Subject", "Grade" };
        Object[][] data = {
                { "Math", 85 },
                { "Science", 72 },
                { "History", 64 },
                { "Programming", 95 },
                { "English", 48 }
        };
        table = new MyTable(columns, data, baseTheme);
        JScrollPane scrollPane = table.inScrollPane();
        panel.add(scrollPane, BorderLayout.CENTER);

        // formulario para agregar notas
        MyPanel formPanel = new MyPanel(baseTheme, 10, new FlowLayout(FlowLayout.CENTER, 10, 10));
        formPanel.setBorderColor(null);

        subjectField = new MyTextField("Materia", baseTheme);
        formPanel.add(subjectField);

        gradeField = new MyTextField("Nota", baseTheme);
        formPanel.add(gradeField);

        MyButton addButton = new MyButton("Agregar", baseTheme, 10);
        addButton.setPreferredSize(new Dimension(100, 30));
        addButton.addActionListener(event -> addGrade());
        formPanel.add(addButton);

        MyButton deleteButton = new MyButton("Borrar", baseTheme, 10);
        deleteButton.setPreferredSize(new Dimension(100, 30));
        deleteButton.addActionListener(event -> deleteGrade());
        formPanel.add(deleteButton);

        MyButton averageButton = new MyButton("Promedio", baseTheme, 10);
        averageButton.setPreferredSize(new Dimension(100, 30));
        averageButton.addActionListener(event -> showAverage());
        formPanel.add(averageButton);

        averageLabel = new JLabel("Promedio: -");
        averageLabel.setForeground(baseTheme.textOverColor());
        averageLabel.setFont(baseTheme.font(Font.BOLD, 14));
        formPanel.add(averageLabel);

        panel.add(formPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    /**
     * Valida los datos de los campos y, si son correctos, agrega la nota a la
     * tabla y limpia el formulario.
     */
    private void addGrade() {
        String subject = subjectField.getText().trim();
        String gradeText = gradeField.getText().trim();

        if (subject.isEmpty()) {
            showError("La materia no puede estar vac\u00EDa.");
            subjectField.requestFocus();
            return;
        }

        int grade;
        try {
            grade = Integer.parseInt(gradeText);
        } catch (NumberFormatException e) {
            showError("La nota debe ser un n\u00FAmero entero.");
            gradeField.requestFocus();
            return;
        }

        if (grade < 0 || grade > 100) {
            showError("La nota debe estar entre 0 y 100.");
            gradeField.requestFocus();
            return;
        }

        table.addRow(new Object[] { subject, grade });
        subjectField.setText("");
        gradeField.setText("");
        subjectField.requestFocus();
    }

    /**
     * Borra la fila seleccionada. Si no hay ninguna, avisa al usuario.
     */
    private void deleteGrade() {
        if (!table.removeSelectedRow()) {
            JOptionPane.showMessageDialog(this, "Selecciona una fila para borrar.", "Sin selecci\u00F3n",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Muestra en el label el promedio con dos decimales, o un aviso si la tabla
     * esta vacia.
     */
    private void showAverage() {
        if (table.getRowCount() == 0) {
            averageLabel.setText("No hay notas");
            return;
        }
        averageLabel.setText("Promedio: " + String.format("%.2f", table.getAverage()));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Dato inv\u00E1lido", JOptionPane.ERROR_MESSAGE);
    }
}
