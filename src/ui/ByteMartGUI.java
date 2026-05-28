package ui;
import models.*;
import assets.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;     // FOR RECEIPT PURPOSES
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;



//  ByteMartGUI CLASS

public class ByteMartGUI {

   //  FILE DATABASE – reads & writes all data to /data/
   static class FileDatabase {
   
      private static final String DATA_DIR      = "data";
      private static final String USERS_FILE    = DATA_DIR + File.separator + "users.txt";
      private static final String PRODUCTS_FILE = DATA_DIR + File.separator + "products.txt";
      private static final String TX_FILE       = DATA_DIR + File.separator + "transactions.txt";
   
      static void init() {
         new File(DATA_DIR).mkdirs();
         ensureFile(USERS_FILE,    "username,password,customerType,balance");
         ensureFile(PRODUCTS_FILE, "id,name,price,stock,category,store");
         ensureFile(TX_FILE,       "username,datetime,store,subtotal,discount,total");
      }
   
      private static void ensureFile(String path, String header) {
         File f = new File(path);
         if (!f.exists()) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(f))) {
               pw.println(header);
            } catch (IOException e) {
               System.err.println("Could not create " + path + ": " + e.getMessage());
            }
         }
      }
   
      // ── USERS ─────────────────────────────────────────────
   
      static ArrayList<User> loadUsers() {
         ArrayList<User> list = new ArrayList<>();
         try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))) {
            String line; boolean first = true;
            while ((line = br.readLine()) != null) {
               if (first) { first = false; 
                  continue; }
               line = line.trim();
               if (line.isEmpty()) 
                  continue;
               String[] p = line.split(",", 4);
               if (p.length < 4) 
                  continue;
               User u = new User(p[0], p[1], p[2]);
               u.deposit(Double.parseDouble(p[3]));
               list.add(u);
            }
         } catch (IOException e) {
            System.err.println("Could not load users: " + e.getMessage());
         }
         return list;
      }
   
      static void saveUsers(ArrayList<User> users) {
         try (PrintWriter pw = new PrintWriter(new FileWriter(USERS_FILE))) {
            pw.println("username,password,customerType,balance");
            for (User u : users)
               pw.printf("%s,%s,%s,%.2f%n",
                      u.getUsername(), u.getPassword(),
                      u.getCustomerType(), u.getBalance());
         } catch (IOException e) {
            System.err.println("Could not save users: " + e.getMessage());
         }
      }
   
      // ── PRODUCTS ──────────────────────────────────────────
   
      static void loadProductStock(ArrayList<Product> store1, ArrayList<Product> store2) {
         try (BufferedReader br = new BufferedReader(new FileReader(PRODUCTS_FILE))) {
            String line; boolean first = true;
            while ((line = br.readLine()) != null) {
               if (first) { first = false; 
                  continue; }
               line = line.trim();
               if (line.isEmpty()) 
                  continue;
               String[] p = line.split(",", 6);
               if (p.length < 6) 
                  continue;
               int id    = Integer.parseInt(p[0]);
               int stock = Integer.parseInt(p[3]);
               int store = Integer.parseInt(p[5]);
               ArrayList<Product> list = store == 1 ? store1 : store2;
               for (Product prod : list)
                  if (prod.getId() == id) { prod.setStock(stock); 
                     break; }
            }
         } catch (IOException e) {
            System.err.println("Could not load products: " + e.getMessage());
         }
      }
   
      static void saveProducts(ArrayList<Product> store1, ArrayList<Product> store2) {
         try (PrintWriter pw = new PrintWriter(new FileWriter(PRODUCTS_FILE))) {
            pw.println("id,name,price,stock,category,store");
            for (Product p : store1)
               pw.printf("%d,%s,%.2f,%d,%s,1%n",
                      p.getId(), p.getName(), p.getPrice(), p.getStock(), p.getCategory());
            for (Product p : store2)
               pw.printf("%d,%s,%.2f,%d,%s,2%n",
                      p.getId(), p.getName(), p.getPrice(), p.getStock(), p.getCategory());
         } catch (IOException e) {
            System.err.println("Could not save products: " + e.getMessage());
         }
      }
   
      // ── TRANSACTIONS ──────────────────────────────────────
   
      static void loadTransactions(ArrayList<User> users) {
         try (BufferedReader br = new BufferedReader(new FileReader(TX_FILE))) {
            String line; boolean first = true;
            while ((line = br.readLine()) != null) {
               if (first) { first = false; 
                  continue; }
               line = line.trim();
               if (line.isEmpty()) 
                  continue;
               String[] p = line.split(",", 6);
               if (p.length < 6) 
                  continue;
               String username = p[0];
               double subtotal = Double.parseDouble(p[3]);
               double discount = Double.parseDouble(p[4]);
               double total    = Double.parseDouble(p[5]);
               String entry = String.format(
                      "[%s] %s | Subtotal: PHP %.2f | Disc: PHP %.2f | Paid: PHP %.2f",
                      p[1], p[2], subtotal, discount, total);
               for (User u : users)
                  if (u.getUsername().equals(username)) { u.addTransaction(entry); 
                     break; }
            }
         } catch (IOException e) {
            System.err.println("Could not load transactions: " + e.getMessage());
         }
      }
   
      static void appendTransaction(String username, String store,
                                    double subtotal, double discount, double total) {
         try (PrintWriter pw = new PrintWriter(new FileWriter(TX_FILE, true))) {
            pw.printf("%s,%s,%s,%.2f,%.2f,%.2f%n",
                   username,
                   LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                   store, subtotal, discount, total);
         } catch (IOException e) {
            System.err.println("Could not save transaction: " + e.getMessage());
         }
      }
   }

   // Image helper 
   public ImageIcon getScaledIcon(String imagePath, int targetWidth, int targetHeight) {
      if (imagePath == null || imagePath.isEmpty()) 
         return null;
      try {
      // Instead of new File(), load the image from the project's compiled resource tree
         java.net.URL imgURL = getClass().getResource(imagePath);
      
         if (imgURL != null) {
            BufferedImage originalImage = ImageIO.read(imgURL);
            Image scaledImage = originalImage.getScaledInstance(
                targetWidth, targetHeight, Image.SCALE_SMOOTH);
            return new ImageIcon(scaledImage);
         } else {
         // This will print to the console if the path is still misspelled
            System.out.println("Resource not found: " + imagePath);
         }
      } catch (Exception e) {
         System.out.println("Could not load image: " + imagePath);
      }
      return null;
   }

   // Theme variables 
   private Color THEME_PRIMARY;
   private Color THEME_SECONDARY;
   private Color THEME_BTN;
   private Color THEME_ACCENT;
   private Color THEME_HOVER;
   private Color THEME_SIDEBAR;
   private Color THEME_ACTIVE;

   private static final Color BG_PAGE    = new Color(245, 245, 245);
   private static final Color BG_WHITE   = Color.WHITE;
   private static final Color TEXT_DARK  = new Color(25, 25, 25);
   private static final Color TEXT_MUTED = new Color(115, 115, 115);
   private static final Color BORDER_CLR = new Color(220, 220, 220);

   private static final Color S1_PRIMARY   = new Color(0,  120,  55);
   private static final Color S1_SECONDARY = new Color(0,  100,  45);
   private static final Color S1_BTN       = new Color(0,  120,  55);
   private static final Color S1_ACCENT    = new Color(255, 120,   0);
   private static final Color S1_HOVER     = new Color(235, 252, 238);
   private static final Color S1_SIDEBAR   = new Color(248, 252, 248);
   private static final Color S1_ACTIVE    = new Color(0,   90,  40);

   private static final Color S2_PRIMARY   = new Color(219,  16,  32);
   private static final Color S2_SECONDARY = new Color(175,  12,  26);
   private static final Color S2_BTN       = new Color(219,  16,  32);
   private static final Color S2_ACCENT    = new Color(255, 215,   0);
   private static final Color S2_HOVER     = new Color(255, 250, 235);
   private static final Color S2_SIDEBAR   = new Color(255, 252, 246);
   private static final Color S2_ACTIVE    = new Color(140,  15,  15);

   // App state 
   private ArrayList<User> users = new ArrayList<>();
   private final ArrayList<Product> store1Prods = new ArrayList<>();
   private final ArrayList<Product> store2Prods = new ArrayList<>();
   private ArrayList<Product> products;
   private User currentUser = null;
   private int activeStore = 1;
   private String currentCategory;

   // Frame references
   private JFrame loginFrame;
   private JFrame storeFrame;

   private JPanel  categoryPanel;
   private JPanel  productGridPanel;
   private JLabel  sectionTitle;
   private JLabel  balanceLabel;
   private JLabel  cartCountLabel;
   private JButton storeSwitchBtn1, storeSwitchBtn2;
   
   // MAIN
   public static void main(String[] args) {
      SwingUtilities.invokeLater(
         () -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new ByteMartGUI().init();
         });
   }
   
   // LOAD DATA NEEDED PER USER
   private void init() {
      FileDatabase.init();
      initProducts();
      users = FileDatabase.loadUsers();
      FileDatabase.loadProductStock(store1Prods, store2Prods);
      FileDatabase.loadTransactions(users);
      applyTheme(1);
      showLoginScreen();
   }

   private void persistAll() {
      FileDatabase.saveUsers(users);
      FileDatabase.saveProducts(store1Prods, store2Prods);
   }

   private void applyTheme(int store) {
      activeStore = store;
      if (store == 1) {            // THEME IF FIRST STORE                      
         THEME_PRIMARY = S1_PRIMARY; THEME_SECONDARY = S1_SECONDARY;
         THEME_BTN = S1_BTN; THEME_ACCENT = S1_ACCENT;
         THEME_HOVER = S1_HOVER; THEME_SIDEBAR = S1_SIDEBAR; THEME_ACTIVE = S1_ACTIVE;
         products = store1Prods;
      } else {             // THEME IF SECOND STORE    
         THEME_PRIMARY = S2_PRIMARY; THEME_SECONDARY = S2_SECONDARY;
         THEME_BTN = S2_BTN; THEME_ACCENT = S2_ACCENT;
         THEME_HOVER = S2_HOVER; THEME_SIDEBAR = S2_SIDEBAR; THEME_ACTIVE = S2_ACTIVE;
         products = store2Prods;
      }
      currentCategory = "All";
   }

   private String storeName() { 
      return activeStore == 1 ? "7/11 Store" : "McJollibee"; }    // 2 STORES

   //  LOGIN / REGISTER SCREEN
   private void showLoginScreen() {
      if (storeFrame != null) { storeFrame.dispose(); storeFrame = null; }
      loginFrame = new JFrame("ByteMart – Login");
      loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      loginFrame.setSize(820, 580);
      loginFrame.setLocationRelativeTo(null);
      loginFrame.setResizable(false);
   
      JPanel root = new JPanel(new BorderLayout());
      root.setBackground(BG_PAGE);
      root.add(buildLoginLeft(),  BorderLayout.WEST);
      root.add(buildLoginRight(), BorderLayout.CENTER);
      loginFrame.setContentPane(root);
      loginFrame.setVisible(true);
   }

   private JPanel buildLoginLeft() {          // LEFT SIDE OF LOGIN PAGE
      JPanel left = new JPanel();
      left.setPreferredSize(new Dimension(320, 580));
      left.setBackground(S1_PRIMARY);
      left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
      left.setBorder(new EmptyBorder(60, 40, 60, 40));
   
      JLabel icon = new JLabel("🛒", SwingConstants.CENTER);
      icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
      icon.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      JLabel title = new JLabel("ByteMart");
      title.setFont(new Font("Segoe UI", Font.BOLD, 36));
      title.setForeground(Color.WHITE);
      title.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      JLabel tagline = new JLabel("E-Convenience Store");
      tagline.setFont(new Font("Segoe UI", Font.PLAIN, 15));
      tagline.setForeground(new Color(180, 235, 185));
      tagline.setHorizontalAlignment(SwingConstants.CENTER);
      tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      JSeparator sep = new JSeparator();
      sep.setForeground(new Color(255, 255, 255, 50));
      sep.setPreferredSize(new Dimension(220, 2));
      sep.setMaximumSize(new Dimension(220, 2));
   
      JLabel sub = new JLabel("<html><center>Your one-stop shop<br>for everyday essentials.</center></html>");      // TAGLINE
      sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
      sub.setForeground(new Color(200, 240, 205));
      sub.setHorizontalAlignment(SwingConstants.CENTER);
      sub.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      left.add(Box.createVerticalGlue());
      left.add(icon);
      left.add(Box.createVerticalStrut(16));
      left.add(title);
      left.add(Box.createVerticalStrut(8));
      left.add(tagline);
      left.add(Box.createVerticalStrut(24));
      left.add(sep);
      left.add(Box.createVerticalStrut(20));
      left.add(sub);
      left.add(Box.createVerticalGlue());
      return left;
   }

   private JPanel buildLoginRight() {         // RIGHT SIDE OF LOGIN PAGE
      JPanel right = new JPanel(new GridBagLayout());
      right.setBackground(BG_PAGE);
   
      JPanel card = new JPanel();
      card.setBackground(BG_WHITE);
      card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
      card.setBorder(new EmptyBorder(36, 44, 36, 44));
      card.setPreferredSize(new Dimension(420, 480));
   
      JPanel tabRow = new JPanel(new GridLayout(1, 2, 0, 0));
      tabRow.setOpaque(false);
      tabRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
      JButton loginTab = tabBtn("Login",    true);
      JButton regTab   = tabBtn("Register", false);
      tabRow.add(loginTab); tabRow.add(regTab);
   
      JLabel userLbl = fieldLabel("Username");              // INPUT USERNAME / PASSWORD 
      JTextField userFld = styledField();
      JLabel passLbl = fieldLabel("Password");
      JPasswordField passFld = styledPass();
      JLabel typeLbl = fieldLabel("Account Type");
      typeLbl.setVisible(false);
      JComboBox<String> typeBox = new JComboBox<>(
             new String[]{"Student (20% off)", "PWD (15% off)", "Regular"});
      styleCombo(typeBox);
      typeBox.setVisible(false);
   
      JLabel msgLbl = new JLabel(" ");
      msgLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
      msgLbl.setForeground(Color.RED);
      msgLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      JButton actionBtn = actionButton("Login", S1_BTN);
      actionBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
      actionBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
   
      boolean[] isLogin = {true};
      Runnable clear = 
         () -> {
            userFld.setText(""); passFld.setText(""); typeBox.setSelectedIndex(0);
            msgLbl.setText(" "); msgLbl.setForeground(Color.RED);
         };
      
      // ACTIONS
      loginTab.addActionListener(
         e -> {
            isLogin[0] = true;
            loginTab.setBackground(S1_PRIMARY); loginTab.setForeground(Color.WHITE);
            regTab.setBackground(new Color(235, 238, 235)); regTab.setForeground(TEXT_DARK);
            typeLbl.setVisible(false); typeBox.setVisible(false);
            actionBtn.setText("Login"); clear.run();
         });
   
      regTab.addActionListener(
         e -> {
            isLogin[0] = false;
            regTab.setBackground(S1_PRIMARY); regTab.setForeground(Color.WHITE);
            loginTab.setBackground(new Color(235, 238, 235)); loginTab.setForeground(TEXT_DARK);
            typeLbl.setVisible(true); typeBox.setVisible(true);
            actionBtn.setText("Create Account"); clear.run();
         });
   
      actionBtn.addActionListener(
         e -> {
            String u = userFld.getText().trim();
            String p = new String(passFld.getPassword()).trim();
            if (u.isEmpty() || p.isEmpty()) {
               msgLbl.setForeground(Color.RED);
               msgLbl.setText("Please fill in all fields.");
               return;
            }
            if (isLogin[0]) {
               for (User usr : users) {
                  if (usr.getUsername().equals(u) && usr.getPassword().equals(p)) {
                     currentUser = usr;
                     loginFrame.setVisible(false);
                     showStoreScreen();
                     return;
                  }
               }
               msgLbl.setForeground(Color.RED);
               msgLbl.setText("Invalid username or password.");
            } else {
               for (User usr : users) {
                  if (usr.getUsername().equals(u)) {
                     msgLbl.setForeground(Color.RED);
                     msgLbl.setText("Username already taken.");
                     return;
                  }
               }
               int ti = typeBox.getSelectedIndex();
               User newUser = new User(u, p, ti == 0 ? "Student" : ti == 1 ? "PWD" : "Regular");
               users.add(newUser);
               persistAll();
               assets.SoundPlayer.playSound("dingAudio.wav");
               showThemedMessage(loginFrame, "Account Created",
                  "ACCOUNT SUCCESSFULLY CREATED!",
                  "Welcome, " + u + "! You can now log in.");
               loginTab.doClick();
            }
         });
   
      card.add(tabRow);
      card.add(Box.createVerticalStrut(28));
      card.add(userLbl);  card.add(Box.createVerticalStrut(6));  card.add(userFld);
      card.add(Box.createVerticalStrut(18));
      card.add(passLbl);  card.add(Box.createVerticalStrut(6));  card.add(passFld);
      card.add(Box.createVerticalStrut(18));
      card.add(typeLbl);  card.add(Box.createVerticalStrut(6));  card.add(typeBox);
      card.add(Box.createVerticalStrut(22));
      card.add(msgLbl);
      card.add(Box.createVerticalStrut(12));
      card.add(actionBtn);
      card.add(Box.createVerticalGlue());
   
      right.add(card);
      return right;
   }

   //  STORE SCREEN
   private void showStoreScreen() {
      storeFrame = new JFrame("ByteMart – " + storeName());
      storeFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
      storeFrame.addWindowListener(
         new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
               persistAll();
               System.exit(0);
            }
         });
      storeFrame.setSize(1180, 720);
      storeFrame.setLocationRelativeTo(null);
      storeFrame.setMinimumSize(new Dimension(900, 600));
   
      JPanel root = new JPanel(new BorderLayout(0, 0));
      root.setBackground(BG_PAGE);
      root.add(buildNavbar(),  BorderLayout.NORTH);
      root.add(buildSidebar(), BorderLayout.WEST);
      root.add(buildMain(),    BorderLayout.CENTER);
   
      storeFrame.setContentPane(root);
      storeFrame.setVisible(true);
      loadCategory(currentCategory);
   }

   // Navbar 
   private JPanel buildNavbar() {
      JPanel nav = new JPanel(new BorderLayout());
      nav.setBackground(THEME_PRIMARY);
      nav.setPreferredSize(new Dimension(0, 58));
      nav.setBorder(new EmptyBorder(16, 18, 16, 18));       //  more top/bottom padding
   
      JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));   //  vertical gap
      left.setOpaque(false);
      JLabel logo = new JLabel("🛒  ByteMart");
      logo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
      logo.setForeground(Color.WHITE);
      logo.setPreferredSize(new Dimension(135, 30));
      logo.setVerticalAlignment(SwingConstants.CENTER);      //  centers vertically
      left.add(logo);
   
      JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
      center.setOpaque(false);
      storeSwitchBtn1 = storePillBtn("🏪  7/11 Store", activeStore == 1);
      storeSwitchBtn2 = storePillBtn("🍔  McJollibee", activeStore == 2);
      storeSwitchBtn1.addActionListener(e -> switchStore(1));
      storeSwitchBtn2.addActionListener(e -> switchStore(2));
      center.add(storeSwitchBtn1);
      center.add(Box.createHorizontalStrut(4));
      center.add(storeSwitchBtn2);
   
      JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
      right.setOpaque(false);
      balanceLabel = new JLabel("PHP 0.00");
      balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
      balanceLabel.setForeground(Color.WHITE);
      balanceLabel.setHorizontalAlignment(SwingConstants.CENTER);
      balanceLabel.setPreferredSize(new Dimension(100, 34));
   
      cartCountLabel = new JLabel("🛒  Cart (0)");
      cartCountLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
      cartCountLabel.setForeground(Color.WHITE);
      cartCountLabel.setHorizontalAlignment(SwingConstants.CENTER);
      cartCountLabel.setPreferredSize(new Dimension(95, 34));
      cartCountLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
      cartCountLabel.addMouseListener(
         new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showCartDialog(); }
         });
   
      right.add(balanceLabel);
      right.add(cartCountLabel);
      right.add(userBadge());
   
      nav.add(left,   BorderLayout.WEST);
      nav.add(center, BorderLayout.CENTER);
      nav.add(right,  BorderLayout.EAST);
      nav.setPreferredSize(new Dimension(0, 70));     // increase navbar height
   
      refreshHeader();
      return nav;
   }

   // Sidebar
   private JScrollPane buildSidebar() {
      JPanel menuPanel = new JPanel();
      menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
      menuPanel.setBackground(BG_WHITE);
      menuPanel.setBorder(new EmptyBorder(16, 12, 16, 12));
   
      // BUTTONS FOR SIDEBAR
      menuPanel.add(sidebarBtn("🛒", "Shop",    true,  e -> loadCategory("All")));
      menuPanel.add(Box.createVerticalStrut(8));
      menuPanel.add(sidebarBtn("🛒", "My Cart", false, e -> showCartDialog()));
      menuPanel.add(Box.createVerticalStrut(8));
      menuPanel.add(sidebarBtn("➕", "Deposit", false, e -> showDepositDialog()));
      menuPanel.add(Box.createVerticalStrut(8));
      menuPanel.add(sidebarBtn("💼", "Balance", false, e -> showBalanceDialog()));
      menuPanel.add(Box.createVerticalStrut(8));
      menuPanel.add(sidebarBtn("🕘", "History", false, e -> showTransactionHistory()));
      menuPanel.add(Box.createVerticalStrut(8));
      menuPanel.add(sidebarBtn("↪",  "Logout",  false, 
         e -> {
            currentUser = null;
            storeFrame.dispose(); storeFrame = null;
            applyTheme(1);
            showLoginScreen();
         }));
      menuPanel.add(Box.createVerticalGlue());
   
      JScrollPane sp = new JScrollPane(menuPanel);
      sp.setPreferredSize(new Dimension(170, 0));
      sp.setBorder(new MatteBorder(0, 0, 0, 1, BORDER_CLR));
      sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
      sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
      return sp;
   }
   
   private String[][] getCategories() {      // TAGS
      return activeStore == 1
             ? new String[][]{{"🍟","Snacks"},{"🥤","Drinks"},{"🍜","Instant Noodles"},{"🧴","Toiletries"},{"📚","School Supplies"}}
             : new String[][]{{"🍗","Meals"},{"🍟","Sides"},{"🥤","Drinks"},{"🍦","Desserts"}};
   }

   private JLabel userBadge() {
      String disc = currentUser.getCustomerType().equals("Student") ? " (20% OFF)"
             : currentUser.getCustomerType().equals("PWD") ? " (15% OFF)" : "";
      JLabel badge = new JLabel("<html><b>Hi, " + currentUser.getUsername() + "!</b><br>"
             + "<span style='font-size:9px;'>" + currentUser.getCustomerType() + disc + "</span></html>");
      badge.setFont(new Font("Segoe UI", Font.PLAIN, 12));
      badge.setForeground(Color.WHITE);
      badge.setPreferredSize(new Dimension(120, 38));
      return badge;
   }

   private JButton sidebarBtn(String icon, String text, boolean active, ActionListener action) {
      JButton btn = new JButton(icon + "   " + text);
      btn.setFont(new Font("Segoe UI Emoji", active ? Font.BOLD : Font.PLAIN, 14));
      btn.setHorizontalAlignment(SwingConstants.LEFT);
      btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setOpaque(true);
      btn.setBackground(active ? THEME_HOVER : BG_WHITE);
      btn.setForeground(active ? THEME_PRIMARY : TEXT_DARK);
      btn.setBorder(new EmptyBorder(10, 12, 10, 12));
      btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
      btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
      btn.addActionListener(action);
      return btn;
   }

   private JButton categoryChip(String emoji, String label) {
      JButton btn = new JButton((label.equals("All") ? "" : emoji + "  ") + label);
      btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
      btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setOpaque(true);
      int textWidth = label.length() * 9;
      int iconWidth = label.equals("All") ? 34 : 54;
      btn.setPreferredSize(new Dimension(Math.max(88, textWidth + iconWidth), 34));
      btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
      btn.addActionListener(e -> loadCategory(label));
      return btn;
   }

   // Main product area 
   private JPanel buildMain() {
      JPanel main = new JPanel(new BorderLayout());
      main.setBackground(BG_PAGE);
   
      JPanel top = new JPanel(new BorderLayout(16, 10));
      top.setBackground(BG_PAGE);
      top.setBorder(new EmptyBorder(22, 26, 4, 26));
   
      JPanel welcome = new JPanel();
      welcome.setOpaque(false);
      welcome.setLayout(new BoxLayout(welcome, BoxLayout.Y_AXIS));
      sectionTitle = new JLabel(activeStore == 1
             ? "Welcome back, " + currentUser.getUsername() + "! 👋"
             : "Welcome to McJollibee! 🍗");
      sectionTitle.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
      sectionTitle.setForeground(activeStore == 1 ? TEXT_DARK : THEME_PRIMARY);
      JLabel subtitle = new JLabel(activeStore == 1
             ? "What would you like to buy today?"
             : "Delicious meals made for you!");
      subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
      subtitle.setForeground(TEXT_MUTED);
      welcome.add(sectionTitle);
      welcome.add(Box.createVerticalStrut(4));
      welcome.add(subtitle);
   
      JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
      searchPanel.setOpaque(false);
      JTextField searchFld = new JTextField();
      searchFld.setFont(new Font("Segoe UI", Font.PLAIN, 13));
      searchFld.setPreferredSize(new Dimension(260, 36));
      searchFld.setBorder(BorderFactory.createCompoundBorder(
             new LineBorder(new Color(210, 210, 210), 1, true),
             new EmptyBorder(6, 12, 6, 12)));
      JButton searchBtn = new JButton("Search");
      searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
      searchBtn.setFocusPainted(false); searchBtn.setBorderPainted(false);
      searchBtn.setBackground(THEME_PRIMARY); searchBtn.setForeground(Color.WHITE);
      searchBtn.setOpaque(true); searchBtn.setPreferredSize(new Dimension(72, 36));
      searchBtn.addActionListener(e -> showSearchDialog(searchFld.getText().trim()));
      searchFld.addActionListener(e -> showSearchDialog(searchFld.getText().trim()));
      searchPanel.add(searchFld); searchPanel.add(searchBtn);
   
      categoryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
      categoryPanel.setOpaque(false);
      categoryPanel.add(categoryChip("All", "All"));
      for (String[] cat : getCategories())
         categoryPanel.add(categoryChip(cat[0], cat[1]));
   
      top.add(welcome,       BorderLayout.WEST);
      top.add(searchPanel,   BorderLayout.EAST);
      top.add(categoryPanel, BorderLayout.SOUTH);
   
      class ProductGridPanel extends JPanel implements Scrollable {      // makes it scrollable
         ProductGridPanel() { super(new GridLayout(0, 4, 20, 20)); }
         public Dimension getPreferredSize() {
            Dimension size = super.getPreferredSize();
            return new Dimension(Math.max(size.width, 960), size.height);
         }
         public Dimension getPreferredScrollableViewportSize() { 
            return getPreferredSize(); }
         public int getScrollableUnitIncrement(Rectangle r, int o, int d) { 
            return 20; }
         public int getScrollableBlockIncrement(Rectangle r, int o, int d) { 
            return 100; }
         public boolean getScrollableTracksViewportWidth()  { 
            return false; }
         public boolean getScrollableTracksViewportHeight() { 
            return false; }
      }
   
      productGridPanel = new ProductGridPanel();
      productGridPanel.setBackground(BG_PAGE);
      productGridPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
   
      JScrollPane sp = new JScrollPane(productGridPanel);
      sp.setBorder(null);
      sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
      sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
      sp.getHorizontalScrollBar().setUnitIncrement(20);
      sp.getVerticalScrollBar().setUnitIncrement(20);
      sp.setBackground(BG_PAGE);
   
      JPanel inner = new JPanel(new BorderLayout());
      inner.setBackground(BG_PAGE);
      inner.setBorder(new EmptyBorder(10, 26, 16, 26));
      inner.add(sp, BorderLayout.CENTER);
   
      main.add(top,   BorderLayout.NORTH);
      main.add(inner, BorderLayout.CENTER);
   
      JPanel bot = new JPanel(new BorderLayout());
      bot.setBackground(THEME_PRIMARY);
      bot.setBorder(new EmptyBorder(8, 24, 8, 24));
      JLabel footer = new JLabel(activeStore == 1
             ? "🛡  7/11 Store - Always here for you!"
             : "🍔  McJollibee - I'm lovin' it, at Jollibee! ❤");
      footer.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
      footer.setForeground(Color.WHITE);
      JButton chkBtn = actionButton("Checkout →", THEME_ACCENT);
      chkBtn.setForeground(activeStore == 1 ? Color.WHITE : TEXT_DARK);
      chkBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
      chkBtn.setPreferredSize(new Dimension(140, 34));
      chkBtn.addActionListener(e -> checkout());
      bot.add(footer, BorderLayout.WEST);
      bot.add(chkBtn, BorderLayout.EAST);
      main.add(bot, BorderLayout.SOUTH);
      return main;
   }

   // Switch store method
   private void switchStore(int store) {
      if (activeStore == store) 
         return;
      if (store == 1) {
         assets.SoundPlayer.playSound("switch1.wav");       // sfx *ding*
      } else {
         assets.SoundPlayer.playSound("switch2.wav");
      }
      applyTheme(store);
      storeFrame.dispose(); storeFrame = null;
      showStoreScreen();
   }


   //  LOAD CATEGORY & BUILD PRODUCT CARD
   private void loadCategory(String cat) {
      currentCategory = cat;
      for (Component c : categoryPanel.getComponents()) {
         if (c instanceof JButton) {
            JButton b = (JButton) c;
            boolean active = b.getText().contains(cat);
            b.setBackground(active ? THEME_PRIMARY : BG_WHITE);
            b.setForeground(active ? Color.WHITE : TEXT_DARK);
            b.setBorder(BorderFactory.createCompoundBorder(
                   new LineBorder(active ? THEME_PRIMARY : new Color(220, 220, 220), 1, true),
                   new EmptyBorder(7, 14, 7, 14)));
         }
      }
      productGridPanel.removeAll();
      for (Product p : products)
         if (cat.equals("All") || p.getCategory().equals(cat))
            productGridPanel.add(buildProductCard(p));
      productGridPanel.revalidate();
      productGridPanel.repaint();
   }

   private JPanel buildProductCard(Product product) {
      JPanel card = new JPanel(new BorderLayout(10, 8));
      card.setBackground(BG_WHITE);
      card.setPreferredSize(new Dimension(260, 210));
      card.setMinimumSize(new Dimension(260, 210));
      card.setMaximumSize(new Dimension(260, 210));
      card.setBorder(BorderFactory.createCompoundBorder(
             new LineBorder(BORDER_CLR, 1, true),
             new EmptyBorder(12, 12, 12, 12)));
   
      JPanel topRow = new JPanel(new BorderLayout(12, 0));
      topRow.setOpaque(false);
   
      JLabel imgLbl = new JLabel();
      imgLbl.setPreferredSize(new Dimension(80, 80));
      imgLbl.setHorizontalAlignment(SwingConstants.CENTER);
      imgLbl.setVerticalAlignment(SwingConstants.CENTER);
   
      ImageIcon icon = getScaledIcon(product.getImagePath(), 84, 84);
      if (icon != null) {
         imgLbl.setIcon(icon);
         imgLbl.setText("");
      } else {
         imgLbl.setIcon(null);
         imgLbl.setText(getEmoji(product.getCategory()));
         imgLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 44));
      }
   
      JPanel imgBox = new JPanel(new BorderLayout());
      imgBox.setOpaque(false);
      imgBox.setBorder(new EmptyBorder(8, 0, 0, 0));
      imgBox.add(imgLbl, BorderLayout.NORTH);
   
      JPanel details = new JPanel();
      details.setOpaque(false);
      details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
   
      JLabel nameLbl = new JLabel("<html><b>" + product.getName() + "</b></html>");
      nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
      nameLbl.setForeground(TEXT_DARK);
      nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
   
      JLabel catLbl = new JLabel(product.getCategory());
      catLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
      catLbl.setForeground(TEXT_MUTED);
      catLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
   
      JLabel priceLbl = new JLabel("PHP " + String.format("%.0f", product.getPrice()));
      priceLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
      priceLbl.setForeground(THEME_PRIMARY);
      priceLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
   
      Color stockClr = product.getStock() == 0 ? Color.RED
             : product.getStock() <= 3 ? new Color(200, 100, 0) : TEXT_MUTED;
      JLabel stockLbl = new JLabel("Stock: " + product.getStock());
      stockLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
      stockLbl.setForeground(stockClr);
      stockLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
   
      details.add(nameLbl); details.add(Box.createVerticalStrut(3));
      details.add(catLbl);  details.add(Box.createVerticalStrut(5));
      details.add(priceLbl);details.add(Box.createVerticalStrut(2));
      details.add(stockLbl);
   
      topRow.add(imgBox,   BorderLayout.WEST);
      topRow.add(details,  BorderLayout.CENTER);
   
      final int[] qtyValue = { product.getStock() == 0 ? 0 : 1 };
      JPanel bottom = new JPanel();
      bottom.setOpaque(false);
      bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
   
      JPanel qtyPanel = new JPanel(new GridLayout(1, 3, 0, 0));
      qtyPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
      qtyPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
      JButton minusBtn = quantityBtn("-");
      JButton plusBtn  = quantityBtn("+");
      JLabel qtyLbl = new JLabel(String.valueOf(qtyValue[0]), SwingConstants.CENTER);
      qtyLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
      qtyLbl.setOpaque(true);
      qtyLbl.setBackground(new Color(248, 248, 248));
      qtyLbl.setBorder(new MatteBorder(1, 0, 1, 0, BORDER_CLR));
      minusBtn.addActionListener(
         e -> {
            if (qtyValue[0] > 1) {
               assets.SoundPlayer.playSound("deduct.wav");
               qtyLbl.setText(String.valueOf(--qtyValue[0]));
            }
         });
      plusBtn.addActionListener(
         e -> {
            if (qtyValue[0] < product.getStock()) {
               assets.SoundPlayer.playSound("add.wav");
               qtyLbl.setText(String.valueOf(++qtyValue[0]));
            }
         });
      qtyPanel.add(minusBtn); qtyPanel.add(qtyLbl); qtyPanel.add(plusBtn);
   
      JButton addBtn = actionButton("Add to Cart", THEME_BTN);
      addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
      addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
      addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
      addBtn.setEnabled(product.getStock() > 0);
      addBtn.addActionListener(
         e -> {
            if (product.getStock() == 0) {
               JOptionPane.showMessageDialog(storeFrame, "This item is out of stock.", "Out of Stock", JOptionPane.WARNING_MESSAGE);
               return;
            }
            int q = Math.min(qtyValue[0], product.getStock());
            currentUser.getCart().addToCart(product, q);
            product.setStock(product.getStock() - q);
            persistAll();
            refreshHeader();
            loadCategory(currentCategory);
            showToast("Added " + q + "×  " + product.getName() + " to cart!");
         });
   
      bottom.add(qtyPanel);
      bottom.add(Box.createVerticalStrut(8));
      bottom.add(addBtn);
   
      card.add(topRow, BorderLayout.CENTER);
      card.add(bottom, BorderLayout.SOUTH);
   
      card.addMouseListener(
         new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
               card.setBackground(THEME_HOVER);
               card.setBorder(BorderFactory.createCompoundBorder(
                  new LineBorder(THEME_PRIMARY, 1, true), new EmptyBorder(12, 12, 12, 12)));
            }
            public void mouseExited(MouseEvent e) {
               card.setBackground(BG_WHITE);
               card.setBorder(BorderFactory.createCompoundBorder(
                  new LineBorder(BORDER_CLR, 1, true), new EmptyBorder(12, 12, 12, 12)));
            }
         });
      return card;
   }

   //  DIALOGS / popup messages
   private void showCartDialog() {
      Cart cart = currentUser.getCart();
      JDialog d = new JDialog(storeFrame, "Your Cart", true);
      d.setSize(640, 520);
      d.setLocationRelativeTo(storeFrame);
   
      JPanel root = themedDialogRoot("Your Cart", "Review your items before checkout.");
   
      if (cart.getItems().isEmpty()) {
         JLabel e = new JLabel("Your cart is empty.", SwingConstants.CENTER);
         e.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));
         e.setForeground(TEXT_MUTED);
         e.setBorder(new EmptyBorder(50, 20, 50, 20));
         root.add(e, BorderLayout.CENTER);
      } else {
         String[] cols = {"Product","Price","Qty","Subtotal","  ","  "};
         Object[][] data = new Object[cart.getItems().size()][6];
         for (int i = 0; i < cart.getItems().size(); i++) {
            CartItem ci = cart.getItems().get(i);
            data[i][0] = ci.getProduct().getName();
            data[i][1] = "PHP " + String.format("%.2f", ci.getProduct().getPrice());
            data[i][2] = ci.getQuantity();
            data[i][3] = "PHP " + String.format("%.2f", ci.getSubtotal());
            data[i][4] = "Change Quantity";
            data[i][5] = "Remove";
         }
         JTable tbl = 
            new JTable(data, cols) { 
               public boolean isCellEditable(int r, int c) { 
                  return false; } };
         tbl.setRowHeight(38);
         tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
         tbl.setGridColor(new Color(230, 238, 230));
         tbl.setShowVerticalLines(false);
         tbl.setSelectionBackground(THEME_HOVER);
         tbl.setSelectionForeground(TEXT_DARK);
         tbl.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
         tbl.getTableHeader().setBackground(new Color(232, 248, 236));
         tbl.getTableHeader().setForeground(TEXT_DARK);
         tbl.getTableHeader().setPreferredSize(new Dimension(0, 36));
         tbl.getTableHeader().setDefaultRenderer(
            (table, value, isSelected, hasFocus, row, col) -> {
               JLabel lb = new JLabel(value == null ? "" : value.toString(), SwingConstants.LEFT);
               lb.setFont(new Font("Segoe UI", Font.BOLD, 12));
               lb.setForeground(TEXT_DARK);
               lb.setBackground(new Color(232, 248, 236));
               lb.setOpaque(true);
               lb.setBorder(BorderFactory.createCompoundBorder(
                  new MatteBorder(0, 0, 2, 1, THEME_PRIMARY),
                  new EmptyBorder(8, 8, 8, 8)));
               return lb;
            });
         tbl.getColumnModel().getColumn(4).setCellRenderer(
            (t2, v, sel, foc, row, col) -> {
               JLabel lb = new JLabel("Change Quantity", SwingConstants.CENTER);
               lb.setFont(new Font("Segoe UI", Font.BOLD, 11));
               lb.setForeground(THEME_PRIMARY);
               lb.setOpaque(true); lb.setBackground(sel ? THEME_HOVER : BG_WHITE); 
               return lb;
            });
         tbl.getColumnModel().getColumn(5).setCellRenderer(
            (t2, v, sel, foc, row, col) -> {
               JLabel lb = new JLabel("Remove", SwingConstants.CENTER);
               lb.setFont(new Font("Segoe UI", Font.BOLD, 11));
               lb.setForeground(new Color(185, 45, 45));
               lb.setOpaque(true); lb.setBackground(sel ? new Color(255, 235, 235) : BG_WHITE); 
               return lb;
            });
         tbl.addMouseListener(
            new MouseAdapter() {
               public void mouseClicked(MouseEvent e) {
                  int col = tbl.columnAtPoint(e.getPoint()), row = tbl.rowAtPoint(e.getPoint());
                  if (col == 4) {
                     CartItem ci = cart.getItems().get(row);
                     int avail = ci.getProduct().getStock() + ci.getQuantity();
                     Integer newQty = showQuantityChangeDialog(d, ci.getQuantity(), avail);
                     if (newQty == null) 
                        return;
                     ci.getProduct().setStock(avail - newQty);
                     ci.setQuantity(newQty);
                     persistAll();
                     refreshHeader(); loadCategory(currentCategory);
                     d.dispose(); showCartDialog();
                  } else if (col == 5) {
                     CartItem ci = cart.getItems().get(row);
                     ci.getProduct().setStock(ci.getProduct().getStock() + ci.getQuantity());
                     cart.removeItem(ci.getProduct().getId());
                     persistAll();
                     refreshHeader(); loadCategory(currentCategory);
                     d.dispose(); showCartDialog();
                  }
               }
            });
         JScrollPane tablePane = new JScrollPane(tbl);
         tablePane.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(18, 22, 8, 22), new LineBorder(BORDER_CLR, 1, true)));
         root.add(tablePane, BorderLayout.CENTER);
      
         double tot = cart.getTotal();
         double disc = currentUser.getCustomerType().equals("Student") ? tot*0.20
                : currentUser.getCustomerType().equals("PWD") ? tot*0.15 : 0;
         double final_ = tot - disc;
      
         JPanel bot = new JPanel(new GridLayout(0, 1, 0, 8));
         bot.setBackground(BG_PAGE);
         bot.setBorder(new EmptyBorder(12, 22, 22, 22));
         JLabel subtotal = label("Subtotal: PHP " + String.format("%.2f", tot));
         subtotal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
         bot.add(subtotal);
         if (disc > 0) {
            JLabel dl = label("Discount (" + currentUser.getCustomerType() + "): -PHP " + String.format("%.2f", disc));
            dl.setForeground(new Color(0, 140, 60)); bot.add(dl);
         }
         JLabel tl = new JLabel("Total: PHP " + String.format("%.2f", final_));
         tl.setFont(new Font("Segoe UI", Font.BOLD, 16));
         tl.setForeground(THEME_PRIMARY);
         bot.add(tl);
         JButton co = actionButton("Proceed to Checkout  ->", THEME_ACCENT);
         co.setFont(new Font("Segoe UI", Font.BOLD, 13));
         co.setForeground(activeStore == 1 ? Color.WHITE : TEXT_DARK);
         co.setPreferredSize(new Dimension(0, 38));
         co.addActionListener(e -> { d.dispose(); checkout(); });
         bot.add(Box.createVerticalStrut(2)); bot.add(co);
         root.add(bot, BorderLayout.SOUTH);
      }
      d.setContentPane(root);
      d.setVisible(true);
   }

   private void checkout() {
      Cart cart = currentUser.getCart();
      if (cart.getItems().isEmpty()) {
         JOptionPane.showMessageDialog(storeFrame, "Your cart is empty!", "ByteMart", JOptionPane.INFORMATION_MESSAGE);
         assets.SoundPlayer.playSound("transactionfailed.wav");
         return;
      }
      double tot    = cart.getTotal();
      double disc   = currentUser.getCustomerType().equals("Student") ? tot*0.20
             : currentUser.getCustomerType().equals("PWD") ? tot*0.15 : 0;
      double final_ = tot - disc;
   
      if (currentUser.getBalance() < final_) {
         assets.SoundPlayer.playSound("transactionfailed.wav");
         showInsufficientBalanceDialog(final_);
         return;
      }
      if (!showCheckoutConfirm(tot, disc, final_)) 
         return;
   
      currentUser.deductBalance(final_);
      currentUser.addTransaction(String.format(
             "[%s] %s | Subtotal: PHP %.2f | Disc: PHP %.2f | Paid: PHP %.2f",
             LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
             storeName(), tot, disc, final_));
   
      FileDatabase.appendTransaction(
             currentUser.getUsername(), storeName(), tot, disc, final_);
   
      String receipt = buildReceiptText(cart, tot, disc, final_);
      cart.clearCart();
   
      persistAll();
      refreshHeader();
      loadCategory(currentCategory);
      assets.SoundPlayer.playSound("dingAudio.wav");
      showReceiptDialog(storeName(), receipt);
   }

   private void showDepositDialog() {
      JDialog d = new JDialog(storeFrame, "Deposit Funds", true);
      d.setSize(380, 250);
      d.setLocationRelativeTo(storeFrame);
      JPanel root = themedDialogRoot("Deposit Funds", "Add money to your ByteMart wallet.");
      JPanel body = new JPanel();
      body.setOpaque(false);
      body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
      body.setBorder(new EmptyBorder(18, 24, 22, 24));
   
      JLabel current = new JLabel("Current balance: PHP " + String.format("%.2f", currentUser.getBalance()));
      current.setFont(new Font("Segoe UI", Font.BOLD, 13));
      current.setForeground(THEME_PRIMARY);
      current.setAlignmentX(Component.LEFT_ALIGNMENT);
   
      JLabel prompt = new JLabel("Amount to deposit");
      prompt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
      prompt.setForeground(TEXT_MUTED);
      prompt.setAlignmentX(Component.LEFT_ALIGNMENT);
   
      JTextField amountFld = new JTextField();
      amountFld.setFont(new Font("Segoe UI", Font.BOLD, 16));
      amountFld.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
      amountFld.setBorder(BorderFactory.createCompoundBorder(
             new LineBorder(new Color(210, 210, 210), 1, true), new EmptyBorder(8, 12, 8, 12)));
   
      JLabel msg = new JLabel(" ");
      msg.setFont(new Font("Segoe UI", Font.PLAIN, 12));
      msg.setForeground(new Color(185, 45, 45));
      msg.setAlignmentX(Component.LEFT_ALIGNMENT);
   
      JButton addBtn = actionButton("Deposit", THEME_PRIMARY);
      addBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
      addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
      addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      ActionListener depositAction = 
         e -> {
            try {
               double amt = Double.parseDouble(amountFld.getText().trim());
               if (amt <= 0) throw new NumberFormatException();
               currentUser.deposit(amt);
               persistAll();
               refreshHeader();
               d.dispose();
               assets.SoundPlayer.playSound("switch1.wav");
               showThemedMessage(storeFrame, "Deposit Successful", "FUNDS ADDED!",
                  "PHP " + String.format("%.2f", amt) + " was added to your wallet.");
            } catch (NumberFormatException ex) {
               msg.setText("Please enter a valid positive amount.");
            }
         };
      addBtn.addActionListener(depositAction);
      amountFld.addActionListener(depositAction);
   
      body.add(current);
      body.add(Box.createVerticalStrut(16));
      body.add(prompt); body.add(Box.createVerticalStrut(6));
      body.add(amountFld); body.add(Box.createVerticalStrut(6));
      body.add(msg); body.add(Box.createVerticalStrut(8));
      body.add(addBtn);
      root.add(body, BorderLayout.CENTER);
      d.setContentPane(root);
      d.setVisible(true);
   }

   private void showBalanceDialog() {
      showThemedMessage(storeFrame, "Wallet Balance", "CURRENT BALANCE",
             "You have PHP " + String.format("%.2f", currentUser.getBalance()) + " in your wallet.");
   }

   private boolean showCheckoutConfirm(double subtotal, double discount, double total) {
      final boolean[] confirmed = {false};
      JDialog d = new JDialog(storeFrame, "Checkout", true);
      d.setSize(430, 390); d.setLocationRelativeTo(storeFrame);
      JPanel root = themedDialogRoot("Checkout", "Confirm your ByteMart purchase.");
      JPanel body = new JPanel();
      body.setBackground(BG_PAGE);
      body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
      body.setBorder(new EmptyBorder(22, 28, 30, 28));
   
      JPanel summary = new JPanel(new GridLayout(0, 2, 12, 10));
      summary.setBackground(BG_WHITE);
      summary.setBorder(BorderFactory.createCompoundBorder(
             new LineBorder(BORDER_CLR, 1, true), new EmptyBorder(16, 18, 16, 18)));
      addSummaryRow(summary, "Subtotal", "PHP " + String.format("%.2f", subtotal), TEXT_DARK);
      addSummaryRow(summary, "Discount", "-PHP " + String.format("%.2f", discount), new Color(0, 140, 60));
      addSummaryRow(summary, "Total",    "PHP " + String.format("%.2f", total),    THEME_PRIMARY);
   
      JLabel confirm = new JLabel("Confirm purchase?", SwingConstants.CENTER);
      confirm.setFont(new Font("Segoe UI", Font.BOLD, 14));
      confirm.setForeground(TEXT_DARK);
      confirm.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
      actions.setOpaque(false); actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
      JButton yes = actionButton("Yes, Checkout", THEME_PRIMARY);
      yes.setFont(new Font("Segoe UI", Font.BOLD, 13));
      JButton no = actionButton("Cancel", new Color(130, 130, 130));
      no.setFont(new Font("Segoe UI", Font.BOLD, 13));
      yes.addActionListener(e -> { confirmed[0] = true; d.dispose(); });
      no .addActionListener(e -> d.dispose());
      actions.add(yes); actions.add(no);
   
      body.add(summary); body.add(Box.createVerticalStrut(22));
      body.add(confirm); body.add(Box.createVerticalStrut(22));
      body.add(actions);
      root.add(body, BorderLayout.CENTER);
      d.setContentPane(root); d.setVisible(true);
      return confirmed[0];
   }

   private void showInsufficientBalanceDialog(double required) {
      JDialog d = new JDialog(storeFrame, "Insufficient Balance", true);
      d.setSize(430, 390); d.setLocationRelativeTo(storeFrame);
      JPanel root = themedDialogRoot("Insufficient Balance", "Your wallet needs more funds for this purchase.");
      JPanel body = new JPanel();
      body.setBackground(BG_PAGE);
      body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
      body.setBorder(new EmptyBorder(22, 28, 32, 28));
   
      JPanel summary = new JPanel(new GridLayout(0, 2, 12, 10));
      summary.setBackground(BG_WHITE);
      summary.setBorder(BorderFactory.createCompoundBorder(
             new LineBorder(BORDER_CLR, 1, true), new EmptyBorder(16, 18, 16, 18)));
      addSummaryRow(summary, "Balance",  "PHP " + String.format("%.2f", currentUser.getBalance()), new Color(185, 45, 45));
      addSummaryRow(summary, "Required", "PHP " + String.format("%.2f", required),                 THEME_PRIMARY);
      addSummaryRow(summary, "Short by", "PHP " + String.format("%.2f", required - currentUser.getBalance()), new Color(185, 45, 45));
   
      JLabel hint = new JLabel("Deposit more funds, then try checkout again.", SwingConstants.CENTER);
      hint.setFont(new Font("Segoe UI", Font.PLAIN, 13));
      hint.setForeground(TEXT_MUTED); hint.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
      actions.setOpaque(false); actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
      JButton dep   = actionButton("Deposit Now", THEME_PRIMARY);
      dep.setFont(new Font("Segoe UI", Font.BOLD, 13));
      JButton close = actionButton("Close", new Color(130, 130, 130));
      close.setFont(new Font("Segoe UI", Font.BOLD, 13));
      dep  .addActionListener(e -> { d.dispose(); showDepositDialog(); });
      close.addActionListener(e -> d.dispose());
      actions.add(dep); actions.add(close);
   
      body.add(summary); body.add(Box.createVerticalStrut(22));
      body.add(hint);    body.add(Box.createVerticalStrut(24));
      body.add(actions);
      root.add(body, BorderLayout.CENTER);
      d.setContentPane(root); d.setVisible(true);
   }

   private Integer showQuantityChangeDialog(Component parent, int currentQty, int maxQty) {
      final Integer[] result = {null};
      Window owner = SwingUtilities.getWindowAncestor(parent);
      JDialog d = new JDialog(owner, "Change Quantity", Dialog.ModalityType.APPLICATION_MODAL);
      d.setSize(330, 270); d.setLocationRelativeTo(parent);
      JPanel root = themedDialogRoot("Change Quantity", "Choose a quantity from 1 to " + maxQty + ".");
      JPanel body = new JPanel();
      body.setBackground(BG_PAGE);
      body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
      body.setBorder(new EmptyBorder(20, 24, 28, 24));
   
      JLabel lbl = new JLabel("New quantity");
      lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
      lbl.setForeground(TEXT_MUTED);
      lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
   
      JSpinner qty = new JSpinner(new SpinnerNumberModel(currentQty, 1, maxQty, 1));
      qty.setFont(new Font("Segoe UI", Font.BOLD, 15));
      qty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
      JComponent editor = qty.getEditor();
      if (editor instanceof JSpinner.DefaultEditor) {
         JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
         tf.setHorizontalAlignment(SwingConstants.CENTER);
         tf.setFont(new Font("Segoe UI", Font.BOLD, 15));
      }
   
      JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
      actions.setOpaque(false); actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
      JButton ok     = actionButton("Update", THEME_PRIMARY);
      ok.setFont(new Font("Segoe UI", Font.BOLD, 12));
      JButton cancel = actionButton("Cancel", new Color(130, 130, 130));
      cancel.setFont(new Font("Segoe UI", Font.BOLD, 12));
      ok    .addActionListener(e -> { result[0] = (Integer) qty.getValue(); d.dispose(); });
      cancel.addActionListener(e -> d.dispose());
      actions.add(ok); actions.add(cancel);
   
      body.add(lbl); body.add(Box.createVerticalStrut(6));
      body.add(qty); body.add(Box.createVerticalStrut(20));
      body.add(actions);
      root.add(body, BorderLayout.CENTER);
      d.setContentPane(root); d.setVisible(true);
      return result[0];
   }

   private void showTransactionHistory() {
      JDialog d = new JDialog(storeFrame, "Transaction History", true);
      d.setSize(780, 560);
      d.setLocationRelativeTo(storeFrame);
   
      // ── Root panel with themed header ──
      JPanel root = new JPanel(new BorderLayout());
      root.setBackground(BG_PAGE);
   
      // ── Custom header ──
      JPanel header = new JPanel(new BorderLayout());
      header.setBackground(THEME_PRIMARY);
      header.setBorder(new EmptyBorder(18, 24, 18, 24));
   
      JPanel headerLeft = new JPanel();
      headerLeft.setOpaque(false);
      headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.Y_AXIS));
      JLabel titleLbl = new JLabel("🕘  Transaction History");
      titleLbl.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
      titleLbl.setForeground(Color.WHITE);
      JLabel subLbl = new JLabel("All purchases made by " + currentUser.getUsername()
             + "  •  Type: " + currentUser.getCustomerType());
      subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
      subLbl.setForeground(new Color(200, 240, 205));
      headerLeft.add(titleLbl);
      headerLeft.add(Box.createVerticalStrut(4));
      headerLeft.add(subLbl);
   
      ArrayList<String> hist = currentUser.getTransactionHistory();
   
      // ── Summary badges on the right ──
      JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
      headerRight.setOpaque(false);
   
      double totalSpent = 0;
      for (String tx : hist) {
         try {
            // parse "Paid: PHP XX.XX" from the transaction string
            int idx = tx.indexOf("Paid: PHP ");
            if (idx >= 0) {
               String numStr = tx.substring(idx + 10).trim().split("\\s")[0];
               totalSpent += Double.parseDouble(numStr);
            }
         } catch (Exception ignored) {}
      }
   
      JPanel countBadge = statBadge(String.valueOf(hist.size()), "Transactions", new Color(255,255,255,30));
      JPanel spentBadge = statBadge("PHP " + String.format("%.2f", totalSpent), "Total Spent", new Color(255,255,255,30));
      headerRight.add(countBadge);
      headerRight.add(spentBadge);
   
      header.add(headerLeft,  BorderLayout.WEST);
      header.add(headerRight, BorderLayout.EAST);
      root.add(header, BorderLayout.NORTH);
   
      if (hist.isEmpty()) {
         // ── Empty state ──
         JPanel emptyPanel = new JPanel();
         emptyPanel.setBackground(BG_PAGE);
         emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
      
         JLabel emptyIcon = new JLabel("🛒", SwingConstants.CENTER);
         emptyIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
         emptyIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
      
         JLabel emptyTitle = new JLabel("No transactions yet");
         emptyTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
         emptyTitle.setForeground(TEXT_DARK);
         emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
      
         JLabel emptySub = new JLabel("Your purchase history will appear here.");
         emptySub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
         emptySub.setForeground(TEXT_MUTED);
         emptySub.setAlignmentX(Component.CENTER_ALIGNMENT);
      
         emptyPanel.add(Box.createVerticalGlue());
         emptyPanel.add(emptyIcon);
         emptyPanel.add(Box.createVerticalStrut(12));
         emptyPanel.add(emptyTitle);
         emptyPanel.add(Box.createVerticalStrut(6));
         emptyPanel.add(emptySub);
         emptyPanel.add(Box.createVerticalGlue());
         root.add(emptyPanel, BorderLayout.CENTER);
      
      } else {
         // ── Parse transactions into table rows ──
         // Format: "[datetime] store | Subtotal: PHP XX | Disc: PHP XX | Paid: PHP XX"
         String[] cols = {"#", "Date & Time", "Store", "Subtotal", "Discount", "Total Paid"};
         Object[][] data = new Object[hist.size()][6];
      
         for (int i = 0; i < hist.size(); i++) {
            String tx = hist.get(hist.size() - 1 - i); // newest first
            int rowNum = i + 1;
            data[i][0] = rowNum;
         
            try {
               // Extract [datetime]
               String datetime = "";
               if (tx.startsWith("[")) {
                  int end = tx.indexOf("]");
                  if (end > 0) datetime = tx.substring(1, end);
               }
               data[i][1] = datetime;
            
               // Extract store (between "] " and " |")
               String store = "";
               int storeStart = tx.indexOf("] ") + 2;
               int storeEnd   = tx.indexOf(" | Subtotal:");
               if (storeStart > 1 && storeEnd > storeStart)
                  store = tx.substring(storeStart, storeEnd).trim();
               data[i][2] = store;
            
               // Extract Subtotal
               String sub = extractField(tx, "Subtotal: PHP ");
               data[i][3] = "PHP " + sub;
            
               // Extract Discount
               String disc = extractField(tx, "Disc: PHP ");
               data[i][4] = "PHP " + disc;
            
               // Extract Paid
               String paid = extractField(tx, "Paid: PHP ");
               data[i][5] = "PHP " + paid;
            
            } catch (Exception ex) {
               data[i][1] = tx;
               data[i][2] = ""; data[i][3] = ""; data[i][4] = ""; data[i][5] = "";
            }
         }
      
         // ── Build JTable ──
         javax.swing.table.DefaultTableModel tableModel =
                    new javax.swing.table.DefaultTableModel(data, cols) {
                       public boolean isCellEditable(int r, int c) { 
                          return false; }
                    };
         JTable table = new JTable(tableModel);
         table.setRowHeight(44);
         table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
         table.setGridColor(new Color(235, 235, 235));
         table.setShowVerticalLines(false);
         table.setSelectionBackground(THEME_HOVER);
         table.setSelectionForeground(TEXT_DARK);
         table.setIntercellSpacing(new Dimension(0, 0));
         table.setFocusable(false);
      
         // Column widths
         int[] widths = {40, 145, 120, 100, 100, 110};
         for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
      
         // ── Custom header renderer ──
         javax.swing.table.DefaultTableCellRenderer headerRenderer =
                    new javax.swing.table.DefaultTableCellRenderer() {
                       public Component getTableCellRendererComponent(
                           JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                          JLabel lbl = new JLabel(val == null ? "" : val.toString());
                          lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                          lbl.setForeground(Color.WHITE);
                          lbl.setBackground(THEME_SECONDARY != null ? THEME_SECONDARY : THEME_PRIMARY.darker());
                          lbl.setOpaque(true);
                          lbl.setBorder(BorderFactory.createCompoundBorder(
                             new MatteBorder(0, 0, 2, 0, THEME_PRIMARY),
                             new EmptyBorder(10, 12, 10, 12)));
                          lbl.setHorizontalAlignment(col == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
                          return lbl;
                       }
                    };
         for (int i = 0; i < cols.length; i++)
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
      
         // ── Custom cell renderer ──
         javax.swing.table.DefaultTableCellRenderer cellRenderer =
                    new javax.swing.table.DefaultTableCellRenderer() {
                       public Component getTableCellRendererComponent(
                           JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                          JLabel lbl = new JLabel(val == null ? "" : val.toString());
                          lbl.setOpaque(true);
                          lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                       
                       // Alternating row color
                          Color rowBg = row % 2 == 0 ? BG_WHITE : new Color(248, 251, 248);
                          lbl.setBackground(sel ? THEME_HOVER : rowBg);
                       
                       // Column-specific styling
                          if (col == 0) {
                          // Row number — centered, muted
                             lbl.setHorizontalAlignment(SwingConstants.CENTER);
                             lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                             lbl.setForeground(TEXT_MUTED);
                          } else if (col == 5) {
                          // Total Paid — bold green
                             lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                             lbl.setForeground(sel ? TEXT_DARK : THEME_PRIMARY);
                          } else if (col == 4) {
                          // Discount — colored
                             lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                             lbl.setForeground(sel ? TEXT_DARK : new Color(0, 140, 60));
                          } else if (col == 2) {
                          // Store — small badge style
                             lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                             lbl.setForeground(sel ? TEXT_DARK : THEME_PRIMARY);
                          } else {
                             lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                             lbl.setForeground(sel ? TEXT_DARK : TEXT_DARK);
                          }
                          return lbl;
                       }
                    };
         for (int i = 0; i < cols.length; i++)
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
      
         JScrollPane sp = new JScrollPane(table);
         sp.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(16, 20, 4, 20),
                new LineBorder(BORDER_CLR, 1, true)));
         sp.getViewport().setBackground(BG_WHITE);
         sp.getVerticalScrollBar().setUnitIncrement(16);
      
         // ── Bottom summary bar ──
         JPanel bottomBar = new JPanel(new BorderLayout());
         bottomBar.setBackground(new Color(245, 250, 245));
         bottomBar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_CLR),
                new EmptyBorder(12, 24, 14, 24)));
      
         JLabel summaryLbl = new JLabel(String.format(
                "Showing %d transaction%s  •  Total spent: PHP %.2f",
                hist.size(), hist.size() == 1 ? "" : "s", totalSpent));
         summaryLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
         summaryLbl.setForeground(TEXT_MUTED);
      
         JButton closeBtn = actionButton("Close", THEME_PRIMARY);
         closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
         closeBtn.setPreferredSize(new Dimension(90, 32));
         closeBtn.addActionListener(e -> d.dispose());
      
         bottomBar.add(summaryLbl, BorderLayout.WEST);
         bottomBar.add(closeBtn,   BorderLayout.EAST);
      
         root.add(sp,        BorderLayout.CENTER);
         root.add(bottomBar, BorderLayout.SOUTH);
      }
   
      d.setContentPane(root);
      d.setVisible(true);
   }

   // Helper: extract a value after a label like "Paid: PHP "
   private String extractField(String tx, String label) {
      int idx = tx.indexOf(label);
      if (idx < 0) 
         return "0.00";
      String rest = tx.substring(idx + label.length()).trim();
      // read until space or end
      int end = rest.indexOf(' ');
      return end > 0 ? rest.substring(0, end) : rest;
   }

   // Helper: small stat badge for the header 
   private JPanel statBadge(String value, String label, Color bg) {
      JPanel badge = new JPanel();
      badge.setLayout(new BoxLayout(badge, BoxLayout.Y_AXIS));
      badge.setBackground(new Color(0, 0, 0, 40));
      badge.setBorder(new EmptyBorder(8, 14, 8, 14));
      badge.setOpaque(true);
   
      JLabel valLbl = new JLabel(value, SwingConstants.CENTER);
      valLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
      valLbl.setForeground(Color.WHITE);
      valLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      JLabel lblLbl = new JLabel(label, SwingConstants.CENTER);
      lblLbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
      lblLbl.setForeground(new Color(200, 240, 205));
      lblLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      badge.add(valLbl);
      badge.add(Box.createVerticalStrut(2));
      badge.add(lblLbl);
      return badge;
   }

   private void showSearchDialog(String kw) {
      if (kw.isEmpty()) 
         return;
      JDialog d = new JDialog(storeFrame, "Search: \"" + kw + "\"", true);
      d.setSize(920, 620);
      d.setLocationRelativeTo(storeFrame);
   
      // ── Header ──
      JPanel root = new JPanel(new BorderLayout(0, 0));
      root.setBackground(BG_PAGE);
   
      JPanel header = new JPanel(new BorderLayout());
      header.setBackground(THEME_PRIMARY);
      header.setBorder(new EmptyBorder(14, 22, 14, 22));
      JLabel titleLbl = new JLabel("🔍  Search results for \"" + kw + "\"");
      titleLbl.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
      titleLbl.setForeground(Color.WHITE);
      header.add(titleLbl, BorderLayout.WEST);
      root.add(header, BorderLayout.NORTH);
   
      // ── Count products found ──
      int count = 0;
      for (Product p : products)
         if (p.getName().toLowerCase().contains(kw.toLowerCase())) count++;
   
      if (count == 0) {
         JPanel emptyPanel = new JPanel();
         emptyPanel.setBackground(BG_PAGE);
         emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
         JLabel emptyIcon = new JLabel("🔍", SwingConstants.CENTER);
         emptyIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
         emptyIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
         JLabel emptyLbl = new JLabel("No products found for \"" + kw + "\".");
         emptyLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
         emptyLbl.setForeground(TEXT_MUTED);
         emptyLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
         emptyPanel.add(Box.createVerticalGlue());
         emptyPanel.add(emptyIcon);
         emptyPanel.add(Box.createVerticalStrut(12));
         emptyPanel.add(emptyLbl);
         emptyPanel.add(Box.createVerticalGlue());
         root.add(emptyPanel, BorderLayout.CENTER);
      } else {
         // ── Scrollable product grid ──
         JPanel grid = new JPanel(new GridLayout(0, 3, 20, 20));
         grid.setBackground(BG_PAGE);
         grid.setBorder(new EmptyBorder(16, 16, 16, 16));
      
         for (Product p : products)
            if (p.getName().toLowerCase().contains(kw.toLowerCase()))
               grid.add(buildSearchCard(p, d, kw));
      
         JScrollPane sp = new JScrollPane(grid);
         sp.setBorder(null);
         sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
         sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
         sp.getVerticalScrollBar().setUnitIncrement(20);
         sp.getViewport().setBackground(BG_PAGE);
         // ── Bottom bar ──
         JPanel bot = new JPanel(new BorderLayout());
         bot.setBackground(new Color(245,250,245));
         bot.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1,0,0,0, BORDER_CLR),
                new EmptyBorder(10, 22, 10, 22)));
         JLabel countLbl = new JLabel("Found " + count + " product"
                + (count == 1 ? "" : "s") + " matching \"" + kw + "\"");
         countLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
         countLbl.setForeground(TEXT_MUTED);
         JButton closeBtn = actionButton("✕  Close", THEME_PRIMARY);
         closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
         closeBtn.setPreferredSize(new Dimension(100, 32));
         closeBtn.addActionListener(e -> d.dispose());
         bot.add(countLbl, BorderLayout.WEST);
         bot.add(closeBtn, BorderLayout.EAST);
      
         root.add(sp,  BorderLayout.CENTER);
         root.add(bot, BorderLayout.SOUTH);
      }
   
      d.setContentPane(root);
      d.setVisible(true);
   }

   private JPanel buildSearchCard(Product product, JDialog parentDialog, String keyword) {
      JPanel card = buildProductCard(product);
   
      // Find the Add to Cart button and rewire it
      rewireAddToCart(card, product, 
         () -> {
         // Refresh the search dialog after adding
            parentDialog.dispose();
            showSearchDialog(keyword);
         });
      return card;
   }

   private void rewireAddToCart(Container container, Product product, Runnable afterAdd) {
      for (Component c : container.getComponents()) {
         if (c instanceof JButton && ((JButton) c).getText().equals("Add to Cart")) {
            JButton addBtn = (JButton) c;
            // Remove all old listeners
            for (ActionListener al : addBtn.getActionListeners())
               addBtn.removeActionListener(al);
            // Add new one that refreshes the dialog
            addBtn.addActionListener(
               e -> {
                  if (product.getStock() == 0) {
                     JOptionPane.showMessageDialog(storeFrame,
                        "Out of stock.", "ByteMart", JOptionPane.WARNING_MESSAGE);
                     return;
                  }
                  int q = Integer.parseInt(
                     ((JLabel)((JPanel)((JPanel) addBtn.getParent())
                             .getComponent(0)).getComponent(1)).getText());
                  q = Math.min(q, product.getStock());
                  currentUser.getCart().addToCart(product, q);
                  product.setStock(product.getStock() - q);
                  persistAll();
                  refreshHeader();
                  loadCategory(currentCategory);
                  showToast("Added " + q + "×  " + product.getName() + " to cart!");
                  afterAdd.run();
               });
         }
         if (c instanceof Container)
            rewireAddToCart((Container) c, product, afterAdd);
      }
   }

   // RECEIPT METHODS
   private String buildReceiptText(Cart cart, double subtotal, double discount, double total) {
      final int width = 48;
      StringBuilder r = new StringBuilder();
      receiptLine(r, '+', '-', '+', width);
      receiptCentered(r, "BYTEMART RECEIPT", width);
      receiptCentered(r, storeName(), width);
      receiptLine(r, '+', '-', '+', width);
      receiptPair(r, "Customer", currentUser.getUsername(), width);
      receiptPair(r, "Type", currentUser.getCustomerType(), width);
      receiptPair(r, "Date", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a")), width);
      receiptLine(r, '+', '-', '+', width);
      for (CartItem ci : cart.getItems()) {
         String name = ci.getProduct().getName();
         if (name.length() > 22) name = name.substring(0, 22);
         String right = String.format("x%-2d PHP %7.2f", ci.getQuantity(), ci.getSubtotal());
         receiptText(r, String.format("%-24s%20s", name, right), width);
      }
      receiptLine(r, '+', '-', '+', width);
      receiptAmount(r, "SUBTOTAL", subtotal,  width);
      receiptAmount(r, "DISCOUNT", discount,  width);
      receiptAmount(r, "TOTAL",    total,     width);
      receiptAmount(r, "BALANCE",  currentUser.getBalance(), width);
      receiptLine(r, '+', '-', '+', width);
      receiptCentered(r, "Thank you for shopping ByteMart!", width);
      receiptLine(r, '+', '-', '+', width);
      return r.toString();
   }

   private void receiptLine(StringBuilder r, char left, char fill, char right, int width) {
      r.append(left); 
      for (int i = 0; i < width; i++) r.append(fill); r.append(right).append('\n');
   }
   private void receiptText(StringBuilder r, String text, int width) {
      if (text.length() > width) text = text.substring(0, width);
      r.append("|").append(String.format("%-" + width + "s", text)).append("|\n");
   }
   private void receiptCentered(StringBuilder r, String text, int width) {
      int leftPad = Math.max(0, (width - text.length()) / 2);
      StringBuilder padded = new StringBuilder();
      for (int i = 0; i < leftPad; i++) padded.append(' ');
      padded.append(text);
      receiptText(r, padded.toString(), width);
   }
   private void receiptPair(StringBuilder r, String label, String value, int width) {
      receiptText(r, String.format("  %-10s : %s", label, value), width);
   }
   private void receiptAmount(StringBuilder r, String label, double amount, int width) {
      receiptText(r, String.format("  %-10s : PHP %10.2f", label, amount), width);
   }

   private void showReceiptDialog(String store, String receiptText) {
      JDialog d = new JDialog(storeFrame, "Receipt - " + store, true);
      d.setSize(500, 560); d.setLocationRelativeTo(storeFrame);
      JPanel root = themedDialogRoot("ByteMart Receipt", store + " purchase summary");
      JPanel body = new JPanel(new BorderLayout(0, 14));
      body.setBackground(BG_PAGE); body.setBorder(new EmptyBorder(18, 24, 22, 24));
      JTextArea ta = new JTextArea(receiptText);
      ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
      ta.setEditable(false); ta.setBackground(new Color(250, 255, 250));
      ta.setForeground(TEXT_DARK); ta.setBorder(new EmptyBorder(14, 14, 14, 14));
      JScrollPane sp = new JScrollPane(ta);
      sp.setBorder(BorderFactory.createCompoundBorder(
             new LineBorder(THEME_PRIMARY, 1, true), new EmptyBorder(4, 4, 4, 4)));
      sp.getVerticalScrollBar().setUnitIncrement(16);
      JButton ok = actionButton("Done", THEME_PRIMARY);
      ok.setFont(new Font("Segoe UI", Font.BOLD, 13));
      ok.setPreferredSize(new Dimension(120, 36));
      ok.addActionListener(e -> d.dispose());
      JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
      actions.setOpaque(false); actions.add(ok);
      body.add(sp, BorderLayout.CENTER); body.add(actions, BorderLayout.SOUTH);
      root.add(body, BorderLayout.CENTER);
      d.setContentPane(root); d.setVisible(true);
   }

   // Themed dialog helper 
   private JPanel themedDialogRoot(String title, String subtitle) {
      JPanel root = new JPanel(new BorderLayout());
      root.setBackground(BG_PAGE);
      JPanel header = new JPanel(new BorderLayout());
      header.setBackground(THEME_PRIMARY);
      header.setBorder(new EmptyBorder(16, 22, 16, 22));
      JLabel titleLbl = new JLabel(title);
      titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 18)); titleLbl.setForeground(Color.WHITE);
      JLabel subLbl = new JLabel(subtitle);
      subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12)); subLbl.setForeground(new Color(220, 245, 225));
      JPanel text = new JPanel(); text.setOpaque(false);
      text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
      text.add(titleLbl); text.add(Box.createVerticalStrut(3)); text.add(subLbl);
      header.add(text, BorderLayout.CENTER);
      root.add(header, BorderLayout.NORTH);
      return root;
   }

   private void showThemedMessage(Component parent, String windowTitle, String heading, String body) {
      Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
      JDialog d = new JDialog(owner, windowTitle, Dialog.ModalityType.APPLICATION_MODAL);
      d.setSize(430, 330); d.setLocationRelativeTo(parent);
      JPanel root = themedDialogRoot(windowTitle, "ByteMart wallet and account update");
      JPanel card = new JPanel();
      card.setBackground(BG_WHITE);
      card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
      card.setBorder(new EmptyBorder(20, 24, 22, 24));
   
      JComponent check = checkBadge(58);
      check.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      JLabel h = new JLabel(heading, SwingConstants.CENTER);
      h.setFont(new Font("Segoe UI", Font.BOLD, 16)); h.setForeground(THEME_PRIMARY);
      h.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      JLabel b = new JLabel("<html><center>" + body + "</center></html>", SwingConstants.CENTER);
      b.setFont(new Font("Segoe UI", Font.PLAIN, 13)); b.setForeground(TEXT_DARK);
      b.setAlignmentX(Component.CENTER_ALIGNMENT);
   
      JButton ok = actionButton("OK", THEME_PRIMARY);
      ok.setFont(new Font("Segoe UI", Font.BOLD, 13));
      ok.setMaximumSize(new Dimension(110, 36));
      ok.setAlignmentX(Component.CENTER_ALIGNMENT);
      ok.addActionListener(e -> d.dispose());
   
      card.add(check); card.add(Box.createVerticalStrut(14));
      card.add(h);     card.add(Box.createVerticalStrut(8));
      card.add(b);     card.add(Box.createVerticalStrut(18));
      card.add(ok);
      root.add(card, BorderLayout.CENTER);
      d.setContentPane(root); d.setVisible(true);
   }

   private JComponent checkBadge(int size) {
      return 
         new JComponent() {
            { setPreferredSize(new Dimension(size, size)); setMaximumSize(new Dimension(size, size)); setMinimumSize(new Dimension(size, size)); }
            protected void paintComponent(Graphics g) {
               super.paintComponent(g);
               Graphics2D g2 = (Graphics2D) g.create();
               g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
               g2.setColor(THEME_PRIMARY); g2.fillOval(0, 0, size-1, size-1);
               g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
               g2.setColor(Color.WHITE);
               g2.drawLine(size/4, size/2, size/2-3, size*2/3);
               g2.drawLine(size/2-3, size*2/3, size*3/4+2, size/3);
               g2.dispose();
            }
         };
   }

   private void addSummaryRow(JPanel p, String label, String value, Color vc) {
      JLabel l = new JLabel(label); l.setFont(new Font("Segoe UI", Font.PLAIN, 13)); l.setForeground(TEXT_MUTED);
      JLabel v = new JLabel(value, SwingConstants.RIGHT); v.setFont(new Font("Segoe UI", Font.BOLD, 13)); v.setForeground(vc);
      p.add(l); p.add(v);
   }

   // Toast 
   private void showToast(String msg) {
      JWindow w = new JWindow(storeFrame);
      JLabel lb = new JLabel("  ✓  " + msg + "  ");
      lb.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
      lb.setForeground(Color.WHITE); lb.setBackground(THEME_PRIMARY);
      lb.setOpaque(true); lb.setBorder(new EmptyBorder(12, 20, 12, 20));
      w.getContentPane().add(lb); w.pack();
      w.setLocation(storeFrame.getX() + storeFrame.getWidth()  - w.getWidth()  - 30,
             storeFrame.getY() + storeFrame.getHeight() - w.getHeight() - 80);
      w.setVisible(true);
         new Timer(2600, e -> w.dispose()) {
            { setRepeats(false); start(); }};
   }

   private void refreshHeader() {
      if (balanceLabel   != null) balanceLabel.setText("PHP " + String.format("%.2f", currentUser.getBalance()));
      if (cartCountLabel != null) cartCountLabel.setText("🛒  Cart (" + currentUser.getCart().getItems().size() + ")");
   }

   private String getEmoji(String cat) {
      switch (cat) {
         case "Snacks":          
            return "🍟";
         case "Drinks":          
            return "🥤";
         case "Instant Noodles": 
            return "🍜";
         case "Toiletries":      
            return "🧴";
         case "School Supplies": 
            return "📚";
         case "Meals":           
            return "🍗";
         case "Sides":           
            return "🍟";
         case "Desserts":        
            return "🍦";
         default:                
            return "📦";
      }
   }

   // Button / field makers
   private JButton actionButton(String txt, Color bg) {
      JButton b = new JButton(txt);
      b.setBackground(bg); b.setForeground(Color.WHITE);
      b.setFont(new Font("Segoe UI", Font.BOLD, 16));
      b.setFocusPainted(false); b.setBorderPainted(false); b.setOpaque(true);
      b.setBorder(new EmptyBorder(8, 16, 8, 16));
      b.setCursor(new Cursor(Cursor.HAND_CURSOR));
      b.addMouseListener(
         new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(bg.darker()); }
            public void mouseExited (MouseEvent e) { b.setBackground(bg); }
         });
      return b;
   }

   private JButton quantityBtn(String txt) {
      JButton b = new JButton(txt);
      b.setFont(new Font("Segoe UI", Font.BOLD, 13));
      b.setFocusPainted(false);
      b.setBorder(new LineBorder(BORDER_CLR, 1));
      b.setBackground(new Color(245, 245, 245));
      b.setForeground(TEXT_DARK); b.setOpaque(true);
      b.setCursor(new Cursor(Cursor.HAND_CURSOR));
      return b;
   }

   private JButton tabBtn(String txt, boolean active) {
      JButton b = new JButton(txt);
      b.setFont(new Font("Segoe UI", Font.BOLD, 14));
      b.setFocusPainted(false); b.setBorderPainted(false); b.setOpaque(true);
      b.setBackground(active ? S1_PRIMARY : new Color(235, 238, 235));
      b.setForeground(active ? Color.WHITE : TEXT_DARK);
      b.setBorder(new EmptyBorder(12, 0, 12, 0));
      b.setCursor(new Cursor(Cursor.HAND_CURSOR));
      return b;
   }

   private JButton storePillBtn(String txt, boolean active) {
      JButton b = new JButton(txt);
      b.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
      b.setFocusPainted(false); b.setBorderPainted(false); b.setOpaque(true);
      boolean mc = txt.contains("McJollibee");
      Color inactive = mc ? S2_PRIMARY : S1_PRIMARY;
      b.setBackground(active ? THEME_ACCENT : inactive);
      b.setForeground(active ? TEXT_DARK : Color.WHITE);
      b.setBorder(new EmptyBorder(7, 12, 7, 12));
      b.setPreferredSize(new Dimension(112, 34));
      b.setCursor(new Cursor(Cursor.HAND_CURSOR));
      return b;
   }

   private JLabel fieldLabel(String txt) {
      JLabel l = new JLabel(txt);
      l.setFont(new Font("Segoe UI", Font.BOLD, 13)); l.setForeground(TEXT_DARK);
      l.setHorizontalAlignment(SwingConstants.CENTER);
      l.setPreferredSize(new Dimension(320, 30)); l.setMaximumSize(new Dimension(320, 30));
      l.setAlignmentX(Component.CENTER_ALIGNMENT);
      return l;
   }

   private JTextField styledField() {
      JTextField f = new JTextField();
      f.setFont(new Font("Segoe UI", Font.PLAIN, 16));
      f.setPreferredSize(new Dimension(320, 40)); f.setMaximumSize(new Dimension(320, 42));
      f.setBorder(BorderFactory.createCompoundBorder(
             new LineBorder(BORDER_CLR, 1, true), new EmptyBorder(8, 12, 8, 12)));
      return f;
   }

   private JPasswordField styledPass() {
      JPasswordField f = new JPasswordField();
      f.setFont(new Font("Segoe UI", Font.PLAIN, 16));
      f.setPreferredSize(new Dimension(320, 40)); f.setMaximumSize(new Dimension(320, 42));
      f.setBorder(BorderFactory.createCompoundBorder(
             new LineBorder(BORDER_CLR, 1, true), new EmptyBorder(8, 12, 8, 12)));
      return f;
   }

   private void styleCombo(JComboBox<?> c) {
      c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
      c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
   }

   private JLabel label(String txt) {
      JLabel l = new JLabel(txt); l.setFont(new Font("Segoe UI", Font.PLAIN, 13)); 
      return l;
   }


   //  PRODUCTS DATA

   private void initProducts() {
     // 11-7 STORE PRODUCTS
      store1Prods.add(new SnackItem    (1,  "Piattos",           25, 10, "/images/piatos.jpg"));
      store1Prods.add(new SnackItem    (2,  "Nova",              20, 10, "/images/nova.jpg"));
      store1Prods.add(new SnackItem    (3,  "Skyflakes",         15, 10, "/images/skyflakes.jpg"));
      store1Prods.add(new SnackItem    (16, "Hansel",            18, 10, "/images/hansel.jpg"));
      store1Prods.add(new DrinkItem    (4,  "Coke",              25, 10, "/images/coke.jpg"));
      store1Prods.add(new DrinkItem    (5,  "Mountain Dew",      25, 10, "/images/mountaindew.jpg"));
      store1Prods.add(new DrinkItem    (6,  "C2 Green Tea",      20, 10, "/images/c2green.jpg"));
      store1Prods.add(new DrinkItem    (17, "Coffee (3-in-1)",   15, 10, "/images/3n1.jpg"));
      store1Prods.add(new NoodleItem   (7,  "Lucky Me Beef",     15, 10, "/images/luckymebeef.jpg"));
      store1Prods.add(new NoodleItem   (8,  "Lucky Me Chicken",  15, 10, "/images/luckymechicken.jpg"));
      store1Prods.add(new NoodleItem   (9,  "Payless Xtra Big",  20, 10, "/images/paylessxtrabig.jpg"));
      store1Prods.add(new ToiletryItem (10, "Safeguard",         35, 10, "/images/safeguard.jpg"));
      store1Prods.add(new ToiletryItem (11, "Colgate",           50, 10, "/images/colagate.jpg"));
      store1Prods.add(new ToiletryItem (12, "Shampoo Sachet",     8, 10, "/images/shampoosachet.jpg"));
      store1Prods.add(new SchoolItem   (13, "Notebook",          35, 10, "/images/notebook.jpg"));
      store1Prods.add(new SchoolItem   (14, "Ballpen",           10, 10, "/images/ballpen.jpg"));
      store1Prods.add(new SchoolItem   (15, "Yellow Pad",        45, 10, "/images/yellowpad.jpg"));
      
      // MCJOLLIBEE PRODUCTS
      store2Prods.add(new MealItem     (101, "Chickenjoy Solo",   89, 10, "/images/chikenjoysolo.jpg"));
      store2Prods.add(new MealItem     (102, "Burger Steak",      85, 10, "/images/burgersteak.jpg"));
      store2Prods.add(new MealItem     (103, "Spaghetti",         65, 10, "/images/spaghetti.jpg"));
      store2Prods.add(new MealItem     (104, "Yum Burger",        55, 10, "/images/yumburger.jpg"));
      store2Prods.add(new MealItem     (105, "Big Mac",          149, 10, "/images/bigmac.jpg"));
      store2Prods.add(new MealItem     (106, "Rice Meal",         95, 10, "/images/ricemeal.jpg"));
      store2Prods.add(new SideItem     (107, "Regular Fries",     55, 10, "/images/regularfries.jpg"));
      store2Prods.add(new SideItem     (108, "Large Fries",       75, 10, "/images/largefries.jpg"));
      store2Prods.add(new SideItem     (109, "Mozzarella Sticks", 79, 10, "/images/mozzarellasticks.jpg"));
      store2Prods.add(new FastDrinkItem(110, "Coke Regular",      45, 10, "/images/coke.jpg"));
      store2Prods.add(new FastDrinkItem(111, "Coke Large",        60, 10, "/images/cokelarge.jpg"));
      store2Prods.add(new FastDrinkItem(112, "McFloat",           55, 10, "/images/mcfloat.jpg"));
      store2Prods.add(new FastDrinkItem(113, "Iced Coffee",       65, 10, "/images/icedcoffee.png"));
      store2Prods.add(new DessertItem  (114, "Hot Fudge Sundae",  45, 10, "/images/hotfudgesundae.jpg"));
      store2Prods.add(new DessertItem  (115, "McFlurry Oreo",     75, 10, "/images/mcflurry.jpg"));
      store2Prods.add(new DessertItem  (116, "Halo-Halo",         89, 10, "/images/halohalo.png"));
   
      products = store1Prods;
   }
}