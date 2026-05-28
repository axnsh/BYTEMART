// CART ITEM CLASS
package models;
public class CartItem {
   private final Product product; private int quantity;
   public CartItem(Product p, int q) { 
      product=p; 
      quantity=q; 
   }
   
   public Product getProduct(){ 
      return product; 
   }
      
   public int getQuantity(){ 
      return quantity; 
   }
      
   public void setQuantity(int q){ 
      quantity=q; 
   }
   
   public double getSubtotal()     { 
      return product.getPrice() * quantity; 
   }
}