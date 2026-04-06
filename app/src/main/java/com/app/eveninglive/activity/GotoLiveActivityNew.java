package com.app.eveninglive.activity;

import static android.provider.MediaStore.MediaColumns.DATA;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.MediaStore;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;
import androidx.work.WorkRequest;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.app.eveninglive.R;
import com.app.eveninglive.SharedConstants;
import com.app.eveninglive.adapter.LivePagerApapter;
import com.app.eveninglive.audioLive.HostLiveAudioActivity;
import com.app.eveninglive.databinding.ActivityGoLiveNewBinding;
import com.app.eveninglive.databinding.HostMoreOptionsSheetBinding;
import com.app.eveninglive.dilog.CustomDialogClass;
import com.app.eveninglive.modelclass.LiveStreamRoot;
import com.app.eveninglive.modelclass.SongRoot;
import com.app.eveninglive.modelclass.StickerRoot;
import com.app.eveninglive.pk.HostPKLiveActivity;
import com.app.eveninglive.pk.viewmodel.PKLiveViewModel;
import com.app.eveninglive.popups.PopupBuilder;
import com.app.eveninglive.posts.UploadPostActivity;
import com.app.eveninglive.reels.record.FilterActivity;
import com.app.eveninglive.reels.record.FilterAdapter;
import com.app.eveninglive.reels.record.RecorderActivity;
import com.app.eveninglive.reels.record.TrimmerActivity;
import com.app.eveninglive.reels.record.VideoFilter;
import com.app.eveninglive.reels.record.VolumeActivity;
import com.app.eveninglive.reels.record.filters.ExposureFilter;
import com.app.eveninglive.reels.record.filters.HazeFilter;
import com.app.eveninglive.reels.record.filters.MonochromeFilter;
import com.app.eveninglive.reels.record.filters.PixelatedFilter;
import com.app.eveninglive.reels.record.filters.SolarizeFilter;
import com.app.eveninglive.reels.record.songPicker.SongPickerActivity;
import com.app.eveninglive.reels.record.sticker.StickerPickerActivity;
import com.app.eveninglive.reels.record.workers.FileDownloadWorker;
import com.app.eveninglive.reels.record.workers.VideoSpeedWorker2;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.retrofit.RetrofitBuilder;
import com.app.eveninglive.utils.AnimationUtil;
import com.app.eveninglive.utils.BitmapUtil;
import com.app.eveninglive.utils.Filters.FilterRoot;
import com.app.eveninglive.utils.Filters.FilterUtils;
import com.app.eveninglive.utils.IntentUtil;
import com.app.eveninglive.utils.NoAnimationViewPagerTransformer;
import com.app.eveninglive.utils.TempUtil;
import com.app.eveninglive.utils.TextFormatUtil;
import com.app.eveninglive.utils.VideoUtil;
import com.app.eveninglive.viewModel.ViewModelFactory;
import com.example.segmentedprogressbar.SegmentedProgressBar;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.slider.Slider;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.otaliastudios.cameraview.CameraListener;
import com.otaliastudios.cameraview.CameraView;
import com.otaliastudios.cameraview.PictureResult;
import com.otaliastudios.cameraview.controls.Facing;
import com.otaliastudios.cameraview.controls.Flash;
import com.otaliastudios.cameraview.controls.Mode;
import com.otaliastudios.cameraview.filter.Filters;
import com.otaliastudios.cameraview.filters.BrightnessFilter;
import com.otaliastudios.cameraview.filters.GammaFilter;
import com.otaliastudios.cameraview.filters.SharpnessFilter;
import com.otaliastudios.transcoder.Transcoder;
import com.otaliastudios.transcoder.TranscoderListener;
import com.otaliastudios.transcoder.TranscoderOptions;
import com.otaliastudios.transcoder.resize.AtMostResizer;
import com.otaliastudios.transcoder.strategy.DefaultVideoStrategy;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import info.hoang8f.android.segmented.SegmentedGroup;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import pub.devrel.easypermissions.AfterPermissionGranted;
import pub.devrel.easypermissions.EasyPermissions;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GotoLiveActivityNew extends BaseActivity {
    private static final String TAG = "gotoLive";

    ActivityGoLiveNewBinding binding;

    int timeInSeconds = 0;
    private CameraView mCamera;

    private int pendingAction = -1;

    boolean isPrivate = false;
    private Uri selectedImage;
    private MediaPlayer player2;
    public static final String EXTRA_SONG = "song";
    private String resultFilter = "";
    public static final String EXTRA_AUDIO = "audio";
    private FilterRoot filter = null;
    private int selectedTabPosition = 0;
    public static final int RESULT_LOAD_IMAGE = 201;
    private static final int REQ_ID = 1;
    private static final int PERMISSION_REQ_ID = 22;
    private static final String[] REQUESTED_PERMISSIONS = {Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE};
    private boolean isCameraFacingBack = false;
    private static final int GALLERY_CODE = 1001;
    private static final String[] REQUESTED_PERMISSIONS_13 = {Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA, Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO};
    private final Runnable mStopper = this::stopRecording;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    boolean isPrivateA = false;
    LivePagerApapter livePagerApapter;
    ActivityResultLauncher<Intent> startForResult = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {

//        Log.d(TAG, "sdd: ");
//        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
//            Uri uri = Uri.parse(TrimVideo.getTrimmedVideoPath(result.getData()));
//
//            Intent intent = new Intent(this, FilterActivity.class);
//            intent.putExtra(FilterActivity.EXTRA_VIDEO, TrimVideo.getTrimmedVideoPath(result.getData()));
//            startActivity(intent);
//            finish();
//
//        } else LogMessage.v("videoTrimResultLauncher data is null");
    });
    private YoYo.YoYoString mPulse;
    private MediaPlayer mMediaPlayer;
    private PKLiveViewModel viewModel;
    private CustomDialogClass customDialogClass;
    private String picturePath, picturePathAudio;
    private RecorderActivity.RecorderActivityViewModel mModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_go_live_new);
        viewModel = ViewModelProviders.of(this, new ViewModelFactory(new PKLiveViewModel()).createFor()).get(PKLiveViewModel.class);
        initView();
        initCamera();
        initListener();
        initReels();
        viewModelListener();
    }

    private void viewModelListener() {
        viewModel.isShowFilterSheet.observe(this, aBoolean -> {
            Log.d(TAG, "initListner:i sShowFilterSheet aBoolean ========    " + aBoolean);
            if (aBoolean) {
                binding.rlGolive.setVisibility(View.GONE);
            } else {
                binding.rlGolive.setVisibility(View.VISIBLE);
            }
        });
    }

    public static final String EXTRA_GOLIVE_SELECTED_TAB = "EXTRA_GOLIVE_SELECTED_TAB";
    private String[] categories = new String[]{"Live", "Audio Live", "Reels", "Post"};

    private void initView() {
        binding.setViewModel(viewModel);
        binding.setLifecycleOwner(this);
        viewModel.initLister();
        customDialogClass = new CustomDialogClass(this, R.style.customStyle);
        customDialogClass.setCancelable(false);
        customDialogClass.setCanceledOnTouchOutside(false);
    }

    private boolean checkSelfPermission(String permission, int requestCode) {
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return true;
    }

    @SuppressLint("SetTextI18n")
    private void initListener() {

        binding.ivBack.setOnClickListener(view -> onBackPressed());

        Log.d(TAG, "initListner: >>>>>>>>>>>>>>>>>>  ");
        livePagerApapter = new LivePagerApapter(getSupportFragmentManager(), categories);
        binding.liveViewpager.setAdapter(livePagerApapter);

        int initialTab = getIntent() != null ? getIntent().getIntExtra(EXTRA_GOLIVE_SELECTED_TAB, 0) : 0;
        if (initialTab < 0 || initialTab >= categories.length) {
            initialTab = 0;
        }
        binding.liveViewpager.setCurrentItem(initialTab, false);
        if (binding.liveViewpager.getParent() != null) {
            ((ViewGroup) binding.liveViewpager.getParent()).removeView(binding.liveViewpager);
            binding.framelayout.addView(binding.liveViewpager, 0);
        }

        binding.tabTablayout.setupWithViewPager(binding.liveViewpager);
        binding.liveViewpager.setPageTransformer(false, new NoAnimationViewPagerTransformer());

        binding.tabTablayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {

                binding.liveViewpager.setCurrentItem(tab.getPosition(), false);
                View v = tab.getCustomView();
                if (v != null) {
                    TextView tv = v.findViewById(R.id.tvTab);
                    tv.setTextColor(ContextCompat.getColor(GotoLiveActivityNew.this, R.color.black));
                    tv.setTextSize(16);
                    View indicator = v.findViewById(R.id.indicator);
                    indicator.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                View v = tab.getCustomView();
                if (v != null) {
                    TextView tv = v.findViewById(R.id.tvTab);
                    tv.setTextColor(ContextCompat.getColor(GotoLiveActivityNew.this, R.color.graydark));
                    tv.setTextSize(14);
                    View indicator = v.findViewById(R.id.indicator);
                    indicator.setVisibility(View.INVISIBLE);
                }
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        settab(categories);

        binding.layPublic.setOnClickListener(view -> {
            isPrivateA = false;
            binding.layPublic.setBackgroundTintList(null);
            binding.layPrivate.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.transparent));
            binding.scrollViewTop.post(() -> {
                binding.layPasscode.animate().alpha(0f).setDuration(300).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        binding.layPasscode.setVisibility(View.GONE);
                    }
                });

                ObjectAnimator animator = ObjectAnimator.ofInt(binding.scrollViewTop, "scrollY", 0);
                animator.setDuration(500);
                animator.start();
            });

        });

        binding.layPrivate.setOnClickListener(view -> {
            isPrivateA = true;
            binding.layPublic.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.transparent));
            binding.layPrivate.setBackgroundTintList(null);
            binding.layPasscode.setVisibility(View.VISIBLE);
            Random random = new Random();
            int randomNumber = 100000 + random.nextInt(900000);
            binding.etPasscode.setText(randomNumber + "");
            binding.layPasscode.setAlpha(0f);
            binding.layPasscode.animate().alpha(1f).setDuration(300).setListener(null);
            binding.scrollViewTop.post(() -> {
                int maxScrollY = binding.scrollViewTop.getChildAt(0).getHeight() - binding.scrollViewTop.getHeight();
                ObjectAnimator animator = ObjectAnimator.ofInt(binding.scrollViewTop, "scrollY", maxScrollY);
                animator.setDuration(500);
                animator.start();
            });
        });

        binding.btnPk.setOnClickListener(v -> {
            if (binding.liveViewpager.getCurrentItem() == 0) {
                goToLiveStreamActivity();
            } else if (binding.liveViewpager.getCurrentItem() == 1) {
                goToAudioStreamActivity();
            } else if (binding.liveViewpager.getCurrentItem() == 3) {
                if (!sessionManager.getUser().getLevel().getAccessibleFunction().isUploadPost()) {
                    new PopupBuilder(this).showSimplePopup(getString(R.string.you_are_not_able_to_upload_post_at_your_level), getString(R.string.dismiss), () -> {
                    });
                    return;
                }
                checkPermission(0);
            }
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        });

        binding.btnSwitchCamaraFunction.setOnClickListener(v -> switchCamera());

        binding.liveViewpager.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                vibrateDevice();
                if (position == 0) {
                    binding.imgMore.setVisibility(View.VISIBLE);
                    binding.lytLiveFilterFunctions.setVisibility(View.GONE);
                    binding.btnPk.setText(getString(R.string.go_live));
                    binding.btnPk.setVisibility(View.VISIBLE);
                    binding.galleryBtn.setVisibility(View.GONE);
                    binding.btnSwitchCamara.setVisibility(View.GONE);
                    binding.lytReelFilterFunction.setVisibility(View.GONE);
                    binding.constraintLayout.setVisibility(View.GONE);
                    binding.topLayout.setVisibility(View.GONE);
                    binding.segments.setVisibility(View.GONE);
                    binding.audioBg.setVisibility(View.GONE);
                    binding.layTop.setVisibility(View.GONE);
                } else if (position == 1) {
                    binding.imgMore.setVisibility(View.GONE);
                    binding.lytLiveFilterFunctions.setVisibility(View.GONE);
                    binding.btnPk.setText(R.string.start_audio_live);
                    binding.galleryBtn.setVisibility(View.GONE);
                    binding.btnSwitchCamara.setVisibility(View.GONE);
                    binding.lytReelFilterFunction.setVisibility(View.GONE);
                    binding.constraintLayout.setVisibility(View.GONE);
                    binding.topLayout.setVisibility(View.GONE);
                    binding.segments.setVisibility(View.GONE);
                    binding.audioBg.setVisibility(View.VISIBLE);
                    binding.btnPk.setVisibility(View.VISIBLE);
                    binding.layTop.setVisibility(View.VISIBLE);
                } else if (position == 2) {
                    binding.imgMore.setVisibility(View.GONE);
                    binding.lytReelFilterFunction.setVisibility(View.VISIBLE);
                    binding.lytLiveFilterFunctions.setVisibility(View.GONE);
                    binding.btnPk.setVisibility(View.GONE);
                    binding.galleryBtn.setVisibility(View.GONE);
                    binding.audioBg.setVisibility(View.GONE);
                    binding.btnSwitchCamara.setVisibility(View.GONE);
                    binding.constraintLayout.setVisibility(View.VISIBLE);
                    binding.topLayout.setVisibility(View.VISIBLE);
                    binding.segments.setVisibility(View.VISIBLE);
                    binding.layTop.setVisibility(View.GONE);
                } else {
                    binding.imgMore.setVisibility(View.GONE);
                    binding.lytLiveFilterFunctions.setVisibility(View.GONE);
                    binding.lytReelFilterFunction.setVisibility(View.GONE);
                    binding.btnPk.setVisibility(View.VISIBLE);
                    binding.btnPk.setText(R.string.take_picture);
                    binding.galleryBtn.setVisibility(View.VISIBLE);
                    binding.btnSwitchCamara.setVisibility(View.VISIBLE);
                    binding.constraintLayout.setVisibility(View.GONE);
                    binding.topLayout.setVisibility(View.GONE);
                    binding.audioBg.setVisibility(View.GONE);
                    binding.segments.setVisibility(View.GONE);
                    binding.layTop.setVisibility(View.GONE);
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });

        binding.galleryBtn.setOnClickListener(v -> {
            if (binding.liveViewpager.getCurrentItem() == 2) {  // record reels
                checkPermission(2);
            } else if (binding.liveViewpager.getCurrentItem() == 3) {  // take picture
                checkPermission(1);
            }
        });

        binding.btnGifIcon.setOnClickListener(v -> {
            Log.d(TAG, "initListener: ");
            viewModel.isShowFilterSheet.setValue(true);
            binding.rvFilters.setAdapter(viewModel.filterAdapter2);
        });

        binding.btnFilter.setOnClickListener(v -> {
            viewModel.isShowFilterSheet.setValue(true);
            binding.rvFilters.setAdapter(viewModel.filterAdapter_tt);
        });

        binding.btnSwitchCamara.setOnClickListener(v -> {
            switchCamera();
        });

        binding.btnMute.setOnClickListener(v -> {
            viewModel.isMuted = !viewModel.isMuted;
            if (viewModel.isMuted) {
                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.mute));
            } else {
                binding.btnMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.unmute));
            }
        });

        binding.imgMore.setOnClickListener(v -> onClickMore());

        binding.imgProfile.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

                if (checkSelfPermission(REQUESTED_PERMISSIONS_13[0], REQ_ID) && checkSelfPermission(REQUESTED_PERMISSIONS_13[1], REQ_ID) && checkSelfPermission(REQUESTED_PERMISSIONS_13[2], REQ_ID) && checkSelfPermission(REQUESTED_PERMISSIONS_13[3], REQ_ID)) {
                    Intent i = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    startActivityForResult(i, GALLERY_CODE);
                } else {
                    ActivityCompat.requestPermissions(this, REQUESTED_PERMISSIONS_13, REQ_ID);
                }

            } else {

                if (checkSelfPermission(REQUESTED_PERMISSIONS[0], PERMISSION_REQ_ID) && checkSelfPermission(REQUESTED_PERMISSIONS[1], PERMISSION_REQ_ID) && checkSelfPermission(REQUESTED_PERMISSIONS[2], PERMISSION_REQ_ID) && checkSelfPermission(REQUESTED_PERMISSIONS[3], PERMISSION_REQ_ID)) {
                    Intent i = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    startActivityForResult(i, GALLERY_CODE);
                } else {
                    ActivityCompat.requestPermissions(this, REQUESTED_PERMISSIONS, PERMISSION_REQ_ID);
                }
            }
        });

        viewModelObserver();
    }

    private void choosePhoto() {
        try {
            startActivityForResult(new Intent("android.intent.action.PICK", MediaStore.Images.Media.EXTERNAL_CONTENT_URI), RESULT_LOAD_IMAGE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @AfterPermissionGranted(SharedConstants.REQUEST_CODE_PERMISSIONS_UPLOAD)
    private void chooseVideoForUpload() {
        IntentUtil.startChooser(this, SharedConstants.REQUEST_CODE_PICK_VIDEO, "video/mp4");
    }
    private void checkPermission(int caseScenario) {
        pendingAction = caseScenario;
        List<String> stringList;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            stringList = Arrays.asList(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO);
        } else {
            stringList = Arrays.asList(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        requestPermissionIfNeeded(stringList, (allGranted, grantedList, deniedList) -> {
            if (allGranted) {
                executePendingAction();
            }
        });
    }

    private void executePendingAction() {
        switch (pendingAction) {
            case 0:
                takePicture();
                break;
            case 1:
                choosePhoto();
                break;
            case 2:
                chooseVideoForUpload();
                break;
        }
        pendingAction = -1; // Reset
    }

/*    private void checkPermission(int caseScenario) {    // 0 == capturingPicture, 1==Gallery Picture, 2== Gallery video
        List<String> stringList = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            stringList = Arrays.asList(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO);
        } else {
            stringList = Arrays.asList(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        requestPermissionIfNeeded(stringList, (allGranted, grantedList, deniedList) -> {
            if (allGranted) {
                if (caseScenario == 0) takePicture();
                else if (caseScenario == 1) choosePhoto();
                else chooseVideoForUpload();
            }
        });

    }*/

    public void takePicture() {
        if (mCamera == null || !mCamera.isOpened()) {
            Log.d(TAG, "takePicture: Camera not ready. Please try again.");
            return;
        }

        Log.d(TAG, "Taking picture...");

        mCamera.setMode(Mode.PICTURE);
        makeCameraSound();

        // Show dialog immediately
        customDialogClass.show();

        mCamera.takePicture();
        mCamera.addCameraListener(new CameraListener() {
            @Override
            public void onPictureTaken(@NonNull PictureResult result) {
                super.onPictureTaken(result);
                Log.d(TAG, "Picture taken!");

                byte[] data = result.getData();
                if (data == null || data.length == 0) {
                    Log.e(TAG, "Failed to capture image. Data is null.");
                    customDialogClass.dismiss();
                    return;
                }

                File imageFile = saveImageToFile(data);
                if (imageFile == null || !imageFile.exists()) {
                    Log.e(TAG, "Failed to save image file.");
                    customDialogClass.dismiss();
                    return;
                }

                Log.d(TAG, "Saved image at: " + imageFile.getAbsolutePath());

                // Proceed to next activity
                Intent intent = new Intent(GotoLiveActivityNew.this, UploadPostActivity.class);
                intent.putExtra(Const.CAPTURED_POST_IMAGE, imageFile.getAbsolutePath());
                intent.putExtra(Const.IS_CAPTURED, true);
                startActivity(intent);

                finish();
                mCamera.setMode(Mode.VIDEO); // Reset mode
            }
        });
    }


    private File saveImageToFile(byte[] data) {
        if (data == null || data.length == 0) {
            Log.e(TAG, "Error: Image data is empty.");
            return null;
        }

        File imageFile = createImageFile();
        if (imageFile == null) {
            Log.e(TAG, "Error: Unable to create image file.");
            return null;
        }

        try (FileOutputStream fos = new FileOutputStream(imageFile)) {
            fos.write(data);
            fos.flush();
            Log.d(TAG, "Image successfully saved.");
        } catch (IOException e) {
            Log.e(TAG, "Error saving image: " + e.getMessage());
            e.printStackTrace();
            return null;
        }

        return imageFile;
    }

    public void onClickMore() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this, R.style.CustomBottomSheetDialogTheme);
        HostMoreOptionsSheetBinding moreBinding = DataBindingUtil.inflate(LayoutInflater.from(this), R.layout.host_more_options_sheet, null, false);
        bottomSheetDialog.setContentView(moreBinding.getRoot());

        moreBinding.lytFilter.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            binding.btnGifIcon.performClick();
        });
        moreBinding.lytEffect.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            binding.btnFilter.performClick();
        });
        moreBinding.lytCamera.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            binding.btnSwitchCamaraFunction.performClick();
        });
        moreBinding.lytMute.setOnClickListener(v -> {
            binding.btnMute.performClick();
            if (viewModel.isMuted) {
                moreBinding.imgMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.mute));
            } else {
                moreBinding.imgMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.unmute));
            }
        });
        moreBinding.lytPK.setVisibility(View.GONE);

        if (viewModel.isMuted) {
            moreBinding.imgMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.mute));
        } else {
            moreBinding.imgMute.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.unmute));
        }

        bottomSheetDialog.show();
    }


    private File createImageFile() {
        // Create an image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";

        // Get the directory where you want to save the image (e.g., getExternalFilesDir)
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        // Create the File object
        File imageFile = null;
        try {
            imageFile = File.createTempFile(imageFileName, ".jpg", storageDir);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return imageFile;
    }

    private void goToAudioStreamActivity() {

        if (!sessionManager.getUser().isHost()) {
            if (!sessionManager.getUser().getEnableToLive()) {
                new PopupBuilder(this).showSimplePopup(getString(R.string.you_are_block_from_admin_to_go_live), getString(R.string.dismiss), () -> {
                });
                return;
            }
        }

//        if (!sessionManager.getUser().isHost()) {
//            if (!sessionManager.getUser().getLevel().getAccessibleFunction().isLiveStreaming()) {
//                new PopupBuilder(this).showSimplePopup("You are not able to Live at your level", getString(R.string.dismiss), () -> {
//                });
//                return;
//            }
//        }

        try {
            String title = binding.etTitle.getText().toString();
            if (title.isEmpty()) {
                Toast.makeText(this, R.string.please_enter_room_title, Toast.LENGTH_SHORT).show();
                return;
            }

            if (picturePathAudio == null) {
                Toast.makeText(this, R.string.please_select_room_image, Toast.LENGTH_SHORT).show();
                return;
            }

            customDialogClass.show();
            RequestBody titleBody = RequestBody.create(MediaType.parse("text/plain"), title);
            RequestBody roomWelcomeBody = RequestBody.create(MediaType.parse("text/plain"), (binding.etWelcomeMessage.getText().toString().trim().isEmpty()) ? "Welcome to the party" : binding.etWelcomeMessage.getText().toString().trim());
            RequestBody userIdBody = RequestBody.create(MediaType.parse("text/plain"), sessionManager.getUser().getId());
            RequestBody channelBody = RequestBody.create(MediaType.parse("text/plain"), sessionManager.getUser().getId());
            RequestBody isPublicBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(true));
            RequestBody audioBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(true));
            RequestBody agoraUIDBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(0));
            String defaultThemePath = sessionManager.getStringValue("isDefaultBackground");
            RequestBody themeBody = RequestBody.create(MediaType.parse("text/plain"), defaultThemePath != null ? defaultThemePath : "");

            MultipartBody.Part body = null;

            if (picturePathAudio != null) {
                File file = new File(picturePathAudio);
                RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), file);
                body = MultipartBody.Part.createFormData("roomImage", file.getName(), requestFile);
            }
            HashMap<String, RequestBody> map = new HashMap<>();
            map.put("roomName", titleBody);
            map.put("roomWelcome", roomWelcomeBody);
            map.put("userId", userIdBody);
            map.put("channel", channelBody);
            map.put("isPublic", isPublicBody);
            map.put("background", themeBody);
            RequestBody privateCodeBody;
            if (isPrivateA) {
                privateCodeBody = RequestBody.create(MediaType.parse("text/plain"), binding.etPasscode.getText().toString());
            }else{
                privateCodeBody = RequestBody.create(MediaType.parse("text/plain"), "0");
            }
            map.put("privateCode", privateCodeBody);
            map.put("audio", audioBody);
            map.put("agoraUID", agoraUIDBody);

            Log.d(TAG, "goToAudioStreamActivity: ====> " +themeBody);
            Call<com.app.eveninglive.audioLive.LiveStreamRoot> call = RetrofitBuilder.create().makeLiveUser(map, body);
            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<com.app.eveninglive.audioLive.LiveStreamRoot> call, Response<com.app.eveninglive.audioLive.LiveStreamRoot> response) {
                    if (response.code() == 200) {
                        if (response.body().isStatus()) {
                            customDialogClass.dismiss();

                            com.app.eveninglive.audioLive.LiveStreamRoot.LiveUser liveUser = response.body().getLiveUser();

                            // Force Room Name if missing
                            if (liveUser.getRoomName() == null || liveUser.getRoomName().isEmpty()) {
                                liveUser.setRoomName(binding.etTitle.getText().toString());
                            }

                            // Force Room Image if missing (Use local path for Host view)
                            if ((liveUser.getRoomImage() == null || liveUser.getRoomImage().isEmpty()) && picturePathAudio != null) {
                                liveUser.setRoomImage(picturePathAudio);
                            }

                            if (liveUser.getBackground() != null) {
                                Log.d(TAG, "onResponse:  ====> " + liveUser.getBackground());
                            }
                            Intent intent = new Intent(GotoLiveActivityNew.this, HostLiveAudioActivity.class);
                            intent.putExtra(Const.DATA, new Gson().toJson(liveUser));
                            intent.putExtra(Const.PRIVACY, isPrivateA ? "Private" : "Public");
                            intent.putExtra("backgroundroom", false);
                            startActivity(intent);
                            finish();
                        }
                    }
                }

                @Override
                public void onFailure(Call<com.app.eveninglive.audioLive.LiveStreamRoot> call, Throwable t) {
                    Log.d(TAG, "onFailure: " + t);
                    t.printStackTrace();
                }

            });

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void settab(String[] contry) {
        binding.tabTablayout.setTabGravity(TabLayout.GRAVITY_FILL);
        binding.tabTablayout.removeAllTabs();

        for (int i = 0; i < contry.length; i++) {
            binding.tabTablayout.addTab(binding.tabTablayout.newTab().setCustomView(createCustomView(i, contry[i])));
        }
    }


    private View createCustomView(int i, String s) {

        View v = LayoutInflater.from(GotoLiveActivityNew.this).inflate(R.layout.custom_tabhorizontal, null);

        TextView tv = (TextView) v.findViewById(R.id.tvTab);

        tv.setText(s);
        View indicator = (View) v.findViewById(R.id.indicator);

        if (i == 0) {
            tv.setTextColor(ContextCompat.getColor(GotoLiveActivityNew.this, R.color.black));
            indicator.setVisibility(View.VISIBLE);

        } else {
            tv.setTextColor(ContextCompat.getColor(GotoLiveActivityNew.this, R.color.graydark));
            indicator.setVisibility(View.GONE);
//            tv.setBackgroundTintList(ContextCompat.getColorStateList(GotoLiveActivity.this, R.color.grayinsta));
        }
        return v;

    }

    @SuppressLint("RestrictedApi")
    private void initCamera() {
        if ((ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) || ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO}, 1);
        } else {

            /*runOnUiThread(() -> {
                final ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);

                cameraProviderFuture.addListener(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            cameraProvider = cameraProviderFuture.get();

                            cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;

                            preview = new Preview.Builder().build();

                            preview.setSurfaceProvider(binding.previewView.getSurfaceProvider());

                            cameraProvider.unbindAll();

                            imageCapture = new ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).setTargetRotation(getWindowManager().getDefaultDisplay().getRotation()).build();

                            cameraProvider.bindToLifecycle((LifecycleOwner) GotoLiveActivityNew.this, cameraSelector, preview, imageCapture);

                        } catch (ExecutionException | InterruptedException e) {
                        }
                    }
                }, ContextCompat.getMainExecutor(this));
            });*/

            mCamera = findViewById(R.id.camera);
            mCamera.setLifecycleOwner(this);
            mCamera.setMode(Mode.VIDEO);

        }
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            fragment.onActivityResult(requestCode, resultCode, data);
        }
        if (requestCode == RESULT_LOAD_IMAGE && resultCode == RESULT_OK && null != data) {
            selectedImage = data.getData();
            startCropActivity(data.getData());
        } else if (requestCode == 69 && resultCode == -1) {
            handleCropResult(data);
        }
        if (resultCode == 96) {
            handleCropError(data);
        }
      /*  if (requestCode == SharedConstants.REQUEST_CODE_PICK_VIDEO && resultCode == RESULT_OK && data != null) {
            submitUpload(data.getData());
        }*/
        if (requestCode == SharedConstants.REQUEST_CODE_PICK_VIDEO && resultCode == RESULT_OK && data != null) {
            double filesizeMB = getFileSizeInMB(data.getData());
            Log.d(TAG, "onActivityResult: filesizeMB ============================" + filesizeMB);
            if (filesizeMB <= Const.UPLOADINGLIMIT) {
                submitUploadReels(data.getData());
            } else {
                Toast.makeText(this, R.string.you_cannot_upload_video_above_30_mb_text, Toast.LENGTH_SHORT).show();
                return;
            }
        } else if (requestCode == SharedConstants.REQUEST_CODE_PICK_SONG && resultCode == RESULT_OK && data != null) {
            SongRoot.SongItem songDummy = data.getParcelableExtra(EXTRA_SONG);
            Uri audio = data.getParcelableExtra(EXTRA_AUDIO);
            setupSong(songDummy, audio);
        } else if (requestCode == SharedConstants.REQUEST_CODE_PICK_STICKER && resultCode == RESULT_OK && data != null) {
            StickerRoot.StickerItem stickerDummy = data.getParcelableExtra(StickerPickerActivity.EXTRA_STICKER);
            downloadSticker(stickerDummy);
        } else if (requestCode == GALLERY_CODE && resultCode == RESULT_OK && null != data) {
            selectedImage = data.getData();
            RequestOptions requestOptions = new RequestOptions();
            requestOptions = requestOptions.transforms(new CenterCrop(), new RoundedCorners(16));

            Glide.with(this).load(selectedImage).apply(requestOptions).into(binding.imgProfile);
            String[] filePathColumn = {DATA};
            Cursor cursor = this.getContentResolver().query(selectedImage, filePathColumn, null, null, null);
            cursor.moveToFirst();
            int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
            picturePathAudio = cursor.getString(columnIndex);
            cursor.close();
        }
    }

    private void submitUploadReels(Uri data) {
        File copy = TempUtil.createCopy(this, data, ".mp4");

//        TrimVideo.activity(String.valueOf(data)).start(this, startForResult);
        proceedToFilter(copy);
    }

    private void submitUpload(Uri uri) {
        File copy = TempUtil.createCopy(this, uri, ".mp4");
        Intent intent = new Intent(this, TrimmerActivity.class);
        intent.putExtra(TrimmerActivity.EXTRA_VIDEO, copy.getAbsolutePath());
        startActivity(intent);
        finish();

    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    private void handleCropResult(@NonNull Intent result) {
        Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {

            selectedImage = resultUri;
            Log.d(TAG, "handleCropResult: selectedImage ===== " + selectedImage);
            picturePath = getRealPathFromURI(selectedImage);
            startActivity(new Intent(GotoLiveActivityNew.this, UploadPostActivity.class).putExtra(Const.GALLERY_PHOTO_PATH, picturePath).putExtra(Const.IS_CAPTURED, false));
            finish();

        } else {
            Toast.makeText(this, getString(R.string.toast_cannot_retrieve_cropped_image), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleCropError(@NonNull Intent result) {
        Throwable cropError = UCrop.getError(result);
        if (cropError != null) {
            Log.e("TAG", "handleCropError: ", cropError);
            Toast.makeText(this, cropError.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, getString(R.string.toast_unexpected_error), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        new Handler(Looper.getMainLooper()).postDelayed(this::initCamera, 500);
        Log.d(TAG, "onResume: selectedTabPosition -==-===== " + selectedTabPosition);
        binding.tabTablayout.setScrollPosition(selectedTabPosition, 0f, true);
        binding.liveViewpager.setCurrentItem(selectedTabPosition);
    }

    public void makeCameraSound() {
        if (player2 != null) {
            player2.release();
            player2 = null;
        }
        try {
            player2 = new MediaPlayer();
            try {
                AssetFileDescriptor afd2 = getAssets().openFd("camera_shutter.mp3");
                player2.setDataSource(afd2.getFileDescriptor(), afd2.getStartOffset(), afd2.getLength());
                player2.prepare();
                player2.start();
            } catch (IOException e) {
                Log.d(TAG, "initUI: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.d(TAG, "initUI: errrr " + e.getMessage());
        }
    }

    public void vibrateDevice() {
        Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        // Output yes if can vibrate, no otherwise
        if (v.hasVibrator()) {
            Log.d(TAG, "vibrateDevice: Can Vibrate yes");
            if (Build.VERSION.SDK_INT >= 26) {
                ((Vibrator) getSystemService(VIBRATOR_SERVICE)).vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                ((Vibrator) getSystemService(VIBRATOR_SERVICE)).vibrate(50);
            }
        } else {
            Log.d(TAG, "vibrateDevice: Can Vibrate no");
        }
    }


    private void viewModelObserver() {
        viewModel.isShowFilterSheet.observe(this, aBoolean -> {
            //Log.d(TAG, "initLister:filter sheet  " + aBoolean);
            if (aBoolean) {
                binding.lytFilters.setVisibility(View.VISIBLE);
            } else {
                binding.lytFilters.setVisibility(View.GONE);
            }
        });
        viewModel.selectedFilter.observe(this, selectedFilter -> {
            Log.d(TAG, "viewModelObserver: electedFilter.toString() ===== " + selectedFilter.getTitle());
            if (selectedFilter.getTitle().equalsIgnoreCase("None")) {
                //  Log.d(TAG, "initLister: null");
                binding.imgFilter.setImageDrawable(null);
            } else {
                if (!isFinishing()) {
                    Glide.with(this).load(FilterUtils.getDraw(selectedFilter.getTitle())).into(binding.imgFilter);
                }
            }
        });
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void goToLiveStreamActivity() {

//        if (!sessionManager.getUser().isHost()) {
//            if (!sessionManager.getUser().getLevel().getAccessibleFunction().isLiveStreaming()) {
//                new PopupBuilder(this).showSimplePopup("You are not able to Live at your level", getString(R.string.dismiss), () -> {
//                });
//                return;
//            }
//        }

        if (!sessionManager.getUser().isHost()) {
            if (!sessionManager.getUser().getEnableToLive()) {
                new PopupBuilder(this).showSimplePopup(getString(R.string.you_are_block_from_admin_to_go_live), getString(R.string.dismiss), () -> {
                });
                return;
            }
        }

        if (sessionManager.getBooleanValue("isUserKeep") || sessionManager.getBooleanValue("isHostKeep") ){
            new PopupBuilder(this).showSimplePopup(getString(R.string.you_are_currently_in_audioroom_please_exit_room_and_go_live), getString(R.string.dismiss), new PopupBuilder.OnPopupClickListner() {
                @Override
                public void onClickCountinue() {

                }
            });
            return;
        }

        customDialogClass.show();
        filter = viewModel.selectedFilter.getValue();
        if (filter != null && !filter.getTitle().isEmpty()) {
            resultFilter = filter.getTitle();
        }
        try {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("userId", sessionManager.getUser().getId());
            jsonObject.addProperty("isPublic", !isPrivate);
            jsonObject.addProperty("channel", sessionManager.getUser().getId());
            jsonObject.addProperty("filter", resultFilter);
            jsonObject.addProperty("agoraUID", 1);  // just for unique host int id

            Log.d(TAG, "goToLiveStreamActivity: =====" + jsonObject);// just for unique host int id

            Call<LiveStreamRoot> call = RetrofitBuilder.create().makelivestreamUser(jsonObject);
            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(Call<LiveStreamRoot> call, Response<LiveStreamRoot> response) {
                    if (response.code() == 200) {
                        if (response.body().isStatus()) {
                            customDialogClass.dismiss();
                            Intent intent = new Intent(GotoLiveActivityNew.this, HostPKLiveActivity.class);
                            intent.putExtra(Const.ISHOST, true);
                            intent.putExtra(Const.DATA, new Gson().toJson(response.body().getLiveUser()));
                            Log.d(TAG, "goLive====" + response.body().getLiveUser().getLiveStreamingId() );
                            Log.d(TAG, "onResponse: isCameraFacingBack  ===== " + isCameraFacingBack);
                            intent.putExtra(Const.PRIVACY, isPrivate ? "Private" : "Public");
                            intent.putExtra(Const.CAMERAFACING, isCameraFacingBack);
                            startActivity(intent);
                            finish();
                        }
                    }
                }

                @Override
                public void onFailure(Call<LiveStreamRoot> call, Throwable t) {
                    Log.d(TAG, "onFailure: " + t.getMessage());
                    customDialogClass.dismiss();
                }
            });


        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void switchCamera() {
        if (mCamera.isTakingVideo()) {
            Toast.makeText(this, R.string.recorder_error_in_progress, Toast.LENGTH_SHORT).show();
        } else {
            mCamera.toggleFacing();
            Log.d(TAG, "switchCamera: mCamera.getFacing() ===  " + mCamera.getFacing());
            isCameraFacingBack = mCamera.getFacing() == Facing.BACK;
        }
    }

    private void setupSong(@Nullable SongRoot.SongItem songDummy, Uri file) {
        mMediaPlayer = MediaPlayer.create(this, file);
        mMediaPlayer.setOnCompletionListener(mp -> mMediaPlayer = null);
        TextView sound = findViewById(R.id.sound);
        if (songDummy != null) {
            sound.setText(songDummy.getTitle());
            mModel.song = songDummy.getId();
        } else {
            sound.setText(getString(R.string.audio_from_clip));
        }

        mModel.audio = file;
    }

    private void commitRecordings(@NonNull List<RecorderActivity.RecordSegment> segments, @Nullable Uri audio) {
        timeInSeconds = 0;
        new ReelsCommitTask(audio, segments).execute();

//        customDialogClass.show();
//
//        List<String> videos = new ArrayList<>();
//        for (RecorderActivity.RecordSegment segment : segments) {
//            videos.add(segment.file);
//        }
//
//        File merged = TempUtil.createNewFile(this, ".mp4");
//        Data data = new Data.Builder().putStringArray(MergeVideosWorker2.KEY_INPUTS, videos.toArray(new String[0])).putString(MergeVideosWorker2.KEY_OUTPUT, merged.getAbsolutePath()).build();
//        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(MergeVideosWorker2.class).setInputData(data).build();
//        WorkManager wm = WorkManager.getInstance(this);
//        wm.enqueue(request);
//        wm.getWorkInfoByIdLiveData(request.getId()).observe(this, info -> {
//            boolean ended = info.getState() == WorkInfo.State.CANCELLED || info.getState() == WorkInfo.State.FAILED || info.getState() == WorkInfo.State.SUCCEEDED;
//            if (ended) {
//                customDialogClass.dismiss();
//            }
//
//            if (info.getState() == WorkInfo.State.SUCCEEDED) {
//                if (audio != null) {
//
//                    proceedToVolume(merged, new File(audio.getPath()));
//                } else {
//                    proceedToFilter(merged);
//                }
//            }
//        });


    }

    @SuppressLint("SetTextI18n")
    private void startTimer() {
        View countdown = findViewById(R.id.countdown);
        TextView count = findViewById(R.id.count);
        count.setText(null);
        Slider selection = findViewById(R.id.selection);
        long duration = (long) selection.getValue();
        CountDownTimer timer = new CountDownTimer(3000, 1000) {

            @Override
            public void onTick(long remaining) {
                mHandler.post(() -> count.setText(TimeUnit.MILLISECONDS.toSeconds(remaining) + 1 + ""));
            }

            @Override
            public void onFinish() {
                mHandler.post(() -> countdown.setVisibility(View.GONE));
                startRecording();
                mHandler.postDelayed(mStopper, duration);
            }
        };
        countdown.setOnClickListener(v -> {
            timer.cancel();
            countdown.setVisibility(View.GONE);
        });
        countdown.setVisibility(View.VISIBLE);
        timer.start();
    }

    private void applyPreviewFilter(VideoFilter filter) {
        switch (filter) {
            case BRIGHTNESS: {
                BrightnessFilter glf = (BrightnessFilter) Filters.BRIGHTNESS.newInstance();
                glf.setBrightness(1.2f);
                mCamera.setFilter(glf);
                break;
            }
            case EXPOSURE:
                mCamera.setFilter(new ExposureFilter());
                break;
            case GAMMA: {
                GammaFilter glf = (GammaFilter) Filters.GAMMA.newInstance();
                glf.setGamma(2);
                mCamera.setFilter(glf);
                break;
            }
            case GRAYSCALE:
                mCamera.setFilter(Filters.GRAYSCALE.newInstance());
                break;
            case HAZE: {
                HazeFilter glf = new HazeFilter();
                glf.setSlope(-0.5f);
                mCamera.setFilter(glf);
                break;
            }
            case INVERT:
                mCamera.setFilter(Filters.INVERT_COLORS.newInstance());
                break;
            case MONOCHROME:
                mCamera.setFilter(new MonochromeFilter());
                break;
            case PIXELATED: {
                PixelatedFilter glf = new PixelatedFilter();
                glf.setPixel(5);
                mCamera.setFilter(glf);
                break;
            }
            case POSTERIZE:
                mCamera.setFilter(Filters.POSTERIZE.newInstance());
                break;
            case SEPIA:
                mCamera.setFilter(Filters.SEPIA.newInstance());
                break;
            case SHARP: {
                SharpnessFilter glf = (SharpnessFilter) Filters.SHARPNESS.newInstance();
                glf.setSharpness(0.25f);
                mCamera.setFilter(glf);
                break;
            }
            case SOLARIZE:
                mCamera.setFilter(new SolarizeFilter());
                break;
            case VIGNETTE:
                mCamera.setFilter(Filters.VIGNETTE.newInstance());
                break;
            default:
                mCamera.setFilter(Filters.NONE.newInstance());
                break;
        }
    }

    private void stopRecording() {
        Log.d(TAG, "stopRecording: ");
        mCamera.stopVideo();
    }

    private void processCurrentRecording() {
        if (mModel.video != null) {
            long duration = 0;
            try {
                duration = VideoUtil.getDuration(this, Uri.fromFile(mModel.video));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (mModel.speed != 1) {
                applyVideoSpeed(mModel.video, mModel.speed, duration);
            } else {
                RecorderActivity.RecordSegment segment = new RecorderActivity.RecordSegment();
                segment.file = mModel.video.getAbsolutePath();
                segment.duration = duration;
                mModel.segments.add(segment);
            }
        }
        mModel.video = null;
    }

    private void applyVideoSpeed(File file, float speed, long duration) {
        File output = TempUtil.createNewFile(this, ".mp4");

        customDialogClass.show();

        Data data = new Data.Builder().putString(VideoSpeedWorker2.KEY_INPUT, file.getAbsolutePath()).putString(VideoSpeedWorker2.KEY_OUTPUT, output.getAbsolutePath()).putFloat(VideoSpeedWorker2.KEY_SPEED, speed).build();
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(VideoSpeedWorker2.class).setInputData(data).build();
        WorkManager wm = WorkManager.getInstance(this);
        wm.enqueue(request);
        wm.getWorkInfoByIdLiveData(request.getId()).observe(this, info -> {
            boolean ended = info.getState() == WorkInfo.State.CANCELLED || info.getState() == WorkInfo.State.FAILED || info.getState() == WorkInfo.State.SUCCEEDED;
            if (ended) {
                customDialogClass.dismiss();
            }

            if (info.getState() == WorkInfo.State.SUCCEEDED) {
                RecorderActivity.RecordSegment segment = new RecorderActivity.RecordSegment();
                segment.file = output.getAbsolutePath();
                segment.duration = duration;
                mModel.segments.add(segment);
            }
        });

    }

    private void toggleVisibility(boolean show) {
        if (!getResources().getBoolean(R.bool.clutter_free_recording_enabled)) {
            return;
        }

        View top = findViewById(R.id.top);
        AnimationUtil.toggleVisibilityToTop(top, show);
        View right = findViewById(R.id.right);
        AnimationUtil.toggleVisibilityToLeft(right, show);
        View upload = findViewById(R.id.upload);
        AnimationUtil.toggleVisibilityToBottom(upload, show);
        View done = findViewById(R.id.done);
        AnimationUtil.toggleVisibilityToBottom(done, show);

    }

    private void startRecording() {
        Log.d(TAG, "startRecording: ");
        long recorded = mModel.recorded();
        if (recorded >= SharedConstants.MAX_DURATION) {
            Toast.makeText(GotoLiveActivityNew.this, R.string.recorder_error_maxed_out, Toast.LENGTH_SHORT).show();
        } else {
            mModel.video = TempUtil.createNewFile(this, ".mp4");
            mCamera.takeVideoSnapshot(mModel.video, (int) (SharedConstants.MAX_DURATION - recorded));
        }
    }

    private void proceedToFilter(File video) {
        Log.d(TAG, "Proceeding to filter screen with " + video);
        Intent intent = new Intent(this, FilterActivity.class);
        intent.putExtra(FilterActivity.EXTRA_SONG, mModel.song);
        intent.putExtra(FilterActivity.EXTRA_VIDEO, video.getAbsolutePath());
        startActivity(intent);
        finish();
    }

    private void proceedToVolume(File video, File audio) {
        Log.v(TAG, "Proceeding to volume screen with " + video + "; " + audio);
        Intent intent = new Intent(this, VolumeActivity.class);
        intent.putExtra(VolumeActivity.EXTRA_SONG, mModel.song);
        intent.putExtra(VolumeActivity.EXTRA_VIDEO, video.getAbsolutePath());
        intent.putExtra(VolumeActivity.EXTRA_AUDIO, audio.getAbsolutePath());
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mMediaPlayer != null) {
            if (mMediaPlayer.isPlaying()) {
                mMediaPlayer.stop();
            }

            mMediaPlayer.release();
            mMediaPlayer = null;
        }

        for (RecorderActivity.RecordSegment segment : mModel.segments) {
            File file = new File(segment.file);
            if (!file.delete()) {
                Log.v(TAG, "Could not delete record segment file: " + file);
            }
        }


    }

    private void downloadSticker(StickerRoot.StickerItem stickerDummy) {
        File stickers = new File(getFilesDir(), "stickers");
        if (!stickers.exists() && !stickers.mkdirs()) {
            Log.w(TAG, "Could not create directory at " + stickers);
        }

        String extension = stickerDummy.getSticker().substring(stickerDummy.getSticker().lastIndexOf(".") + 1);
        File image = new File(stickers, stickerDummy.getId() + extension);
        if (image.exists()) {
            addSticker(image);
            return;
        }

        CustomDialogClass progress = new CustomDialogClass(this, R.style.customStyle);
        progress.setCancelable(false);
        progress.show();
        Data input = new Data.Builder().putString(FileDownloadWorker.KEY_INPUT, stickerDummy.getSticker()).putString(FileDownloadWorker.KEY_OUTPUT, image.getAbsolutePath()).build();
        WorkRequest request = new OneTimeWorkRequest.Builder(FileDownloadWorker.class).setInputData(input).build();
        WorkManager wm = WorkManager.getInstance(this);
        wm.enqueue(request);
        wm.getWorkInfoByIdLiveData(request.getId()).observe(this, info -> {
            boolean ended = info.getState() == WorkInfo.State.CANCELLED || info.getState() == WorkInfo.State.FAILED || info.getState() == WorkInfo.State.SUCCEEDED;
            if (ended) {
                progress.dismiss();
            }

            if (info.getState() == WorkInfo.State.SUCCEEDED) {
                addSticker(image);
            }
        });
    }

    private void initReels() {
        mModel = new ViewModelProvider(this).get(RecorderActivity.RecorderActivityViewModel.class);
        SongRoot.SongItem songDummy = getIntent().getParcelableExtra(EXTRA_SONG);
        Uri audio = getIntent().getParcelableExtra(EXTRA_AUDIO);
        if (audio != null) {
            setupSong(songDummy, audio);
        }

        binding.done.setOnClickListener(view -> {
            if (mCamera.isTakingVideo()) {
                Toast.makeText(this, R.string.recorder_error_in_progress, Toast.LENGTH_SHORT).show();
            } else if (mModel.segments.isEmpty()) {
                Toast.makeText(this, R.string.recorder_error_no_clips, Toast.LENGTH_SHORT).show();
            } else {
                commitRecordings(mModel.segments, mModel.audio);
            }
        });
        binding.flip.setOnClickListener(view -> {
            switchCamera();
        });
        binding.flash.setOnClickListener(view -> {
            if (mCamera.isTakingVideo()) {
                Toast.makeText(this, R.string.recorder_error_in_progress, Toast.LENGTH_SHORT).show();
            } else {
                mCamera.setFlash(mCamera.getFlash() == Flash.OFF ? Flash.TORCH : Flash.OFF);
            }
        });
        SegmentedGroup speeds = findViewById(R.id.speeds);
        View speed = findViewById(R.id.speed);
        speed.setOnClickListener(view -> {
            if (mCamera.isTakingVideo()) {
                Toast.makeText(this, R.string.recorder_error_in_progress, Toast.LENGTH_SHORT).show();
            } else {
                speeds.setVisibility(speeds.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
            }
        });
        speed.setVisibility(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? View.VISIBLE : View.GONE);
        RadioButton speed05x = findViewById(R.id.speed05x);
        RadioButton speed075x = findViewById(R.id.speed075x);
        RadioButton speed1x = findViewById(R.id.speed1x);
        RadioButton speed15x = findViewById(R.id.speed15x);
        RadioButton speed2x = findViewById(R.id.speed2x);
        speed05x.setChecked(mModel.speed == .5f);
        speed075x.setChecked(mModel.speed == .75f);
        speed1x.setChecked(mModel.speed == 1);
        speed15x.setChecked(mModel.speed == 1.5f);
        speed2x.setChecked(mModel.speed == 2);
        speeds.setOnCheckedChangeListener((group, checked) -> {
            float factor = 1;
            if (checked != R.id.speed05x) {
                speed05x.setChecked(false);
            } else {
                factor = .5f;
            }

            if (checked != R.id.speed075x) {
                speed075x.setChecked(false);
            } else {
                factor = .75f;
            }

            if (checked != R.id.speed1x) {
                speed1x.setChecked(false);
            }

            if (checked != R.id.speed15x) {
                speed15x.setChecked(false);
            } else {
                factor = 1.5f;
            }

            if (checked != R.id.speed2x) {
                speed2x.setChecked(false);
            } else {
                factor = 2;
            }

            mModel.speed = factor;
        });
        RecyclerView filters = findViewById(R.id.filters);
        findViewById(R.id.filter).setOnClickListener(view -> {
            if (mCamera.isTakingVideo()) {
                Toast.makeText(this, R.string.recorder_error_in_progress, Toast.LENGTH_SHORT).show();
            } else if (filters.getVisibility() == View.VISIBLE) {
                filters.setAdapter(null);
                filters.setVisibility(View.GONE);
            } else {
                customDialogClass.show();
                mCamera.takePictureSnapshot();
            }
        });
//        TurboImageView stickers = findViewById(R.id.stickerTurbo);
//        mCamera.setOnTouchListener((v, event) -> stickers.dispatchTouchEvent(event));
        View remove = findViewById(R.id.remove);
        remove.setOnClickListener(v -> {
//            stickers.removeSelectedObject();
//            if (stickers.getObjectCount() <= 0) {
//                remove.setVisibility(View.GONE);
//            }
        });

        View sticker = findViewById(R.id.sticker);
        sticker.setVisibility(getResources().getBoolean(R.bool.stickers_enabled) ? View.VISIBLE : View.GONE);


        View sheet = findViewById(R.id.timer_sheet);
        BottomSheetBehavior<View> bsb = BottomSheetBehavior.from(sheet);
        ImageView close = sheet.findViewById(R.id.btnClose);
        close.setOnClickListener(view -> bsb.setState(BottomSheetBehavior.STATE_COLLAPSED));


        ImageView start = sheet.findViewById(R.id.btnDone);
        start.setOnClickListener(view -> {
            bsb.setState(BottomSheetBehavior.STATE_COLLAPSED);
            startTimer();
        });
        findViewById(R.id.timer).setOnClickListener(view -> {
            if (mCamera.isTakingVideo()) {
                Toast.makeText(this, R.string.recorder_error_in_progress, Toast.LENGTH_SHORT).show();
            } else {
                bsb.setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        TextView maximum = findViewById(R.id.maximum);
        View sound = findViewById(R.id.sound);
        sound.setOnClickListener(view -> {
            if (mModel.segments.isEmpty()) {
                Intent intent = new Intent(this, SongPickerActivity.class);
                startActivityForResult(intent, SharedConstants.REQUEST_CODE_PICK_SONG);
            } else if (mModel.audio == null) {
                Toast.makeText(this, R.string.message_song_select, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.message_song_change, Toast.LENGTH_SHORT).show();
            }
        });
        Slider selection = findViewById(R.id.selection);
        selection.setLabelFormatter(value -> TextFormatUtil.toMMSS((long) value));


        View upload = findViewById(R.id.upload);
        upload.setOnClickListener(view -> {
            String[] permissions = new String[0];
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                permissions = new String[]{Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO, Manifest.permission.READ_MEDIA_AUDIO,};
            } else {
                permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE,};
            }
            if (EasyPermissions.hasPermissions(GotoLiveActivityNew.this, permissions)) {
                chooseVideoForUpload();
            } else {
                Toast.makeText(this, R.string.you_need_storage_permission, Toast.LENGTH_SHORT).show();
                EasyPermissions.requestPermissions(this, getString(R.string.permission_rationale_upload), SharedConstants.REQUEST_CODE_PERMISSIONS_UPLOAD, permissions);
            }
        });
        bsb.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {

            @Override
            public void onSlide(@NonNull View v, float offset) {
            }

            @Override
            public void onStateChanged(@NonNull View v, int state) {
                if (state == BottomSheetBehavior.STATE_EXPANDED) {
                    long max;
                    max = SharedConstants.MAX_DURATION - mModel.recorded();
                    max = TimeUnit.MILLISECONDS.toSeconds(max);
                    max = TimeUnit.SECONDS.toMillis(max);
                    selection.setValue(0);
                    selection.setValueTo(max);
                    selection.setValue(max);
                    maximum.setText(TextFormatUtil.toMMSS(max));
                }
            }
        });
        SegmentedProgressBar segments = findViewById(R.id.segments);
        segments.enableAutoProgressView(SharedConstants.MAX_DURATION);
        segments.setDividerColor(Color.BLACK);
        segments.setDividerEnabled(true);
        segments.setDividerWidth(2f);
        segments.setListener(l -> { /* eaten */ });
        segments.setShader(new int[]{ContextCompat.getColor(this, R.color.purple), ContextCompat.getColor(this, R.color.pink),});
        mCamera.addCameraListener(new CameraListener() {

            @Override
            public void onPictureTaken(@NonNull PictureResult result) {
                super.onPictureTaken(result);
                result.toBitmap(bitmap -> {
                    if (bitmap != null) {
                        Bitmap square = BitmapUtil.getSquareThumbnail(bitmap, 250);
                        bitmap.recycle();
                        Bitmap rounded = BitmapUtil.addRoundCorners(square, 10);
                        square.recycle();
                        FilterAdapter adapter = new FilterAdapter(GotoLiveActivityNew.this, rounded);
                        adapter.setListener(GotoLiveActivityNew.this::applyPreviewFilter);
                        RecyclerView filters = findViewById(R.id.filters);
                        filters.setAdapter(adapter);
                        filters.setVisibility(View.VISIBLE);
                    }

                    customDialogClass.dismiss();
                });
            }

            @Override
            public void onVideoRecordingEnd() {
                Log.v(TAG, "Video recording has ended.");
                segments.pause();
                segments.addDivider();
                mHandler.removeCallbacks(mStopper);
                mHandler.postDelayed(() -> processCurrentRecording(), 500);
                if (mMediaPlayer != null) {
                    mMediaPlayer.pause();
                }//

                mPulse.stop();
                binding.record.setSelected(false);
                toggleVisibility(true);
            }

            @Override
            public void onVideoRecordingStart() {
                Log.v(TAG, "Video recording has started.");
                segments.resume();
                if (mMediaPlayer != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        float speed = 1f;
                        if (mModel.speed == .5f) {
                            speed = 2f;
                        } else if (mModel.speed == .75f) {
                            speed = 1.5f;
                        } else if (mModel.speed == 1.5f) {
                            speed = .75f;
                        } else if (mModel.speed == 2f) {
                            speed = .5f;
                        }

                        PlaybackParams params = new PlaybackParams();
                        params.setSpeed(speed);
                        mMediaPlayer.setPlaybackParams(params);
                    }

                    mMediaPlayer.start();
                }

                mPulse = YoYo.with(Techniques.Pulse).repeat(YoYo.INFINITE).playOn(binding.record);
                binding.record.setSelected(true);
                toggleVisibility(false);
            }
        });

        binding.record.setOnClickListener(view -> {
            if (mCamera.isTakingVideo()) {
                stopRecording();
                binding.tabTablayout.setVisibility(View.VISIBLE);
            } else {
                filters.setVisibility(View.GONE);
                speeds.setVisibility(View.GONE);
                binding.tabTablayout.setVisibility(View.GONE);
//                stickers.deselectAll();
                startRecording();
            }
        });
    }

    private void addSticker(File file) {
//        TurboImageView stickers = findViewById(R.id.stickerTurbo);
//        stickers.addObject(this, BitmapFactory.decodeFile(file.getAbsolutePath()));

        View remove = findViewById(R.id.remove);
        remove.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onPause() {
        super.onPause();
        selectedTabPosition = binding.tabTablayout.getSelectedTabPosition();
        Log.d(TAG, "onPause: selectedTabPosition  === " + selectedTabPosition);
        Log.d(TAG, "onPause: binding.tabTablayout.getSelectedTabPosition()  === " + binding.tabTablayout.getSelectedTabPosition());
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    public class ReelsCommitTask extends AsyncTask<Void, Void, Boolean> {

        private static final String TAG = "ReelsCommitTask";

        private Uri audio;
        private List<RecorderActivity.RecordSegment> segments;
        private File merged;

        public ReelsCommitTask(@Nullable Uri audio, List<RecorderActivity.RecordSegment> segments) {
            this.audio = audio;
            this.segments = segments;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            customDialogClass.show();
            merged = TempUtil.createNewFile(GotoLiveActivityNew.this, ".mp4");
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            List<String> videos = new ArrayList<>();
            for (RecorderActivity.RecordSegment segment : segments) {
                videos.add(segment.file);
            }

            String[] paths = videos.toArray(new String[0]);
            File output = new File(merged.getAbsolutePath());
            File[] files = new File[paths.length];
            for (int i = 0; i < paths.length; i++) {
                files[i] = new File(paths[i]);
            }

            try {
                TranscoderOptions.Builder transcoder = Transcoder.into(output.getAbsolutePath());
                for (File input : files) {
                    transcoder.addDataSource(VideoUtil.createDataSource(GotoLiveActivityNew.this, input.getAbsolutePath()));
                }

                DefaultVideoStrategy strategy = new DefaultVideoStrategy.Builder(new AtMostResizer(Integer.MAX_VALUE)).build();
                transcoder.setVideoTrackStrategy(strategy);

                transcoder.setListener(new TranscoderListener() {

                    @Override
                    public void onTranscodeProgress(double progress) {
                        // You can update progress here if needed
                    }

                    @Override
                    public void onTranscodeCompleted(int code) {
                        Log.d(TAG, "Merging video files has finished.");
                        for (File input : files) {
                            if (!input.delete()) {
                                Log.w(TAG, "Could not delete input file: " + input);
                            }
                        }
                    }

                    @Override
                    public void onTranscodeCanceled() {
                        Log.d(TAG, "Merging video files was cancelled.");
                        if (!output.delete()) {
                            Log.w(TAG, "Could not delete failed output file: " + output);
                        }
                    }

                    @Override
                    public void onTranscodeFailed(@NonNull Throwable e) {
                        Log.e(TAG, "Merging video files failed with error.", e);
                        if (!output.delete()) {
                            Log.w(TAG, "Could not delete failed output file: " + output);
                        }
                    }
                });

                transcoder.transcode().get();
                return true;

            } catch (Exception e) {
                Log.e(TAG, "Transcoding failed", e);
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            super.onPostExecute(success);
            if (success) {
                if (audio != null) {
                    proceedToVolume(merged, new File(Objects.requireNonNull(audio.getPath())));
                } else {
                    proceedToFilter(merged);
                }
            } else {
                // Handle failure case here
                Log.e(TAG, "Merging video files failed.");
            }
            customDialogClass.dismiss();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQ_ID) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                initCamera(); // This ensures mCamera is available for the second click
                Toast.makeText(this, "Permission granted. Please tap again to take a picture.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permission denied. Cannot take picture.", Toast.LENGTH_SHORT).show();
            }
        }
    }

}
