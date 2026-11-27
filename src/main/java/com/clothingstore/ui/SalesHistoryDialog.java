package com.clothingstore.ui;

import com.clothingstore.dto.SaleDto;
import com.clothingstore.service.SaleService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Окно истории продаж с аналитикой (7 баллов ТЗ).
 *
 * Показывает:
 *  - список всех продаж с датами, суммами и кассирами;
 *  - агрегатную статистику: количество продаж, общая выручка, средний чек;
 *  - фильтрацию по дате;
 *  - экспорт отчёта в CSV (UTF-8 BOM + разделитель ; для Excel).
 */
public class SalesHistoryDialog extends JDialog {

    private final SaleService saleService;
    private JTable salesTable;
    private DefaultTableModel tableModel;
    private JLabel totalSalesLabel;
    private JLabel totalRevenueLabel;
    private JLabel avgCheckLabel;
    private JSpinner dateSpinner;

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public SalesHistoryDialog(JFrame owner, SaleService saleService) {
        super(owner, "История продаж", ModalityType.APPLICATION_MODAL);
        this.saleService = saleService;

        setSize(900, 600);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initComponents();
        loadAllSales();
    }

    private void initComponents() {
        // === Верхняя панель: фильтр по дате ===
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Фильтр по дате"));

        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "dd.MM.yyyy");
        dateSpinner.setEditor(editor);

        JButton filterBtn = new JButton("Показать за день");
        JButton resetBtn = new JButton("Показать все");

        filterPanel.add(new JLabel("Дата:"));
        filterPanel.add(dateSpinner);
        filterPanel.add(filterBtn);
        filterPanel.add(resetBtn);

        // === Таблица продаж ===
        String[] columns = {"ID", "Дата и время", "Сумма, руб.", "Кассир"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        salesTable = new JTable(tableModel);
        salesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(salesTable);

        // === Панель аналитики ===
        JPanel analyticsPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        analyticsPanel.setBorder(BorderFactory.createTitledBorder("Аналитика"));

        totalSalesLabel = new JLabel("Продаж: 0");
        totalRevenueLabel = new JLabel("Выручка: 0.00 руб.");
        avgCheckLabel = new JLabel("Средний чек: 0.00 руб.");

        analyticsPanel.add(totalSalesLabel);
        analyticsPanel.add(totalRevenueLabel);
        analyticsPanel.add(avgCheckLabel);

        // === Кнопки действий ===
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton exportBtn = new JButton("Экспорт в CSV");
        JButton closeBtn = new JButton("Закрыть");

        buttonPanel.add(exportBtn);
        buttonPanel.add(closeBtn);

        // === Сборка окна ===
        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(filterPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(analyticsPanel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        // === Обработчики ===
        filterBtn.addActionListener(e -> filterByDate());
        resetBtn.addActionListener(e -> loadAllSales());
        exportBtn.addActionListener(e -> exportToCsv());
        closeBtn.addActionListener(e -> dispose());
    }

    private void loadAllSales() {
        List<SaleDto> sales = saleService.getAllSales();
        updateTable(sales);
        updateAnalytics(sales);
    }

    private void filterByDate() {
        LocalDate date = ((java.util.Date) dateSpinner.getValue())
                .toInstant()
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate();

        List<SaleDto> sales = saleService.getSalesByDate(date);
        updateTable(sales);
        updateAnalytics(sales);
    }

    private void updateTable(List<SaleDto> sales) {
        tableModel.setRowCount(0);
        for (SaleDto sale : sales) {
            tableModel.addRow(new Object[]{
                    sale.id(),
                    sale.saleDate().format(DATE_FMT),
                    sale.totalAmount().setScale(2, java.math.RoundingMode.HALF_UP),
                    sale.cashierLogin() != null ? sale.cashierLogin() : "ID=" + sale.cashierId()
            });
        }
    }

    /**
     * Обновляет агрегатную аналитику (требование ТЗ 7 баллов: SUM/COUNT/AVG).
     */
    private void updateAnalytics(List<SaleDto> sales) {
        int count = sales.size();
        BigDecimal revenue = sales.stream()
                .map(SaleDto::totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avgCheck = count > 0
                ? revenue.divide(BigDecimal.valueOf(count), 2, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        totalSalesLabel.setText("Продаж: " + count);
        totalRevenueLabel.setText("Выручка: "
                + revenue.setScale(2, java.math.RoundingMode.HALF_UP) + " руб.");
        avgCheckLabel.setText("Средний чек: " + avgCheck + " руб.");
    }

    /**
     * Экспорт отчёта в CSV (UTF-8 BOM + разделитель ; для корректного открытия в Excel).
     * Требование ТЗ 7 баллов: экспорт отчётов.
     */
    private void exportToCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Сохранить отчёт о продажах");
        chooser.setSelectedFile(new java.io.File("sales_report.csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path path = chooser.getSelectedFile().toPath();
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            // UTF-8 BOM для корректного отображения кириллицы в Excel
            writer.write("\uFEFF");

            // Заголовок
            writer.write("ID;Дата и время;Сумма, руб.;Кассир\n");

            // Данные из таблицы
            for (int row = 0; row < tableModel.getRowCount(); row++) {
                StringBuilder line = new StringBuilder();
                for (int col = 0; col < tableModel.getColumnCount(); col++) {
                    if (col > 0) line.append(";");
                    Object value = tableModel.getValueAt(row, col);
                    line.append(value != null ? value.toString() : "");
                }
                writer.write(line.toString());
                writer.newLine();
            }

            // Итоговая строка с аналитикой
            writer.newLine();
            writer.write("ИТОГО;" + totalSalesLabel.getText() + ";"
                    + totalRevenueLabel.getText() + ";" + avgCheckLabel.getText() + "\n");

            JOptionPane.showMessageDialog(this,
                    "Отчёт сохранён:\n" + path,
                    "Экспорт CSV",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка записи файла:\n" + ex.getMessage(),
                    "Ошибка экспорта",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}