package my.edu.uitm.pawsmap;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import com.google.android.gms.location.*;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.google.android.gms.tasks.CancellationTokenSource;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {
    private Reports reports;
    private GoogleMap map;
    private ViewFlipper pages;
    private RadioGroup types;
    private EditText name, description;
    private TextView gps, status;
    private Button submit;
    private Location fix;
    private CancellationTokenSource locating;
    private int generation;
    private final int[] nav = {R.id.navMap,R.id.navReport,R.id.navAbout};

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.main);
        findViewById(R.id.root).setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                    i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        reports = new Reports(this);
        pages = findViewById(R.id.pages);
        types = findViewById(R.id.types);
        name = findViewById(R.id.name);
        description = findViewById(R.id.description);
        gps = findViewById(R.id.gps);
        status = findViewById(R.id.status);
        submit = findViewById(R.id.submit);
        if (Reports.LOCAL) submit.setText("Save on this device");
        paint(submit,true);
        for(int i=0;i<nav.length;i++){
            int index=i;
            findViewById(nav[i]).setOnClickListener(v->show(index));
            RadioButton option = new RadioButton(this);
            option.setId(100+i);
            option.setText(Reports.TYPES[i]);
            option.setTextSize(16);
            option.setMinHeight(dp(52));
            option.setBackgroundResource(R.drawable.choice);
            option.setButtonTintList(android.content.res.ColorStateList.valueOf(getColor(R.color.brand)));
            RadioGroup.LayoutParams params = new RadioGroup.LayoutParams(-1,-2);
            params.bottomMargin=dp(6);
            option.setLayoutParams(params);
            types.addView(option);
        }
        findViewById(R.id.refresh).setOnClickListener(v->refresh());
        findViewById(R.id.locate).setOnClickListener(v->locate(true));
        findViewById(R.id.retry).setOnClickListener(v->locate(true));
        submit.setOnClickListener(v->send());
        about();
        show(state==null?0:state.getInt("page"));
        if(BuildConfig.HAS_MAP_KEY){
            findViewById(R.id.key).setVisibility(View.GONE);
            MapFragment fragment = (MapFragment)getFragmentManager().findFragmentById(R.id.map);
            if(fragment==null){
                fragment = MapFragment.newInstance();
                getFragmentManager().beginTransaction().add(R.id.map,fragment).commitNow();
            }
            fragment.getMapAsync(m->{
                map=m;
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(4,109),5));
                map.getUiSettings().setZoomControlsEnabled(true);
                map.setInfoWindowAdapter(new GoogleMap.InfoWindowAdapter(){
                    public View getInfoWindow(Marker marker){return null;}
                    public View getInfoContents(Marker marker){
                        TextView view = new TextView(MainActivity.this);
                        view.setMaxWidth(getResources().getDisplayMetrics().widthPixels*3/4);
                        view.setTextColor(getColor(R.color.ink));
                        view.setText(marker.getTitle()+"\n"+marker.getSnippet());
                        return view;
                    }
                });
                refresh();
                locate(state==null);
            });
        } else {
            message("Google Maps key needed");
            locate(state==null);
        }
    }

    private void paint(Button button,boolean active){
        GradientDrawable bg=new GradientDrawable();
        bg.setCornerRadius(18*getResources().getDisplayMetrics().density);
        bg.setColor(getColor(active?R.color.brand:R.color.paper));
        button.setBackground(bg);
        button.setTextColor(getColor(active?R.color.paper:R.color.brand));
    }

    private void show(int page){
        pages.setDisplayedChild(page);
        for(int i=0;i<nav.length;i++) paint(findViewById(nav[i]),page==i);
        findViewById(R.id.refresh).setVisibility(page==0 && BuildConfig.HAS_MAP_KEY?View.VISIBLE:View.GONE);
        status.setVisibility(page==0?View.VISIBLE:View.GONE);
        if(page!=1) getSystemService(android.view.inputmethod.InputMethodManager.class)
            .hideSoftInputFromWindow(name.getWindowToken(),0);
    }

    private int dp(int value){ return Math.round(value*getResources().getDisplayMetrics().density); }

    private void about(){
        findViewById(R.id.aboutLogo).setClipToOutline(true);
        int number=0;
        LinearLayout team=findViewById(R.id.team);
        for(String member:getResources().getStringArray(R.array.team)){
            TextView row=new TextView(this);
            android.text.SpannableString text=new android.text.SpannableString(member);
            int split=member.indexOf('\n');
            if(split>0){
                text.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),0,split,0);
                text.setSpan(new android.text.style.ForegroundColorSpan(getColor(R.color.brand)),split+1,member.length(),0);
            }
            row.setText(text);
            row.setTextSize(15);
            row.setLineSpacing(dp(4),1);
            row.setPadding(dp(16),dp(14),dp(16),dp(14));
            row.setBackgroundResource(R.drawable.field);
            GradientDrawable card=(GradientDrawable)row.getBackground().mutate();
            card.setStroke(dp(2),getColor(new int[]{R.color.purple,R.color.orchid,R.color.lilac,R.color.tint}[number++ % 4]));
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);
            params.bottomMargin=dp(10);
            team.addView(row,params);
        }
        ((TextView)findViewById(R.id.copyright)).setText("© 2026 "+getString(R.string.app_name)+" team. All rights reserved.");
        String url=getString(R.string.website);
        Button site=findViewById(R.id.website);
        if(url.isEmpty()){site.setText("GitHub repository pending");site.setEnabled(false);}
        else site.setOnClickListener(v->{
            try {startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}
            catch(ActivityNotFoundException e){toast("Open "+url+" in a browser.");}
        });
    }

    private void toast(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
    private void message(String text){status.setText((Reports.LOCAL?"Device preview  •  ":"")+text);}
    private void refresh(){
        if(map==null)return;
        int current=++generation;
        message("Refreshing…");
        reports.read(rows->{
            if(current!=generation)return;
            List<MarkerOptions> markers=new ArrayList<>();
            try {
                for(int i=0;i<rows.length();i++){
                    JSONObject r=rows.getJSONObject(i);
                    String category=r.getString("category");
                    int type=Arrays.asList(Reports.TYPES).indexOf(category);
                    double lat=r.getDouble("lat"),lng=r.getDouble("lng");
                    if(type<0 || Math.abs(lat)>90 || Math.abs(lng)>180) throw new JSONException("Invalid report");
                    markers.add(new MarkerOptions().position(new LatLng(lat,lng))
                        .icon(BitmapDescriptorFactory.defaultMarker(new float[]{0,39,150}[type]))
                        .title(category).snippet(r.getString("description")+"\n"+r.getString("username")+" • "+r.getString("reported_at")));
                }
            } catch(JSONException e){message("Invalid report data. Check the API and refresh.");return;}
            map.clear();
            for(MarkerOptions option:markers)map.addMarker(option);
            message(markers.isEmpty()?"No reports yet":markers.size()+" reports • Tap a pin for details");
        },()->{if(current==generation)message("Couldn’t load reports. Check the connection and refresh.");});
    }

    @SuppressLint("MissingPermission")
    private void locate(boolean ask){
        if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){
            gps.setText("Allow precise location in app settings, then update location.");
            if(ask)requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION},1);
            else toast(gps.getText().toString());
            return;
        }
        if(map!=null)map.setMyLocationEnabled(true);
        if(locating!=null)locating.cancel();
        CancellationTokenSource token=new CancellationTokenSource();
        locating=token;
        fix=null;
        gps.setText("Finding your location…");
        LocationServices.getFusedLocationProviderClient(this)
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY,token.getToken())
            .addOnCompleteListener(task->{
                if(token!=locating||isDestroyed())return;
                fix=task.isSuccessful()?task.getResult():null;
                if(fix==null){
                    gps.setText("Turn on location and try again.");
                    toast(gps.getText().toString());
                    return;
                }
                gps.setText(String.format(Locale.US,"%.6f, %.6f",fix.getLatitude(),fix.getLongitude()));
                if(map!=null)map.animateCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(fix.getLatitude(),fix.getLongitude()),16));
            });
    }

    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] results){
        super.onRequestPermissionsResult(code,permissions,results);
        if(code==1)locate(false);
    }

    private void send(){
        String user=name.getText().toString().trim(), details=description.getText().toString().trim();
        int type=types.getCheckedRadioButtonId()-100;
        if(user.isEmpty()){name.setError("Enter your name");name.requestFocus();return;}
        if(type<0){toast("Choose a category.");return;}
        if(details.isEmpty()){description.setError("Describe the animal");description.requestFocus();return;}
        if(fix==null || SystemClock.elapsedRealtimeNanos()-fix.getElapsedRealtimeNanos()>60000000000L
            || checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){
            locate(true);
            toast("Update your location, then submit again.");
            return;
        }
        submit.setEnabled(false);
        reports.submit(user,type,details,fix,()->{
            submit.setEnabled(true);
            description.setText("");
            types.clearCheck();
            show(0);
            refresh();
            toast(Reports.LOCAL?"Saved on this device only.":"Report submitted.");
        },()->{submit.setEnabled(true);toast("Couldn’t confirm submission. Refresh the map before retrying.");});
    }

    @Override protected void onSaveInstanceState(Bundle state){
        state.putInt("page",pages.getDisplayedChild());
        super.onSaveInstanceState(state);
    }
    @Override protected void onDestroy(){
        if(locating!=null)locating.cancel();
        reports.close();
        super.onDestroy();
    }
}

