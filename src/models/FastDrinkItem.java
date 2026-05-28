// FASTDRINK CLASS - SUBCLASS OF PRODUCT
package models;
public class FastDrinkItem extends Product {
   public FastDrinkItem(int i,String n,double p,int s) { 
      super(i,n,p,s,"Drinks"); }
   
   public FastDrinkItem(int i,String n,double p,int s,String img) { 
      super(i,n,p,s,"Drinks",img); }
}