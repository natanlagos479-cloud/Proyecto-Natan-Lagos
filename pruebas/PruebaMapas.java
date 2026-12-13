import com.proyecto.mapas.*;
import java.util.ArrayDeque;
public class PruebaMapas {
 public static void main(String[] args) {
  GestorMapas g=FabricaMapas.crear();
  if(g.getTotalMapas()!=4) throw new AssertionError();
  for(int n=0;n<4;n++) {
   Mapa m=g.getMapaActual(); int[][] z=m.getColisiones();
   if(m.getFilas()!=30 || m.getColumnas()!=20 || g.retrocederMapa()) throw new AssertionError();
   boolean[][] v=new boolean[30][20]; ArrayDeque<int[]> q=new ArrayDeque<>(); q.add(new int[]{27,9}); v[27][9]=true;
   while(!q.isEmpty()){int[] p=q.remove(); for(int[] d:new int[][]{{-1,0},{0,1},{0,-1}}){int y=p[0]+d[0],x=p[1]+d[1]; if(y>=0&&y<30&&x>=0&&x<20&&!v[y][x]&&z[y][x]==0){v[y][x]=true;q.add(new int[]{y,x});}}}
   if(!v[1][9]||!v[1][10]) throw new AssertionError("Salida inaccesible");
   System.out.println(m.getNombre()+": ruta ascendente sin retroceso libre, dimensiones correctas");
   if(g.avanzarMapa()!=(n<3)) throw new AssertionError();
  }
  g.reiniciar(); if(g.getIndiceActual()!=0) throw new AssertionError();
 }
}
