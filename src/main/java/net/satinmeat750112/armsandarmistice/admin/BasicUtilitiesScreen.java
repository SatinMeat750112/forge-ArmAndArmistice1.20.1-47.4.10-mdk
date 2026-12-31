package net.satinmeat750112.armsandarmistice.admin;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class BasicUtilitiesScreen extends Screen {
    private final Screen parent;
    private Button daylight,weatherCycle,spawning;
    private final List<Button> controls=new ArrayList<>();
    private final Map<String,Button> seasons=new LinkedHashMap<>();
    private int ticks;
    public BasicUtilitiesScreen(Screen parent) {super(Component.literal("Basic Utilities"));this.parent=parent;}
    public static void refreshOpen() {
        var screen=Minecraft.getInstance().screen;
        if(screen instanceof BasicUtilitiesScreen basic)basic.refresh();
        if(screen instanceof MobBlacklistScreen mobs)mobs.refresh();
    }
    private Button button(String text,int x,int y,int width,Runnable action) {
        Button b=addRenderableWidget(Button.builder(Component.literal(text),pressed->action.run()).bounds(x,y,width,20).build());controls.add(b);return b;
    }
    @Override protected void init() {
        controls.clear();seasons.clear();int w=Math.min(420,width-24),x=(width-w)/2,half=(w-6)/2;
        daylight=button("Daylight cycle",x,32,half,()->UtilitiesNetwork.send("daylight",Boolean.toString(!UtilitiesNetwork.state.daylight())));
        weatherCycle=button("Weather cycle",x+half+6,32,half,()->UtilitiesNetwork.send("weather_cycle",Boolean.toString(!UtilitiesNetwork.state.weatherCycle())));
        String[] times={"day","noon","night","midnight"};int cell=(w-9)/4;
        for(int i=0;i<times.length;i++){String time=times[i];button(time.substring(0,1).toUpperCase()+time.substring(1),x+i*(cell+3),58,cell,()->UtilitiesNetwork.send("time",time));}
        String[] weather={"clear","rain","thunder"};cell=(w-6)/3;
        for(int i=0;i<weather.length;i++){String value=weather[i];button(value.substring(0,1).toUpperCase()+value.substring(1),x+i*(cell+3),84,cell,()->UtilitiesNetwork.send("weather",value));}
        spawning=button("Mob spawning",x,110,half,()->UtilitiesNetwork.send("mob_spawning",Boolean.toString(!UtilitiesNetwork.state.mobSpawning())));
        button("Mob blacklist",x+half+6,110,half,()->minecraft.setScreen(new MobBlacklistScreen(this)));
        String[] names={"Winter","Spring","Summer","Autumn"};cell=(w-9)/4;
        for(int i=0;i<names.length;i++){String season=names[i];seasons.put(season,button(season,x+i*(cell+3),149,cell,()->UtilitiesNetwork.send("season",season)));}
        addRenderableWidget(Button.builder(Component.translatable("gui.back"),b->onClose()).bounds(width/2-45,height-23,90,20).build());
        UtilitiesNetwork.state=null;refresh();UtilitiesNetwork.send("refresh","");
    }
    private void refresh() {
        var s=UtilitiesNetwork.state;controls.forEach(b->b.active=s!=null);if(s==null)return;
        daylight.setMessage(Component.literal("Daylight cycle: "+(s.daylight()?"ON":"OFF")));
        weatherCycle.setMessage(Component.literal("Weather cycle: "+(s.weatherCycle()?"ON":"OFF")));
        spawning.setMessage(Component.literal("Mob spawning: "+(s.mobSpawning()?"ON":"OFF")));
        seasons.forEach((name,b)->b.setMessage(Component.literal((name.equals(s.season())?"✓ ":"")+name)));
    }
    @Override public void tick() {if(++ticks%20==0)UtilitiesNetwork.send("refresh","");}
    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        renderBackground(g);g.drawCenteredString(font,title,width/2,12,0xFFFFFF);
        g.drawCenteredString(font,Component.literal("Season"),width/2,136,0xCCCCCC);
        var s=UtilitiesNetwork.state;
        if(s!=null) {
            long clock=Math.floorMod(s.time()+6000,24000);int hours=(int)(clock/1000),minutes=(int)((clock%1000)*60/1000);
            String line=String.format(Locale.ROOT,"Day %d | %02d:%02d | %s | Players: %d",Math.floorDiv(s.time(),24000),hours,minutes,s.weather(),s.players());
            g.drawCenteredString(font,Component.literal(line),width/2,height-51,0xDDDDDD);
            double tps=s.mspt()>0?Math.min(20,1000.0/s.mspt()):20;
            g.drawCenteredString(font,Component.literal(String.format(Locale.ROOT,"TPS est: %.1f | %.1f ms/tick | Cycle: 24 min",tps,s.mspt())),width/2,height-39,0xAAAAAA);
        }
        super.render(g,mx,my,partial);
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
