package com.proyecto.mapas;
public final class FabricaMapas {
 public static final int TILE=50,FILAS=30,COLUMNAS=20;
 private FabricaMapas(){}
 public static GestorMapas crear(){ GestorMapas g=new GestorMapas(); String[] nombres={"Barrio abandonado","Hospital","Base militar","Helipuerto"}; for(int n=0;n<4;n++)g.agregarMapa(crearMapa(nombres[n],n)); return g; }
 private static void bloque(int[][] e,int[][] z,int f,int c,int w,int h,int id,boolean solido){for(int y=0;y<h;y++)for(int x=0;x<w;x++){e[f+y][c+x]=id+y*w+x;if(solido)z[f+y][c+x]=1;}}
 private static Mapa crearMapa(String nombre,int n){
 int[][] s=new int[FILAS][COLUMNAS],e=new int[FILAS][COLUMNAS],d=new int[FILAS][COLUMNAS],z=new int[FILAS][COLUMNAS];
 for(int f=0;f<FILAS;f++)for(int c=0;c<COLUMNAS;c++){
 s[f][c]=n==1?((f+c)%7==0?2:1):((c>=6&&c<=13)?1:(c==5||c==14?3:4));
 if(f==0||f==29||c==0||c==19){e[f][c]=25;z[f][c]=1;}}
 for(int f=3;f<=23;f+=10){bloque(e,z,f,2,3,2,5,true);bloque(e,z,f,15,4,2,11,true);bloque(e,z,f+4,2,3,1,19,true);}
 // Barricadas transversales: dos pasos alternativos por fila.
 int[][] filas={{12,22},{8,17,26},{8,12,17,22},{8,12,17,22,26}};
 for(int i=0;i<filas[n].length;i++){
   int f=filas[n][i]; boolean izquierda=(i+n)%2==0;
   int a=izquierda?3:6, b=izquierda?12:15;
   for(int c=1;c<COLUMNAS-1;c++){
     if((c>=a&&c<a+3)||(c>=b&&c<b+3)) continue;
     if(z[f][c]==0){e[f][c]=19+(c%3);z[f][c]=1;}
   }
 }
 if(n==3)bloque(s,z,3,7,5,4,29,false);
 bloque(e,z,1,9,2,1,27,false);
 return new Mapa(nombre,s,e,d,z); }
}
