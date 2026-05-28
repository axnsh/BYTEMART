// NOODLE ITEM CLASS - SUBCLASS OF PRODUCT
package models;
public class NoodleItem    extends Product {
   public NoodleItem(int i,String n,double p,int s) { 
      super(i,n,p,s,"Instant Noodles"); 
   }
   
   public NoodleItem(int i,String n,double p,int s,String img) { 
      super(i,n,p,s,"Instant Noodles",img); 
   }
}
