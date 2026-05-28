// PRODUCT CLASS
package models;
public abstract class Product {
   private final int id; private final String name;
   private final double price; private int stock;
   private final String category; private final String imagePath;

   public Product(int id, String name, double price, int stock, String category) {
      this.id=id; this.name=name; this.price=price; this.stock=stock;
      this.category=category; this.imagePath=null;
   }
   public Product(int id, String name, double price, int stock, String category, String imagePath) {
      this.id=id; this.name=name; this.price=price; this.stock=stock;
      this.category=category; this.imagePath=imagePath;
   }
   public int    getId()        { 
      return id; }
   public String getName()      { 
      return name; }
   public double getPrice()     { 
      return price; }
   public int    getStock()     { 
      return stock; }
   public void   setStock(int s){ stock=s; }
   public String getCategory()  { 
      return category; }
   public String getImagePath() { 
      return imagePath; }
}