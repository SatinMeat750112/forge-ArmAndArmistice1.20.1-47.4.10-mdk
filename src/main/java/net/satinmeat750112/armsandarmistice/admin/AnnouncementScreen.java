package net.satinmeat750112.armsandarmistice.admin;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AnnouncementScreen extends Screen {
    private final Screen parent;
    private Announcements.Kind kind=Announcements.Kind.ANNOUNCEMENT;
    private Announcements.Trigger trigger=Announcements.Trigger.ONE_TIME;
    private MultiLineEditBox message;
    private EditBox interval;
    private Button kindButton,triggerButton,save;
    private boolean pending;
    public AnnouncementScreen(Screen parent){super(Component.literal("Announcement Setup"));this.parent=parent;}
    private static String label(Enum<?> value){return switch(value.name()) {
        case "ADMIN_ONLY"->"Admin Only";case "SYSTEM"->"System";case "ANNOUNCEMENT"->"Announcement";case "HINT"->"Hint";
        case "REPEAT"->"Repeat";case "ONE_TIME"->"One-time";case "SERVER_RESTART"->"Server Restart";case "SERVER_BACKUP"->"Server Backup";default->"Item Clear";};}
    public static void refreshOpen(){
        var screen=Minecraft.getInstance().screen;
        if(screen instanceof AnnouncementScreen editor){editor.pending=false;editor.update();}
        if(screen instanceof SavedScreen list)list.rebuild();
    }
    @Override protected void init(){
        int w=Math.min(480,width-24),x=(width-w)/2;
        String text=message==null?"":message.getValue(),seconds=interval==null?"60":interval.getValue();
        kindButton=addRenderableWidget(Button.builder(Component.empty(),b->{kind=Announcements.Kind.values()[(kind.ordinal()+1)%4];update();}).bounds(x,32,w,20).build());
        triggerButton=addRenderableWidget(Button.builder(Component.empty(),b->{trigger=Announcements.Trigger.values()[(trigger.ordinal()+1)%5];update();}).bounds(x,58,w,20).build());
        message=addRenderableWidget(new MultiLineEditBox(font,x,84,w,50,Component.literal("Enter announcement message..."),Component.literal("Announcement message")));
        message.setCharacterLimit(1024);message.setValue(text);
        interval=addRenderableWidget(new EditBox(font,x+145,140,w-145,20,Component.literal("Repeat interval in seconds")));interval.setMaxLength(5);interval.setFilter(value->value.matches("[0-9]*"));interval.setValue(seconds);
        save=addRenderableWidget(Button.builder(Component.empty(),b->{pending=true;AnnouncementNetwork.send("save","",kind,trigger,message.getValue(),seconds());update();}).bounds(x,168,(w-6)/2,20).build());
        addRenderableWidget(Button.builder(Component.literal("Saved announcements"),b->minecraft.setScreen(new SavedScreen(this))).bounds(x+(w-6)/2+6,168,(w-6)/2,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.back"),b->onClose()).bounds(width/2-45,height-23,90,20).build());
        update();AnnouncementNetwork.refresh();
    }
    private int seconds(){try{return trigger==Announcements.Trigger.REPEAT?Integer.parseInt(interval.getValue()):60;}catch(NumberFormatException e){return 0;}}
    private void update(){
        if(save==null)return;
        kindButton.setMessage(Component.literal("Type: "+label(kind)+"  (click to change)"));
        triggerButton.setMessage(Component.literal("Delivery: "+label(trigger)+"  (click to change)"));
        interval.setEditable(trigger==Announcements.Trigger.REPEAT);
        save.setMessage(Component.literal(pending?"Sending...":trigger==Announcements.Trigger.ONE_TIME?"Send once now":"Save announcement"));
        save.active=!pending && !message.getValue().isBlank() && seconds()>=5 && seconds()<=86400;
    }
    @Override public void tick(){interval.tick();update();}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);g.drawCenteredString(font,title,width/2,12,0xFFFFFF);
        g.drawString(font,"Repeat seconds (5–86400)",(width-Math.min(480,width-24))/2,146,0xCCCCCC);
        super.render(g,mx,my,partial);
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}

    private static final class SavedScreen extends Screen {
        private final Screen parent;private int page;
        SavedScreen(Screen parent){super(Component.literal("Saved Announcements"));this.parent=parent;}
        private int rows(){return Math.max(1,(height-90)/40);}
        void rebuild(){rebuildWidgets();}
        @Override protected void init(){
            page=Math.max(0,Math.min(page,Math.max(0,(AnnouncementNetwork.rules.size()-1)/rows())));
            int w=Math.min(560,width-24),x=(width-w)/2;
            for(int i=0;i<rows() && page*rows()+i<AnnouncementNetwork.rules.size();i++){
                var rule=AnnouncementNetwork.rules.get(page*rows()+i);
                addRenderableWidget(Button.builder(Component.literal("Remove"),b->{b.active=false;AnnouncementNetwork.send("remove",rule.id().toString(),rule.kind(),rule.trigger(),"",60);}).bounds(x+w-66,37+i*40,66,20).build());
            }
            addRenderableWidget(Button.builder(Component.literal("<"),b->{page--;rebuild();}).bounds(x,height-48,35,20).build()).active=page>0;
            addRenderableWidget(Button.builder(Component.literal(">"),b->{page++;rebuild();}).bounds(x+w-35,height-48,35,20).build()).active=(page+1)*rows()<AnnouncementNetwork.rules.size();
            addRenderableWidget(Button.builder(Component.translatable("gui.back"),b->onClose()).bounds(width/2-45,height-23,90,20).build());
        }
        @Override public void render(GuiGraphics g,int mx,int my,float partial){
            renderBackground(g);g.drawCenteredString(font,title,width/2,12,0xFFFFFF);int w=Math.min(560,width-24),x=(width-w)/2;
            for(int i=0;i<rows() && page*rows()+i<AnnouncementNetwork.rules.size();i++){
                var r=AnnouncementNetwork.rules.get(page*rows()+i);int y=35+i*40;
                String header=label(r.kind())+" | "+label(r.trigger())+(r.trigger()==Announcements.Trigger.REPEAT?" | "+r.seconds()+"s":"");
                g.drawString(font,font.plainSubstrByWidth(header,w-75),x,y,0xFFCC66);
                g.drawString(font,font.plainSubstrByWidth(r.message().replace('\n',' '),w-75),x,y+13,0xFFFFFF);
            }
            if(AnnouncementNetwork.rules.isEmpty())g.drawCenteredString(font,Component.literal("No saved announcements"),width/2,45,0xAAAAAA);
            g.drawCenteredString(font,Component.literal("Page "+(page+1)+" | "+AnnouncementNetwork.rules.size()+" saved"),width/2,height-42,0xAAAAAA);
            super.render(g,mx,my,partial);
        }
        @Override public void onClose(){minecraft.setScreen(parent);}
        @Override public boolean isPauseScreen(){return false;}
    }
}
