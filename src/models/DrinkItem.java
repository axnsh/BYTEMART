   // DRINK ITEM CLASS - SUBCLASS OF PRODUCT
package models;
public class DrinkItem     extends Product {
   public DrinkItem(int i,String n,double p,int s) { 
      super(i,n,p,s,"Drinks"); 
   }
   
   public DrinkItem(int i,String n,double p,int s,String img) { 
      super(i,n,p,s,"Drinks",img); 
   }
}