package com.parsa.androidboost;

import android.app.*;
import android.content.*;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.File;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final int BLACK=Color.rgb(8,8,8), PANEL=Color.rgb(17,17,17), GREEN=Color.rgb(54,218,49), WHITE=Color.WHITE, GREY=Color.rgb(105,105,105), YELLOW=Color.rgb(255,190,0), ORANGE=Color.rgb(255,82,35), PINK=Color.rgb(232,26,105);
    private LinearLayout root, body, tabBar;
    private String tab="games";
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private int ping=-1;
    private TextView pingValue, storageValue, tempValue;
    private RamRing ramRing;
    private final Handler handler=new Handler(Looper.getMainLooper());

    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BLACK);getWindow().setNavigationBarColor(Color.rgb(4,4,4));getWindow().getDecorView().setSystemUiVisibility(0);draw();measurePing();}
    @Override protected void onDestroy(){super.onDestroy();worker.shutdownNow();}

    private void draw(){
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(BLACK);setContentView(root);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);
        body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(15),dp(8),dp(15),dp(8));scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        header();dashboard();tabs();showTab();supporter();
    }

    private void header(){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);TextView gear=txt("⚙",29,WHITE,true);gear.setGravity(Gravity.CENTER);gear.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_SETTINGS)));r.addView(gear,new LinearLayout.LayoutParams(dp(54),dp(52)));TextView title=txt("DASHBOARD",25,WHITE,true);title.setGravity(Gravity.CENTER);r.addView(title,new LinearLayout.LayoutParams(0,dp(52),1));TextView refresh=txt("⟳",27,WHITE,true);refresh.setGravity(Gravity.CENTER);refresh.setOnClickListener(v->{draw();measurePing();});r.addView(refresh,new LinearLayout.LayoutParams(dp(42),dp(52)));body.addView(r);}

    private void dashboard(){
        LinearLayout wrap=new LinearLayout(this);wrap.setGravity(Gravity.CENTER_VERTICAL);wrap.setPadding(0,dp(12),0,dp(8));
        LinearLayout left=new LinearLayout(this);left.setOrientation(LinearLayout.VERTICAL);left.setPadding(0,dp(2),dp(10),0);
        long total=storageTotal(),free=storageFree();int storagePct=percent(total-free,total);
        storageValue=txt("Storage: "+gb(total-free)+" GB / "+gb(total)+" GB",15,WHITE,false);left.addView(storageValue);bar(left,storagePct,YELLOW);
        LinearLayout pingRow=new LinearLayout(this);pingRow.setGravity(Gravity.CENTER_VERTICAL);pingRow.addView(txt("Ping: ",15,WHITE,false));pingValue=txt(ping<0?"checking…":ping+" ms",15,WHITE,false);pingRow.addView(pingValue);left.addView(pingRow);bar(left,ping<0?45:Math.min(100,ping/3),ORANGE);
        Battery b=battery();LinearLayout tempRow=new LinearLayout(this);tempRow.setGravity(Gravity.CENTER_VERTICAL);tempRow.addView(txt("Temperature: ",15,WHITE,false));tempValue=txt(b.temp<0?"N/A":String.format(Locale.US,"%.1f °C",b.temp/10f),15,WHITE,false);tempRow.addView(tempValue);left.addView(tempRow);bar(left,b.temp<0?0:Math.min(100,Math.max(0,(b.temp-250)/25)),PINK);
        wrap.addView(left,new LinearLayout.LayoutParams(0,dp(195),1));
        ramRing=new RamRing(this);wrap.addView(ramRing,new LinearLayout.LayoutParams(dp(165),dp(195)));body.addView(wrap);
        LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER);Button gfx=outlineButton("GFX TOOL",WHITE);gfx.setOnClickListener(v->openSettings(Settings.ACTION_DISPLAY_SETTINGS));Button ai=outlineButton("AI ANALYSIS",WHITE);ai.setOnClickListener(v->analysis());actions.addView(gfx,new LinearLayout.LayoutParams(0,dp(52),1));LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(0,dp(52),1);ap.leftMargin=dp(12);actions.addView(ai,ap);body.addView(actions);
    }

    private void bar(LinearLayout parent,int progress,int color){ProgressBar p=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);p.setMax(100);p.setProgress(Math.max(0,Math.min(100,progress)));p.setProgressTintList(android.content.res.ColorStateList.valueOf(color));p.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(GREY));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(7));lp.topMargin=dp(5);lp.bottomMargin=dp(13);parent.addView(p,lp);}

    private void tabs(){tabBar=new LinearLayout(this);tabBar.setBackgroundColor(Color.rgb(0,0,0));body.addView(tabBar,new LinearLayout.LayoutParams(-1,dp(56)));}
    private void showTab(){tabBar.removeAllViews();tabButton("BOOST CONFIGS","configs");tabButton("GAME LIST","games");if(tab.equals("games"))games();else configs();}
    private void tabButton(String name,String id){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setGravity(Gravity.CENTER);TextView t=txt(name,14,GREEN,true);c.addView(t);View line=new View(this);line.setBackgroundColor(tab.equals(id)?GREEN:Color.TRANSPARENT);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(3));lp.topMargin=dp(12);c.addView(line,lp);c.setOnClickListener(v->{tab=id;showTab();});tabBar.addView(c,new LinearLayout.LayoutParams(0,-1,1));}

    private void games(){TextView prompt=txt("Tap a game to boost",17,WHITE,false);LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.topMargin=dp(22);pp.bottomMargin=dp(18);body.addView(prompt,pp);
        LinearLayout grid=new LinearLayout(this);grid.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);grid.setPadding(dp(4),dp(10),dp(4),dp(10));
        LinearLayout add=gameTile(null,"Add Game",true);grid.addView(add,new LinearLayout.LayoutParams(dp(105),dp(130)));
        List<ApplicationInfo> list=installedGames();int count=0;for(ApplicationInfo ai:list){if(count++>=12)break;grid.addView(gameTile(ai,label(ai),false),new LinearLayout.LayoutParams(dp(105),dp(130)));}
        body.addView(grid);
        if(list.isEmpty()){TextView empty=txt("No games detected. Tap Add Game to choose an installed app.",12,GREY,false);body.addView(empty);}
    }

    private LinearLayout gameTile(ApplicationInfo ai,String name,boolean add){LinearLayout tile=new LinearLayout(this);tile.setOrientation(LinearLayout.VERTICAL);tile.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);tile.setPadding(dp(4),dp(4),dp(4),dp(4));ImageView icon=new ImageView(this);if(add){TextView plus=txt("＋",45,GREEN,false);plus.setGravity(Gravity.CENTER);plus.setBackground(round(Color.TRANSPARENT,GREEN,dp(12),dp(2)));tile.addView(plus,new LinearLayout.LayoutParams(dp(78),dp(78)));tile.setOnClickListener(v->chooseGame());}else{try{icon.setImageDrawable(getPackageManager().getApplicationIcon(ai));}catch(Exception ignored){}icon.setScaleType(ImageView.ScaleType.FIT_CENTER);tile.addView(icon,new LinearLayout.LayoutParams(dp(70),dp(78)));tile.setOnClickListener(v->{Intent i=getPackageManager().getLaunchIntentForPackage(ai.packageName);if(i!=null)startActivity(i);else Toast.makeText(this,"Cannot launch this app",Toast.LENGTH_SHORT).show();});}TextView n=txt(name,12,Color.LTGRAY,false);n.setGravity(Gravity.CENTER);n.setMaxLines(2);tile.addView(n,new LinearLayout.LayoutParams(-1,dp(42)));return tile;}

    private void configs(){TextView prompt=txt("Choose a boost profile",17,WHITE,false);LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.topMargin=dp(22);body.addView(prompt,pp);config("BALANCED MODE","Recommended settings for everyday use.",GREEN);config("GAMING MODE","Open display and battery settings before gaming.",YELLOW);config("BATTERY MODE","Open battery saver and background limits.",PINK);config("PERFORMANCE TIPS","Review storage, memory and running apps.",ORANGE);}
    private void config(String title,String desc,int color){LinearLayout p=panel();TextView t=txt(title,15,color,true);p.addView(t);p.addView(txt(desc,12,Color.LTGRAY,false));p.setOnClickListener(v->{if(title.startsWith("BATTERY"))openSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS);else if(title.startsWith("GAMING"))openSettings(Settings.ACTION_DISPLAY_SETTINGS);else analysis();});body.addView(p);}

    private void supporter(){LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(0,dp(8),0,dp(6));box.setBackgroundColor(Color.rgb(5,5,5));LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);TextView badge=txt("SUPPORTER",17,GREEN,true);badge.setPadding(dp(5),dp(2),dp(5),dp(2));badge.setBackground(round(Color.TRANSPARENT,GREEN,0,dp(2)));top.addView(badge);View spacer=new View(this);top.addView(spacer,new LinearLayout.LayoutParams(0,1,1));TextView upgrade=txt("Upgrade",15,Color.BLACK,false);upgrade.setGravity(Gravity.CENTER);upgrade.setBackground(round(Color.rgb(180,153,76),Color.rgb(180,153,76),dp(10),1));top.addView(upgrade,new LinearLayout.LayoutParams(dp(120),dp(34)));upgrade.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Android Boost Supporter").setMessage("Supporter features are not enabled yet. This version is free; no payment is collected.").setPositiveButton("OK",null).show());box.addView(top);TextView a=txt("Enjoy SUPPORTER exclusive privileges now!",14,WHITE,false);a.setGravity(Gravity.CENTER);box.addView(a);TextView b=txt("Unlimited booster and connection speed",14,GREEN,false);b.setGravity(Gravity.CENTER);box.addView(b);root.addView(box,new LinearLayout.LayoutParams(-1,-2));}

    private void chooseGame(){List<ApplicationInfo> apps=installedGames();if(apps.isEmpty()){new AlertDialog.Builder(this).setMessage("No launchable games were found.").setPositiveButton("OK",null).show();return;}String[] names=new String[apps.size()];for(int i=0;i<apps.size();i++)names[i]=label(apps.get(i));new AlertDialog.Builder(this).setTitle("Add a game").setItems(names,(d,w)->{ApplicationInfo ai=apps.get(w);Intent in=getPackageManager().getLaunchIntentForPackage(ai.packageName);if(in!=null)startActivity(in);}).setNegativeButton("Cancel",null).show();}
    private List<ApplicationInfo> installedGames(){ArrayList<ApplicationInfo> out=new ArrayList<>();try{for(ApplicationInfo ai:getPackageManager().getInstalledApplications(PackageManager.GET_META_DATA)){if(!ai.enabled||getPackageManager().getLaunchIntentForPackage(ai.packageName)==null)continue;boolean game=Build.VERSION.SDK_INT>=26&&ai.category==ApplicationInfo.CATEGORY_GAME;if(game||(ai.flags&ApplicationInfo.FLAG_SYSTEM)==0&&isLikelyGame(label(ai)))out.add(ai);}}catch(Exception ignored){}return out;}
    private boolean isLikelyGame(String s){String n=s.toLowerCase(Locale.ROOT);return n.contains("call of duty")||n.contains("pubg")||n.contains("free fire")||n.contains("minecraft")||n.contains("racing")||n.contains("asphalt")||n.contains("game");}
    private String label(ApplicationInfo ai){try{return String.valueOf(getPackageManager().getApplicationLabel(ai));}catch(Exception e){return ai.packageName;}}

    private void analysis(){Battery b=battery();long total=totalRam(),avail=availableRam();String msg="RAM: "+percent(total-avail,total)+"% used ("+human(total-avail)+" / "+human(total)+")\nStorage free: "+human(storageFree())+"\nBattery: "+b.level+"%\nTemperature: "+(b.temp<0?"N/A":String.format(Locale.US,"%.1f °C",b.temp/10f))+"\nNetwork probe: "+(ping<0?"not available":ping+" ms")+"\n\nSuggestions:\n• Close apps you are not using through Android settings.\n• Keep enough free storage for updates.\n• Use the phone's built-in game mode if available.";new AlertDialog.Builder(this).setTitle("DEVICE ANALYSIS").setMessage(msg).setPositiveButton("OK",null).show();}
    private void openSettings(String action){try{startActivity(new Intent(action));}catch(Exception e){startActivity(new Intent(Settings.ACTION_SETTINGS));}}
    private void measurePing(){worker.execute(()->{int result=-1;try{long start=System.nanoTime();Socket s=new Socket();s.connect(new InetSocketAddress("1.1.1.1",443),1800);result=(int)((System.nanoTime()-start)/1000000);s.close();}catch(Exception ignored){}final int value=result;handler.post(()->{ping=value;if(pingValue!=null)pingValue.setText(value<0?"unavailable":value+" ms");});});}

    private LinearLayout panel(){LinearLayout p=new LinearLayout(this);p.setOrientation(LinearLayout.VERTICAL);p.setPadding(dp(14),dp(12),dp(14),dp(12));p.setBackground(round(PANEL,Color.rgb(50,50,50),dp(9),dp(1)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);p.setLayoutParams(lp);return p;}
    private TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);if(bold)t.setTypeface(null,android.graphics.Typeface.BOLD);t.setPadding(0,dp(3),0,dp(3));return t;}
    private Button outlineButton(String s,int color){Button b=new Button(this);b.setText(s);b.setTextSize(13);b.setTextColor(color);b.setAllCaps(false);b.setBackground(round(Color.TRANSPARENT,Color.rgb(90,90,90),dp(3),dp(1)));return b;}
    private GradientDrawable round(int fill,int stroke,int radius,int width){GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(radius);if(width>0)d.setStroke(width,stroke);return d;}
    private int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    private long totalRam(){ActivityManager m=(ActivityManager)getSystemService(ACTIVITY_SERVICE);if(m==null)return 0;ActivityManager.MemoryInfo i=new ActivityManager.MemoryInfo();m.getMemoryInfo(i);return i.totalMem;}
    private long availableRam(){ActivityManager m=(ActivityManager)getSystemService(ACTIVITY_SERVICE);if(m==null)return 0;ActivityManager.MemoryInfo i=new ActivityManager.MemoryInfo();m.getMemoryInfo(i);return i.availMem;}
    private long storageTotal(){StatFs s=new StatFs(Environment.getDataDirectory().getPath());return s.getBlockSizeLong()*s.getBlockCountLong();}
    private long storageFree(){StatFs s=new StatFs(Environment.getDataDirectory().getPath());return s.getBlockSizeLong()*s.getAvailableBlocksLong();}
    private int percent(long a,long b){return b<=0?0:(int)Math.max(0,Math.min(100,a*100/b));}
    private String gb(long b){return String.format(Locale.US,"%.0f",b/1073741824.0);}
    private String human(long b){if(b<0)return "N/A";if(b>=1073741824L)return String.format(Locale.US,"%.1f GB",b/1073741824.0);if(b>=1048576L)return String.format(Locale.US,"%.0f MB",b/1048576.0);return String.format(Locale.US,"%.0f KB",b/1024.0);}
    private Battery battery(){Battery b=new Battery();Intent i=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));if(i==null)return b;int l=i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),s=i.getIntExtra(BatteryManager.EXTRA_SCALE,-1);if(l>=0&&s>0)b.level=l*100/s;b.temp=i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);return b;}
    private static class Battery{int level=-1,temp=-1;}

    private class RamRing extends View{private final Paint p=new Paint(3);private final int value;RamRing(Context c){super(c);value=percent(totalRam()-availableRam(),totalRam());setLayerType(View.LAYER_TYPE_SOFTWARE,null);}protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight(),cx=w/2,cy=h/2-5,r=Math.min(w,h)*.40f;RectF oval=new RectF(cx-r,cy-r,cx+r,cy+r);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(7));p.setStrokeCap(Paint.Cap.ROUND);p.setColor(Color.rgb(75,75,75));c.drawArc(oval,135,270,false,p);p.setShader(new SweepGradient(cx,cy,new int[]{GREEN,Color.rgb(20,170,70),GREEN},null));c.drawArc(oval,135,270*value/100f,false,p);p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(WHITE);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.NORMAL));p.setTextSize(dp(37));c.drawText(String.valueOf(value),cx,cy+dp(10),p);p.setTextSize(dp(16));c.drawText("%",cx+dp(31),cy+dp(2),p);p.setTextSize(dp(13));c.drawText("RAM",cx,cy+r+dp(25),p);}}
}
