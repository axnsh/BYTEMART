// SCHOOL ITEM CLASS - SUBCLASS OF PRODUCT
package models;
public class SchoolItem    extends Product {
   public SchoolItem(int i,String n,double p,int s){ 
      super(i,n,p,s,"School Supplies"); }
      
   public SchoolItem(int i,String n,double p,int s,String img) { 
      super(i,n,p,s,"School Supplies",img); }
}
