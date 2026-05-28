// DESSERT CLASS - SUBCLASS OF PRODUCT
package models;
public class DessertItem   extends Product {
   public DessertItem(int i,String n,double p,int s) { 
      super(i,n,p,s,"Desserts"); }
   
   public DessertItem(int i,String n,double p,int s,String img) { 
      super(i,n,p,s,"Desserts",img); }
}