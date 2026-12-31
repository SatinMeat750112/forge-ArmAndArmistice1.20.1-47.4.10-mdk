package net.satinmeat750112.armsandarmistice.admin;

import java.util.*;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

public final class MobBlacklistScreen extends Screen {
    private final Screen parent;
    private EditBox search;
    private Button mode;
    private Button previous,next;
    private boolean blacklistedOnly;
    private int page;
    private List<ResourceLocation> matches=List.of();
    private final List<Button> rows=new ArrayList<>();
    private List<ResourceLocation> visible=List.of();
    public MobBlacklistScreen(Screen parent) {super(Component.literal("Mob Blacklist"));this.parent=parent;}
    public static void refreshOpen() {
        if(Minecraft.getInstance().screen instanceof MobBlacklistScreen screen) screen.refresh();
    }
    private int panelWidth() {return Math.min(620,width-24);}
    private int left() {return (width-panelWidth())/2;}
    private int rowCount() {return Math.max(1,(height-142)/32);}
    @Override protected void init() {
        String query=search==null ? "" : search.getValue();
        rows.clear();
        search=addRenderableWidget(new EditBox(font,left(),34,panelWidth(),20,Component.literal("Search mobs by name or ID")));
        search.setMaxLength(256);search.setHint(Component.literal("Search by mob name or mod:entity_id"));search.setValue(query);
        search.setResponder(text->{page=0;refresh();});
        mode=addRenderableWidget(Button.builder(Component.empty(),button->{blacklistedOnly=!blacklistedOnly;page=0;refresh();})
                .bounds(left(),60,panelWidth(),20).build());
        previous=addRenderableWidget(Button.builder(Component.literal("<"),button->{page--;refresh();}).bounds(left(),height-46,35,20).build());
        next=addRenderableWidget(Button.builder(Component.literal(">"),button->{page++;refresh();}).bounds(left()+panelWidth()-35,height-46,35,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.back"),button->onClose()).bounds(width/2-45,height-23,90,20).build());
        refresh();setInitialFocus(search);UtilitiesNetwork.send("refresh","");
    }
    public void refresh() {
        if(search==null || UtilitiesNetwork.state==null)return;
        String query=search.getValue().strip().toLowerCase(Locale.ROOT);
        matches=ForgeRegistries.ENTITY_TYPES.getKeys().stream().filter(id->{
            net.minecraft.world.entity.EntityType<?> item=ForgeRegistries.ENTITY_TYPES.getValue(id);
            return item!=null && MobBlacklist.selectable(item) && (!blacklistedOnly || UtilitiesNetwork.state.mobs().contains(id.toString()))
                && (id.toString().toLowerCase(Locale.ROOT).contains(query)
                || item.getDescription().getString().toLowerCase(Locale.ROOT).contains(query));
        }).sorted(Comparator.comparing(ResourceLocation::toString)).toList();
        int count=rowCount(),last=Math.max(0,(matches.size()-1)/count);
        page=Math.max(0,Math.min(page,last));
        rows.forEach(this::removeWidget);rows.clear();
        visible=matches.subList(Math.min(page*count,matches.size()),Math.min((page+1)*count,matches.size()));
        for(int i=0;i<visible.size();i++) {
            String id=visible.get(i).toString();boolean banned=UtilitiesNetwork.state.mobs().contains(id);
            Button row=Button.builder(Component.literal(banned?"Remove":"Add"),button->{
                button.active=false;UtilitiesNetwork.send(UtilitiesNetwork.state.mobs().contains(id)?"mob_remove":"mob_add",id);
            }).bounds(left()+panelWidth()-66,87+i*32,66,20).build();
            rows.add(addRenderableWidget(row));
        }
        mode.setMessage(Component.literal((blacklistedOnly?"Showing blacklist":"Showing all mobs")+" | Blacklisted: "+UtilitiesNetwork.state.mobs().size()+" | Click to switch"));
        previous.active=page>0;next.active=page<last;
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick) {
        renderBackground(g);g.drawCenteredString(font,title,width/2,12,0xFFFFFF);
        for(int i=0;i<visible.size();i++) {
            ResourceLocation id=visible.get(i);net.minecraft.world.entity.EntityType<?> item=ForgeRegistries.ENTITY_TYPES.getValue(id);int y=84+i*32;
            g.fill(left(),y,left()+panelWidth(),y+30,0x99303030);
            var egg=net.minecraft.world.item.SpawnEggItem.byId(item);
            g.renderItem((egg==null?Items.PAPER:egg).getDefaultInstance(),left()+4,y+6);
            int textWidth=panelWidth()-100;
            g.drawString(font,font.plainSubstrByWidth(item.getDescription().getString(),textWidth),left()+25,y+3,0xFFFFFF);
            g.drawString(font,font.plainSubstrByWidth(id.toString(),textWidth),left()+25,y+16,UtilitiesNetwork.state.mobs().contains(id.toString())?0xFF8888:0xAAAAAA);
        }
        if(matches.isEmpty())g.drawCenteredString(font,Component.literal("No matching mobs"),width/2,96,0xAAAAAA);
        g.drawCenteredString(font,Component.literal("Page "+(page+1)+" / "+Math.max(1,(matches.size()+rowCount()-1)/rowCount())+" | "+matches.size()+" mobs"),width/2,height-40,0xCCCCCC);
        super.render(g,mouseX,mouseY,partialTick);
    }
    private int refreshTicks;
    @Override public void tick() {search.tick();if(++refreshTicks%20==0)UtilitiesNetwork.send("refresh","");}
    @Override public void onClose() {minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen() {return false;}
}
