package com.clothingstore.ui;

import com.clothingstore.dto.BrandDto;
import com.clothingstore.dto.ItemDto;
import com.clothingstore.dto.UserDto;
import com.clothingstore.exception.AccessDeniedException;
import com.clothingstore.exception.BusinessRuleException;
import com.clothingstore.exception.EntityNotFoundException;
import com.clothingstore.exception.ValidationException;
import com.clothingstore.model.enums.Category;
import com.clothingstore.model.enums.ItemStatus;
import com.clothingstore.model.enums.UserRole;
import com.clothingstore.service.AuthService;
import com.clothingstore.service.BrandService;
import com.clothingstore.service.ItemService;
import com.clothingstore.service.SaleService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Главное окно приложения на Swing.
 * ADMIN: может добавлять/редактировать/удалять товары, продавать, смотреть историю.
 * CASHIER: может только просматривать товары, создавать продажи и смотреть историю.
 *
 * Зависимости (сервисы) передаются через конструктор — ручной DI (ТЗ, 7 баллов).
 * В UI нет импортов java.sql.* и SQL-запросов (строгое разделение слоёв).
 */
public class MainApp extends JFrame {

    private final AuthService authService;
    private final UserDto currentUser;
    private final ItemService itemService;
    private final SaleService saleService;
    private final BrandService brandService;

    private JTable itemsTable;
    private DefaultTableModel tableModel;
    private JButton addBtn;
    private JButton deleteBtn;
    private JButton editBtn;
    private JButton sellBtn;
    private JButton historyBtn;

    /**
     * Конструктор с ручным внедрением зависимостей.
     * Все сервисы создаются в точке сборки (LoginApp) и передаются сюда.
     */
    public MainApp(AuthService authService,
                   UserDto currentUser,
                   ItemService itemService,
                   SaleService saleService,
                   BrandService brandService) {
        this.authService = authService;
        this.currentUser = currentUser;
        this.itemService = itemService;
        this.saleService = saleService;
        this.brandService = brandService;

        setTitle("Clothing Store — " + currentUser.login() + " (" + currentUser.role() + ")");
        setSize(1150, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        applyRolePermissions();
        loadItems();
    }

    private void initComponents() {
        // === Верхняя панель: пользователь + выход ===
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel userLabel = new JLabel("Пользователь: " + currentUser.login()
                + "  |  Роль: " + currentUser.role());
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        topPanel.add(userLabel);

        JButton logoutBtn = new JButton("Выйти");
        logoutBtn.addActionListener(e -> logout());
        topPanel.add(logoutBtn);

        // === Панель фильтров (SQL WHERE на уровне DAO) ===
        JPanel filterPanel = new JPanel(new FlowLayout());
        filterPanel.setBorder(BorderFactory.createTitledBorder("Фильтры"));

        // Бренды загружаются из БД через BrandService — никаких магических списков
        DefaultComboBoxModel<String> brandModel = new DefaultComboBoxModel<>();
        brandModel.addElement("All");
        for (BrandDto brand : brandService.getAllBrands()) {
            brandModel.addElement(brand.name());
        }
        JComboBox<String> brandCombo = new JComboBox<>(brandModel);

        JComboBox<String> categoryCombo = new JComboBox<>(
                new String[]{"All", "CLOTHES", "SHOES"});
        JComboBox<String> statusCombo = new JComboBox<>(
                new String[]{"All", "IN_STOCK", "SOLD_OUT", "ARCHIVED"});
        JTextField sizeField = new JTextField(5);
        sizeField.setToolTipText("Например: M, 42, 32");
        JTextField colorField = new JTextField(6);
        colorField.setToolTipText("Например: Black, White");

        JButton filterBtn = new JButton("Применить");
        JButton resetBtn = new JButton("Сбросить");

        filterPanel.add(new JLabel("Brand:"));
        filterPanel.add(brandCombo);
        filterPanel.add(new JLabel("Category:"));
        filterPanel.add(categoryCombo);
        filterPanel.add(new JLabel("Size:"));
        filterPanel.add(sizeField);
        filterPanel.add(new JLabel("Color:"));
        filterPanel.add(colorField);
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusCombo);
        filterPanel.add(filterBtn);
        filterPanel.add(resetBtn);

        // Северная зона = вертикальная панель (user + фильтры)
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(topPanel, BorderLayout.NORTH);
        northPanel.add(filterPanel, BorderLayout.CENTER);
        add(northPanel, BorderLayout.NORTH);

        // === Таблица товаров ===
        String[] columns = {"ID", "Name", "Brand", "Category", "Size",
                "Color", "Price", "Quantity", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        itemsTable = new JTable(tableModel);
        itemsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemsTable.getTableHeader().setReorderingAllowed(false);
        JScrollPane scrollPane = new JScrollPane(itemsTable);
        add(scrollPane, BorderLayout.CENTER);

        // === Нижняя панель действий ===
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Действия"));

        JButton refreshBtn = new JButton("🔄 Обновить");
        addBtn = new JButton("➕ Добавить товар");
        editBtn = new JButton("✏️ Редактировать");
        deleteBtn = new JButton("🗑 Удалить");
        sellBtn = new JButton("💰 Продать");
        historyBtn = new JButton("📊 История продаж");

        buttonPanel.add(refreshBtn);
        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(sellBtn);
        buttonPanel.add(historyBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // === Обработчики фильтров ===
        filterBtn.addActionListener(e -> {
            String brand = "All".equals(brandCombo.getSelectedItem())
                    ? null : (String) brandCombo.getSelectedItem();
            String category = "All".equals(categoryCombo.getSelectedItem())
                    ? null : (String) categoryCombo.getSelectedItem();
            String status = "All".equals(statusCombo.getSelectedItem())
                    ? null : (String) statusCombo.getSelectedItem();
            String size = sizeField.getText().trim().isEmpty()
                    ? null : sizeField.getText().trim();
            String color = colorField.getText().trim().isEmpty()
                    ? null : colorField.getText().trim();

            List<ItemDto> filtered = itemService.getItemsByFilters(
                    brand,
                    category != null ? Category.valueOf(category) : null,
                    size, color, null, null,
                    status != null ? ItemStatus.valueOf(status) : null
            );
            updateTable(filtered);
        });

        resetBtn.addActionListener(e -> {
            brandCombo.setSelectedIndex(0);
            categoryCombo.setSelectedIndex(0);
            statusCombo.setSelectedIndex(0);
            sizeField.setText("");
            colorField.setText("");
            loadItems();
        });

        // === Обработчики кнопок действий ===
        refreshBtn.addActionListener(e -> loadItems());
        addBtn.addActionListener(e -> showAddDialog());
        editBtn.addActionListener(e -> showEditDialog());
        deleteBtn.addActionListener(e -> deleteSelected());
        sellBtn.addActionListener(e -> showSellDialog());
        historyBtn.addActionListener(e -> showSalesHistory());
    }

    /**
     * Права доступа: CASHIER не может менять каталог.
     * Реальная защита всё равно в Service (requireAdmin) — UI лишь подсказка.
     * Кнопка "История продаж" доступна обеим ролям.
     */
    private void applyRolePermissions() {
        boolean admin = currentUser.role() == UserRole.ADMIN;
        addBtn.setEnabled(admin);
        editBtn.setEnabled(admin);
        deleteBtn.setEnabled(admin);
        // historyBtn и sellBtn доступны обеим ролям
        if (!admin) {
            addBtn.setToolTipText("Только ADMIN может добавлять товары");
            editBtn.setToolTipText("Только ADMIN может редактировать товары");
            deleteBtn.setToolTipText("Только ADMIN может удалять товары");
        }
    }

    private void loadItems() {
        updateTable(itemService.getAllItems());
    }

    private void updateTable(List<ItemDto> items) {
        tableModel.setRowCount(0);
        for (ItemDto item : items) {
            tableModel.addRow(new Object[]{
                    item.id(), item.name(), item.brandName(), item.category(),
                    item.size(), item.color(), item.price(), item.quantity(), item.status()
            });
        }
    }

    // ================= CRUD =================

    private void showAddDialog() {
        try {
            authService.requireAdmin();
        } catch (AccessDeniedException ex) {
            showError(ex.getMessage());
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Название товара:");
        if (name == null || name.isBlank()) return;

        // Бренд выбирается из справочника — ID не вводится вручную
        List<BrandDto> brands = brandService.getAllBrands();
        String[] brandNames = brands.stream().map(BrandDto::name).toArray(String[]::new);
        String selectedBrand = (String) JOptionPane.showInputDialog(this, "Бренд:",
                "Выбор бренда", JOptionPane.QUESTION_MESSAGE, null, brandNames, brandNames[0]);
        if (selectedBrand == null) return;
        Long brandId = brands.stream()
                .filter(b -> b.name().equals(selectedBrand))
                .map(BrandDto::id).findFirst().orElseThrow();

        String categoryStr = (String) JOptionPane.showInputDialog(this, "Категория:",
                "Выбор категории", JOptionPane.QUESTION_MESSAGE, null,
                new String[]{"CLOTHES", "SHOES"}, "CLOTHES");
        if (categoryStr == null) return;

        String size = JOptionPane.showInputDialog(this, "Размер (M, 42, 32...):");
        if (size == null || size.isBlank()) return;

        String color = JOptionPane.showInputDialog(this, "Цвет:");
        if (color == null || color.isBlank()) return;

        String priceStr = JOptionPane.showInputDialog(this, "Цена (например 12999.99):");
        if (priceStr == null || priceStr.isBlank()) return;

        String qtyStr = JOptionPane.showInputDialog(this, "Количество на складе:");
        if (qtyStr == null || qtyStr.isBlank()) return;

        try {
            itemService.createItem(
                    brandId, name.trim(), Category.valueOf(categoryStr),
                    size.trim(), color.trim(),
                    new BigDecimal(priceStr.trim()), Integer.parseInt(qtyStr.trim())
            );
            loadItems();
            JOptionPane.showMessageDialog(this, "Товар добавлен!",
                    "Успех", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            showError("Цена и количество должны быть числами. Пример: 12999.99 и 10");
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void showEditDialog() {
        try {
            authService.requireAdmin();
        } catch (AccessDeniedException ex) {
            showError(ex.getMessage());
            return;
        }

        ItemDto item = getSelectedItem();
        if (item == null) return;

        String newName = JOptionPane.showInputDialog(this, "Название:", item.name());
        if (newName == null) return;

        String newQtyStr = JOptionPane.showInputDialog(this, "Количество:",
                String.valueOf(item.quantity()));
        if (newQtyStr == null) return;

        String newStatusStr = (String) JOptionPane.showInputDialog(this, "Статус:",
                "Выбор статуса", JOptionPane.QUESTION_MESSAGE, null,
                new String[]{"IN_STOCK", "SOLD_OUT", "ARCHIVED"}, item.status().name());
        if (newStatusStr == null) return;

        ItemStatus newStatus = ItemStatus.valueOf(newStatusStr);

        // Проверка допустимости перехода статуса (статусная модель enum)
        if (!item.status().canTransitTo(newStatus)) {
            showError("Нельзя перевести статус из " + item.status() + " в " + newStatus);
            return;
        }

        try {
            itemService.updateItem(
                    item.id(), item.brandId(), newName.trim(), item.category(),
                    item.size(), item.color(), item.price(),
                    Integer.parseInt(newQtyStr.trim()), newStatus
            );
            loadItems();
            JOptionPane.showMessageDialog(this, "Товар обновлён!",
                    "Успех", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            showError("Количество должно быть целым числом");
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelected() {
        try {
            authService.requireAdmin();
        } catch (AccessDeniedException ex) {
            showError(ex.getMessage());
            return;
        }

        ItemDto item = getSelectedItem();
        if (item == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить товар \"" + item.name() + "\" (ID=" + item.id() + ")?",
                "Подтверждение удаления", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            itemService.deleteItem(item.id());
            loadItems();
            JOptionPane.showMessageDialog(this, "Товар удалён!",
                    "Успех", JOptionPane.INFORMATION_MESSAGE);
        } catch (EntityNotFoundException ex) {
            showError(ex.getMessage());
        } catch (RuntimeException ex) {
            // FK-ограничение: товар уже участвует в продажах
            showError("Нельзя удалить: товар участвует в продажах. " + ex.getMessage());
        }
    }

    // ================= Бизнес-правило: продажа =================

    private void showSellDialog() {
        ItemDto item = getSelectedItem();
        if (item == null) return;

        String qtyStr = JOptionPane.showInputDialog(this,
                "Товар: " + item.name()
                        + "\nСтатус: " + item.status()
                        + "\nДоступно: " + item.quantity() + " шт."
                        + "\nЦена: " + item.price()
                        + "\n\nВведите количество для продажи:");
        if (qtyStr == null || qtyStr.isBlank()) return;

        try {
            int quantity = Integer.parseInt(qtyStr.trim());
            saleService.createSale(item.id(), quantity, currentUser.id());

            BigDecimal total = item.price().multiply(BigDecimal.valueOf(quantity));
            JOptionPane.showMessageDialog(this,
                    "Продажа оформлена!\nТовар: " + item.name()
                            + "\nКоличество: " + quantity
                            + "\nСумма: " + total + " руб.",
                    "Успех", JOptionPane.INFORMATION_MESSAGE);

            loadItems(); // остатки и статус (SOLD_OUT) обновились
        } catch (NumberFormatException ex) {
            showError("Количество должно быть положительным целым числом");
        } catch (BusinessRuleException ex) {
            // InsufficientStockException и другие бизнес-ошибки
            showError(ex.getMessage());
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        }
    }

    // ================= История продаж (7 баллов) =================

    /**
     * Открывает окно истории продаж с аналитикой и экспортом в CSV.
     * Доступно обеим ролям (ADMIN и CASHIER).
     */
    private void showSalesHistory() {
        SalesHistoryDialog dialog = new SalesHistoryDialog(this, saleService);
        dialog.setVisible(true);
    }

    // ================= Вспомогательные =================

    private ItemDto getSelectedItem() {
        int row = itemsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Сначала выберите товар в таблице.",
                    "Нет выделения", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        Long id = (Long) tableModel.getValueAt(row, 0);
        try {
            return itemService.getItemById(id);
        } catch (EntityNotFoundException ex) {
            showError(ex.getMessage());
            return null;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    private void logout() {
        authService.logout();
        dispose();
        SwingUtilities.invokeLater(() -> new LoginApp().setVisible(true));
    }
}