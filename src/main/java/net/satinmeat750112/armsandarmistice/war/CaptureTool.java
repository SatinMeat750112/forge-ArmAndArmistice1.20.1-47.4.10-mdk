package net.satinmeat750112.armsandarmistice.war;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.satinmeat750112.armsandarmistice.admin.*;
import net.satinmeat750112.armsandarmistice.claims.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import static net.satinmeat750112.armsandarmistice.war.WarData.*;

public final class CaptureTool extends Item {
    public CaptureTool(){super(new Properties().stacksTo(1));}
    @Override public InteractionResult useOn(UseOnContext context){
        if(!(context.getPlayer() instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        if(!p.hasPermissions(2))return InteractionResult.FAIL;
        var draft=p.getPersistentData();
        var pos=context.getClickedPos().above();
        var points=draft.getLongArray("AA_RingCorners");
        String dimension=dim(p.level());
        try{
            if(p.isShiftKeyDown()){
                draft.remove("AA_RingCorners");say(p,"Draft cleared.");
            }else if(points.length>0&&dimension.equals(draft.getString("AA_RingDimension"))&&
                BlockPos.of(points[0]).getX()==pos.getX()&&BlockPos.of(points[0]).getZ()==pos.getZ()){
                Zone z=new Zone();z.dimension=dimension;z.anchor=points[0];
                for(long corner:points)z.corners.add(corner);
                z.shape();
                var db=get(p.server);
                String id="R"+db.data.nextRing++;
                z.name=id;db.data.rings.put(id,z);db.setDirty();
                draft.remove("AA_RingCorners");say(p,"Saved "+z.label()+" in War Capture Manager.");
            }else{
                if(points.length>0){
                    var last=BlockPos.of(points[points.length-1]);
                    check(dimension.equals(draft.getString("AA_RingDimension")),"Shift-click to clear the other dimension's draft.");
                    check((last.getX()==pos.getX())!=(last.getZ()==pos.getZ()),"Choose a different corner on the same X or Z.");
                }
                check(points.length<128,"128 corner limit.");
                long[] next=Arrays.copyOf(points,points.length+1);next[points.length]=pos.asLong();
                draft.putLongArray("AA_RingCorners",next);draft.putString("AA_RingDimension",dimension);
                say(p,"Corner "+next.length+" at "+pos.toShortString()+". Close at "+BlockPos.of(next[0]).toShortString()+" or shift-click to clear.");
            }
        }catch(IllegalArgumentException e){say(p,e.getMessage());}
        return InteractionResult.CONSUME;
    }
    static void say(ServerPlayer p,String message){p.sendSystemMessage(Component.literal(message));}
}
