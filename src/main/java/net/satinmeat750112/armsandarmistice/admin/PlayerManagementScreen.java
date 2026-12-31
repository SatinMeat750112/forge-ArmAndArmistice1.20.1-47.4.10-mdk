package net.satinmeat750112.armsandarmistice.admin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.*;
import net.minecraft.world.item.ItemStack;
public final class PlayerManagementScreen extends Screen {
    private final Screen parent;private EditBox search;private String query="";private int page,ticks,delay;private boolean bannedOnly;
    public PlayerManagementScreen(Screen parent){super(Component.literal("Player Management"));this.parent=parent;}
    public static void refreshOpen(){var s=Minecraft.getInstance().screen;if(s instanceof PlayerManagementScreen p)p.rebuildWidgets();else if(s instanceof Detail d)d.refresh();}
    private void request(){PlayerAdminNetwork.send(bannedOnly?"banned_list":"list","","",query,page);}
    @Override protected void init(){
        search=new EditBox(font,width/2-150,27,195,20,Component.literal("Search players / named entities"));search.setMaxLength(64);search.setValue(query);search.setResponder(s->{query=s;page=0;delay=6;});addRenderableWidget(search);
        addRenderableWidget(Button.builder(Component.literal(bannedOnly?"Show All":"Banned Players"),b->{bannedOnly=!bannedOnly;page=0;request();}).bounds(width/2+50,27,100,20).build());
        var state=PlayerAdminNetwork.state;var list=state.getList("Players",10);
        for(int i=0;i<list.size();i++){var row=list.getCompound(i);String id=row.getUUID("Id").toString();String label=(row.getBoolean("Banned")?"[Banned] ":row.getBoolean("Entity")?"[Entity] ":row.getBoolean("Online")?"[Online] ":"[Offline] ")+row.getString("Name");addRenderableWidget(Button.builder(Component.literal(font.plainSubstrByWidth(label,290)),b->{PlayerAdminNetwork.state.remove("Detail");minecraft.setScreen(new Detail(this,id));}).bounds(width/2-150,52+i*22,300,20).build());}
        addRenderableWidget(Button.builder(Component.literal("<"),b->{page=Math.max(0,page-1);request();}).bounds(width/2-150,height-28,40,20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"),b->onClose()).bounds(width/2-45,height-28,90,20).build());
        addRenderableWidget(Button.builder(Component.literal(">"),b->{page=Math.min(Math.max(0,state.getInt("Pages")-1),page+1);request();}).bounds(width/2+110,height-28,40,20).build());
        if(ticks==0){ticks=1;request();}
    }
    @Override public void tick(){if(delay>0&&--delay==0)request();if(++ticks%100==0)request();}
    @Override public void render(GuiGraphics g,int x,int y,float p){renderBackground(g);g.drawCenteredString(font,title,width/2,10,0xFFFFFF);g.drawCenteredString(font,(bannedOnly?"Banned players | Page ":"Players and loaded named entities | Page ")+(PlayerAdminNetwork.state.getInt("Page")+1)+" / "+Math.max(1,PlayerAdminNetwork.state.getInt("Pages")),width/2,height-41,0xAAAAAA);super.render(g,x,y,p);}
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
    private static final class Detail extends Screen {
        final PlayerManagementScreen parent;final String id;private String reason="",faction="";private int ticks;private boolean inventory;
        Detail(PlayerManagementScreen parent,String id){super(Component.literal("Player Details"));this.parent=parent;this.id=id;request("view","");}
        private CompoundTag data(){var t=PlayerAdminNetwork.state.getCompound("Detail");return t.hasUUID("Id")&&t.getUUID("Id").toString().equals(id)?t:new CompoundTag();}
        private void request(String action,String value){PlayerAdminNetwork.send(action,id,value,parent.query,parent.page);}
        void refresh(){if(id.equals(PlayerAdminNetwork.state.getString("Target")))rebuildWidgets();}
        private Button button(String label,int column,int row,Runnable action){return addRenderableWidget(Button.builder(Component.literal(label),b->action.run()).bounds(width/2-150+column*153,105+row*23,147,20).build());}
        private void confirm(String action,String text,String value){minecraft.setScreen(new ConfirmScreen(yes->{minecraft.setScreen(this);if(yes)request(action,value);},Component.literal(text),Component.literal("Target: "+data().getString("Name")+". This action affects the selected "+(data().getBoolean("Entity")?"entity":"player")+".")));}
        @Override protected void init(){
            var d=data();
            addRenderableWidget(Button.builder(Component.literal(inventory?"Stats / Actions":"View Inventory"),b->{inventory=!inventory;rebuildWidgets();}).bounds(width/2-150,height-25,147,20).build());
            addRenderableWidget(Button.builder(Component.literal("Back"),b->onClose()).bounds(width/2+3,height-25,147,20).build());
            if(inventory)return;
            var input=new EditBox(font,width/2-150,80,300,20,Component.literal("Kick / ban reason"));input.setMaxLength(256);input.setValue(reason);input.setHint(Component.literal("Optional kick / ban reason"));input.setResponder(s->reason=s);addRenderableWidget(input);
            button(d.getBoolean("Banned")?"Unban":"Ban",0,0,()->confirm(d.getBoolean("Banned")?"unban":"ban",d.getBoolean("Entity")?"Ban and remove this entity?":"Change player ban?",reason));
            button(d.getBoolean("Entity")?"Kick (remove entity)":"Kick",1,0,()->confirm("kick","Kick selected target?",reason));
            button(d.getBoolean("Frozen")?"Unfreeze":"Freeze",0,1,()->request("freeze",""));
            button("Remove all items",1,1,()->confirm("clear","Remove inventory, equipment and ender items?",""));
            var teams=PlayerAdminNetwork.state.getList("Teams",8);
            java.util.List<String> ids=new java.util.ArrayList<>();for(int i=0;i<teams.size();i++)ids.add(teams.getString(i));
            if(!ids.contains(faction))faction=ids.contains(d.getString("FactionId"))?d.getString("FactionId"):ids.isEmpty()?"":ids.get(0);
            String label=PlayerAdminNetwork.state.getCompound("TeamLabels").getString(faction);
            var chooser=button("Faction: "+(faction.isEmpty()?"None created":font.plainSubstrByWidth(label,100)),0,2,()->{if(!ids.isEmpty()){faction=ids.get((ids.indexOf(faction)+1)%ids.size());rebuildWidgets();}});
            chooser.active=!ids.isEmpty();chooser.setTooltip(Tooltip.create(Component.literal(faction.isEmpty()?"Create a faction in Faction Management first.":label+" | Current leader: "+PlayerAdminNetwork.state.getCompound("TeamLeaders").getString(faction))));
            var assign=button("Assign faction leader",1,2,()->{
                String chosen=faction,chosenName=PlayerAdminNetwork.state.getCompound("TeamLabels").getString(chosen);
                String previous=PlayerAdminNetwork.state.getCompound("TeamLeaders").getString(chosen);
                confirm("leader","Assign "+d.getString("Name")+" to lead "+chosenName+" (current leader: "+previous+")?",chosen);
            });assign.active=!faction.isEmpty()&&!d.isEmpty();
            button("Kick from faction",0,3,()->confirm("faction_remove","Remove faction membership?",""));
            button("Refresh",1,3,()->request("view",""));
        }
        @Override public void tick(){if(++ticks%40==0 && !isEditFocused())request("view","");}
        private boolean isEditFocused(){return getFocused() instanceof EditBox;}
        @Override public void render(GuiGraphics g,int mx,int my,float partial){
            renderBackground(g);var d=data();g.drawCenteredString(font,d.getString("Name")+(d.getBoolean("Entity")?" [Named entity]":d.getBoolean("Online")?" [Online]":" [Offline]"),width/2,8,0xFFFFFF);
            if(inventory)renderInventory(g,mx,my,d);else{
                g.drawCenteredString(font,"Health: "+d.getFloat("Health")+" | Food: "+d.getInt("Food")+" | XP level: "+d.getInt("XP"),width/2,23,0xFFFFFF);
                g.drawCenteredString(font,d.getBoolean("Entity")?"Entity testing: equipment and supported container contents":"Deaths: "+d.getInt("Deaths")+" | Player kills: "+d.getInt("Kills")+" | Mob kills: "+d.getInt("MobKills")+" | Minutes: "+d.getInt("PlayTicks")/1200,width/2,35,0xFFFFFF);
                var pos=d.getList("Pos",6);g.drawCenteredString(font,d.getString("Dimension")+(pos.size()==3?" | "+(int)pos.getDouble(0)+", "+(int)pos.getDouble(1)+", "+(int)pos.getDouble(2):""),width/2,47,0xAAAAAA);
                g.drawCenteredString(font,"Faction: "+d.getString("Faction")+(d.getBoolean("Leader")?" (Leader)":"")+" | "+(d.getBoolean("Frozen")?"Frozen":"Unfrozen"),width/2,59,0xFFFFFF);
            }
            String message=PlayerAdminNetwork.state.getString("Message");g.drawCenteredString(font,font.plainSubstrByWidth(message,Math.max(20,width-20)),width/2,height-38,0xFFFF88);
            super.render(g,mx,my,partial);
        }
        private void renderInventory(GuiGraphics g,int mx,int my,CompoundTag d){
            ItemStack[] stacks=new ItemStack[69];java.util.Arrays.fill(stacks,ItemStack.EMPTY);
            var list=d.getList("Inventory",10);for(int i=0;i<list.size();i++){var tag=list.getCompound(i);int slot=tag.getByte("Slot")&255;int index=slot<36?slot:slot>=100&&slot<=103?36+slot-100:slot==150?40:-1;if(index>=0)stacks[index]=ItemStack.of(tag);}
            var ender=d.getList("EnderItems",10);for(int i=0;i<ender.size();i++){var tag=ender.getCompound(i);int slot=tag.getByte("Slot")&255;if(slot<27)stacks[42+slot]=ItemStack.of(tag);}if(d.contains("Cursor"))stacks[41]=ItemStack.of(d.getCompound("Cursor"));
            g.drawCenteredString(font,"Read-only: inventory, armor/offhand/cursor, then ender chest",width/2,23,0xAAAAAA);
            int left=width/2-81,top=39;ItemStack hover=ItemStack.EMPTY;
            for(int i=0;i<stacks.length;i++){int x=left+(i%9)*18,y=top+(i/9)*18;g.fill(x,y,x+17,y+17,0xFF444444);g.renderItem(stacks[i],x+1,y+1);g.renderItemDecorations(font,stacks[i],x+1,y+1);if(mx>=x&&mx<x+18&&my>=y&&my<y+18)hover=stacks[i];}
            if(!hover.isEmpty())g.renderTooltip(font,hover,mx,my);
        }
        @Override public void onClose(){minecraft.setScreen(parent);parent.request();}
        @Override public boolean isPauseScreen(){return false;}
    }
}
