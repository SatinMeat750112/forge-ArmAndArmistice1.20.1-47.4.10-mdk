package net.satinmeat750112.armsandarmistice.economy;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.ForgeRegistries;

public final class EconomyScreen extends Screen {
 public static CompoundTag data=new CompoundTag();
 private final Screen parent;private final String mode;private final String category,tree;
 private String selected="",tab="",searchText="",notice="";private int page,tabPage;private boolean shipOnly;
 private static final ResourceLocation TABS=new ResourceLocation("textures/gui/container/gamemode_switcher.png"), SCROLL=new ResourceLocation("textures/gui/container/creative_inventory/tabs.png");
 private int scrollX,scrollY,scrollHeight,maxScroll,gridLeft,gridRight;private boolean draggingScroll;private String qty="1";
 private int left,top,w,h;private EditBox quantity,search;private final Map<String,EditBox> fields=new LinkedHashMap<>();
 private final Map<String,Integer> depths=new HashMap<>();
 private final Map<String,int[]> nodePositions=new LinkedHashMap<>();
 private String chosenCurrency="virtual";private boolean buyEnabled,sellEnabled,enabled=true,bypass;
 public EconomyScreen(Screen parent,String mode){this(parent,mode,"","");}
 private EconomyScreen(Screen parent,String mode,String category,String tree){super(Component.literal(mode.startsWith("admin")?"Administration":mode.equals("shop")?"Shop":"Research"));this.parent=parent;this.mode=mode;this.category=category;this.tree=tree;}
 public static void open(Screen parent,String mode){Minecraft.getInstance().setScreen(new EconomyScreen(parent,mode));EconomyNetwork.send("refresh",new CompoundTag());}
 public static void receive(CompoundTag t){data=t;if(Minecraft.getInstance().screen instanceof EconomyScreen s){s.notice=t.getString("Message");s.rebuildWidgets();}}
 private boolean admin(){return mode.startsWith("admin");}
 private void next(String mode,String category,String tree){minecraft.setScreen(new EconomyScreen(this,mode,category,tree));}
 private Button button(String label,int x,int y,int width,Runnable run){return addRenderableWidget(Button.builder(Component.literal(label),b->run.run()).bounds(x,y,width,20).build());}
 private EditBox field(String key,String value,int x,int y,int width){var edit=new EditBox(font,x,y,width,18,Component.literal(key));edit.setMaxLength(2048);edit.setValue(value);fields.put(key,addRenderableWidget(edit));return edit;}
 private String value(String key){return fields.get(key).getValue().trim();}
 private void send(String action,CompoundTag t){notice="";EconomyNetwork.send(action,t);}
 private CompoundTag identified(){var t=new CompoundTag();t.putString("Id",selected);return t;}
 private long number(String key){long n=Long.parseLong(value(key));if(n<0||n>1_000_000_000)throw new IllegalArgumentException("Enter a nonnegative number up to 1 billion.");return n;}
 private void attempt(Runnable r){try{r.run();}catch(IllegalArgumentException e){notice="Check the fields: "+e.getMessage();}}
 private void edit(String mode,String id){var s=new EconomyScreen(this,mode,category,tree);s.selected=id;minecraft.setScreen(s);}
 @Override protected void init(){w=Math.min(480,width-12);h=Math.min(326,height-12);left=(width-w)/2;top=(height-h)/2;fields.clear();nodePositions.clear();depths.clear();scrollHeight=0;
  if(admin()&&!data.getBoolean("Admin")){button("Back",left+8,top+h-28,70,this::onClose);return;}
  button("Back",left+8,top+h-28,60,this::onClose);
  switch(mode){case "shop","points"->shop();case "adminShop"->roster(false);case "adminRoster"->roster(true);case "research","adminResearch"->research();case "adminOffer"->offer();case "adminNode"->node();case "adminSettings"->settings();case "adminGrant"->grant();case "wallet"->wallet();default->{}}
 }
 private void shop(){
  if(mode.equals("shop"))button("Wallet",left+8,top+35,70,()->next("wallet","",""));
  var offers=data.getCompound("Offers");var tabs=new TreeSet<String>();for(String id:offers.getAllKeys()){var o=offers.getCompound(id);if(o.getBoolean("BuyEnabled")||o.getBoolean("SellEnabled"))tabs.add(o.getString("Tab"));}if(mode.equals("points")){tabs.clear();tabs.add("Research points");}
  var list=new ArrayList<>(tabs);if(list.isEmpty()){selected="";return;}if(!tabs.contains(tab))tab=list.get(0);int count=Math.max(1,(w-58)/100);tabPage=Math.min(tabPage,Math.max(0,(list.size()-1)/count));
  button("<",left+8,top+57,20,()->{tabPage=Math.max(0,tabPage-1);rebuildWidgets();});button(">",left+w-28,top+57,20,()->{tabPage=Math.min((list.size()-1)/count,tabPage+1);rebuildWidgets();});
  for(int i=0;i<count&&tabPage*count+i<list.size();i++){String name=list.get(tabPage*count+i);button((tab.equals(name)?"> ":"")+name,left+32+i*((w-64)/count),top+57,(w-64)/count-3,()->{tab=name;page=0;selected="";rebuildWidgets();});}
  if(mode.equals("points")){selected="@points";shopGrid(List.of("@points"),top+86,w-180,id->{});}
  else{var ids=offers.getAllKeys().stream().filter(id->offers.getCompound(id).getString("Tab").equals(tab)).sorted().toList();shopGrid(ids,top+86,w-180,id->{selected=id;rebuildWidgets();});}
  int x=left+w-160;quantity=field("QTY",qty,x+29,top+165,85);quantity.setMaxLength(4);quantity.setResponder(v->qty=v);
  button("−",x,top+165,24,()->changeQty(-1));button("+",x+119,top+165,24,()->changeQty(1));
  button("Purchase",x,top+190,143,()->attempt(()->{var t=identified();t.putInt("Qty",Integer.parseInt(quantity.getValue()));send(selected.equals("@points")?"points":"buy",t);}));
  if(mode.equals("shop"))button("Sell",x,top+215,143,()->attempt(()->{var t=identified();t.putInt("Qty",Integer.parseInt(quantity.getValue()));send("sell",t);})).active=!selected.isEmpty()&&!selected.equals("@points");
 }
 private void shopGrid(List<String> ids,int y,int available,java.util.function.Consumer<String> click){
  int cols=Math.max(1,(available-18)/26),rows=Math.max(1,(top+h-60-y)/26);maxScroll=Math.max(0,(ids.size()+cols-1)/cols-rows);page=Math.min(page,maxScroll);
  gridLeft=left+10;gridRight=gridLeft+cols*26;scrollX=gridRight+3;scrollY=y;scrollHeight=rows*26;
  for(int i=page*cols;i<Math.min(ids.size(),(page+rows)*cols);i++){String id=ids.get(i);int n=i-page*cols;ItemStack stack=new ItemStack(id.equals("@points")?Items.EXPERIENCE_BOTTLE:EconomyData.item(id));String name=id.equals("@points")?"Research points":stack.getHoverName().getString();
   var b=new Button(gridLeft+n%cols*26,y+n/cols*26,26,26,Component.literal(name),ignored->click.accept(id),v->v.get()){
    @Override public void renderWidget(GuiGraphics g,int mx,int my,float partial){g.blit(TABS,getX(),getY(),0F,75F,26,26,128,128);g.renderItem(stack,getX()+5,getY()+5);if(id.equals(selected)||isHoveredOrFocused())g.blit(TABS,getX(),getY(),26F,75F,26,26,128,128);}
   };b.setTooltip(Tooltip.create(Component.literal(name)));addRenderableWidget(b);
  }
 }
 private void changeQty(int delta){int n=1;try{n=Integer.parseInt(quantity.getValue());}catch(NumberFormatException ignored){}quantity.setValue(Integer.toString(Math.max(1,Math.min(4096,n+delta))));}
 private void grid(List<String> ids,int y,int width,java.util.function.Consumer<String> click){int columns=Math.max(1,width/90),rows=Math.max(1,(h-155)/44),size=columns*rows;page=Math.min(page,Math.max(0,(ids.size()-1)/size));int cell=width/columns;
  for(int i=page*size;i<Math.min(ids.size(),(page+1)*size);i++){String id=ids.get(i);int n=i-page*size,x=left+10+(n%columns)*cell,yy=y+(n/columns)*44;if(mode.equals("research")||mode.equals("adminResearch"))nodePositions.put(id,new int[]{x,yy,cell-4});var item=EconomyData.item(id);var stack=new ItemStack(item);var b=new Button(x,yy,cell-4,40,Component.literal(id),ignored->click.accept(id),s->s.get()){
   @Override public void renderWidget(GuiGraphics g,int mx,int my,float partial){g.fill(getX(),getY(),getX()+getWidth(),getY()+getHeight(),id.equals(selected)?0xFF3C6B86:isHoveredOrFocused()?0xFF52677B:0xFF303A46);g.renderItem(stack,getX()+getWidth()/2-8,getY()+3);g.drawCenteredString(font,font.plainSubstrByWidth(stack.getHoverName().getString(),getWidth()-4),getX()+getWidth()/2,getY()+24,0xFFFFFF);}
  };b.setTooltip(Tooltip.create(Component.literal(stack.getHoverName().getString()+"\n"+id)));addRenderableWidget(b);}
  int footer=top+h-55;button("<",left+85,footer,28,()->{page=Math.max(0,page-1);rebuildWidgets();});button(">",left+118,footer,28,()->{if((page+1)*size<ids.size())page++;rebuildWidgets();});
 }
 private void roster(boolean research){
  search=field("Search",searchText,left+10,top+43,w-160);search.setResponder(v->{searchText=v;page=0;});
  button("Search",left+w-145,top+42,62,()->rebuildWidgets());button(shipOnly?"Ships ✓":"Ships",left+w-78,top+42,68,()->{searchText=search.getValue();shipOnly=!shipOnly;page=0;rebuildWidgets();});
  if(!research)button("Currency settings",left+10,top+16,125,()->next("adminSettings","",""));
  var ids=ForgeRegistries.ITEMS.getKeys().stream().filter(id->{var item=ForgeRegistries.ITEMS.getValue(id);String text=id+" "+item.getDescription().getString();return item!=Items.AIR&&text.toLowerCase(Locale.ROOT).contains(searchText.toLowerCase(Locale.ROOT))&&(!shipOnly||shipItem(id.toString(),item));}).map(Object::toString).sorted().toList();
  grid(ids,top+68,w-20,id->edit(research?"adminNode":"adminOffer",id));
 }
 private boolean shipItem(String id,Item item){return item instanceof net.satinmeat750112.armsandarmistice.naval.NavalItem||item instanceof net.minecraft.world.item.BlockItem bi&&(bi.getBlock() instanceof net.satinmeat750112.armsandarmistice.ship.ArmorFrameBlock||bi.getBlock() instanceof net.satinmeat750112.armsandarmistice.ship.ShipPartBlock||bi.getBlock() instanceof net.satinmeat750112.armsandarmistice.ship.ShipEngineBlock)||id.contains("ship")||id.contains("naval")||id.contains("armor_frame")||id.contains("hatch")||id.contains("anchor")||id.contains("rudder")||id.contains("propeller")||id.contains("helm")||id.contains("uboat")||id.contains("fuel_storage")||id.contains("ballast")||id.contains("gun_control")||id.contains("yamato")||id.contains("14inch")||id.contains("15_5")||id.contains("bismarck");}
 private void research(){
  if(!admin()&&category.isEmpty())button("Buy research points",left+12,top+35,145,()->next("points","","" )).active=data.getBoolean("PointsForSale");
  if(category.isEmpty()){for(int i=0;i<EconomyData.CATEGORIES.size();i++){String c=EconomyData.CATEGORIES.get(i);button(c,left+12+(i%2)*(w-24)/2,top+60+(i/2)*32,(w-30)/2,()->next(mode,c,""));}return;}
  var nodes=data.getCompound("Nodes");if(tree.isEmpty()){var trees=new TreeSet<String>();for(String id:nodes.getAllKeys()){var n=nodes.getCompound(id);if(n.getString("Category").equals(category))trees.add(n.getString("Tree"));}if(admin())button("Add item / new tree",left+12,top+33,w-24,()->next("adminRoster",category,""));int row=0;for(String name:trees.stream().skip(page*5L).limit(5).toList())button(name,left+12,top+65+row++*27,w-24,()->next(mode,category,name));button("<",left+80,top+h-28,30,()->{page=Math.max(0,page-1);rebuildWidgets();});button(">",left+115,top+h-28,30,()->{if((page+1)*5<trees.size())page++;rebuildWidgets();});return;}
  var ids=nodes.getAllKeys().stream().filter(id->{var n=nodes.getCompound(id);return n.getString("Category").equals(category)&&n.getString("Tree").equals(tree);}).sorted(java.util.Comparator.<String>comparingInt(id->depth(id,new HashSet<>())).thenComparing(id->id)).toList();grid(ids,top+45,w-180,id->{if(admin())edit("adminNode",id);else{selected=id;rebuildWidgets();}});
  if(!admin()){int x=left+w-160;button("Use research points",x,top+158,148,()->{var t=identified();t.putBoolean("Currency",false);send("research",t);});button("Use currency",x,top+183,148,()->{var t=identified();t.putBoolean("Currency",true);send("research",t);});}
 }
 private String screenLabel(){return switch(mode){case "adminShop"->"Shop Controls";case "adminResearch"->"Research Controls";case "adminOffer"->"Edit Shop Item";case "adminNode"->"Edit Research";case "adminSettings"->"Currency Settings";case "adminGrant"->"Grant Currency";case "adminRoster"->"Add Research Item";case "wallet"->"Wallet";case "shop"->"Shop";case "points"->"Research Points";default->"Research";};}
 private int depth(String id,Set<String> seen){if(depths.containsKey(id))return depths.get(id);if(!seen.add(id))return 0;int d=0;for(Tag p:data.getCompound("Nodes").getCompound(id).getList("Parents",Tag.TAG_STRING))d=Math.max(d,1+depth(p.getAsString(),new HashSet<>(seen)));depths.put(id,d);return d;}
 private void offer(){var o=data.getCompound("Offers").getCompound(selected);chosenCurrency=o.contains("Currency")?o.getString("Currency"):data.getString("Default");buyEnabled=o.getBoolean("BuyEnabled");sellEnabled=o.getBoolean("SellEnabled");field("Tab",o.contains("Tab")?o.getString("Tab"):"Navy",left+125,top+55,w-140);field("Buy price",Long.toString(o.getLong("Buy")),left+125,top+82,w-140);field("Sell price",Long.toString(o.getLong("Sell")),left+125,top+109,w-140);
  button("Currency: "+chosenCurrency,left+12,top+137,w-24,()->{chosenCurrency=chosenCurrency.equals("virtual")?"physical":"virtual";refreshButtonLabels();});
  button("Buying: "+buyEnabled,left+12,top+162,(w-30)/2,()->{buyEnabled=!buyEnabled;refreshButtonLabels();});button("Selling: "+sellEnabled,left+w/2,top+162,(w-30)/2,()->{sellEnabled=!sellEnabled;refreshButtonLabels();});button("Save",left+w-92,top+h-28,80,()->attempt(()->{var t=identified();t.putString("Tab",value("Tab"));t.putString("Currency",chosenCurrency);t.putLong("Buy",number("Buy price"));t.putLong("Sell",number("Sell price"));t.putBoolean("BuyEnabled",buyEnabled);t.putBoolean("SellEnabled",sellEnabled);send("admin_offer",t);}));}
 private void refreshButtonLabels(){for(var child:children())if(child instanceof Button b){String text=b.getMessage().getString();if(text.startsWith("Currency:"))b.setMessage(Component.literal("Currency: "+chosenCurrency));if(text.startsWith("Buying:"))b.setMessage(Component.literal("Buying: "+buyEnabled));if(text.startsWith("Selling:"))b.setMessage(Component.literal("Selling: "+sellEnabled));if(text.startsWith("Enabled:"))b.setMessage(Component.literal("Enabled: "+enabled));if(text.startsWith("Bypass:"))b.setMessage(Component.literal("Bypass: "+bypass));}}
 private void stepCost(String key,int amount){try{fields.get(key).setValue(Long.toString(Math.max(0,Math.min(1_000_000_000L,Long.parseLong(value(key))+amount))));}catch(NumberFormatException e){fields.get(key).setValue("0");}}
 private void node(){var n=data.getCompound("Nodes").getCompound(selected);enabled=!n.contains("Enabled")||n.getBoolean("Enabled");bypass=n.getBoolean("Bypass");field("Category",n.contains("Category")?n.getString("Category"):category,left+125,top+48,w-140);field("Tree",n.contains("Tree")?n.getString("Tree"):"Main",left+125,top+73,w-140);field("Points",n.contains("Points")?Long.toString(n.getLong("Points")):"10",left+125,top+98,w-140);field("Currency cost",Long.toString(n.getLong("Cost")),left+125,top+123,w-140);field("Prerequisites",String.join(",",n.getList("Parents",Tag.TAG_STRING).stream().map(Tag::getAsString).toList()),left+125,top+148,w-140);
  for(String key:List.of("Points","Currency cost")){var edit=fields.get(key);edit.setWidth(w-198);button("−",left+w-68,edit.getY()-1,24,()->stepCost(key,-1));button("+",left+w-41,edit.getY()-1,24,()->stepCost(key,1));}
  fields.get("Prerequisites").setTooltip(Tooltip.create(Component.literal("Comma-separated item IDs of existing research nodes. Hover roster items to see their IDs.")));
  button("Enabled: "+enabled,left+12,top+177,(w-30)/2,()->{enabled=!enabled;refreshButtonLabels();});button("Bypass: "+bypass,left+w/2,top+177,(w-30)/2,()->{bypass=!bypass;refreshButtonLabels();});button("Save",left+w-92,top+h-28,80,()->attempt(()->{var t=identified();t.putString("Category",value("Category"));t.putString("Tree",value("Tree"));t.putString("ParentText",value("Prerequisites"));t.putLong("Points",number("Points"));t.putLong("Cost",number("Currency cost"));t.putBoolean("Enabled",enabled);t.putBoolean("Bypass",bypass);send("admin_node",t);}));}
 private void settings(){field("Physical item",data.getString("Physical"),left+135,top+45,w-150);field("Virtual name",data.getString("Name"),left+135,top+70,w-150);field("Default",data.getString("Default"),left+135,top+95,w-150);field("Point price",Long.toString(data.getLong("PointPrice")),left+135,top+120,w-150);field("Sell points?",Boolean.toString(data.getBoolean("PointsForSale")),left+135,top+145,w-150);button("Grant virtual currency",left+12,top+174,w-24,()->next("adminGrant","",""));
  button("Save",left+w-92,top+h-28,80,()->attempt(()->{var t=new CompoundTag();t.putString("Physical",value("Physical item"));t.putString("Name",value("Virtual name"));t.putString("Default",value("Default"));t.putLong("PointPrice",number("Point price"));t.putBoolean("PointsForSale",Boolean.parseBoolean(value("Sell points?")));send("admin_settings",t);}));}
 private void grant(){field("Player",minecraft.player.getGameProfile().getName(),left+125,top+55,w-140);field("Amount","0",left+125,top+82,w-140);button("Grant",left+w-92,top+h-28,80,()->attempt(()->{var t=new CompoundTag();t.putString("Player",value("Player"));t.putLong("Amount",number("Amount"));send("admin_grant",t);}));}
 private void wallet(){chosenCurrency=data.getString("Default");quantity=field("QTY","1",left+150,top+80,100);button("Currency: "+chosenCurrency,left+12,top+110,w-24,()->{chosenCurrency=chosenCurrency.equals("physical")?"virtual":"physical";refreshButtonLabels();});for(int i=0;i<2;i++){String action=i==0?"deposit":"withdraw";button(i==0?"Deposit to faction":"Withdraw (leader)",left+12+i*(w-24)/2,top+140,(w-30)/2,()->attempt(()->{var t=new CompoundTag();t.putString("Currency",chosenCurrency);t.putInt("Qty",Integer.parseInt(quantity.getValue()));send(action,t);}));}}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g);g.fill(0,0,width,height,0xFF202730);g.fill(left,top,left+w,top+h,0xFF202730);g.drawString(font,screenLabel()+(!category.isEmpty()?" / "+category:"")+(!tree.isEmpty()?" / "+tree:""),left+10,top+5,0xFFFFFF);
  if(!admin()){String a="Personal: "+data.getCompound("Account").getLong("Balance")+" "+data.getString("Name")+" / "+data.getInt("PhysicalBalance")+" items";String f="Faction: "+data.getCompound("Faction").getLong("Balance")+" / "+data.getCompound("Faction").getLong("Physical");g.drawString(font,a,left+w-font.width(a)-10,top+17,0xFFF0A0);g.drawString(font,f,left+w-font.width(f)-10,top+28,0xC6DFFF);if(mode.equals("research")||mode.equals("points"))g.drawString(font,"Research points: "+data.getCompound("Account").getLong("Points"),left+10,top+h-44,0xBCE6FF);}
  for(var e:fields.entrySet())if(!e.getKey().equals("Search")&&!e.getKey().equals("QTY"))g.drawString(font,e.getKey(),left+12,e.getValue().getY()+5,0xCCCCCC);
  if(!selected.isEmpty()){int x=left+w-158,y=top+85;if(mode.equals("shop")||mode.equals("points")){String label=selected.equals("@points")?"Research points":EconomyData.item(selected).getDescription().getString();g.drawWordWrap(font,Component.literal(label),x,y,145,0xFFFFFF);var o=data.getCompound("Offers").getCompound(selected);g.drawString(font,"Buy: "+(selected.equals("@points")?data.getLong("PointPrice"):o.getLong("Buy")),x,y+28,0xAADDFF);if(mode.equals("shop"))g.drawString(font,"Sell: "+o.getLong("Sell"),x,y+40,0xAADDFF);g.drawString(font,selected.equals("@points")?data.getString("Default"):o.getString("Currency"),x,top+139,0xCCCCCC);g.drawString(font,"QTY",x,top+153,0xFFFFFF);}else if(mode.equals("research")){var n=data.getCompound("Nodes").getCompound(selected);String status=!n.getBoolean("Enabled")?"Disabled":n.getBoolean("Bypass")?"Bypassed":data.getCompound("Account").getCompound("Unlocked").getBoolean(selected)?"Researched":"Locked";g.drawWordWrap(font,Component.literal(status+"\nPoints: "+n.getLong("Points")+"\nCurrency: "+n.getLong("Cost")),x,y,145,0xFFFFFF);if(mx>=x&&my>=y&&my<top+158)g.renderTooltip(font,font.split(Component.literal("Prerequisites: "+n.getList("Parents",Tag.TAG_STRING).toString()),220),mx,my);}else if(admin()&&!mode.equals("adminShop")&&!mode.equals("adminResearch"))g.drawString(font,font.plainSubstrByWidth(selected,w-24),left+12,top+30,0xAADDFF);}
  if(!nodePositions.isEmpty())for(var entry:nodePositions.entrySet())for(Tag parent:data.getCompound("Nodes").getCompound(entry.getKey()).getList("Parents",Tag.TAG_STRING)){
   var from=nodePositions.get(parent.getAsString());var to=entry.getValue();if(from!=null){int x1=from[0]+from[2]/2,y1=from[1]+39,x2=to[0]+to[2]/2,y2=to[1];g.vLine(x1,Math.min(y1,y2),Math.max(y1,y2),0xFF8CB4CF);g.hLine(Math.min(x1,x2),Math.max(x1,x2),y2,0xFF8CB4CF);}
  }
  if(mode.equals("shop")&&data.getCompound("Offers").getAllKeys().stream().noneMatch(id->{var o=data.getCompound("Offers").getCompound(id);return o.getBoolean("BuyEnabled")||o.getBoolean("SellEnabled");}))g.drawCenteredString(font,"No items are available in the shop yet.",left+w/2,top+100,0xCCCCCC);
  if(scrollHeight>0){g.fill(scrollX,scrollY,scrollX+12,scrollY+scrollHeight,0xFF111111);int sy=scrollY+(maxScroll==0?0:(scrollHeight-15)*page/maxScroll);g.blit(SCROLL,scrollX,sy,maxScroll==0?244F:232F,0F,12,15,256,256);}
  super.render(g,mx,my,partial);if(!notice.isEmpty())g.drawString(font,font.plainSubstrByWidth(notice,w-90),left+78,top+h-18,0xFFCC88);
 }
 private boolean overGrid(double x,double y){return scrollHeight>0&&x>=gridLeft&&x<scrollX+12&&y>=scrollY&&y<scrollY+scrollHeight;}
 private void dragScroll(double y){int next=maxScroll==0?0:(int)Math.round(Math.max(0,Math.min(1,(y-scrollY-7.5)/Math.max(1,scrollHeight-15)))*maxScroll);if(next!=page){page=next;rebuildWidgets();}}
 @Override public boolean mouseClicked(double x,double y,int button){if(button==0&&scrollHeight>0&&x>=scrollX&&x<scrollX+12&&y>=scrollY&&y<scrollY+scrollHeight){draggingScroll=true;dragScroll(y);return true;}return super.mouseClicked(x,y,button);}
 @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){if(draggingScroll&&button==0){dragScroll(y);return true;}return super.mouseDragged(x,y,button,dx,dy);}
 @Override public boolean mouseReleased(double x,double y,int button){draggingScroll=false;return super.mouseReleased(x,y,button);}
 @Override public boolean mouseScrolled(double x,double y,double amount){if(mode.equals("shop")||mode.equals("points")){if(!overGrid(x,y))return super.mouseScrolled(x,y,amount);int next=Math.max(0,Math.min(maxScroll,page-(int)Math.signum(amount)));if(next!=page){page=next;rebuildWidgets();}return true;}if(mode.equals("adminOffer")||mode.equals("adminNode")||mode.equals("adminSettings")||mode.equals("adminGrant")||mode.equals("wallet"))return false;page=Math.max(0,page-(int)Math.signum(amount));rebuildWidgets();return true;}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public boolean isPauseScreen(){return false;}
}
