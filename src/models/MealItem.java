// MEAL ITEM CLASS - SUBCLASS OF PRODUCT
package models;
public class MealItem  extends Product {
   public MealItem(int i,String n,double p,int s) { 
      super(i,n,p,s,"Meals"); }
      
   public MealItem(int i,String n,double p,int s,String img) { 
      super(i,n,p,s,"Meals",img); }
}
