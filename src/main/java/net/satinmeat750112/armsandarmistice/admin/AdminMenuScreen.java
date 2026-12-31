package net.satinmeat750112.armsandarmistice.admin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/** Six-category launcher using Minecraft's gamemode-switcher panel and slot artwork. */
public final class AdminMenuScreen extends Screen {
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/container/gamemode_switcher.png");
    private int selected;
    private final Button[] slots = new Button[Section.values().length];
    public AdminMenuScreen() { super(Component.translatable("admin.arms_and_armistice.title")); }
    public static void open() {
        Minecraft mc=Minecraft.getInstance();
        if(mc.player!=null && mc.level!=null) mc.setScreen(new AdminMenuScreen());
    }
    private enum Section {
        PLAYER("player",Items.PLAYER_HEAD), WAR("war",Items.IRON_SWORD),
        FACTION("faction",Items.WHITE_BANNER), ITEMS("items",Items.CHEST),
        UTILITIES("utilities",Items.COMPASS), ANNOUNCEMENT("announcement",Items.PAPER), SHIPS("saved_ships",Items.OAK_BOAT), SHOP("shop_controls",Items.EMERALD), RESEARCH("research_controls",Items.BOOK);
        final String key; final ItemStack icon;
        Section(String key,Item item) { this.key=key;this.icon=new ItemStack(item); }
        Component label() { return Component.translatable("admin.arms_and_armistice."+key); }
    }
    @Override protected void init() {
        int left=width/2-(slots.length*31-5)/2,top=height/2-13;
        for(int i=0;i<slots.length;i++) {
            final int index=i;
            Section section=Section.values()[i];
            slots[i]=addRenderableWidget(new Button(left+i*31,top,26,26,section.label(),
                    button -> openSection(index),supplier -> supplier.get()) {
                @Override public void renderWidget(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
                    graphics.blit(TEXTURE,getX(),getY(),0F,75F,26,26,128,128);
                    graphics.renderItem(section.icon,getX()+5,getY()+5);
                    if(index==selected || isHoveredOrFocused())
                        graphics.blit(TEXTURE,getX(),getY(),26F,75F,26,26,128,128);
                }
            });
            slots[i].setTooltip(Tooltip.create(section.label()));
        }
        select(selected);
    }
    private void select(int index) { selected=Math.floorMod(index,slots.length);setFocused(slots[selected]); }
    private void openSection(int index) { selected=index;if(Section.values()[index]==Section.WAR){net.satinmeat750112.armsandarmistice.war.WarScreen.open(this,true);return;}if(Section.values()[index]==Section.SHOP||Section.values()[index]==Section.RESEARCH){net.satinmeat750112.armsandarmistice.economy.EconomyScreen.open(this,Section.values()[index]==Section.SHOP?"adminShop":"adminResearch");return;}if(Section.values()[index]==Section.SHIPS){net.satinmeat750112.armsandarmistice.port.PortScreen.admin(this);return;}minecraft.setScreen(Section.values()[index]==Section.FACTION ? new FactionManagementScreen(this) : Section.values()[index]==Section.PLAYER ? new PlayerManagementScreen(this) : Section.values()[index]==Section.ITEMS ? new ItemBlacklistScreen(this) : Section.values()[index]==Section.UTILITIES ? new BasicUtilitiesScreen(this) : Section.values()[index]==Section.ANNOUNCEMENT ? new AnnouncementScreen(this) : new Placeholder(this,Section.values()[index])); }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        // Stretch the vanilla panel to accommodate six slots, keeping the slots themselves pixel-sized.
        graphics.pose().pushPose();
        graphics.pose().translate(width/2F-(slots.length*31+22)/2F,height/2F-40,0);
        graphics.pose().scale((slots.length*31+22F)/125F,1,1);
        graphics.blit(TEXTURE,0,0,0F,0F,125,75,128,128);
        graphics.pose().popPose();
        graphics.drawCenteredString(font,Section.values()[selected].label(),width/2,height/2-33,0xFFFFFF);
        super.render(graphics,mouseX,mouseY,partialTick);
        graphics.drawCenteredString(font,title,width/2,height/2-57,0xFFFFFF);
        graphics.drawCenteredString(font,Component.translatable("admin.arms_and_armistice.help"),width/2,height/2+42,0xCCCCCC);
    }
    @Override public void mouseMoved(double x,double y) {
        super.mouseMoved(x,y);
        for(int i=0;i<slots.length;i++) {
            Button slot=slots[i];
            if(x>=slot.getX() && x<slot.getX()+26 && y>=slot.getY() && y<slot.getY()+26) {
                select(i);
                break;
            }
        }
    }
    @Override public boolean keyPressed(int key,int scan,int mods) {
        if(key==GLFW.GLFW_KEY_RIGHT || key==GLFW.GLFW_KEY_TAB) {select(selected+(hasShiftDown()?-1:1));return true;}
        if(key==GLFW.GLFW_KEY_LEFT) {select(selected-1);return true;}
        if(key==GLFW.GLFW_KEY_ENTER || key==GLFW.GLFW_KEY_KP_ENTER || key==GLFW.GLFW_KEY_SPACE) {openSection(selected);return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean isPauseScreen() { return false; }

    private static final class Placeholder extends Screen {
        private final AdminMenuScreen parent;
        Placeholder(AdminMenuScreen parent,Section section) {super(section.label());this.parent=parent;}
        @Override protected void init() {
            addRenderableWidget(Button.builder(Component.translatable("gui.back"),button -> onClose())
                    .bounds(width/2-75,height/2+35,150,20).build());
        }
        @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
            renderBackground(graphics);
            graphics.drawCenteredString(font,title,width/2,height/2-45,0xFFFFFF);
            graphics.drawCenteredString(font,Component.translatable("admin.arms_and_armistice.placeholder"),width/2,height/2-10,0xAAAAAA);
            super.render(graphics,mouseX,mouseY,partialTick);
        }
        @Override public void onClose() {minecraft.setScreen(parent);}
        @Override public boolean isPauseScreen() {return false;}
    }
}
