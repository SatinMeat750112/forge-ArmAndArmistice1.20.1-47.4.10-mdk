package net.satinmeat750112.armsandarmistice.claims;
import java.util.*;
/** Integer X/Z ring geometry. Height does not change territorial ownership. */
public record RingShape(int minX,int minZ,int width,int depth,BitSet cells) {
    public static long column(int x,int z){return ((long)x<<32)|(z&0xffffffffL);}
    public static RingShape enclose(Set<Long> border){
        if(border.size()<8)throw new IllegalArgumentException("Place a complete ring enclosing at least one block.");
        int minX=Integer.MAX_VALUE,minZ=Integer.MAX_VALUE,maxX=Integer.MIN_VALUE,maxZ=Integer.MIN_VALUE;
        for(long p:border){int x=(int)(p>>32),z=(int)p;minX=Math.min(minX,x);maxX=Math.max(maxX,x);minZ=Math.min(minZ,z);maxZ=Math.max(maxZ,z);
        }
        int width=maxX-minX+1,depth=maxZ-minZ+1;
        if(width>4096||depth>4096||(long)width*depth>1048576)throw new IllegalArgumentException("Ring limit: 4096 blocks per side and 1,048,576 bounding columns.");
        int stride=width+2,height=depth+2;var blocked=new BitSet(stride*height);for(long p:border)blocked.set(((int)p-minZ+1)*stride+(int)(p>>32)-minX+1);
        var outside=new BitSet(stride*height);int[] queue=new int[stride*height];int head=0,tail=0;queue[tail++]=0;outside.set(0);
        // Eight-way exterior flood treats diagonal gaps as open, while allowing redundant walls and multiple enclosed pockets.
        while(head<tail){int i=queue[head++],x=i%stride,z=i/stride;for(int dz=-1;dz<=1;dz++)for(int dx=-1;dx<=1;dx++){if(dx==0&&dz==0||x+dx<0||x+dx>=stride||z+dz<0||z+dz>=height)continue;int next=i+dz*stride+dx;if(!outside.get(next)&&!blocked.get(next)){outside.set(next);queue[tail++]=next;}}}
        var interior=new BitSet(stride*height);for(int z=1;z<=depth;z++)for(int x=1;x<=width;x++){int i=z*stride+x;if(!outside.get(i)&&!blocked.get(i))interior.set(i);}
        if(interior.isEmpty())throw new IllegalArgumentException("The border is open: no enclosed land remains. Close every gap and try again.");
        var cells=new BitSet(width*depth);for(int z=0;z<depth;z++)for(int x=0;x<width;x++){int i=(z+1)*stride+x+1;boolean include=interior.get(i);if(blocked.get(i))for(int dz=-1;dz<=1&&!include;dz++)for(int dx=-1;dx<=1;dx++)if(interior.get(i+dz*stride+dx)){include=true;break;}if(include)cells.set(z*width+x);}
        return new RingShape(minX,minZ,width,depth,cells);
    }
}
