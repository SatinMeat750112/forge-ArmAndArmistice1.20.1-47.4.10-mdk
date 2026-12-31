package net.satinmeat750112.armsandarmistice.menu;

import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.resources.ResourceLocation;
import net.satinmeat750112.armsandarmistice.entity.custom.*;
import net.satinmeat750112.armsandarmistice.item.*;
import net.satinmeat750112.armsandarmistice.crate.CrateItem;

public abstract class VehicleMenu<T extends Entity> extends AbstractContainerMenu {
    public static final int FUEL_SLOT=0, AMMO_START=1, AMMO_COUNT=18, VEHICLE_SLOT_COUNT=19;
    private final T vehicle;
    private final ContainerData data;
    private final SimpleContainer kits=new SimpleContainer(6);
    private final int playerStart;
    private int page;

    protected VehicleMenu(MenuType<?> type,int id,Inventory inv,T entity,boolean tankMenu){
        super(type,id);
        vehicle=entity;
        var tank=entity instanceof M4ShermanEntity t?t:null;
        var car=entity instanceof KubelwagenEntity c?c:null;
        data=entity==null || inv.player.level().isClientSide ? new SimpleContainerData(7)
            : tank!=null?tank.getMenuData():new ContainerData(){
                public int get(int i){return i==6?car.getFuelPercent():car.servicePercent(i);}
                public void set(int i,int v){}
                public int getCount(){return 7;}
            };
        addDataSlots(data);
        Container ammo=tank!=null?tank.getTankInventory():car!=null?car.getStorage():new SimpleContainer(27);
        Container cargo=tank!=null?tank.cargo:tankMenu?new SimpleContainer(18):ammo;
        addSlot(new PageSlot(ammo,0,8,81,0){
            public boolean accepts(ItemStack s){return FuelCans.gas(s)||FuelCans.diesel(s)||(tank!=null&&s.is(Moditems.Raw_Oil.get()));}
        });
        for(int i=0;i<(tankMenu?18:8);i++){
            int pos=i;
            addSlot(new PageSlot(ammo,tankMenu?i+1:i+19,8+i%9*18,18+i/9*18,0){
                public boolean accepts(ItemStack s){
                    if(car instanceof KatyushaEntity)return getComponentPercent(5)>0&&s.is(Moditems.M13_ROCKET.get());
                    if(car!=null)return car.getClass()==KubelwagenEntity.class&&s.is(Moditems.KUBELWAGEN_SPARE_TIRE.get());
                    if(tank==null)return false;
                    if(pos==9||pos==17)return s.is(ItemTags.create(new ResourceLocation("arms_and_armistice","vehicle_utilities/"+net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(tank.getType()).getPath())));
                    boolean mg=s.is(Moditems.ROUND_792_MG.get())||s.is(Moditems.ROUND_303.get())||s.is(Moditems.ROUND_8MM_L3.get());
                    return (pos>=10)==mg && tank.acceptsMainGunAmmo(s);
                }
            });
        }
        for(int i=0;i<18;i++)addSlot(new PageSlot(cargo,tankMenu?i:i+1,8+i%9*18,18+i/9*18,1){
            public boolean accepts(ItemStack s){
                if(car!=null&&getComponentPercent(5)==0)return false;
                if(car instanceof Zis5Entity || car instanceof ChevyG506Entity || car instanceof KatyushaEntity)
                    return s.getItem() instanceof CrateItem || s.is(Items.BARREL);
                return true;
            }
        });
        for(int i=0;i<6;i++){
            int part=i;
            addSlot(new PageSlot(kits,i,101,20+i*18,2){
                public boolean accepts(ItemStack s){return s.is(Moditems.REPAIR_KIT.get())&&getComponentPercent(part)<100;}
                public int getMaxStackSize(){return 1;}
            });
        }
        playerStart=slots.size();
        for(int i=0;i<36;i++)addSlot(new Slot(inv,(i+9)%36,8+i%9*18,i<27?140+i/9*18:198));
    }

    private abstract class PageSlot extends Slot {
        private final int tab;
        PageSlot(Container c,int i,int x,int y,int tab){super(c,i,x,y);this.tab=tab;}
        abstract boolean accepts(ItemStack stack);
        @Override public boolean isActive(){return page==tab;}
        @Override public boolean mayPlace(ItemStack stack){return isActive()&&accepts(stack);}
        @Override public boolean mayPickup(Player p){return isActive();}
    }

    public T getVehicle(){return vehicle;}
    public int page(){return page;}
    public int getFuelPercent(){return data.get(6);}
    public int getComponentPercent(int i){return data.get(i);}
    public String[] finishes(){
        if(vehicle instanceof M4ShermanEntity t)return t.finishes();
        return vehicle instanceof KubelwagenEntity c&&c.alternateFinish()?new String[]{"Gray","Desert"}:new String[]{"Standard"};
    }
    public int finish(){return vehicle instanceof M4ShermanEntity t?t.finish():vehicle instanceof KubelwagenEntity c?c.paint():0;}
    @Override public boolean stillValid(Player p){
        return vehicle!=null&&vehicle.isAlive()&&!vehicle.isVehicle()&&p.distanceToSqr(vehicle)<(vehicle instanceof M4ShermanEntity?144:64);
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(!stillValid(p))return false;
        if(id>=0&&id<4){page=id;return true;}
        if(page!=3||p.isSpectator())return false;
        if(id==20&&vehicle instanceof KubelwagenEntity car){
            if(!p.level().isClientSide)car.toggleCanopy(p);
            return true;
        }
        int index=id-10;
        if(index<0||index>=finishes().length)return false;
        if(!p.level().isClientSide){
            if(vehicle instanceof M4ShermanEntity t)t.setFinish(index);
            if(vehicle instanceof KubelwagenEntity c)c.setFinish(index);
        }
        return true;
    }
    private void service(Player p){
        if(page!=2||p.level().isClientSide||p.isSpectator())return;
        for(int i=0;i<6;i++)if(kits.getItem(i).is(Moditems.REPAIR_KIT.get())){
            boolean fixed=vehicle instanceof M4ShermanEntity t?t.repairSegment(i):vehicle instanceof KubelwagenEntity c&&c.repairSegment(i);
            if(fixed)kits.removeItem(i,1);
        }
    }
    @Override public void removed(Player p){
        super.removed(p);
        if(!p.level().isClientSide)clearContainer(p,kits);
    }
    @Override public void clicked(int index,int button,ClickType type,Player p){
        if(!stillValid(p)||index>=slots.size()||index>=0&&!slots.get(index).isActive())return;
        super.clicked(index,button,type,p);
        service(p);
    }
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(!stillValid(p)||index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot from=slots.get(index);
        if(!from.isActive()||!from.hasItem()||!from.mayPickup(p))return ItemStack.EMPTY;
        ItemStack stack=from.getItem(),before=stack.copy();
        if(index<playerStart){
            if(!moveItemStackTo(stack,playerStart,slots.size(),true))return ItemStack.EMPTY;
        }else{
            for(int i=0;i<playerStart&&!stack.isEmpty();i++){
                Slot to=slots.get(i);
                if(to.mayPlace(stack)&&to.getItem().getCount()<to.getMaxStackSize(stack)){
                    to.safeInsert(stack);
                    if(page==2&&before.getCount()!=stack.getCount())break;
                }
            }
        }
        if(stack.getCount()==before.getCount())return ItemStack.EMPTY;
        if(stack.isEmpty())from.set(ItemStack.EMPTY);else from.setChanged();
        from.onTake(p,stack);
        service(p);
        return before;
    }
}