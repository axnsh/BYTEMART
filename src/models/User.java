 //  USER CLASS
package models;
 
public class User {
   private final String username, password, customerType;
   private double balance = 0;
   private final Cart cart = new Cart();
   private final java.util.ArrayList<String> history = new java.util.ArrayList<>();
   
   public User(String u, String p, String ct) { 
      username=u; password=p; customerType=ct; 
   }
   
   public String getUsername()     { 
      return username; 
   }
      
   public String getPassword()     { 
      return password; 
   }
      
   public String getCustomerType() { 
      return customerType; 
   }
      
   public double getBalance()      { 
      return balance; 
   }
      
   public void deposit(double a) { balance+=a; }
   public void deductBalance(double a) { balance-=a; }
   public Cart getCart() { 
      return cart; 
   }
      
   public java.util.ArrayList<String> getTransactionHistory() { 
      return history; 
   }
      
   public void addTransaction(String t) { 
      history.add(t); 
   }
}