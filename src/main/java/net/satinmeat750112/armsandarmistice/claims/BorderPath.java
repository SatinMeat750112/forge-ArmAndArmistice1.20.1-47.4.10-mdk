package net.satinmeat750112.armsandarmistice.claims;
import java.util.*;
/** Four-connected grid strokes: every diagonal step includes a side-connected bridge. */
public final class BorderPath {
    public static List<Long> line(int x,int z,int endX,int endZ){
        long distance=Math.abs((long)endX-x)+Math.abs((long)endZ-z);
        if(distance>=8192)throw new IllegalArgumentException("One stroke supports up to 8192 border columns. Split longer lines into strokes.");
        var result=new ArrayList<Long>();int dx=Math.abs(endX-x),dz=Math.abs(endZ-z),sx=Integer.compare(endX,x),sz=Integer.compare(endZ,z),ix=0,iz=0;
        result.add(RingShape.column(x,z));
        while(ix<dx||iz<dz){if(ix<dx&&(iz==dz||(1L+2L*ix)*dz<=(1L+2L*iz)*dx)){x+=sx;ix++;}else{z+=sz;iz++;}result.add(RingShape.column(x,z));}
        return result;
    }
    public static List<Set<Long>> components(Set<Long> columns){
        var remaining=new HashSet<>(columns);var result=new ArrayList<Set<Long>>();
        while(!remaining.isEmpty()){long first=remaining.iterator().next();remaining.remove(first);var component=new LinkedHashSet<Long>();var queue=new ArrayDeque<Long>();queue.add(first);
            while(!queue.isEmpty()){long v=queue.remove();component.add(v);int x=(int)(v>>32),z=(int)v;for(long next:new long[]{RingShape.column(x+1,z),RingShape.column(x-1,z),RingShape.column(x,z+1),RingShape.column(x,z-1)})if(remaining.remove(next))queue.add(next);}
            result.add(component);
        }return result;
    }
}
