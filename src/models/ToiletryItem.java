// TOILETRY ITEM CLASS - SUBCLASS OF PRODUCT
package models;
public class ToiletryItem  extends Product {
   public ToiletryItem(int i,String n,double p,int s) { 
      super(i,n,p,s,"Toiletries"); }
   
   public ToiletryItem(int i,String n,double p,int s,String img) { 
      super(i,n,p,s,"Toiletries",img); }
}