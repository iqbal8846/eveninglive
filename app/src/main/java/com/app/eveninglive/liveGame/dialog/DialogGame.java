package com.app.eveninglive.liveGame.dialog;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.widget.FrameLayout;

import androidx.databinding.DataBindingUtil;

import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.databinding.DialogGameBinding;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

public class DialogGame {
    private static final String TAG = "DialogGame";
    DialogGameBinding binding;
    SessionManager sessionManager;

    @SuppressLint("SetJavaScriptEnabled")
    public DialogGame(Context context, String gameUrl,OnDialogDismissListener onDialogDismissListener) {
        if (context != null) {
            BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(context, R.style.CustomBottomSheetDialogTheme);
            sessionManager = new SessionManager(context);
            if (bottomSheetDialog.getWindow() != null) {
                bottomSheetDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            
            bottomSheetDialog.setOnShowListener(dialog -> {
                BottomSheetDialog d = (BottomSheetDialog) dialog;
                FrameLayout bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                if (bottomSheet != null) {
                    BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                }
            });

            binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.dialog_game, null, false);
            bottomSheetDialog.setContentView(binding.getRoot());
            
            binding.loader.setVisibility(View.VISIBLE);
            binding.webViewGame.setWebViewClient(new WebViewClient());
            binding.webViewGame.loadUrl(gameUrl + "?id=" + sessionManager.getUser().getId());
            binding.webViewGame.getSettings().setJavaScriptEnabled(true);
            binding.webViewGame.getSettings().setDomStorageEnabled(true);
            binding.webViewGame.setBackgroundColor(Color.TRANSPARENT);
            WebView.setWebContentsDebuggingEnabled(true);
            
            bottomSheetDialog.show();
            
            binding.closeBtn.setOnClickListener(v -> {
                bottomSheetDialog.dismiss();
                onDialogDismissListener.onDismiss();
            });
            
            bottomSheetDialog.setOnDismissListener(dialog -> onDialogDismissListener.onDismiss());
        }

    }

    public class WebViewClient extends android.webkit.WebViewClient {
        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            view.loadUrl(url);
            return true;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            binding.loader.setVisibility(View.GONE);
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            super.onReceivedError(view, request, error);
            Log.d(TAG, "onReceivedError: " + error.getErrorCode());
        }

        @Override
        public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
            Log.d(TAG, "onRenderProcessGone: " + detail.toString());
            return super.onRenderProcessGone(view, detail);
        }
    }

    public interface OnDialogDismissListener {

        void onDismiss();

    }

}
