package ru.pizzamenu.anchor;

public final class AnchorInfo {
    public int dimension,x,y,z;
    public String label="",icon="";
    public AnchorInfo(){}
    public AnchorInfo(int dimension,int x,int y,int z,String label,String icon){this.dimension=dimension;this.x=x;this.y=y;this.z=z;this.label=label;this.icon=icon;}
    public boolean valid(){return Math.abs((long)x)<=29999984&&Math.abs((long)z)<=29999984&&y>=0&&y<255&&label!=null&&label.length()<=48&&icon!=null&&icon.length()<=32768;}
}
