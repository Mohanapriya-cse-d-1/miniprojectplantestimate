import java.io.*;
import java.util.Scanner;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.sql.*;
import java.text.DecimalFormat;

public class Main {

    static double lastArea = 0;
    static double spacing = 0;
    static int lastPlants = 0;
    static String currentUser = "";
    static DecimalFormat df = new DecimalFormat("#,##0.00");

    public static void main(String[] args) {
        // Initialize database on startup
        initializeDatabase();
        
        Scanner sc = new Scanner(System.in);

        // LOGIN / REGISTRATION
        boolean loggedIn = false;
        while (!loggedIn) {
            String[] options = {"Login", "Register", "Exit"};
            int choice = JOptionPane.showOptionDialog(
                    null,
                    "Welcome to Plantation Estimator System\nSelect an option to continue:",
                    "User Authentication",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]);

            if (choice == 0) loggedIn = guiLogin();
            else if (choice == 1) guiRegister();
            else System.exit(0);
        }

        // MAIN MENU
        int choice = 0;
        while (choice != 15) {
            System.out.println("\n" + "═".repeat(55));
            System.out.println("REAL-TIME PLANTATION ESTIMATOR & FARM MANAGER 🌱");
            System.out.println("═".repeat(55));
            System.out.println(" BASIC CALCULATIONS:");
            System.out.println("1)  Manual Plant Calculation");
            System.out.println("2)  VISUAL PLANT GRID VIEW");
            System.out.println("3)  SAVE REPORT TO FILE");
            System.out.println("4)  QUICK EXAMPLE DEMO");
    
            System.out.println("5)  FERTILIZER CALCULATOR & SCHEDULER");
            System.out.println("6)  CLIMATE-BASED PLANT SUGGESTIONS");
            System.out.println("7)  SOIL-BASED YIELD PREDICTION");
            System.out.println("8)  PLANT GROWTH TIMELINE & HARVEST PREDICTION");
            System.out.println("9)  COST ESTIMATION & BUDGET PLANNING");
            System.out.println("10) WATER REQUIREMENT CALCULATOR");
            System.out.println("11) PEST & DISEASE ALERT SYSTEM");
            System.out.println("12) SMART CROP RECOMMENDATION");
            System.out.println("13) VISUAL FIELD PLANNER");
            System.out.println(" DATA & HISTORY:");
            System.out.println("14) VIEW CALCULATION HISTORY");
            
            System.out.println("15) BROWSER MAP TOOL");
            System.out.println("0)  Exit Program");
            System.out.println("═".repeat(55));
            System.out.print("Choose an option (0-15): ");

            if (!sc.hasNextInt()) {
                System.out.println("❌ Please enter a number between 0 and 15.");
                sc.nextLine();
                continue;
            }

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> manualCalculation(sc);
                case 2 -> showVisualPlantGrid();
                case 3 -> saveReport();
                case 4 -> exampleRun();
                case 5 -> fertilizerCalculator();
                case 6 -> climateSuggestion();
                case 7 -> soilYieldPrediction();
                case 8 -> growthTimelinePrediction();
                case 9 -> costEstimation();
                case 10 -> waterRequirementCalculator();
                case 11 -> pestDiseaseAlerts();
                case 12 -> smartCropRecommendation();
                case 13 -> showVisualFieldPlanner();
                case 14 -> viewCalculationHistory();
                case 15 -> mapIntegration();
                case 0 -> {
                    System.out.println(" THANK YOU FOR USING PLANTATION ESTIMATOR! ");
                    System.out.println(" Goodbye " + currentUser + "! Happy Farming!");
                    System.exit(0);
                }
                default -> System.out.println("❌ Invalid option. Please choose between 0-15.");
            }
        }
        sc.close();
    }

    // ===============================
    // DATABASE METHODS
    // ===============================

    static void initializeDatabase() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "password VARCHAR(255) NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
            stmt.executeUpdate(createUsersTable);
            
            String createRecordsTable = "CREATE TABLE IF NOT EXISTS plantation_records (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) NOT NULL, " +
                    "area DOUBLE NOT NULL, " +
                    "spacing DOUBLE NOT NULL, " +
                    "plants_count INT NOT NULL, " +
                    "calculation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "crop_type VARCHAR(50), " +
                    "soil_type VARCHAR(50))";
            stmt.executeUpdate(createRecordsTable);
            
            String createClimateTable = "CREATE TABLE IF NOT EXISTS climate_suggestions (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "climate_type VARCHAR(50) NOT NULL, " +
                    "recommended_plants TEXT, " +
                    "growing_tips TEXT)";
            stmt.executeUpdate(createClimateTable);
            
            String checkClimateData = "SELECT COUNT(*) as count FROM climate_suggestions";
            ResultSet rs = stmt.executeQuery(checkClimateData);
            if (rs.next() && rs.getInt("count") == 0) {
                String insertClimateData = "INSERT INTO climate_suggestions (climate_type, recommended_plants, growing_tips) VALUES " +
                        "('Tropical', 'Banana, Coconut, Mango, Papaya, Pineapple, Cassava', 'High rainfall suitable, Watch for fungal diseases, Year-round growing season'), " +
                        "('Arid', 'Cactus, Date Palm, Aloe Vera, Millet, Sorghum', 'Drought-resistant crops, Drip irrigation recommended, Mulching to retain moisture'), " +
                        "('Temperate', 'Apple, Wheat, Maize, Barley, Grapes, Potatoes', 'Seasonal crops work well, Moderate water requirements, Watch for frost'), " +
                        "('Cold', 'Carrot, Potato, Spinach, Peas, Cabbage, Broccoli', 'Cold-resistant varieties, Greenhouse possible, Short growing season'), " +
                        "('Wet', 'Rice, Sugarcane, Jute, Bamboo, Taro, Water Chestnut', 'Good drainage essential, Flood-resistant varieties, High humidity management')";
                stmt.executeUpdate(insertClimateData);
            }
            
            System.out.println("✅ Database initialized successfully!");
            
        } catch (SQLException e) {
            System.out.println("❌ Database initialization failed: " + e.getMessage());
            JOptionPane.showMessageDialog(null, 
                "❌ Database setup failed!\nThe program will work with limited features.\nYou can still use all calculation features.", 
                "Database Warning", 
                JOptionPane.WARNING_MESSAGE);
        }
    }

    static void saveCalculationToDatabase(double area, double spacing, int plants, String cropType, String soilType) {
        if (currentUser.isEmpty()) return;
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO plantation_records (username, area, spacing, plants_count, crop_type, soil_type) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, currentUser);
            stmt.setDouble(2, area);
            stmt.setDouble(3, spacing);
            stmt.setInt(4, plants);
            stmt.setString(5, cropType);
            stmt.setString(6, soilType);
            
            stmt.executeUpdate();
            System.out.println(" Calculation saved to database.");
        } catch (SQLException e) {
            System.out.println("❌ Error saving to database: " + e.getMessage());
        }
    }

    // ===============================
    // AUTHENTICATION METHODS
    // ===============================

    static boolean guiLogin() {
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        Object[] message = {"Username:", userField, "Password:", passField};

        int option = JOptionPane.showConfirmDialog(null, message, " Login", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) return false;

        String username = userField.getText().trim();
        String password = new String(passField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(null, "❌ Username and password cannot be empty!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Test database connection
        if (!testDatabaseConnection()) {
            // If database fails, allow login with any credentials for demo
            currentUser = username;
            JOptionPane.showMessageDialog(null, " Welcome " + currentUser + "! (Demo Mode - Database not available)", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
            return true;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT username FROM users WHERE username = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                currentUser = rs.getString("username");
                JOptionPane.showMessageDialog(null, " Welcome " + currentUser + "! Login Successful ✅", "Success", JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "❌ Invalid username or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "❌ Database error. Using demo mode.", "Database Error", JOptionPane.WARNING_MESSAGE);
            currentUser = username;
            return true;
        }
    }

    static boolean testDatabaseConnection() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            conn.close();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    static void guiRegister() {
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        Object[] message = {"Choose Username:", userField, "Choose Password:", passField};

        int option = JOptionPane.showConfirmDialog(null, message, " Register New User", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) return;

        String username = userField.getText().trim();
        String password = new String(passField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(null, "❌ Username and password cannot be empty!", "Registration Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!testDatabaseConnection()) {
            JOptionPane.showMessageDialog(null, 
                "❌ Cannot connect to database!\nYou can still use the program in demo mode.", 
                "Database Warning", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "✅ Registration Successful!\nYou can now login.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(null, "❌ Username already exists!", "Registration Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, 
                    "❌ Error saving user: " + e.getMessage() + "\nYou can still use demo mode.", 
                    "Error", 
                    JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // ===============================
    // OPTION 1 - MANUAL CALCULATION
    // ===============================
    static void manualCalculation(Scanner sc) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField areaField = new JTextField();
        JTextField spacingField = new JTextField();
        JTextField cropField = new JTextField();
        JComboBox<String> soilCombo = new JComboBox<>(new String[]{"Select", "Sandy", "Clay", "Loamy", "Black", "Red", "Chalky"});

        panel.add(new JLabel(" Area (m²):"));
        panel.add(areaField);
        panel.add(new JLabel(" Spacing per plant (m²):"));
        panel.add(spacingField);
        panel.add(new JLabel(" Crop Type (optional):"));
        panel.add(cropField);
        panel.add(new JLabel(" Soil Type:"));
        panel.add(soilCombo);

        int result = JOptionPane.showConfirmDialog(null, panel, " Plant Calculation", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                lastArea = Double.parseDouble(areaField.getText());
                spacing = Double.parseDouble(spacingField.getText());
                String cropType = cropField.getText();
                String soilType = soilCombo.getSelectedItem().equals("Select") ? "" : soilCombo.getSelectedItem().toString();

                if (lastArea <= 0 || spacing <= 0) {
                    JOptionPane.showMessageDialog(null, "❌ Area and spacing must be positive numbers!", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                lastPlants = (int) (lastArea / spacing);
                saveCalculationToDatabase(lastArea, spacing, lastPlants, cropType, soilType);
                showCalculationResult(cropType, soilType);
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "❌ Please enter valid numbers for area and spacing!", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    static void showCalculationResult(String cropType, String soilType) {
        JFrame frame = new JFrame(" Calculation Result");
        frame.setSize(500, 400);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(240, 255, 240));

        String resultText = String.format(
            " PLANTATION CALCULATION RESULT \n\n" +
            " Area: %s m²\n" +
            " Spacing: %s m² per plant\n" +
            "Estimated Plants: %d\n" +
            " Plant Density: %s plants/m²\n" +
            " Crop Type: %s\n" +
            " Soil Type: %s\n" +
            " Calculation Date: %s\n\n" +
            " Saved to database!\n\n" +
            " Tip: Use other options for detailed analysis!",
            df.format(lastArea), df.format(spacing), lastPlants, 
            df.format(1/spacing), 
            cropType.isEmpty() ? "Not specified" : cropType,
            soilType.isEmpty() ? "Not specified" : soilType,
            LocalDate.now()
        );

        JTextArea textArea = new JTextArea(resultText);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.BOLD, 14));
        textArea.setBackground(new Color(255, 255, 240));
        textArea.setForeground(new Color(0, 100, 0));

        JButton backButton = createStyledButton("⬅ Back to Main Menu", new Color(70, 130, 180));
        backButton.addActionListener(e -> frame.dispose());

        frame.add(new JScrollPane(textArea), BorderLayout.CENTER);
        frame.add(backButton, BorderLayout.SOUTH);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    // ===============================
    // OPTION 2 - VISUAL PLANT GRID
    // ===============================
    static void showVisualPlantGrid() {
        if (lastPlants == 0) {
            showErrorDialog("No plant calculation found!\nPlease use Option 1 first to calculate plants.");
            return;
        }

        JFrame frame = new JFrame(" VISUAL PLANT GRID - " + lastPlants + " Plants");
        frame.setSize(900, 700);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(240, 255, 240));

        // Header
        JPanel headerPanel = createHeaderPanel(" PLANT ARRANGEMENT GRID", 
            "Total Plants: " + lastPlants + " | Area: " + df.format(lastArea) + " m² | Spacing: " + df.format(spacing) + " m²\n" +
            "Plant Density: " + df.format(1/spacing) + " plants/m²");
        frame.add(headerPanel, BorderLayout.NORTH);

        // Grid display
        JPanel gridPanel = createPlantGrid();
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Statistics
        JPanel statsPanel = createStatisticsPanel();
        
        // Add back button to stats panel
        JButton backButton = createStyledButton("⬅ Back to Main Menu", new Color(70, 130, 180));
        backButton.addActionListener(e -> frame.dispose());
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(statsPanel, BorderLayout.CENTER);
        bottomPanel.add(backButton, BorderLayout.SOUTH);
        
        frame.add(bottomPanel, BorderLayout.SOUTH);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    static JPanel createPlantGrid() {
        int cols = 10;
        int plantsToShow = Math.min(lastPlants, 200);
        int rows = (int) Math.ceil(plantsToShow / (double) cols);

        JPanel gridPanel = new JPanel(new GridLayout(rows, cols, 5, 5));
        gridPanel.setBackground(new Color(240, 255, 240));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] plantIcons = {"🌱", "🌿", "🍀", "🎋", "🌾", "🌵", "🌴", "🌳"};
        
        for (int i = 0; i < plantsToShow; i++) {
            JPanel plantCell = createPlantCell(i, plantIcons[i % plantIcons.length]);
            gridPanel.add(plantCell);
        }

        // Fill empty cells
        int totalCells = rows * cols;
        for (int i = plantsToShow; i < totalCells; i++) {
            JPanel emptyCell = new JPanel();
            emptyCell.setBackground(Color.LIGHT_GRAY);
            emptyCell.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            gridPanel.add(emptyCell);
        }

        return gridPanel;
    }

    static JPanel createPlantCell(int index, String icon) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(new Color(144, 238, 144));
        cell.setBorder(BorderFactory.createLineBorder(new Color(0, 100, 0), 2));
        
        JLabel iconLabel = new JLabel(icon, JLabel.CENTER);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        
        JLabel numberLabel = new JLabel(String.valueOf(index + 1), JLabel.CENTER);
        numberLabel.setFont(new Font("Arial", Font.BOLD, 10));
        numberLabel.setForeground(Color.DARK_GRAY);
        
        int row = (index / 10) + 1;
        int col = (index % 10) + 1;
        cell.setToolTipText("Plant " + (index + 1) + " | Row: " + row + " | Column: " + col);
        
        cell.add(iconLabel, BorderLayout.CENTER);
        cell.add(numberLabel, BorderLayout.SOUTH);
        
        return cell;
    }

    // ===============================
    // OPTION 3 - SAVE REPORT
    // ===============================
    static void saveReport() {
        if (lastArea == 0) {
            showErrorDialog("No calculation found!\nPlease use Option 1 first.");
            return;
        }

        JTextField filenameField = new JTextField("plantation_report_" + LocalDate.now() + ".txt");
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("💾 Enter filename:"), BorderLayout.NORTH);
        panel.add(filenameField, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(null, panel, "Save Report", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String filename = filenameField.getText().trim();
            if (filename.isEmpty()) filename = "plantation_report.txt";
            
            try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
                pw.println("PLANTATION ESTIMATION REPORT ");
                pw.println("═".repeat(50));
                pw.println("Generated for: " + currentUser);
                pw.println("Date: " + LocalDate.now());
                pw.println("Area: " + df.format(lastArea) + " m²");
                pw.println("Spacing: " + df.format(spacing) + " m²");
                pw.println("Estimated Plants: " + lastPlants);
                pw.println("Plant Density: " + df.format(1/spacing) + " plants/m²");
                pw.println("═".repeat(50));
                pw.println("Thank you for using Plantation Estimator!");
                
                showSuccessDialog("Report saved successfully as: " + filename);
            } catch (IOException e) {
                showErrorDialog("Error saving report: " + e.getMessage());
            }
        }
    }

    // ===============================
    // OPTION 4 - EXAMPLE RUN
    // ===============================
    static void exampleRun() {
        lastArea = 1000;
        spacing = 2.5;
        lastPlants = (int) (lastArea / spacing);
        
        saveCalculationToDatabase(lastArea, spacing, lastPlants, "Tomato", "Loamy");
        
        JFrame frame = new JFrame("🚀 Example Run Demo");
        frame.setSize(500, 400);
        frame.setLayout(new BorderLayout());
        
        String demoText = 
            "QUICK DEMO RUN COMPLETED! 🚀\n\n" +
            "SAMPLE CALCULATION:\n" +
            "Area: 1,000 m²\n" +
            "Spacing: 2.5 m² per plant\n" +
            "Estimated Plants: 400\n" +
            "Plant Density: 0.40 plants/m²\n" +
            "Crop Type: Tomato\n" +
            "Soil Type: Loamy\n\n" +
            "Saved to database!\n\n" +
            "This demonstrates how the system works.\n" +
            "Now try Option 1 with your own values!";
            
        JTextArea textArea = new JTextArea(demoText);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.BOLD, 14));
        textArea.setBackground(new Color(255, 255, 240));
        
        JButton backButton = createStyledButton("⬅ Back to Main Menu", new Color(70, 130, 180));
        backButton.addActionListener(e -> frame.dispose());
        
        frame.add(new JScrollPane(textArea), BorderLayout.CENTER);
        frame.add(backButton, BorderLayout.SOUTH);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    // ===============================
    // OPTION 5 - FERTILIZER CALCULATOR
    // ===============================
    static void fertilizerCalculator() {
        if (lastArea == 0) {
            showErrorDialog("Please calculate area first using Option 1!");
            return;
        }

        JFrame frame = new JFrame("🎯 Fertilizer Calculator & Scheduler");
        frame.setSize(800, 600);
        frame.setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("🧪 Calculator", createFertilizerCalculatorPanel());
        tabbedPane.addTab("📅 Scheduler", createFertilizerSchedulerPanel());
        tabbedPane.addTab("💡 Soil Health", createSoilHealthTipsPanel());

        // Add back button
        JButton backButton = createStyledButton("⬅ Back to Main Menu", new Color(70, 130, 180));
        backButton.addActionListener(e -> frame.dispose());

        frame.add(tabbedPane, BorderLayout.CENTER);
        frame.add(backButton, BorderLayout.SOUTH);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    static JPanel createFertilizerCalculatorPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 255, 240));

        // Header
        JTextArea header = new JTextArea(
            "🧪 FERTILIZER CALCULATOR\n\n" +
            "📍 Your Field Area: " + df.format(lastArea) + " m²\n" +
            "🌿 Based on your field size, we'll calculate optimal fertilizer requirements."
        );
        header.setEditable(false);
        header.setFont(new Font("Arial", Font.BOLD, 14));
        header.setBackground(new Color(255, 255, 240));
        panel.add(header, BorderLayout.NORTH);

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        inputPanel.setBackground(new Color(240, 255, 240));

        String[] crops = {"Rice", "Wheat", "Corn", "Cotton", "Sugarcane", "Vegetables", "Fruits", "Pulses"};
        String[] soils = {"Sandy", "Clay", "Loamy", "Black", "Red"};
        String[] stages = {"Pre-Planting", "Vegetative", "Flowering", "Fruiting", "Maturation"};

        JComboBox<String> cropCombo = new JComboBox<>(crops);
        JComboBox<String> soilCombo = new JComboBox<>(soils);
        JComboBox<String> stageCombo = new JComboBox<>(stages);

        inputPanel.add(new JLabel("🌾 Select Crop:"));
        inputPanel.add(cropCombo);
        inputPanel.add(new JLabel("🏺 Soil Type:"));
        inputPanel.add(soilCombo);
        inputPanel.add(new JLabel("📈 Growth Stage:"));
        inputPanel.add(stageCombo);

        // Results area
        JTextArea resultArea = new JTextArea(15, 35);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        resultArea.setBackground(new Color(255, 255, 240));

        // Calculate button
        JButton calculateBtn = createStyledButton("🧮 Calculate Fertilizer Needs", new Color(70, 130, 180));
        calculateBtn.addActionListener(e -> {
            String crop = (String) cropCombo.getSelectedItem();
            String soil = (String) soilCombo.getSelectedItem();
            String stage = (String) stageCombo.getSelectedItem();
            calculateFertilizerNeeds(crop, soil, stage, resultArea);
        });

        panel.add(inputPanel, BorderLayout.CENTER);
        panel.add(calculateBtn, BorderLayout.SOUTH);
        panel.add(new JScrollPane(resultArea), BorderLayout.EAST);

        return panel;
    }

    static void calculateFertilizerNeeds(String crop, String soil, String stage, JTextArea resultArea) {
        double nitrogenBase = 0, phosphorusBase = 0, potassiumBase = 0;
        
        switch (crop.toLowerCase()) {
            case "rice" -> { nitrogenBase = 120; phosphorusBase = 60; potassiumBase = 60; }
            case "wheat" -> { nitrogenBase = 100; phosphorusBase = 50; potassiumBase = 40; }
            case "corn" -> { nitrogenBase = 150; phosphorusBase = 70; potassiumBase = 80; }
            case "cotton" -> { nitrogenBase = 80; phosphorusBase = 40; potassiumBase = 50; }
            case "sugarcane" -> { nitrogenBase = 200; phosphorusBase = 80; potassiumBase = 100; }
            case "vegetables" -> { nitrogenBase = 100; phosphorusBase = 60; potassiumBase = 80; }
            case "fruits" -> { nitrogenBase = 80; phosphorusBase = 40; potassiumBase = 60; }
            case "pulses" -> { nitrogenBase = 20; phosphorusBase = 40; potassiumBase = 20; }
            default -> { nitrogenBase = 100; phosphorusBase = 50; potassiumBase = 50; }
        }

        double soilFactor = getSoilFactor(soil);
        double stageFactor = getStageFactor(stage);

        double areaInHectares = lastArea / 10000.0;
        double nitrogen = (nitrogenBase * soilFactor * stageFactor * areaInHectares) / 1000;
        double phosphorus = (phosphorusBase * soilFactor * stageFactor * areaInHectares) / 1000;
        double potassium = (potassiumBase * soilFactor * stageFactor * areaInHectares) / 1000;

        double urea = nitrogen / 0.46;
        double dap = phosphorus / 0.46;
        double mop = potassium / 0.60;

        String result = String.format(
            "🧪 FERTILIZER RECOMMENDATION\n\n" +
            "🌾 Crop: %s\n🏺 Soil: %s\n📈 Stage: %s\n📍 Area: %s m²\n\n" +
            "📊 NUTRIENT REQUIREMENTS:\n" +
            "• Nitrogen (N): %s kg\n• Phosphorus (P₂O₅): %s kg\n• Potassium (K₂O): %s kg\n\n" +
            "🛒 FERTILIZER QUANTITIES:\n" +
            "• Urea (46%% N): %s kg\n• DAP (46%% P₂O₅): %s kg\n• MOP (60%% K₂O): %s kg\n\n" +
            "💡 APPLICATION TIPS:\n" +
            "• Split nitrogen application\n• Apply phosphorus at planting\n• Potassium during growth\n• Water after application",
            crop, soil, stage, df.format(lastArea), 
            df.format(nitrogen), df.format(phosphorus), df.format(potassium),
            df.format(urea), df.format(dap), df.format(mop)
        );

        resultArea.setText(result);
    }

    static double getSoilFactor(String soil) {
        return switch (soil.toLowerCase()) {
            case "sandy" -> 1.2;
            case "clay" -> 0.9;
            case "loamy" -> 1.0;
            case "black" -> 0.8;
            case "red" -> 1.1;
            default -> 1.0;
        };
    }

    static double getStageFactor(String stage) {
        return switch (stage.toLowerCase()) {
            case "pre-planting" -> 0.3;
            case "vegetative" -> 1.0;
            case "flowering" -> 0.8;
            case "fruiting" -> 0.6;
            case "maturation" -> 0.2;
            default -> 1.0;
        };
    }

    static JPanel createFertilizerSchedulerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String scheduleText = 
            "📅 FERTILIZER APPLICATION SCHEDULER\n\n" +
            "🌱 PRE-PLANTING (2 weeks before):\n" +
            "• Apply 50%% of phosphorus requirement\n" +
            "• Apply 25%% of nitrogen requirement\n" +
            "• Full potassium application\n\n" +
            "🌿 VEGETATIVE STAGE (3-4 weeks):\n" +
            "• Apply 50%% of nitrogen requirement\n" +
            "• Apply remaining phosphorus\n" +
            "• Monitor leaf color\n\n" +
            "🌸 FLOWERING STAGE (6-8 weeks):\n" +
            "• Apply remaining 25%% nitrogen\n" +
            "• Foliar spray if needed\n" +
            "• Reduce water stress\n\n" +
            "🍎 FRUITING STAGE (8-12 weeks):\n" +
            "• Minimal fertilizer application\n" +
            "• Focus on micronutrients\n" +
            "• Maintain soil moisture\n\n" +
            "📝 SCHEDULING TIPS:\n" +
            "• Test soil every season\n" +
            "• Adjust based on rainfall\n" +
            "• Consider organic alternatives\n" +
            "• Record application dates";

        JTextArea content = createStyledTextArea(scheduleText);
        panel.add(new JScrollPane(content), BorderLayout.CENTER);
        return panel;
    }

    static JPanel createSoilHealthTipsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String tipsText = 
            "💡 SOIL HEALTH MANAGEMENT\n\n" +
            "🌱 ORGANIC MATTER IMPROVEMENT:\n" +
            "• Add compost: 2-3 kg per m²\n" +
            "• Use green manure crops\n" +
            "• Practice crop rotation\n" +
            "• Avoid excessive tillage\n\n" +
            "📊 SOIL TESTING GUIDE:\n" +
            "• Test pH every 6 months\n" +
            "• Check NPK levels seasonally\n" +
            "• Monitor organic content\n" +
            "• Test before major applications\n\n" +
            "🔄 CROP ROTATION BENEFITS:\n" +
            "• Legumes fix nitrogen naturally\n" +
            "• Break pest cycles\n" +
            "• Improve soil structure\n" +
            "• Reduce fertilizer needs\n\n" +
            "🌧️ SEASONAL MANAGEMENT:\n" +
            "SUMMER: Add mulch to retain moisture\n" +
            "MONSOON: Ensure proper drainage\n" +
            "WINTER: Use organic warm fertilizers\n" +
            "SPRING: Prepare for new planting";

        JTextArea content = createStyledTextArea(tipsText);
        panel.add(new JScrollPane(content), BorderLayout.CENTER);
        return panel;
    }

    // ===============================
    // OPTION 6 - CLIMATE SUGGESTION
    // ===============================
    static void climateSuggestion() {
        JFrame frame = new JFrame("🌤️ Climate-Based Plant Suggestions");
        frame.setSize(600, 500);
        frame.setLayout(new BorderLayout());
        frame.setLocationRelativeTo(null);

        // Header
        JPanel headerPanel = createHeaderPanel("🌤️ Climate-Based Plant Suggestions", 
            "Select your climate conditions for personalized plant recommendations");
        frame.add(headerPanel, BorderLayout.NORTH);

        // Content
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Climate selection
        String[] climateOptions = {
            "Tropical 🌴 - Hot & Humid, Year-round rain",
            "Arid 🏜️ - Hot & Dry, Low rainfall", 
            "Temperate 🍂 - Moderate, Four seasons",
            "Cold ❄️ - Cold winters, Short summers",
            "Wet 🌧️ - High rainfall, Humid"
        };
        
        JComboBox<String> climateCombo = new JComboBox<>(climateOptions);
        climateCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        
        gbc.gridx = 0; gbc.gridy = 0;
        contentPanel.add(new JLabel("🏝️ Climate Zone:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        contentPanel.add(climateCombo, gbc);

        // Region selection
        String[] regions = {"North India", "South India", "East India", "West India", "Central India", "Other"};
        JComboBox<String> regionCombo = new JComboBox<>(regions);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        contentPanel.add(new JLabel("🌍 Region:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        contentPanel.add(regionCombo, gbc);

        // Season selection
        String[] seasons = {"Summer ☀️", "Monsoon 🌧️", "Winter ❄️", "Spring 🌸"};
        JComboBox<String> seasonCombo = new JComboBox<>(seasons);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        contentPanel.add(new JLabel("📅 Current Season:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        contentPanel.add(seasonCombo, gbc);

        // Results area
        JTextArea resultArea = new JTextArea(12, 40);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        resultArea.setBackground(new Color(255, 255, 240));
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        contentPanel.add(new JScrollPane(resultArea), gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton suggestBtn = createStyledButton("🌱 Get Suggestions", new Color(70, 130, 180));
        JButton backButton = createStyledButton("⬅ Back to Main Menu", new Color(200, 200, 200));

        suggestBtn.addActionListener(e -> {
            String selected = (String) climateCombo.getSelectedItem();
            String climate = selected.split(" ")[0];
            String region = (String) regionCombo.getSelectedItem();
            String season = (String) seasonCombo.getSelectedItem();
            getClimateSuggestions(climate, region, season, resultArea);
        });

        backButton.addActionListener(e -> frame.dispose());

        buttonPanel.add(suggestBtn);
        buttonPanel.add(backButton);

        frame.add(contentPanel, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    static void getClimateSuggestions(String climate, String region, String season, JTextArea resultArea) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT recommended_plants, growing_tips FROM climate_suggestions WHERE climate_type = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, climate);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String plants = rs.getString("recommended_plants");
                String tips = rs.getString("growing_tips");
                String enhancedTips = enhanceTipsWithRegionSeason(tips, region, season);
                
                String result = String.format(
                    "🌤️ CLIMATE ANALYSIS REPORT\n\n" +
                    "🏝️ Climate: %s\n🌍 Region: %s\n📅 Season: %s\n\n" +
                    "🌿 RECOMMENDED PLANTS:\n%s\n\n" +
                    "💡 GROWING GUIDANCE:\n%s\n\n" +
                    "🎯 SEASONAL TIPS:\n%s",
                    climate, region, season, plants, tips, enhancedTips
                );
                
                resultArea.setText(result);
            } else {
                resultArea.setText(getFallbackClimateData(climate, region, season));
            }
        } catch (SQLException e) {
            resultArea.setText(getFallbackClimateData(climate, region, season));
        }
    }

    static String enhanceTipsWithRegionSeason(String baseTips, String region, String season) {
        StringBuilder enhanced = new StringBuilder();
        
        switch (region) {
            case "North India" -> enhanced.append("• North India: Watch for temperature extremes\n");
            case "South India" -> enhanced.append("• South India: Manage high humidity levels\n");
            case "East India" -> enhanced.append("• East India: Heavy rainfall management needed\n");
            case "West India" -> enhanced.append("• West India: Water conservation important\n");
            case "Central India" -> enhanced.append("• Central India: Balanced climate approach\n");
        }
        
        switch (season) {
            case "Summer ☀️" -> enhanced.append("• Summer: Increase irrigation frequency\n");
            case "Monsoon 🌧️" -> enhanced.append("• Monsoon: Ensure proper drainage\n");
            case "Winter ❄️" -> enhanced.append("• Winter: Protect from frost\n");
            case "Spring 🌸" -> enhanced.append("• Spring: Ideal planting season\n");
        }
        
        return enhanced.toString();
    }

    static String getFallbackClimateData(String climate, String region, String season) {
        String plants, tips;
        
        switch (climate.toLowerCase()) {
            case "tropical":
                plants = "Banana, Coconut, Mango, Papaya, Pineapple, Cassava";
                tips = "High rainfall suitable, Watch for fungal diseases, Year-round growing season";
                break;
            case "arid":
                plants = "Cactus, Date Palm, Aloe Vera, Millet, Sorghum";
                tips = "Drought-resistant crops, Drip irrigation recommended, Mulching to retain moisture";
                break;
            case "temperate":
                plants = "Apple, Wheat, Maize, Barley, Grapes, Potatoes";
                tips = "Seasonal crops work well, Moderate water requirements, Watch for frost";
                break;
            case "cold":
                plants = "Carrot, Potato, Spinach, Peas, Cabbage, Broccoli";
                tips = "Cold-resistant varieties, Greenhouse possible, Short growing season";
                break;
            case "wet":
                plants = "Rice, Sugarcane, Jute, Bamboo, Taro, Water Chestnut";
                tips = "Good drainage essential, Flood-resistant varieties, High humidity management";
                break;
            default:
                plants = "General crops suitable for most conditions";
                tips = "Consult local agricultural expert for specific advice";
        }
        
        return String.format(
            "🌤️ CLIMATE ANALYSIS REPORT (Fallback Data)\n\n" +
            "🏝️ Climate: %s\n🌍 Region: %s\n📅 Season: %s\n\n" +
            "🌿 RECOMMENDED PLANTS:\n%s\n\n" +
            "💡 GROWING GUIDANCE:\n%s\n\n" +
            "💡 Note: Using fallback data as database is not available.",
            climate, region, season, plants, tips
        );
    }

    // ===============================
    // OPTION 7 - SOIL YIELD PREDICTION
    // ===============================
    static void soilYieldPrediction() {
        if (lastPlants == 0) {
            showErrorDialog("Please calculate plants first using Option 1!");
            return;
        }

        JFrame frame = new JFrame("🏺 Soil-Based Yield Prediction");
        frame.setSize(600, 500);
        frame.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] soils = {"Sandy", "Clay", "Loamy", "Black", "Red", "Chalky"};
        JComboBox<String> soilCombo = new JComboBox<>(soils);
        
        JTextArea resultArea = new JTextArea(15, 40);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JButton predictBtn = createStyledButton("📊 Predict Yield", new Color(70, 130, 180));
        predictBtn.addActionListener(e -> {
            String soil = (String) soilCombo.getSelectedItem();
            predictSoilYield(soil, resultArea);
        });

        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("🏺 Select Soil Type:"));
        inputPanel.add(soilCombo);
        inputPanel.add(predictBtn);

        // Back button
        JButton backButton = createStyledButton("⬅ Back to Main Menu", new Color(200, 200, 200));
        backButton.addActionListener(e -> frame.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(backButton);

        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    static void predictSoilYield(String soil, JTextArea resultArea) {
        double yieldFactor = 0;
        String plants = "";
        String characteristics = "";

        switch (soil.toLowerCase()) {
            case "sandy" -> {
                yieldFactor = 0.8; plants = "Groundnut, Cotton, Watermelon, Carrot";
                characteristics = "• Good drainage\n• Low nutrient retention\n• Warms quickly";
            }
            case "clay" -> {
                yieldFactor = 1.1; plants = "Rice, Wheat, Broccoli, Cabbage";
                characteristics = "• High nutrient retention\n• Poor drainage\n• Heavy when wet";
            }
            case "loamy" -> {
                yieldFactor = 1.3; plants = "Sugarcane, Tomato, Potato, Most vegetables";
                characteristics = "• Ideal soil type\n• Good drainage & retention\n• Easy to work with";
            }
            case "black" -> {
                yieldFactor = 1.2; plants = "Cotton, Soybean, Sunflower, Millet";
                characteristics = "• Rich in nutrients\n• Good moisture retention\n• Cotton soil";
            }
            case "red" -> {
                yieldFactor = 0.9; plants = "Tobacco, Citrus fruits, Mango, Groundnut";
                characteristics = "• Iron rich\n• Good drainage\n• Acidic nature";
            }
            case "chalky" -> {
                yieldFactor = 0.7; plants = "Spinach, Beets, Sweet corn, Cabbage";
                characteristics = "• Alkaline soil\n• Poor nutrient retention\n• Free draining";
            }
            default -> {
                yieldFactor = 1.0; plants = "General Crops";
                characteristics = "Consult soil test for specific recommendations";
            }
        }

        double estimatedYield = lastPlants * yieldFactor;
        
        String result = String.format(
            "🏺 SOIL-BASED YIELD PREDICTION\n\n" +
            "Soil Type: %s\n\n" +
            "📊 SOIL CHARACTERISTICS:\n%s\n\n" +
            "🌿 SUITABLE PLANTS:\n%s\n\n" +
            "📈 YIELD PREDICTION:\n" +
            "• Yield Factor: %.1f\n• Base Plants: %d\n• Predicted Yield: %s units\n\n" +
            "💡 Note: Actual yield depends on management practices",
            soil, characteristics, plants, yieldFactor, lastPlants, df.format(estimatedYield)
        );

        resultArea.setText(result);
    }

    // ===============================
    // OPTION 8 - GROWTH TIMELINE
    // ===============================
    static void growthTimelinePrediction() {
        if (lastPlants == 0) {
            showErrorDialog("Please calculate plants first using Option 1!");
            return;
        }

        String[] crops = {"Tomato", "Rice", "Wheat", "Corn", "Potato", "Sugarcane", "Cotton", "Vegetables"};
        String selectedCrop = (String) JOptionPane.showInputDialog(null, "Select Crop Type:", 
                "📅 Growth Timeline", JOptionPane.QUESTION_MESSAGE, null, crops, crops[0]);
        
        if (selectedCrop == null) return;

        showGrowthTimeline(selectedCrop);
    }

    static void showGrowthTimeline(String crop) {
        int growthDays = 0;
        double yieldPerPlant = 0;
        String stages = "";

        switch (crop.toLowerCase()) {
            case "tomato" -> {
                growthDays = 90; yieldPerPlant = 2.5;
                stages = "• Germination: 7-14 days\n• Seedling: 14-21 days\n• Flowering: 21-45 days\n• Fruiting: 45-90 days";
            }
            case "rice" -> {
                growthDays = 120; yieldPerPlant = 0.1;
                stages = "• Germination: 7 days\n• Seedling: 21-30 days\n• Tillering: 30-55 days\n• Flowering: 55-85 days\n• Ripening: 85-120 days";
            }
            case "wheat" -> {
                growthDays = 110; yieldPerPlant = 0.08;
                stages = "• Germination: 7 days\n• Tillering: 15-30 days\n• Stem elongation: 30-50 days\n• Heading: 50-70 days\n• Ripening: 70-110 days";
            }
            case "corn" -> {
                growthDays = 80; yieldPerPlant = 1.2;
                stages = "• Germination: 5-7 days\n• Vegetative: 7-35 days\n• Tasseling: 35-45 days\n• Ear development: 45-80 days";
            }
            case "potato" -> {
                growthDays = 100; yieldPerPlant = 0.8;
                stages = "• Sprouting: 10-15 days\n• Vegetative: 15-40 days\n• Tuber formation: 40-70 days\n• Maturation: 70-100 days";
            }
            case "sugarcane" -> {
                growthDays = 300; yieldPerPlant = 1.5;
                stages = "• Germination: 10-15 days\n• Tillering: 15-60 days\n• Grand growth: 60-240 days\n• Maturation: 240-300 days";
            }
            case "cotton" -> {
                growthDays = 150; yieldPerPlant = 0.3;
                stages = "• Germination: 7-10 days\n• Squaring: 35-50 days\n• Flowering: 50-80 days\n• Boll development: 80-150 days";
            }
            default -> {
                growthDays = 90; yieldPerPlant = 1.0;
                stages = "• Standard growth stages apply";
            }
        }

        double totalYield = lastPlants * yieldPerPlant;
        LocalDate harvestDate = LocalDate.now().plusDays(growthDays);
        
        String timelineText = String.format(
            "🌱 CROP GROWTH TIMELINE 🌱\n\n" +
            "🌾 Crop: %s\n🌿 Total Plants: %d\n📅 Growth Period: %d days\n" +
            "⚖️ Yield per Plant: %.2f kg\n📊 Estimated Total Yield: %s kg\n" +
            "🌱 Planting Date: %s\n🎯 Expected Harvest: %s\n\n" +
            "📈 GROWTH STAGES:\n%s\n\n" +
            "💡 MANAGEMENT TIPS:\n" +
            "• Monitor soil moisture regularly\n• Apply fertilizers at right stages\n" +
            "• Watch for pests and diseases\n• Harvest at optimal maturity",
            crop, lastPlants, growthDays, yieldPerPlant, df.format(totalYield),
            LocalDate.now(), harvestDate, stages
        );

        showTextDialogWithBackButton("📅 Growth Timeline & Harvest Prediction", timelineText);
    }

    // ===============================
    // OPTION 9 - COST ESTIMATION
    // ===============================
    static void costEstimation() {
        if (lastPlants == 0) {
            showErrorDialog("Please calculate plants first using Option 1!");
            return;
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField seedField = new JTextField("0.5");
        JTextField fertilizerField = new JTextField("2.0");
        JTextField laborField = new JTextField("5.0");
        JTextField equipmentField = new JTextField("10.0");

        panel.add(new JLabel("🌱 Cost per seed (₹):"));
        panel.add(seedField);
        panel.add(new JLabel("🧪 Fertilizer per plant (₹):"));
        panel.add(fertilizerField);
        panel.add(new JLabel("👨‍🌾 Labor per plant (₹):"));
        panel.add(laborField);
        panel.add(new JLabel("🔧 Equipment per plant (₹):"));
        panel.add(equipmentField);

        int result = JOptionPane.showConfirmDialog(null, panel, "💰 Cost Input", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                double seedCost = Double.parseDouble(seedField.getText());
                double fertilizerCost = Double.parseDouble(fertilizerField.getText());
                double laborCost = Double.parseDouble(laborField.getText());
                double equipmentCost = Double.parseDouble(equipmentField.getText());

                calculateCosts(seedCost, fertilizerCost, laborCost, equipmentCost);
            } catch (NumberFormatException e) {
                showErrorDialog("Please enter valid numbers!");
            }
        }
    }

    static void calculateCosts(double seedCost, double fertilizerCost, double laborCost, double equipmentCost) {
        double totalSeedCost = lastPlants * seedCost;
        double totalFertilizerCost = lastPlants * fertilizerCost;
        double totalLaborCost = lastPlants * laborCost;
        double totalEquipmentCost = lastPlants * equipmentCost;
        double totalCost = totalSeedCost + totalFertilizerCost + totalLaborCost + totalEquipmentCost;

        double potentialRevenue = totalCost * 1.5;
        double profit = potentialRevenue - totalCost;

        String costText = String.format(
            "💰 COST ESTIMATION REPORT 💰\n\n" +
            "🌿 Total Plants: %d\n📍 Area Utilized: %s m²\n\n" +
            "📊 COST BREAKDOWN:\n" +
            "🌱 Seed Cost: ₹%s\n🧪 Fertilizer Cost: ₹%s\n" +
            "👨‍🌾 Labor Cost: ₹%s\n🔧 Equipment Cost: ₹%s\n" +
            "═══════════════════════════════\n" +
            "💵 TOTAL COST: ₹%s\n\n" +
            "📈 BUDGET PLANNING:\n" +
            "📅 Monthly Maintenance: ₹%s\n📊 Quarterly Expenses: ₹%s\n" +
            "💰 Potential Revenue: ₹%s\n💹 Estimated Profit: ₹%s\n\n" +
            "💡 FINANCIAL TIPS:\n" +
            "• Consider crop insurance\n• Plan for unexpected costs (+15%%)\n" +
            "• Market research for pricing\n• Government subsidies available",
            lastPlants, df.format(lastArea),
            df.format(totalSeedCost), df.format(totalFertilizerCost),
            df.format(totalLaborCost), df.format(totalEquipmentCost),
            df.format(totalCost),
            df.format(totalCost * 0.1), df.format(totalCost * 0.3),
            df.format(potentialRevenue), df.format(profit)
        );

        showTextDialogWithBackButton("💰 Cost Estimation & Budget Planning", costText);
    }

    // ===============================
    // OPTION 10 - WATER CALCULATOR
    // ===============================
    static void waterRequirementCalculator() {
        if (lastArea == 0) {
            showErrorDialog("Please calculate area first using Option 1!");
            return;
        }

        String[] cropTypes = {"Vegetables", "Fruits", "Grains", "Pulses", "Commercial Crops", "Orchards"};
        String selectedCrop = (String) JOptionPane.showInputDialog(null, "Select Crop Category:", 
                "💧 Water Requirements", JOptionPane.QUESTION_MESSAGE, null, cropTypes, cropTypes[0]);
        
        if (selectedCrop == null) return;

        calculateWaterRequirements(selectedCrop);
    }

    static void calculateWaterRequirements(String crop) {
        double waterPerSqMeter = 0;
        String irrigationMethod = "";

        switch (crop.toLowerCase()) {
            case "vegetables" -> { waterPerSqMeter = 5.0; irrigationMethod = "💧 Drip irrigation recommended"; }
            case "fruits" -> { waterPerSqMeter = 7.0; irrigationMethod = "💦 Sprinkler or drip irrigation"; }
            case "grains" -> { waterPerSqMeter = 4.0; irrigationMethod = "🌊 Flood or sprinkler irrigation"; }
            case "pulses" -> { waterPerSqMeter = 3.0; irrigationMethod = "💧 Drip or furrow irrigation"; }
            case "commercial crops" -> { waterPerSqMeter = 6.0; irrigationMethod = "💧 Drip irrigation optimal"; }
            case "orchards" -> { waterPerSqMeter = 8.0; irrigationMethod = "💦 Drip or micro-sprinkler"; }
            default -> { waterPerSqMeter = 5.0; irrigationMethod = "🔍 Consult local expert"; }
        }

        double dailyWater = lastArea * waterPerSqMeter;
        double weeklyWater = dailyWater * 7;
        double monthlyWater = dailyWater * 30;
        double seasonalWater = dailyWater * 120;

        String waterText = String.format(
            "💧 WATER REQUIREMENT ANALYSIS 💧\n\n" +
            "🌾 Crop Type: %s\n📍 Area: %s m²\n" +
            "⚖️ Water Requirement: %.1f liters/m²/day\n🔧 Irrigation Method: %s\n\n" +
            "📊 WATER REQUIREMENTS:\n" +
            "📅 DAILY: %s liters\n📆 WEEKLY: %s liters\n" +
            "🗓️ MONTHLY: %s liters\n🌱 SEASONAL (4 months): %s liters\n\n" +
            "💡 WATER MANAGEMENT TIPS:\n" +
            "• Water early morning or late evening\n• Use drip irrigation for 30-50%% water saving\n" +
            "• Monitor soil moisture regularly\n• Collect rainwater for irrigation\n" +
            "• Mulch to reduce evaporation\n• Check for water requirements by season",
            crop, df.format(lastArea), waterPerSqMeter, irrigationMethod,
            df.format(dailyWater), df.format(weeklyWater),
            df.format(monthlyWater), df.format(seasonalWater)
        );

        showTextDialogWithBackButton("💧 Water Requirement Calculator", waterText);
    }

    // ===============================
    // OPTION 11 - PEST & DISEASE ALERTS
    // ===============================
    static void pestDiseaseAlerts() {
        String[] regions = {"North India", "South India", "East India", "West India", "Central India"};
        String[] seasons = {"Winter", "Summer", "Monsoon", "Spring"};
        
        String region = (String) JOptionPane.showInputDialog(null, "Select Your Region:", 
                "📍 Region Selection", JOptionPane.QUESTION_MESSAGE, null, regions, regions[0]);
        if (region == null) return;
        
        String season = (String) JOptionPane.showInputDialog(null, "Current Season:", 
                "🌤️ Season Selection", JOptionPane.QUESTION_MESSAGE, null, seasons, seasons[0]);
        if (season == null) return;

        showPestAlerts(region, season);
    }

    static void showPestAlerts(String region, String season) {
        String alerts = "";
        String precautions = "";
        String commonPests = "";

        switch (season.toLowerCase()) {
            case "monsoon" -> {
                alerts = "🚨 HIGH ALERT FOR:\n• Fungal diseases\n• Root rot\n• Leaf spot\n• Aphids\n• Whiteflies";
                precautions = "🛡️ PRECAUTIONS:\n• Ensure proper drainage\n• Use fungicides preventively\n• Remove infected plants immediately\n• Improve air circulation";
                commonPests = "🐛 COMMON PESTS:\n• Aphids, Whiteflies\n• Leaf miners\n• Fungal pathogens";
            }
            case "summer" -> {
                alerts = "⚠️ WATCH FOR:\n• Spider mites\n• Whiteflies\n• Heat stress\n• Drought conditions\n• Thrips";
                precautions = "🛡️ PRECAUTIONS:\n• Regular deep watering\n• Use shade nets\n• Mulching to retain moisture\n• Early morning irrigation";
                commonPests = "🐛 COMMON PESTS:\n• Spider mites\n• Thrips\n• Mealybugs";
            }
            case "winter" -> {
                alerts = "📋 COMMON ISSUES:\n• Frost damage\n• Slow growth\n• Pest hibernation\n• Nutrient deficiency\n• Rodent damage";
                precautions = "🛡️ PRECAUTIONS:\n• Use greenhouses/polyhouses\n• Frost protection covers\n• Balanced fertilizers\n• Crop covers\n• Rodent control";
                commonPests = "🐛 COMMON PESTS:\n• Aphids (in greenhouses)\n• Rodents\n• Slugs and snails";
            }
            case "spring" -> {
                alerts = "🔍 POTENTIAL PROBLEMS:\n• New pest cycles\n• Growth spurts\n• Weed competition\n• Pollination issues\n• Bacterial diseases";
                precautions = "🛡️ PRECAUTIONS:\n• Regular field monitoring\n• Weed control\n• Pollinator support\n• Balanced nutrition\n• Sanitation practices";
                commonPests = "🐛 COMMON PESTS:\n• Caterpillars\n• Aphids\n• Beetles";
            }
            default -> {
                alerts = "📊 GENERAL ALERTS:\n• Regular monitoring needed\n• Watch for seasonal changes\n• Maintain field hygiene";
                precautions = "🛡️ GENERAL PRECAUTIONS:\n• Regular inspection\n• Balanced fertilization\n• Proper irrigation";
                commonPests = "🐛 COMMON PESTS:\n• Varies by season and region";
            }
        }

        String pestText = String.format(
            "🐛 PEST & DISEASE ALERT SYSTEM 🐛\n\n" +
            "📍 Region: %s\n🌤️ Season: %s\n\n%s\n\n%s\n\n%s\n\n" +
            "🌿 INTEGRATED PEST MANAGEMENT:\n" +
            "• Monitor crops regularly\n• Use biological controls\n• Practice crop rotation\n" +
            "• Maintain field sanitation\n• Use pesticides as last resort\n\n" +
            "📞 EMERGENCY CONTACTS:\n" +
            "• Local Agriculture Office: 1800-XXX-XXXX\n• Pest Control Services: 1800-YYY-YYYY\n" +
            "• Crop Insurance Helpline: 1800-ZZZ-ZZZZ\n• Soil Testing Lab: 1800-TEST-NOW",
            region, season, alerts, commonPests, precautions
        );

        showTextDialogWithBackButton("🐛 Pest & Disease Alerts - " + region, pestText);
    }

    // ===============================
    // OPTION 12 - SMART CROP RECOMMENDATION
    // ===============================
    static void smartCropRecommendation() {
        String city = JOptionPane.showInputDialog(null, "Enter your city:", "🤖 Smart Recommendation", JOptionPane.QUESTION_MESSAGE);
        if (city == null || city.trim().isEmpty()) {
            city = "Your Location";
        }

        // Simulated weather and soil data
        double temp = 25 + (Math.random() * 15);
        double humidity = 40 + (Math.random() * 40);
        double soilMoisture = 40 + Math.random() * 20;
        double soilTemp = 22 + Math.random() * 5;
        double soilPH = 6.0 + Math.random() * 1.5;

        String[] soils = {"Sandy", "Clay", "Loamy", "Black", "Red"};
        String soilType = (String) JOptionPane.showInputDialog(null, "Select Soil Type:", "🏺 Soil Input", 
                JOptionPane.QUESTION_MESSAGE, null, soils, soils[0]);
        if (soilType == null) soilType = "Loamy";

        showSmartRecommendation(city, temp, humidity, soilMoisture, soilTemp, soilPH, soilType);
    }

    static void showSmartRecommendation(String city, double temp, double humidity, 
                                      double soilMoisture, double soilTemp, double soilPH, String soilType) {
        String soilCrops = "";
        String soilTips = "";
        String weatherCrops = "";
        String weatherTips = "";

        // Soil-based recommendations
        switch (soilType.toLowerCase()) {
            case "sandy" -> {
                soilCrops = "Groundnut, Cotton, Watermelon, Carrot";
                soilTips = "• Add organic matter\n• Frequent light irrigation\n• Use slow-release fertilizers";
            }
            case "clay" -> {
                soilCrops = "Rice, Wheat, Broccoli, Cabbage";
                soilTips = "• Improve drainage\n• Add gypsum if needed\n• Deep ploughing beneficial";
            }
            case "loamy" -> {
                soilCrops = "Sugarcane, Tomato, Potato, Most vegetables";
                soilTips = "• Ideal soil type\n• Maintain organic content\n• Practice crop rotation";
            }
            case "black" -> {
                soilCrops = "Cotton, Soybean, Sunflower, Millet";
                soilTips = "• Rich in nutrients\n• Good for cotton\n• May need pH adjustment";
            }
            case "red" -> {
                soilCrops = "Tobacco, Citrus fruits, Mango, Groundnut";
                soilTips = "• May need lime application\n• Good for fruits\n• Iron-rich soil";
            }
            default -> {
                soilCrops = "General crops suitable for various soils";
                soilTips = "• Conduct soil test for specific recommendations";
            }
        }

        // Weather-based recommendations
        if (temp > 30 && humidity > 60) {
            weatherCrops = "Rice, Banana, Sugarcane, Taro";
            weatherTips = "• High humidity crops\n• Watch for fungal diseases\n• Good rainfall utilization";
        } else if (temp > 25 && humidity < 50) {
            weatherCrops = "Maize, Cotton, Groundnut, Sorghum";
            weatherTips = "• Drought-tolerant crops\n• Water management critical\n• Mulching recommended";
        } else if (temp < 20) {
            weatherCrops = "Wheat, Carrot, Potato, Cabbage";
            weatherTips = "• Cool season crops\n• Frost protection needed\n• Slower growth rate";
        } else {
            weatherCrops = "Paddy, Tomato, Millets, Beans";
            weatherTips = "• Moderate climate crops\n• Balanced water needs\n• Good for most vegetables";
        }

        String recommendation = String.format(
            "🤖 SMART CROP RECOMMENDATION 🤖\n\n" +
            "📍 Location: %s\n\n--- 🌤️ CURRENT CONDITIONS ---\n" +
            "🌡️ Temperature: %.1f °C\n💧 Humidity: %.1f %%\n\n--- 🔬 SOIL SENSORS ---\n" +
            "🏺 Soil Type: %s\n💦 Soil Moisture: %.1f %%\n🌡️ Soil Temperature: %.1f °C\n" +
            "📊 Soil pH: %.1f\n\n--- 🌿 RECOMMENDED CROPS ---\n" +
            "🏺 Soil-based: %s\n🌤️ Weather-friendly: %s\n\n--- 💡 RECOMMENDATIONS ---\n" +
            "🏺 SOIL MANAGEMENT:\n%s\n\n🌤️ WEATHER ADAPTATION:\n%s\n\n" +
            "🎯 OVERALL STRATEGY:\n• Monitor conditions regularly\n• Adjust irrigation as needed\n" +
            "• Consider mixed cropping\n• Plan for climate variations",
            city, temp, humidity, soilType, soilMoisture, soilTemp, soilPH,
            soilCrops, weatherCrops, soilTips, weatherTips
        );

        showTextDialogWithBackButton("🤖 Smart Crop Recommendation", recommendation);
    }

    // ===============================
    // OPTION 13 - VISUAL FIELD PLANNER
    // ===============================
    static void showVisualFieldPlanner() {
        if (lastArea == 0 || spacing == 0) {
            showErrorDialog("Please calculate area and spacing first using Option 1!");
            return;
        }

        JFrame frame = new JFrame("🌟 VISUAL FIELD PLANNER 🌟");
        frame.setSize(800, 700);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(240, 255, 240));

        // Header
        JPanel headerPanel = createHeaderPanel("🌟 VISUAL FIELD PLANNER 🌟", 
            String.format("Field Area: %s m² | Plant Spacing: %s m² | Total Plants: %d | Density: %s plants/m²",
                df.format(lastArea), df.format(spacing), lastPlants, df.format(1/spacing)));
        frame.add(headerPanel, BorderLayout.NORTH);

        // Visual grid
        JPanel gridPanel = createVisualGrid();
        frame.add(new JScrollPane(gridPanel), BorderLayout.CENTER);

        // Statistics with back button
        JPanel statsPanel = createFieldStatsPanel();
        
        JButton backButton = createStyledButton("⬅ Back to Main Menu", new Color(70, 130, 180));
        backButton.addActionListener(e -> frame.dispose());
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(statsPanel, BorderLayout.CENTER);
        bottomPanel.add(backButton, BorderLayout.SOUTH);
        
        frame.add(bottomPanel, BorderLayout.SOUTH);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    static JPanel createVisualGrid() {
        int plantsToShow = Math.min(lastPlants, 100);
        JPanel gridPanel = new JPanel(new GridLayout(0, 10, 3, 3));
        gridPanel.setBackground(new Color(240, 255, 240));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        for (int i = 0; i < plantsToShow; i++) {
            JLabel plantLabel = new JLabel("🌱", SwingConstants.CENTER);
            plantLabel.setFont(new Font("Arial", Font.PLAIN, 18));
            plantLabel.setOpaque(true);
            plantLabel.setBackground(new Color(144, 238, 144));
            plantLabel.setBorder(BorderFactory.createLineBorder(new Color(0, 100, 0), 1));
            plantLabel.setToolTipText("Plant " + (i + 1));
            gridPanel.add(plantLabel);
        }

        // Fill empty cells for complete grid
        int totalCells = 100;
        for (int i = plantsToShow; i < totalCells; i++) {
            JLabel emptyLabel = new JLabel("○", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 18));
            emptyLabel.setOpaque(true);
            emptyLabel.setBackground(Color.LIGHT_GRAY);
            emptyLabel.setForeground(Color.GRAY);
            gridPanel.add(emptyLabel);
        }

        return gridPanel;
    }

    static JPanel createFieldStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 5));
        panel.setBackground(new Color(255, 255, 240));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        int plantsToShow = Math.min(lastPlants, 100);
        panel.add(createStatLabel("Total Plants Displayed:", String.valueOf(plantsToShow)));
        panel.add(createStatLabel("Field Dimensions:", 
            String.format("%.1fm × %.1fm", Math.sqrt(lastArea), Math.sqrt(lastArea))));
        panel.add(createStatLabel("Plants per Row:", "10 (visual arrangement)"));
        panel.add(createStatLabel("Field Utilization:", "Optimal layout"));

        return panel;
    }

    // ===============================
    // OPTION 14 - CALCULATION HISTORY
    // ===============================
    static void viewCalculationHistory() {
        if (currentUser.isEmpty()) {
            showErrorDialog("Please login first!");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM plantation_records WHERE username = ? ORDER BY calculation_date DESC LIMIT 20";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, currentUser);
            
            ResultSet rs = stmt.executeQuery();
            
            StringBuilder history = new StringBuilder();
            history.append("📚 CALCULATION HISTORY 📚\n\n");
            history.append("👤 User: ").append(currentUser).append("\n\n");
            
            int count = 0;
            while (rs.next()) {
                count++;
                history.append("📋 Record #").append(count).append(":\n");
                history.append("   📍 Area: ").append(rs.getDouble("area")).append(" m²\n");
                history.append("   📏 Spacing: ").append(rs.getDouble("spacing")).append(" m²\n");
                history.append("   🌿 Plants: ").append(rs.getInt("plants_count")).append("\n");
                history.append("   🌾 Crop: ").append(rs.getString("crop_type") != null ? rs.getString("crop_type") : "Not specified").append("\n");
                history.append("   🏺 Soil: ").append(rs.getString("soil_type") != null ? rs.getString("soil_type") : "Not specified").append("\n");
                history.append("   📅 Date: ").append(rs.getTimestamp("calculation_date")).append("\n");
                history.append("   ────────────────────────\n");
            }
            
            if (count == 0) {
                history.append("No calculation history found!\nStart with Option 1 to create records.");
            } else {
                history.append("\n📊 Total records: ").append(count);
            }

            showTextDialogWithBackButton("📚 Calculation History", history.toString());
            
        } catch (SQLException e) {
            showTextDialogWithBackButton("📚 Calculation History", 
                "📊 CALCULATION HISTORY\n\n" +
                "👤 User: " + currentUser + "\n\n" +
                "Database not available in demo mode.\n\n" +
                "Your calculations are still working!\n" +
                "Use Option 1 to create new calculations.");
        }
    }

    // ===============================
    // OPTION 15 - MAP INTEGRATION
    // ===============================
   // ===============================
// OPTION 15 - MAP INTEGRATION
// ===============================
static void mapIntegration() {
    try {
        File mapFile = new File("map.html");
        if (mapFile.exists()) {
            Desktop.getDesktop().browse(mapFile.toURI());
            
            String mapInstructions = 
                "🗺️ INTERACTIVE FIELD MAPPER 🗺️\n\n" +
                "✅ Map tool opened in your browser!\n\n" +
                "📍 TWO METHODS TO MAP YOUR FIELD:\n\n" +
                "METHOD 1: LIVE GPS TRACKING\n" +
                "1. Click 'Start Live Tracking' button\n" +
                "2. Walk around the perimeter of your field\n" +
                "3. The app will record your path with GPS\n" +
                "4. Click 'Stop Tracking' when you complete the boundary\n" +
                "5. Field area will be automatically calculated!\n\n" +
                "METHOD 2: MANUAL DRAWING\n" +
                "1. Click 'Draw Field Boundary' button\n" +
                "2. Click on the map to create field corners\n" +
                "3. Double-click to complete the shape\n" +
                "4. Area will be calculated automatically\n\n" +
                "🌱 CALCULATE PLANTS:\n" +
                "1. Enter your plant spacing (default: 2.5 m²)\n" +
                "2. Click 'Calculate Plants Needed'\n" +
                "3. View results: area, spacing, and total plants\n" +
                "4. Click 'Save to area.txt' to export data\n\n" +
                "💡 TIPS:\n" +
                "• For GPS tracking: Enable location services\n" +
                "• Walk slowly for better accuracy\n" +
                "• Use manual drawing for precise measurements\n" +
                "• Clear button resets everything\n" +
                "• Saved file can be used in Option 1\n\n" +
                "🎯 The calculated values will help you plan your plantation efficiently!";
                
            showInfoDialogWithBackButton("🗺️ Interactive Field Mapper Guide", mapInstructions);
        } else {
            // Map file doesn't exist - offer to create it
            int choice = JOptionPane.showConfirmDialog(null, 
                "Map file 'map.html' not found!\n\n" +
                "Would you like instructions to create it?\n\n" +
                "The map tool includes:\n" +
                "• Live GPS tracking of your field\n" +
                "• Manual drawing on map\n" +
                "• Automatic plant calculation\n" +
                "• Export to use in this program",
                "Map Tool Not Found", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (choice == JOptionPane.YES_OPTION) {
                String instructions = 
                    "📝 HOW TO SET UP THE MAP TOOL:\n\n" +
                    "1. Create a new file named 'map.html' in the same folder as this program\n" +
                    "2. Copy the HTML code for the interactive map\n" +
                    "3. Save the file\n" +
                    "4. Run Option 15 again\n\n" +
                    "The map will include:\n" +
                    "✓ Live GPS tracking feature\n" +
                    "✓ Manual drawing tools\n" +
                    "✓ Automatic area calculation\n" +
                    "✓ Plant count calculator\n" +
                    "✓ Export feature for this program\n\n" +
                    "You can still use all other features of this program!";
                showInfoDialog("Setup Instructions", instructions);
            }
        }
    } catch (Exception e) {
        showErrorDialog("Error opening map: " + e.getMessage() + 
            "\n\nPlease ensure:\n" +
            "1. map.html exists in the program folder\n" +
            "2. You have a default web browser set\n" +
            "3. JavaScript is enabled in your browser\n\n" +
            "You can still use all other calculation features!");
    }
}
    // ===============================
    // HELPER METHODS WITH BACK BUTTONS
    // ===============================
    static void showTextDialogWithBackButton(String title, String text) {
        JFrame frame = new JFrame(title);
        frame.setSize(600, 500);
        frame.setLayout(new BorderLayout());

        JTextArea textArea = createStyledTextArea(text);
        
        JButton backButton = createStyledButton("⬅ Back to Main Menu", new Color(70, 130, 180));
        backButton.addActionListener(e -> frame.dispose());

        frame.add(new JScrollPane(textArea), BorderLayout.CENTER);
        frame.add(backButton, BorderLayout.SOUTH);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    static void showInfoDialogWithBackButton(String title, String message) {
        JFrame frame = new JFrame(title);
        frame.setSize(500, 400);
        frame.setLayout(new BorderLayout());

        JTextArea textArea = createStyledTextArea(message);
        
        JButton backButton = createStyledButton("⬅ Back to Main Menu", new Color(70, 130, 180));
        backButton.addActionListener(e -> frame.dispose());

        frame.add(new JScrollPane(textArea), BorderLayout.CENTER);
        frame.add(backButton, BorderLayout.SOUTH);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    static JPanel createHeaderPanel(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 255, 240));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 100, 0));

        JTextArea subtitleArea = new JTextArea(subtitle);
        subtitleArea.setEditable(false);
        subtitleArea.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitleArea.setBackground(new Color(255, 255, 240));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(subtitleArea, BorderLayout.CENTER);
        return panel;
    }

    static JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 5));
        panel.setBackground(new Color(255, 255, 240));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        int plantsToShow = Math.min(lastPlants, 200);
        panel.add(createStatLabel("Total Plants Displayed:", String.valueOf(plantsToShow)));
        panel.add(createStatLabel("Estimated Rows:", String.valueOf((int)Math.ceil(plantsToShow / 10.0))));
        panel.add(createStatLabel("Plants per Row:", "10 (arranged)"));
        panel.add(createStatLabel("Field Utilization:", "Optimal"));

        return panel;
    }

    static JPanel createStatLabel(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 255, 240));
        
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Arial", Font.PLAIN, 11));
        
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Arial", Font.BOLD, 11));
        valueComp.setForeground(new Color(0, 100, 0));
        
        panel.add(labelComp, BorderLayout.NORTH);
        panel.add(valueComp, BorderLayout.CENTER);
        
        return panel;
    }

    static JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return button;
    }

    static JTextArea createStyledTextArea(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setBackground(new Color(255, 255, 240));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    static void showTextDialog(String title, String text) {
        JTextArea textArea = createStyledTextArea(text);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 500));
        
        JOptionPane.showMessageDialog(null, scrollPane, title, JOptionPane.INFORMATION_MESSAGE);
    }

    static void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(null, message, "❌ Error", JOptionPane.ERROR_MESSAGE);
    }

    static void showSuccessDialog(String message) {
        JOptionPane.showMessageDialog(null, message, "✅ Success", JOptionPane.INFORMATION_MESSAGE);
    }

    static void showInfoDialog(String title, String message) {
        JTextArea textArea = createStyledTextArea(message);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));
        
        JOptionPane.showMessageDialog(null, scrollPane, title, JOptionPane.INFORMATION_MESSAGE);
    }
}