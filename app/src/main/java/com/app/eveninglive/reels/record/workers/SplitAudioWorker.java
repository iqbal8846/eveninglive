package com.app.eveninglive.reels.record.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;




import java.io.File;

public class SplitAudioWorker extends Worker {

    public static final String KEY_INPUT = "input";
    public static final String KEY_OUTPUT = "output";
    private static final String TAG = "SplitAudioWorker";

    public SplitAudioWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    @SuppressWarnings("ConstantConditions")
    public Result doWork() {
        File input = new File(getInputData().getString(KEY_INPUT));
        File output = new File(getInputData().getString(KEY_OUTPUT));
        boolean success = doActualWork(input, output);
        if (!success && !output.delete()) {
            Log.w(TAG, "Could not delete failed output file: " + output);
        }

        return success ? Result.success() : Result.failure();
    }

    int code;

    private boolean doActualWork(File input, File output) {
//        FFmpegKit.executeAsync(
//                "-i" + input.getAbsolutePath() + "-map" + "a" + output.getAbsolutePath(), new FFmpegSessionCompleteCallback() {
//                    @Override
//                    public void apply(FFmpegSession session) {
//                        code = session.getReturnCode().getValue();
//                    }
//                }
//        );
        return code == 0;
    }
}
