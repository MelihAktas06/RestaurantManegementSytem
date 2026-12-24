public class MenuItem {
    private int id;
    private String name;
    private double price;

    public MenuItem( int id,String name,double price
    ){
        this.id=id;
        this.name=name;
        this.price=price;

    }
    public int getid(){

        return id;
    }
    public String getname(){
        return name;
    }
    public double getprice(){
        return price;
    }
    public void setid(int id){
        this.id=id;
    }
    public void setname(String name){
        this.name=name;

    }
    public void setprice(double price){
        this.price=price;

    }
    public void displayInfo() {
        System.out.println("ID: " + id);
        System.out.println("Product name: " + name);
        System.out.println("Price: " + price + " TL");
    }
}
