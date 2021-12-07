package com.construction_site_inspection.app;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.support.multidex.MultiDex;

import com.construction_site_inspection.db.LocalDatabase;
import com.construction_site_inspection.util.UserPreferences;


public class Root extends Application {
    private static Root instance;
    /*private EventBus eventBus;
    private ApiFactory apiFactory;
    private JobManager jobManager;
    */
    private static final String PREF_DEFAULT = "share-app-pref";
    private static SharedPreferences defaultAppSharedPreferences;

    public Root(){
        instance = this;
    }

    public static Root getInstance(){
        return instance;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        LocalDatabase.init(this);
        UserPreferences.init(getAppContext());
        initDefaultSharedPreference(this);

/*
        initEventBus();
        initRest();
      //  initRuntimeStore();
        initJobManager();
        initDefaultSharedPreference();
        hideStatusBar(getApplicationContext());
*/

    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this); // this is the key code
    }

    public void hideStatusBar(Context applicationContext) {


    }


    public static Context getAppContext(){
        return instance.getApplicationContext();
    }

   /* private void initDefaultSharedPreference() {
        defaultAppSharedPreferences = getSharedPreferences(PREF_DEFAULT, Context.MODE_PRIVATE);
    }*/

    private static void initDefaultSharedPreference(Context context) {
        defaultAppSharedPreferences = context.getSharedPreferences(PREF_DEFAULT, Context.MODE_PRIVATE);
    }
    public static SharedPreferences getDefaultAppSharedPreferences(Context context) {
        if (defaultAppSharedPreferences == null) {
            initDefaultSharedPreference(context);
        }
        return defaultAppSharedPreferences;
    }


    /*public SharedPreferences getDefaultAppSharedPreferences() {
        return defaultAppSharedPreferences;
    }*/

/*    private void initJobManager() {
        Configuration configuration = new Configuration.Builder(this)
                .minConsumerCount(1)
                .maxConsumerCount(3)
                .loadFactor(3)
                .consumerKeepAlive(120)
                .build();
        jobManager = new JobManager(configuration);
    }

    public void initRest() {
        this.apiFactory = new ApiFactory();
    }


    private void initEventBus() {
        this.eventBus = EventBus.builder()
                .logNoSubscriberMessages(false)
                .sendNoSubscriberEvent(false)
                .build();
    }

    public EventBus getEventBus() {
        return eventBus;
    }

    public SharedPreferences getDefaultAppSharedPreferences() {
        return defaultAppSharedPreferences;
    }

    public ApiFactory getApiFactory() {
        return apiFactory;
    }
    public JobManager getJobManager() {
        return jobManager;
    }*/


}
