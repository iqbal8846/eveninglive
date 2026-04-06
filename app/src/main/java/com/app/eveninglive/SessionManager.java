package com.app.eveninglive;



import static android.content.Context.MODE_PRIVATE;



import android.annotation.SuppressLint;

import android.content.Context;

import android.content.SharedPreferences;
import android.util.Log;


import com.app.eveninglive.modelclass.AdsRoot;

import com.app.eveninglive.modelclass.BannerRoot;

import com.app.eveninglive.modelclass.GiftCategoryRoot;

import com.app.eveninglive.modelclass.GiftRoot;

import com.app.eveninglive.modelclass.GuestProfileRoot;

import com.app.eveninglive.modelclass.SettingRoot;

import com.app.eveninglive.modelclass.UserRoot;

import com.app.eveninglive.modelclass.VipPlanRoot;



import com.app.eveninglive.modelclass.SVipPlanRoot;

import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;

import com.app.eveninglive.reels.record.UploadActivity;

import com.app.eveninglive.retrofit.Const;

import com.google.gson.Gson;

import com.google.gson.reflect.TypeToken;



import java.lang.reflect.Type;

import java.util.ArrayList;

import java.util.Collections;

import java.util.Iterator;

import java.util.List;





public class SessionManager {

    private static final String USER_STR = "local_user";

    private static final String SETTING = "setting";

    private static final String SEARCHHISTORY = "searchhistry";

    private static final String ADS = "ads";

    private static final String FAKELIVELIST = "fakeLiveList";

    private final SharedPreferences pref;

    private final SharedPreferences.Editor editor;



    @SuppressLint("CommitPrefEdits")

    public SessionManager(Context context) {

        this.pref = context.getSharedPreferences(BuildConfig.APPLICATION_ID, MODE_PRIVATE);

        this.editor = this.pref.edit();

    }



    public static String getUserId(Context context) {

        SessionManager sessionManager = new SessionManager(context);

        if (sessionManager.getBooleanValue(Const.ISLOGIN)) {

            return sessionManager.getUser().getId();

        }

        return "";

    }



    public void notificationOnOff(boolean value) {

        editor.putBoolean("isNotification", value);

        editor.apply();



    }



    public boolean isNotificationOn() {

        return pref.getBoolean("isNotification", true);

    }



    public void saveBooleanValue(String key, boolean value) {

        editor.putBoolean(key, value);

        editor.apply();

    }



    public boolean getBooleanValue(String key) {

        return pref.getBoolean(key, false);

    }



    public void saveStringValue(String key, String value) {

        editor.putString(key, value);

        editor.apply();

    }



    public String getStringValue(String key) {

        return pref.getString(key, "");

    }





    public void saveInt(String key, int value) {

        editor.putInt(key, value);

        editor.apply();

    }



    public int getInt(String key) {

        return pref.getInt(key, 0);

    }



    public void saveUser(UserRoot.User userDummy) {

        editor.putString(USER_STR, new Gson().toJson(userDummy));

        editor.apply();





    }



    public UserRoot.User getUser() {
        String userString = pref.getString(USER_STR, "");
        if (userString != null && !userString.isEmpty() && userString.startsWith("{")) {
            try {
                return new Gson().fromJson(userString, UserRoot.User.class);
            } catch (Exception e) {
                Log.e("SessionManager", "Error parsing user JSON: " + e.getMessage());
                return null;
            }
        }
        return null;
    }



    // workmanager ma big data transfer nathi thato so local ma save kari ne tya get karvama aave 6

    public void saveLocalVideo(UploadActivity.LocalVideo userDummy) {

        editor.putString("localvid", new Gson().toJson(userDummy));

        editor.apply();





    }



    public UploadActivity.LocalVideo getLocalVideo() {

        String userString = pref.getString("localvid", "");

        if (userString != null && !userString.isEmpty()) {

            return new Gson().fromJson(userString, UploadActivity.LocalVideo.class);

        }

        return null;

    }



    public void saveSetting(SettingRoot.Setting setting) {

        editor.putString(SETTING, new Gson().toJson(setting));

        editor.apply();

    }



    public SettingRoot.Setting getSetting() {

        String userString = pref.getString(SETTING, "");

        if (userString != null && !userString.isEmpty()) {

            return new Gson().fromJson(userString, SettingRoot.Setting.class);

        }

        return null;

    }





    public void addToSearchHistory(GuestProfileRoot.User newUser) {

        List<GuestProfileRoot.User> fav = getSearchHistory();



        if (newUser != null) {

//            for (GuestProfileRoot.User user : fav) {

//                if (user.getUserId().equals(newUser.getUserId())) {

//                    fav.remove(user);

//                }

//            }





            for (Iterator<GuestProfileRoot.User> iterator = fav.iterator(); iterator.hasNext(); ) {

                GuestProfileRoot.User user = iterator.next();

                if (user.getUserId().equals(newUser.getUserId())) {

                    iterator.remove();

                }

            }

        }



        fav.add(newUser);

        editor.putString(SEARCHHISTORY, new Gson().toJson(fav));

        editor.apply();

    }



    public void removefromSearchHistory(GuestProfileRoot.User newUser) {

        List<GuestProfileRoot.User> fav = getSearchHistory();

        for (int i = 0; i < fav.size(); i++) {

            if (fav.get(i).getUserId().equals(newUser.getUserId())) {

                fav.remove(i);

            }

        }

        

       /* for (GuestProfileRoot.User user: fav) {

            if (user.getUserId().equals(newUser.getUserId())){

                fav.remove(user);

            }



        }*/

        editor.putString(SEARCHHISTORY, new Gson().toJson(fav));

        editor.apply();

    }



    public List<GuestProfileRoot.User> getSearchHistory() {

        String userString = pref.getString(SEARCHHISTORY, "");

        if (!userString.isEmpty()) {

            List<GuestProfileRoot.User> list = new Gson().fromJson(userString, new TypeToken<ArrayList<GuestProfileRoot.User>>() {

            }.getType());

            Collections.reverse(list);

            return list;

        }

        return new ArrayList<>();

    }



    public void removeAllSearchHistory() {

        ArrayList<GuestProfileRoot.User> fav = new ArrayList<>();

        editor.putString(SEARCHHISTORY, new Gson().toJson(fav));

        editor.apply();



    }



    public void saveAds(AdsRoot.Advertisement setting) {

        editor.putString(ADS, new Gson().toJson(setting));

        editor.apply();

    }



    public AdsRoot.Advertisement getAds() {

        String userString = pref.getString(ADS, "");

        if (userString != null && !userString.isEmpty()) {

            return new Gson().fromJson(userString, AdsRoot.Advertisement.class);

        }

        return null;

    }



    public void clearBooleanValue(String key) {

        editor.remove(key);

        editor.apply();

    }



    public void saveGiftCategories(List<GiftCategoryRoot.CategoryItem> giftCategoryItems) {

        String userListJson = new Gson().toJson(giftCategoryItems);

        editor.putString(Const.GIFT_CATEGORY_LIST, userListJson);

        editor.apply();

    }



    public List<GiftCategoryRoot.CategoryItem> getGiftCategoriesList() {

        String giftCategories = pref.getString(Const.GIFT_CATEGORY_LIST, null);

        if (giftCategories != null) {

            Type userListType = new TypeToken<List<GiftCategoryRoot.CategoryItem>>() {

            }.getType();

            return new Gson().fromJson(giftCategories, userListType);

        }

        return new ArrayList<>(); // Return an empty list if no data found

    }



    public void saveGiftsList(String key, List<GiftRoot.GiftItem> giftCategoryItems) {

        String userListJson = new Gson().toJson(giftCategoryItems);

        editor.putString(key, userListJson);

        editor.apply();

    }



    public List<GiftRoot.GiftItem> getGiftsList(String key) {

        String giftCategories = pref.getString(key, null);

        if (giftCategories != null) {

            Type userListType = new TypeToken<List<GiftRoot.GiftItem>>() {

            }.getType();

            return new Gson().fromJson(giftCategories, userListType);

        }

        return new ArrayList<>(); // Return an empty list if no data found

    }



    public void saveFakeLiveList(List<PkAudioLiveUserRoot.UsersItem> pkAudioLiveUserRoots) {

        String userListJson = new Gson().toJson(pkAudioLiveUserRoots);

        editor.putString(FAKELIVELIST, userListJson);

        editor.apply();

    }



    public List<PkAudioLiveUserRoot.UsersItem> getShuffledFakeLiveList() {

        String giftCategories = pref.getString(FAKELIVELIST, null);

        if (giftCategories != null) {

            Type userListType = new TypeToken<List<PkAudioLiveUserRoot.UsersItem>>() {}.getType();

            List<PkAudioLiveUserRoot.UsersItem> giftItemList = new Gson().fromJson(giftCategories, userListType);

            return giftItemList;

        }

        return new ArrayList<>(); // Return an empty list if no data found

    }



    public void saveVipPlan(List<VipPlanRoot.VipPlanItem> bannerRootsList) {

        String userListJson = new Gson().toJson(bannerRootsList);

        editor.putString("vipPlanList", userListJson);

        editor.apply();

    }



    public List<VipPlanRoot.VipPlanItem> getVipPlan() {

        String bannerList = pref.getString("vipPlanList", null);

        if (bannerList != null) {

            Type userListType = new TypeToken<List<VipPlanRoot.VipPlanItem>>() {

            }.getType();

            return new Gson().fromJson(bannerList, userListType);

        }

        return new ArrayList<>(); // Return an empty list if no data found

    }



    public void saveBannerList(List<BannerRoot.BannerItem> bannerRootsList) {

        String userListJson = new Gson().toJson(bannerRootsList);

        editor.putString("BannerList", userListJson);

        editor.apply();

    }



    public List<BannerRoot.BannerItem> getBannerList() {

        String bannerList = pref.getString("BannerList", null);

        if (bannerList != null) {

            Type userListType = new TypeToken<List<BannerRoot.BannerItem>>() {

            }.getType();

            return new Gson().fromJson(bannerList, userListType);

        }

        return new ArrayList<>(); // Return an empty list if no data found

    }



    public void setIsAudioRoomBackground(boolean isAudioRoomBackground){

        editor.putBoolean("isAudioRoomBackground", isAudioRoomBackground);

        editor.apply();

    }



    public boolean getIsAudioRoomBackground(){

        return pref.getBoolean("isAudioRoomBackground", false);

    }



    public void setIsAudioRoomExit(boolean isAudioRoomExit){

        editor.putBoolean("isAudioRoomExit", isAudioRoomExit);

        editor.apply();

    }



    public boolean getIsAudioRoomExit(){

        return pref.getBoolean("isAudioRoomExit", true);

    }





    public void saveLiveUserForBackground(PkAudioLiveUserRoot.UsersItem bannerRootsList) {

        String userListJson = new Gson().toJson(bannerRootsList);

        editor.putString("liveUserForBackground", userListJson);

        editor.apply();

    }



    public PkAudioLiveUserRoot.UsersItem getLiveUserForBackground() {

        String userString = pref.getString("liveUserForBackground", "");

        if (userString != null && !userString.isEmpty()) {

            return new Gson().fromJson(userString, PkAudioLiveUserRoot.UsersItem.class);

        }

        return null;

    }



    public void setIsUserBackgroundLive(boolean isUserBackgroundLive){

        editor.putBoolean("isUserBackgroundLive", isUserBackgroundLive);

        editor.apply();

    }



    public boolean getIsUserBackgroundLive(){

        return pref.getBoolean("isUserBackgroundLive", false);

    }



    public void saveUserAudioBgModel(PkAudioLiveUserRoot.UsersItem userAudioBgModel) {

        String userListJson = new Gson().toJson(userAudioBgModel);

        editor.putString("userAudioBgModel", userListJson);

        editor.apply();

    }



    public PkAudioLiveUserRoot.UsersItem getUserAudioBgModel() {

        String userString = pref.getString("userAudioBgModel", "");

        if (userString != null && !userString.isEmpty()) {

            return new Gson().fromJson(userString, PkAudioLiveUserRoot.UsersItem.class);

        }

        return null;

    }



    public  void ClearAllData(){

        editor.clear();

        editor.apply();

    }





    public void saveSvipPlanList(List<SVipPlanRoot.SVipPlanItem> svipPlanItems) {

        String userListJson = new Gson().toJson(svipPlanItems);

        editor.putString(Const.SVIP_PLAN_LIST, userListJson);

        editor.apply();

    }



    public List<SVipPlanRoot.SVipPlanItem> getSvipPlanList() {

        String svipPlans = pref.getString(Const.SVIP_PLAN_LIST, null);

        if (svipPlans != null) {

            Type userListType = new TypeToken<List<SVipPlanRoot.SVipPlanItem>>() {

            }.getType();

            return new Gson().fromJson(svipPlans, userListType);

        }

        return new ArrayList<>(); // Return an empty list if no data found

    }



    // AudioRoom data persistence methods

    private static final String AUDIO_ROOM_NAME = "audio_room_name";

    private static final String AUDIO_ROOM_WELCOME_MSG = "audio_room_welcome_msg";

    private static final String AUDIO_ROOM_PASSCODE = "audio_room_passcode";



    public void saveAudioRoomName(String roomName) {

        editor.putString(AUDIO_ROOM_NAME, roomName);

        editor.apply();

    }



    public String getAudioRoomName() {

        return pref.getString(AUDIO_ROOM_NAME, "");

    }



    public void saveAudioRoomWelcomeMsg(String welcomeMsg) {

        editor.putString(AUDIO_ROOM_WELCOME_MSG, welcomeMsg);

        editor.apply();

    }



    public String getAudioRoomWelcomeMsg() {

        return pref.getString(AUDIO_ROOM_WELCOME_MSG, "");

    }



    public void saveAudioRoomPasscode(String passcode) {

        editor.putString(AUDIO_ROOM_PASSCODE, passcode);

        editor.apply();

    }



    public String getAudioRoomPasscode() {

        return pref.getString(AUDIO_ROOM_PASSCODE, "");

    }



}

