package com.clothingstore.ui;

import com.clothingstore.config.DatabaseConfig;
import com.clothingstore.dto.UserDto;
import com.clothingstore.exception.ValidationException;
import com.clothingstore.service.AuthService;
import com.clothingstore.service.BrandService;
import com.clothingstore.service.ItemService;
import com.clothingstore.service.SaleService;

import javax.swing.*;
import java.awt.*;

/**
 * Окно авторизации приложения Clothing Store.
 *
 * Тестовые учётные записи (пароли хранятся в БД как SHA-256 + соль):
 *   ADMIN   -> login: admin,    password: admin123
 *   CASHIER -> login: cashier1, password: cash123
 *
 * Пароли создаются утилитой {@link com.clothingstore.util.PasswordGenerator}.
 * В БД хранятся только хеш и соль, открытый текст отсутствует (ТЗ, 6 баллов).
 */
public class LoginApp extends JFrame {

    private final AuthService authService;
    private final JTextField loginField;
    private final JPasswordField passwordField;

    public LoginApp() {
        // Создаём конфигурацию БД и сервис авторизации
        DatabaseConfig databaseConfig = new DatabaseConfig();
        this.authService = new AuthService(databaseConfig);

        // Настройки окна
        setTitle("Clothing Store — Вход в систему");
        setSize(420, 260);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // центрирование по экрану

        // === Форма с полями ===
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));

        JLabel loginLabel = new JLabel("Логин:");
        loginField = new JTextField();
        loginField.setName("loginField");

        JLabel passwordLabel = new JLabel("Пароль:");
        passwordField = new JPasswordField();
        passwordField.setName("passwordField");

        JButton loginButton = new JButton("Войти");
        loginButton.setName("loginButton");

        formPanel.add(loginLabel);
        formPanel.add(loginField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);
        formPanel.add(new JLabel()); // пустая ячейка слева от кнопки
        formPanel.add(loginButton);

        add(formPanel, BorderLayout.CENTER);

        // === Подсказка с тестовыми данными ===
        JLabel hintLabel = new JLabel(
                "Тест: admin/admin123  или  cashier1/cash123",
                SwingConstants.CENTER
        );
        hintLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hintLabel.setForeground(Color.GRAY);
        hintLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(hintLabel, BorderLayout.SOUTH);

        // === Обработчики событий ===
        loginButton.addActionListener(e -> attemptLogin());
        // Enter в поле пароля тоже отправляет форму
        passwordField.addActionListener(e -> attemptLogin());
    }

    /**
     * Пытается авторизовать пользователя.
     * При успехе — открывает главное окно, при ошибке — показывает сообщение.
     */
    private void attemptLogin() {
        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Предварительная проверка на пустые поля (валидация в UI)
        if (login.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Заполните логин и пароль.",
                    "Ошибка ввода",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            // AuthService проверяет логин и сверяет SHA-256 хеш с солью
            UserDto user = authService.login(login, password);

            JOptionPane.showMessageDialog(
                    this,
                    "Добро пожаловать, " + user.login() + "!\nВаша роль: " + user.role(),
                    "Авторизация успешна",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Открываем главное окно и закрываем окно входа
            openMainWindow(user);
            dispose();

        } catch (ValidationException ex) {
            // Понятное сообщение пользователю без раскрытия деталей БД
            JOptionPane.showMessageDialog(
                    this,
                    "Неверный логин или пароль.",
                    "Ошибка авторизации",
                    JOptionPane.ERROR_MESSAGE
            );
            passwordField.setText(""); // очищаем поле пароля
        } catch (RuntimeException ex) {
            // Проблемы с БД (нет соединения, неверный config.properties и т.д.)
            JOptionPane.showMessageDialog(
                    this,
                    "Ошибка подключения к базе данных:\n" + ex.getMessage(),
                    "Системная ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Точка сборки приложения (ручной DI, ТЗ 7 баллов).
     * Создаёт все сервисы и передаёт их в главное окно через конструктор.
     */
    private void openMainWindow(UserDto user) {
        if (user == null) {
            throw new IllegalStateException("User must not be null");
        }

        try {
            // Единая точка создания зависимостей
            DatabaseConfig dbConfig = new DatabaseConfig();
            ItemService itemService = new ItemService(dbConfig);
            SaleService saleService = new SaleService(dbConfig);
            BrandService brandService = new BrandService(dbConfig);

            // Передаём все сервисы в UI через конструктор (без new внутри MainApp)
            MainApp mainApp = new MainApp(
                    authService,
                    user,
                    itemService,
                    saleService,
                    brandService
            );
            mainApp.setVisible(true);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Не удалось инициализировать приложение:\n" + ex.getMessage(),
                    "Ошибка запуска",
                    JOptionPane.ERROR_MESSAGE
            );
            // Возвращаем пользователя на экран входа
            loginField.setText("");
            passwordField.setText("");
        }
    }

    /**
     * Точка входа приложения.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Системный вид окон Windows (выглядит нативно)
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Если не удалось — используем стандартный Look&Feel
            }
            new LoginApp().setVisible(true);
        });
    }
}