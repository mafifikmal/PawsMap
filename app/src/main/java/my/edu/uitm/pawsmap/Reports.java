package my.edu.uitm.pawsmap;

import android.content.Context;
import android.os.Build;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

final class Reports {
    static final String[] TYPES = {"Needs Help", "Feeding Spot", "Up for Adoption"};
    static final boolean LOCAL = BuildConfig.SERVER.isEmpty();
    private final Context context;
    private final RequestQueue queue;

    Reports(Context context) {
        this.context = context.getApplicationContext();
        queue = Volley.newRequestQueue(this.context);
    }

    private JSONArray saved() throws JSONException {
        return new JSONArray(context.getSharedPreferences("preview",0).getString("reports","[]"));
    }

    void read(Response.Listener<JSONArray> ok, Runnable fail) {
        if (LOCAL) {
            try { ok.onResponse(saved()); } catch (JSONException e) { fail.run(); }
            return;
        }
        JsonArrayRequest request = new JsonArrayRequest(BuildConfig.SERVER+"/get_reports.php",ok,e -> fail.run());
        request.setShouldCache(false);
        queue.add(request);
    }

    void submit(String name, int type, String description, android.location.Location fix,
                Runnable ok, Runnable fail) {
        try {
            JSONObject body = new JSONObject()
                .put("username",name).put("category",TYPES[type]).put("description",description)
                .put("lat",fix.getLatitude()).put("lng",fix.getLongitude())
                .put("user_agent","Android "+Build.VERSION.RELEASE+" / "+Build.MANUFACTURER+" "+Build.MODEL);
            if (LOCAL) {
                body.put("reported_at",new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).format(new Date()));
                context.getSharedPreferences("preview",0).edit().putString("reports",saved().put(body).toString()).apply();
                ok.run();
                return;
            }
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST,
                BuildConfig.SERVER+"/add_report.php",body,result -> {
                    if (result.optBoolean("success")) ok.run(); else fail.run();
                },error -> fail.run());
            request.setShouldCache(false);
            request.setRetryPolicy(new DefaultRetryPolicy(12000,0,1));
            queue.add(request);
        } catch (JSONException e) { fail.run(); }
    }

    void close() { queue.cancelAll(request -> true); queue.stop(); }
}
