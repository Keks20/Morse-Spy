package com.example.morzeovspijun;

import android.content.Context;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.View;

public class MorsePlayer {

    // jedan neprekidan ton, traje koliko mu se zada u startTone
    private static final int TONE = ToneGenerator.TONE_SUP_DIAL;
    private static final int TONE_VOLUME = 80;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Vibrator vibrator;
    private ToneGenerator toneGenerator;
    private View flashView;
    private final CameraManager cameraManager;
    private String torchCameraId;
    private boolean torchOn = false;

    public MorsePlayer(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vibratorManager = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            vibrator = vibratorManager.getDefaultVibrator();
        } else {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        }
        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, TONE_VOLUME);
        } catch (RuntimeException e) {
            // na nekim uređajima zvuk ne može da se pokrene, tada igra ide bez zvuka
            toneGenerator = null;
        }
        cameraManager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
        torchCameraId = findTorchCamera();
    }

    // prva kamera koja ima blic, ili null ako ga telefon nema
    private String findTorchCamera() {
        if (cameraManager == null) {
            return null;
        }
        try {
            for (String id : cameraManager.getCameraIdList()) {
                CameraCharacteristics characteristics = cameraManager.getCameraCharacteristics(id);
                Boolean hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (hasFlash != null && hasFlash) {
                    return id;
                }
            }
        } catch (CameraAccessException e) {
            // bez blica igra radi dalje
        }
        return null;
    }

    public void playVibration(long[] timings, Runnable onFinished) {
        if (vibrator != null && vibrator.hasVibrator() && timings.length > 0) {
            // kao alarm, jer telefon vibraciju bez namene tretira kao dodir i utiša je
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                VibrationEffect effect = VibrationEffect.createWaveform(timings, -1);
                vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM));
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                VibrationEffect effect = VibrationEffect.createWaveform(timings, -1);
                AudioAttributes attributes = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build();
                vibrator.vibrate(effect, attributes);
            } else {
                vibrator.vibrate(timings, -1);
            }
        }
        finishAfter(timings, onFinished);
    }

    public void playSound(long[] timings, Runnable onFinished) {
        long time = 0;
        for (int i = 0; i < timings.length; i++) {
            time += timings[i];
            // neparni članovi niza su signali
            if (i % 2 == 1 && toneGenerator != null) {
                final int duration = (int) timings[i];
                handler.postDelayed(() -> toneGenerator.startTone(TONE, duration), time - duration);
            }
        }
        finishAfter(timings, onFinished);
    }

    public void playScreen(long[] timings, View flashView, Runnable onFinished) {
        this.flashView = flashView;
        long time = 0;
        for (int i = 0; i < timings.length; i++) {
            time += timings[i];
            if (i % 2 == 1) {
                handler.postDelayed(() -> flashView.setBackgroundResource(R.drawable.flash_on), time - timings[i]);
                handler.postDelayed(() -> flashView.setBackgroundResource(R.drawable.flash_off), time);
            }
        }
        finishAfter(timings, onFinished);
    }

    public void playTorch(long[] timings, Runnable onFinished) {
        long time = 0;
        for (int i = 0; i < timings.length; i++) {
            time += timings[i];
            if (i % 2 == 1) {
                handler.postDelayed(() -> setTorch(true), time - timings[i]);
                handler.postDelayed(() -> setTorch(false), time);
            }
        }
        finishAfter(timings, onFinished);
    }

    private void setTorch(boolean on) {
        if (torchCameraId == null) {
            return;
        }
        try {
            cameraManager.setTorchMode(torchCameraId, on);
            torchOn = on;
        } catch (CameraAccessException e) {
            // kamera je zauzeta ili nedostupna, signal se preskače
        }
    }

    // ton traje dok se ne pozove stopTone, za kucanje na ekranu Pošalji
    public void startTone() {
        if (toneGenerator != null) {
            toneGenerator.startTone(TONE);
        }
    }

    public void stopTone() {
        if (toneGenerator != null) {
            toneGenerator.stopTone();
        }
    }

    public void stop() {
        handler.removeCallbacksAndMessages(null);
        if (vibrator != null) {
            vibrator.cancel();
        }
        if (toneGenerator != null) {
            toneGenerator.stopTone();
        }
        if (flashView != null) {
            flashView.setBackgroundResource(R.drawable.flash_off);
        }
        if (torchOn) {
            setTorch(false);
        }
    }

    public void release() {
        stop();
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
    }

    private void finishAfter(long[] timings, Runnable onFinished) {
        long total = 0;
        for (long t : timings) {
            total += t;
        }
        handler.postDelayed(() -> {
            if (onFinished != null) {
                onFinished.run();
            }
        }, total);
    }
}
