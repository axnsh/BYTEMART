 // SNACK ITEM CLASS - SUBCLASS OF PRODUCT
package models;
public class SnackItem  extends Product {
   public SnackItem(int i,String n,double p,int s)            { super(i,n,p,s,"Snacks"); }
   public SnackItem(int i,String n,double p,int s,String img) { super(i,n,p,s,"Snacks",img); }
}