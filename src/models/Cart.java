// CART CLASS
package models;
public class Cart {
   private final java.util.ArrayList<CartItem> items = new java.util.ArrayList<>();
   public java.util.ArrayList<CartItem> getItems() { 
      return items; 
   }
      
   public void addToCart(Product p, int qty) {
      for (int i=0; i<items.size(); i++)
         if (items.get(i).getProduct().getId() == p.getId()) {
            items.set(i, new CartItem(p, items.get(i).getQuantity()+qty)); 
            return;
         }
      items.add(new CartItem(p, qty));
   }
   
   public void   removeItem(int id) { 
      items.removeIf(c -> c.getProduct().getId()==id); 
   }
   
   public double getTotal()         { 
      double t=0; 
      for(CartItem c:items) 
         t+=c.getSubtotal(); 
      return t; 
   }
      
   public void clearCart() { 
      items.clear(); 
   }
}
