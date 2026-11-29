package windows;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;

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
    private static final Dimension BUTTON_SIZE = new Dimension(100, 30);
    private static final Dimension FIELD_SIZE = new Dimension(160, 30);
    private static final Dimension FIELD_MIN_SIZE = new Dimension(80, 30);

    private BaseTheme baseTheme;
    private MyTable table;
    private MyTextField subjectField;
    private MyTextField gradeField;
    private JLabel averageLabel;

    public GradesWindow() {
        setTitle("Grades Window");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 640);
        setMinimumSize(new Dimension(520, 620));

        baseTheme = new BaseTheme();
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

        panel.add(createFormPanel(), BorderLayout.SOUTH);
        showAverage();

        setVisible(true);
    }

    /**
     * Crea el panel inferior: arriba los campos y el boton Agregar; abajo los
     * botones Borrar y Promedio con el resultado. Los campos se estiran al
     * cambiar el tamano de la ventana.
     */
    private MyPanel createFormPanel() {
        MyPanel formPanel = new MyPanel(baseTheme, 10, new GridBagLayout());
        formPanel.setBorderColor(null);

        subjectField = createField("Materia");
        gradeField = createField("Nota");
        MyButton addButton = createButton("Agregar", event -> addGrade());

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.gridy = 0;
        constraints.gridx = 0;
        constraints.weightx = 2;
        formPanel.add(subjectField, constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        formPanel.add(gradeField, constraints);

        constraints.gridx = 2;
        constraints.weightx = 0;
        formPanel.add(addButton, constraints);

        MyPanel actionsPanel = new MyPanel(baseTheme, 10, new FlowLayout(FlowLayout.LEFT, 5, 0));
        actionsPanel.setBorderColor(null);
        actionsPanel.add(createButton("Borrar", event -> deleteGrade()));
        actionsPanel.add(createButton("Promedio", event -> showAverage()));

        averageLabel = new JLabel("Promedio: -");
        averageLabel.setForeground(baseTheme.textOverColor());
        averageLabel.setFont(baseTheme.font(Font.BOLD, 14));
        actionsPanel.add(averageLabel);

        constraints.gridy = 1;
        constraints.gridx = 0;
        constraints.gridwidth = 3;
        constraints.weightx = 1;
        formPanel.add(actionsPanel, constraints);

        return formPanel;
    }

    private MyTextField createField(String placeholder) {
        MyTextField field = new MyTextField(placeholder, baseTheme);
        field.setPreferredSize(FIELD_SIZE);
        field.setMinimumSize(FIELD_MIN_SIZE);
        return field;
    }

    private MyButton createButton(String text, ActionListener listener) {
        MyButton button = new MyButton(text, baseTheme, 10);
        button.setPreferredSize(BUTTON_SIZE);
        button.addActionListener(listener);
        return button;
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
        showAverage();
    }

    /**
     * Borra la fila seleccionada. Si no hay ninguna, avisa al usuario.
     */
    private void deleteGrade() {
        if (table.removeSelectedRow()) {
            showAverage();
        } else {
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
