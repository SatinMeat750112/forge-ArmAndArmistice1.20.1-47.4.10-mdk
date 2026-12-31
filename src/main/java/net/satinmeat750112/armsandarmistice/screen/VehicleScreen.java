package net.satinmeat750112.armsandarmistice.screen;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import net.satinmeat750112.armsandarmistice.entity.custom.*;
import net.satinmeat750112.armsandarmistice.menu.VehicleMenu;
import net.satinmeat750112.armsandarmistice.entity.client.VehicleBoneMesh;

abstract class VehicleScreen<M extends VehicleMenu<?>> extends AbstractContainerScreen<M> {
    private static final String[] TABS={"Fuel & ammunition","Storage","Repairs","Cosmetics"};
    private static final String[] TANK={"Engine","R. track","L. track","Hull","Main gun","Turret"};
    private static final String[] TRUCK={"Engine","Front axle","Rear axle","Chassis","Cab","Cargo bed"};
    private static final ResourceLocation[] ART=new ResourceLocation[4];
    static {
        for(int i=0;i<4;i++)ART[i]=new ResourceLocation("arms_and_armistice","textures/gui/vehicle_"+i+".png");
    }
    VehicleScreen(M menu,Inventory inv,Component title){
        super(menu,inv,title);
        imageWidth=207;imageHeight=221;
    }
    private int tab(int x,int y){
        if(x<174||x>=207||y<1||y>=125)return -1;
        return ((y-1)/31+1)%4;
    }
    private int choice(int x,int y){
        if(menu.page()!=3||x<101||x>=157||y<21)return -1;
        int row=(y-21)/19;
        if(row<menu.finishes().length)return 10+row;
        if(row==3&&menu.getVehicle() instanceof KubelwagenEntity car
            && (car.getClass()==KubelwagenEntity.class || car instanceof Gaz64Entity
                || car instanceof ChevyG506Entity || car instanceof Zis5Entity))return 20;
        return -1;
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        int x=(int)mx-leftPos,y=(int)my-topPos,id=tab(x,y);
        if(id<0)id=choice(x,y);
        if(button==0&&id>=0&&minecraft.gameMode!=null&&menu.clickMenuButton(minecraft.player,id)){
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);
            return true;
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);
        super.render(g,mx,my,partial);
        renderTooltip(g,mx,my);
        int x=mx-leftPos,y=my-topPos,t=tab(x,y);
        String hint=t>=0?TABS[t]:null;
        if(menu.page()==0&&x>=7&&x<169&&y>=17&&y<53&&hoveredSlot!=null&&!hoveredSlot.hasItem()){
            hint=y<35?"Cannon ammunition":x<25||x>=151?"Vehicle smoke / flares":"Machine gun ammunition";
            if(menu.getVehicle() instanceof KubelwagenEntity car)hint=car instanceof KatyushaEntity?"M13 rockets":car.getClass()==KubelwagenEntity.class?"Spare tire":"No mounted equipment";
        }
        if(menu.page()==2&&x>=100&&x<172&&y>=19&&y<127){
            int i=(y-19)/18;
            hint=names()[i]+" "+menu.getComponentPercent(i)+"%"+(menu.getComponentPercent(i)<100?" — insert repair kit":"");
        }
        if(hint!=null)g.renderTooltip(font,Component.literal(hint),mx,my);
    }
    private String[] names(){return menu.getVehicle() instanceof M4ShermanEntity?TANK:TRUCK;}
    private void small(GuiGraphics g,String text,int x,int y,int color){
        var pose=g.pose();pose.pushPose();pose.translate(leftPos+x,topPos+y,0);pose.scale(.75f,.75f,1);
        g.drawString(font,text,0,0,color,false);pose.popPose();
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos,page=menu.page();
        g.blit(ART[page],x,y,0,0,207,221);
        int row=(page+3)%4;
        if(page!=0){
            g.blit(ART[page],x+174,y+94,174,1,33,31);
            g.blit(ART[page],x+177,y+97,177,97,27,25);
            g.blit(ART[page],x+174,y+1+31*row,174,94,33,31);
            g.blit(ART[page],x+177,y+4+31*row,177,4+31*row,27,25);
        }
        g.fill(x+174,y+2+31*row,x+176,y+31+31*row,0xfff5e17a);
        if(page==0){
            int fuel=Math.max(0,Math.min(100,menu.getFuelPercent()));
            int end=Math.round(60*fuel/100f);
            // Erase the baked 5% sample, then repeat its highlight and shaded edge.
            g.blit(ART[0],x+9,y+105,21,105,4,10);
            if(end>0){
                g.fill(x+9,y+105,x+9+end,y+115,0xff58ee8b);
                g.fill(x+8+end,y+105,x+9+end,y+115,0xff24af52);
            }
            for(int i=1;i<20;i++)g.fill(x+8+i*3,y+112,x+9+i*3,y+115,0x66ffffff);
            small(g,"Fuel "+fuel+"%",7,120,0xff303030);
            if(menu.getVehicle() instanceof KubelwagenEntity){
                g.fill(x+7,y+35,x+169,y+53,0xffc6c6c6);
                g.fill(x+151,y+17,x+169,y+35,0xffc6c6c6);
                boolean rockets=menu.getVehicle() instanceof KatyushaEntity;
                boolean spare=menu.getVehicle().getClass()==KubelwagenEntity.class;
                if(!rockets&&!spare)for(int i=1;i<=8;i++)if(!menu.getSlot(i).hasItem())
                    g.fill(x+7+18*(i-1),y+17,x+7+18*i,y+35,0xffc6c6c6);
                small(g,rockets?"M13 rockets":spare?"Spare tires":"No mounted equipment",8,39,0xff303030);
            }
        }
        if(page==1&&(menu.getVehicle() instanceof Zis5Entity||menu.getVehicle() instanceof ChevyG506Entity||menu.getVehicle() instanceof KatyushaEntity))
            small(g,"Crates and barrels only",8,60,0xff303030);
        if(page>=2)preview(g,partial);
        if(page==2){
            for(int i=0;i<6;i++){
                int hp=menu.getComponentPercent(i);
                small(g,names()[i],119,21+i*18,0xff272727);
                small(g,hp==0?"Broken":hp+"%",119,29+i*18,hp<100?0xff963b00:0xff275a28);
            }
        }
        if(page==3){
            String[] options=menu.finishes();
            for(int i=0;i<4;i++){
                int id=choice(104,21+i*19);
                if(id<0)continue;
                int top=y+21+19*i;
                boolean active=i==menu.finish();
                g.fill(x+101,top,x+157,top+17,active?0xff384e38:choice(mx-x,my-y)==id?0xff666e88:0xff505050);
                small(g,id==20?"Canopy":options[i],104,26+i*19,active?0xffffed94:0xffffffff);
            }
        }
    }
    private float previewYaw;
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
        if(button==0&&menu.page()>=2&&x>=leftPos+19&&x<leftPos+97&&y>=topPos+19&&y<topPos+110){
            previewYaw+=(float)dx*2;
            return true;
        }
        return super.mouseDragged(x,y,button,dx,dy);
    }
    private void preview(GuiGraphics g,float partial){
        var v=menu.getVehicle();
        if(v==null)return;
        var pose=g.pose();
        g.enableScissor(leftPos+19,topPos+19,leftPos+97,topPos+110);
        pose.pushPose();
        float scale=Math.min(9f,64f/Math.max(6f,v.getBbWidth()*2.5f));
        pose.translate(leftPos+58,topPos+74,100);pose.scale(scale,scale,scale);
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        pose.mulPose(Axis.XP.rotationDegrees(23));
        pose.mulPose(Axis.YP.rotationDegrees(-45+v.getYRot()+previewYaw));
        var dispatcher=minecraft.getEntityRenderDispatcher();
        Lighting.setupForEntityInInventory();dispatcher.setRenderShadow(false);
        try {
            if(menu.page()==2){
                int mask=0;
                for(int i=0;i<6;i++)if(menu.getComponentPercent(i)<100)mask|=1<<i;
                VehicleBoneMesh.beginRepair(v,mask);
            }
            dispatcher.render(v,0,0,0,0,partial,pose,g.bufferSource(),15728880);
            g.flush();
        }finally{
            VehicleBoneMesh.endRepair();
            dispatcher.setRenderShadow(true);pose.popPose();Lighting.setupFor3DItems();g.disableScissor();
        }
    }
}
