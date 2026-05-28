package main;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import models.User;
import models.Product;


// Handles the text files used for saving users, products, and receipts.
class FileDatabase {
   private static final String DATA_DIR = "data";
   private static final String USERS_FILE = DATA_DIR + File.separator + "users.txt";
   private static final String PRODUCTS_FILE = DATA_DIR + File.separator + "products.txt";
   private static final String TX_FILE = DATA_DIR + File.separator + "transactions.txt";

   static void init() {
      new File(DATA_DIR).mkdirs();
      ensureFile(USERS_FILE, "username,password,customerType,balance");
      ensureFile(PRODUCTS_FILE, "id,name,price,stock,category,store");
      ensureFile(TX_FILE, "username,datetime,store,subtotal,discount,total");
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

   // Loads registered users and their balances.
   static ArrayList<User> loadUsers() {
      ArrayList<User> list = new ArrayList<>();
      try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))) {
         String line;
         boolean first = true;
         while ((line = br.readLine()) != null) {
            if (first) {
               first = false;
               continue;
            }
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
         for (User u : users) {
            pw.printf("%s,%s,%s,%.2f%n",
                   u.getUsername(), u.getPassword(),
                   u.getCustomerType(), u.getBalance());
         }
      } catch (IOException e) {
         System.err.println("Could not save users: " + e.getMessage());
      }
   }

   // Restores stock counts after the app starts.
   static void loadProductStock(ArrayList<Product> store1, ArrayList<Product> store2) {
      try (BufferedReader br = new BufferedReader(new FileReader(PRODUCTS_FILE))) {
         String line;
         boolean first = true;
         while ((line = br.readLine()) != null) {
            if (first) {
               first = false;
               continue;
            }
            line = line.trim();
            if (line.isEmpty()) 
               continue;
            String[] p = line.split(",", 6);
            if (p.length < 6) 
               continue;
            int id = Integer.parseInt(p[0]);
            int stock = Integer.parseInt(p[3]);
            int store = Integer.parseInt(p[5]);
            ArrayList<Product> list = store == 1 ? store1 : store2;
            for (Product prod : list) {
               if (prod.getId() == id) {
                  prod.setStock(stock);
                  break;
               }
            }
         }
      } catch (IOException e) {
         System.err.println("Could not load products: " + e.getMessage());
      }
   }

   static void saveProducts(ArrayList<Product> store1, ArrayList<Product> store2) {
      try (PrintWriter pw = new PrintWriter(new FileWriter(PRODUCTS_FILE))) {
         pw.println("id,name,price,stock,category,store");
         for (Product p : store1) {
            pw.printf("%d,%s,%.2f,%d,%s,1%n",
                   p.getId(), p.getName(), p.getPrice(), p.getStock(), p.getCategory());
         }
         for (Product p : store2) {
            pw.printf("%d,%s,%.2f,%d,%s,2%n",
                   p.getId(), p.getName(), p.getPrice(), p.getStock(), p.getCategory());
         }
      } catch (IOException e) {
         System.err.println("Could not save products: " + e.getMessage());
      }
   }

   // Keeps checkout history available per user.
   static void loadTransactions(ArrayList<User> users) {
      try (BufferedReader br = new BufferedReader(new FileReader(TX_FILE))) {
         String line;
         boolean first = true;
         while ((line = br.readLine()) != null) {
            if (first) {
               first = false;
               continue;
            }
            line = line.trim();
            if (line.isEmpty()) 
               continue;
            String[] p = line.split(",", 6);
            if (p.length < 6) 
               continue;
            String username = p[0];
            double subtotal = Double.parseDouble(p[3]);
            double discount = Double.parseDouble(p[4]);
            double total = Double.parseDouble(p[5]);
            String entry = String.format(
                   "[%s] %s | Subtotal: PHP %.2f | Disc: PHP %.2f | Paid: PHP %.2f",
                   p[1], p[2], subtotal, discount, total);
            for (User u : users) {
               if (u.getUsername().equals(username)) {
                  u.addTransaction(entry);
                  break;
               }
            }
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
