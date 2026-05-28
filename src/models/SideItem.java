// SIDE ITEM CLASS - SUBCLASS OF PRODUCT
package models;
public class SideItem      extends Product {
   public SideItem(int i,String n,double p,int s) { 
      super(i,n,p,s,"Sides"); }
   
   public SideItem(int i,String n,double p,int s,String img) { 
      super(i,n,p,s,"Sides",img); }
}
