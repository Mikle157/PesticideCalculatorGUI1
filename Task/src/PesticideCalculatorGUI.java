import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class PesticideCalculatorGUI {

    // База даних препаратів
    private static final Map<String, Double[]> PESTICIDES = new HashMap<>();
    static {
        // [ціна, норма для колорадського жука, норма для попелиці, норма для фітофторозу]
        PESTICIDES.put("Актар", new Double[]{850.0, 0.06, 0.04, 0.0});
        PESTICIDES.put("Ридоміл Голд", new Double[]{650.0, 0.0, 0.0, 2.5});
        PESTICIDES.put("Децис", new Double[]{720.0, 0.1, 0.05, 0.0});
        PESTICIDES.put("Енжіо", new Double[]{950.0, 0.18, 0.12, 0.0});
    }

    // Одиниці виміру
    private static final Map<String, String> UNITS = new HashMap<>();
    static {
        UNITS.put("Актар", "кг");
        UNITS.put("Ридоміл Голд", "кг");
        UNITS.put("Децис", "л");
        UNITS.put("Енжіо", "л");
    }

    public static void main(String[] args) {
        // Створюємо головне вікно
        JFrame frame = new JFrame("Калькулятор пестицидів");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 450);
        frame.setLayout(new BorderLayout());

        // Панель для введення даних
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Площа поля
        inputPanel.add(new JLabel("Площа поля (га):"));
        JTextField areaField = new JTextField("1.0");
        inputPanel.add(areaField);

        // Препарат
        inputPanel.add(new JLabel("Препарат:"));
        JComboBox<String> pesticideCombo = new JComboBox<>(PESTICIDES.keySet().toArray(new String[0]));
        inputPanel.add(pesticideCombo);

        // Шкідник
        inputPanel.add(new JLabel("Шкідник/Хвороба:"));
        String[] pests = {"колорадський жук", "попелиця", "фітофтороз"};
        JComboBox<String> pestCombo = new JComboBox<>(pests);
        inputPanel.add(pestCombo);

        // Норма внесення
        inputPanel.add(new JLabel("Норма внесення:"));
        JPanel ratePanel = new JPanel(new BorderLayout());
        JTextField rateField = new JTextField();
        JLabel unitLabel = new JLabel("л/га");
        ratePanel.add(rateField, BorderLayout.CENTER);
        ratePanel.add(unitLabel, BorderLayout.EAST);
        inputPanel.add(ratePanel);

        // Автоматично оновлюємо норму при зміні препарату або шкідника
        ActionListener updateRate = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String pesticide = (String) pesticideCombo.getSelectedItem();
                String pest = (String) pestCombo.getSelectedItem();
                Double[] data = PESTICIDES.get(pesticide);

                double rate = 0;
                if (pest.equals("колорадський жук")) rate = data[1];
                else if (pest.equals("попелиця")) rate = data[2];
                else if (pest.equals("фітофтороз")) rate = data[3];

                rateField.setText(String.format("%.3f", rate));
                unitLabel.setText(UNITS.get(pesticide) + "/га");
            }
        };

        pesticideCombo.addActionListener(updateRate);
        pestCombo.addActionListener(updateRate);
        updateRate.actionPerformed(null); // Ініціалізація

        // Панель результатів
        JTextArea resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        resultArea.setBorder(BorderFactory.createTitledBorder("Результати"));
        JScrollPane resultScroll = new JScrollPane(resultArea);

        // Кнопка розрахунку
        JButton calculateButton = new JButton("Розрахувати");
        calculateButton.setFont(new Font("Arial", Font.BOLD, 14));
        calculateButton.setBackground(new Color(70, 130, 180));
        calculateButton.setForeground(Color.WHITE);

        calculateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    double area = Double.parseDouble(areaField.getText().replace(',', '.'));
                    String pesticide = (String) pesticideCombo.getSelectedItem();
                    String pest = (String) pestCombo.getSelectedItem();
                    double rate = Double.parseDouble(rateField.getText().replace(',', '.'));

                    Double[] data = PESTICIDES.get(pesticide);
                    double price = data[0];
                    String unit = UNITS.get(pesticide);

                    // Розрахунки
                    double pesticideAmount = area * rate;
                    double totalCost = pesticideAmount * price;
                    double costPerHectare = rate * price;

                    // Вивід результатів
                    String result = String.format(
                            "══════════════════════════════════════════\n" +
                                    "РЕЗУЛЬТАТИ РОЗРАХУНКУ:\n" +
                                    "══════════════════════════════════════════\n" +
                                    "Площа поля: %.2f га\n" +
                                    "Препарат: %s\n" +
                                    "Шкідник/хвороба: %s\n" +
                                    "Норма внесення: %.3f %s/га\n" +
                                    "──────────────────────────────────────────\n" +
                                    "Необхідна кількість препарату: %.3f %s\n" +
                                    "Ціна за одиницю: %.2f грн/%s\n" +
                                    "Загальна вартість обробки: %.2f грн\n" +
                                    "Витрати на гектар: %.2f грн/га\n" +
                                    "══════════════════════════════════════════",
                            area, pesticide, pest, rate, unit,
                            pesticideAmount, unit, price, unit,
                            totalCost, costPerHectare
                    );

                    resultArea.setText(result);

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame,
                            "Будь ласка, введіть коректні числові значення!",
                            "Помилка введення",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Кнопка скидання
        JButton resetButton = new JButton("Скинути");
        resetButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                areaField.setText("1.0");
                pesticideCombo.setSelectedIndex(0);
                pestCombo.setSelectedIndex(0);
                updateRate.actionPerformed(null);
                resultArea.setText("");
            }
        });

        // Панель кнопок
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(calculateButton);
        buttonPanel.add(resetButton);

        // Додаємо всі компоненти до вікна
        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(resultScroll, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        // Центруємо вікно
        frame.setLocationRelativeTo(null);

        // Показуємо вікно
        frame.setVisible(true);
    }
}