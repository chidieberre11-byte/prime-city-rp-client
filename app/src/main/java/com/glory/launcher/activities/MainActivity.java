package com.glory.launcher.activities;
import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.glory.Config;
import com.glory.Utils;
import com.glory.game.BuildConfig;
import com.glory.game.R;
import com.glory.launcher.dialogs.DiagDialog;
import com.glory.launcher.network.Links;
import com.glory.launcher.network.ManifestManager;
import com.glory.launcher.network.model.LauncherManifest;
import com.glory.launcher.util.GameLaunchHelper;
import com.glory.launcher.util.NicknameHelper;
import java.io.File;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import es.dmoral.toasty.Toasty;
public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    public enum GameDataStatus { COMPLETE, INCOMPLETE, MISSING }
    private TextView tvNickname;
    private View layoutNickname;
    private ImageButton btnEditNickname;
    private View btnSettings;
    private ImageButton btnSocialTelegram;
    private ImageButton btnSocialInstagram;
    private ImageButton btnSocialDiscord;
    private ImageButton btnSocialWebsite;
    private View cardGameData;
    private ImageView ivStatusIcon;
    private TextView tvStatusDesc;
    private Button btnDownloadData;
    private View btnPlay;
    private View btnCoinShop;
    private TextView tvServerStatus;
    private boolean doubleBackToExitPressedOnce = false;
    private final Handler handler = new Handler();
    private final ExecutorService dataCheckExecutor = Executors.newSingleThreadExecutor();
    private volatile GameDataStatus cachedStatus = GameDataStatus.MISSING;
    private volatile boolean cachedIsInterrupted = false;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initViews(); setupClickListeners(); checkStoragePermission();
    }
    @Override protected void onResume() {
        super.onResume(); refreshNickname(); refreshGameDataStatusAsync(); checkManifestAndUpdate(); checkServerStatus();
    }
    private void initViews() {
        tvNickname = findViewById(R.id.tv_nickname);
        layoutNickname = findViewById(R.id.layout_nickname);
        btnEditNickname = findViewById(R.id.btn_edit_nickname);
        btnSettings = findViewById(R.id.btn_settings);
        btnSocialTelegram = findViewById(R.id.btn_social_telegram);
        btnSocialInstagram = findViewById(R.id.btn_social_soroush);
        btnSocialDiscord = findViewById(R.id.btn_social_aparat);
        btnSocialWebsite = findViewById(R.id.btn_social_website);
        cardGameData = findViewById(R.id.card_game_data);
        ivStatusIcon = findViewById(R.id.iv_status_icon);
        tvStatusDesc = findViewById(R.id.tv_status_desc);
        btnDownloadData = findViewById(R.id.btn_download_data);
        btnPlay = findViewById(R.id.btn_play);
        btnCoinShop = findViewById(R.id.btn_coin_shop);
        tvServerStatus = findViewById(R.id.tv_server_status);
    }
    private void setupClickListeners() {
        View.OnClickListener editNickListener = v -> NicknameHelper.showEditNicknameDialog(MainActivity.this, n -> { if (tvNickname != null) tvNickname.setText(n); });
        if (layoutNickname != null) layoutNickname.setOnClickListener(editNickListener);
        if (btnEditNickname != null) btnEditNickname.setOnClickListener(editNickListener);
        View.OnTouchListener diagTouchListener = new View.OnTouchListener() {
            private final Handler h = new Handler(Looper.getMainLooper());
            private final Runnable r = () -> DiagDialog.show(MainActivity.this);
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) h.postDelayed(r, 3000);
                else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) h.removeCallbacks(r);
                return false;
            }
        };
        if (cardGameData != null) cardGameData.setOnTouchListener(diagTouchListener);
        if (tvStatusDesc != null) tvStatusDesc.setOnTouchListener(diagTouchListener);
        if (btnSettings != null) btnSettings.setOnClickListener(v -> openSettings());
        if (btnSocialTelegram != null) btnSocialTelegram.setOnClickListener(v -> openUrl(Links.TELEGRAM_CHANNEL));
        if (btnSocialInstagram != null) btnSocialInstagram.setOnClickListener(v -> openUrl(Links.IG));
        if (btnSocialDiscord != null) btnSocialDiscord.setOnClickListener(v -> openUrl(Links.DISCORD));
        if (btnSocialWebsite != null) btnSocialWebsite.setOnClickListener(v -> openUrl(Links.SITE));
        if (btnDownloadData != null) btnDownloadData.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, DataDownloadActivity.class)));
        if (cardGameData != null) cardGameData.setOnClickListener(v -> {
            if (cachedStatus == GameDataStatus.MISSING || cachedStatus == GameDataStatus.INCOMPLETE)
                startActivity(new Intent(MainActivity.this, DataDownloadActivity.class));
        });
        if (btnPlay != null) btnPlay.setOnClickListener(v -> onPlayClicked());
        if (btnCoinShop != null) btnCoinShop.setOnClickListener(v ->
            Toasty.info(this, "Coin Shop Coming Soon", Toast.LENGTH_LONG).show());
    }
    private void checkServerStatus() {
        if (tvServerStatus == null) return;
        tvServerStatus.setText("● CHECKING...");
        tvServerStatus.setTextColor(Color.parseColor("#FFD700"));
        new Thread(() -> {
            boolean online = false;
            DatagramSocket socket = null;
            try {
                InetAddress addr = InetAddress.getByName(Links.SERVER_IP);
                byte[] ip = addr.getAddress();
                int port = Links.SERVER_PORT;
                if (ip.length == 4) {
                    byte[] packet = new byte[11];
                    packet[0] = 'S'; packet[1] = 'A'; packet[2] = 'M'; packet[3] = 'P';
                    packet[4] = ip[0]; packet[5] = ip[1]; packet[6] = ip[2]; packet[7] = ip[3];
                    packet[8] = (byte) (port & 0xFF);
                    packet[9] = (byte) ((port >> 8) & 0xFF);
                    packet[10] = 'i';
                    socket = new DatagramSocket();
                    socket.setSoTimeout(2500);
                    socket.send(new DatagramPacket(packet, packet.length, addr, port));
                    byte[] buf = new byte[512];
                    socket.receive(new DatagramPacket(buf, buf.length));
                    online = true;
                }
            } catch (Exception e) {
                online = false;
            } finally {
                if (socket != null) socket.close();
            }
            boolean finalOnline = online;
            runOnUiThread(() -> {
                if (tvServerStatus == null) return;
                if (finalOnline) {
                    tvServerStatus.setText("● SERVER ONLINE");
                    tvServerStatus.setTextColor(Color.parseColor("#00FF66"));
                } else {
                    tvServerStatus.setText("● SERVER OFFLINE");
                    tvServerStatus.setTextColor(Color.parseColor("#FF3333"));
                }
            });
        }).start();
    }
    private void refreshNickname() {
        if (tvNickname != null) {
            String nick = NicknameHelper.getNickname(this);
            tvNickname.setText(nick.isEmpty() ? getString(R.string.home_nickname_hint) : nick);
        }
    }
    public void openSettings() { startActivity(new Intent(this, SettingsActivity.class)); }
    private void openUrl(String url) {
        if (url == null || url.isEmpty()) return;
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { Toasty.error(this, "Cannot open link", Toast.LENGTH_SHORT).show(); }
    }
    private void checkManifestAndUpdate() {
        ManifestManager.getInstance().fetchManifest(this, new ManifestManager.ManifestCallback() {
            @Override public void onSuccess(LauncherManifest m) { checkForceUpdate(m); }
            @Override public void onError(Exception e, LauncherManifest f) { if (f != null) checkForceUpdate(f); }
        });
    }
    private void checkForceUpdate(LauncherManifest manifest) {
        if (manifest == null || manifest.getLauncher() == null) return;
        int remote = manifest.getLauncher().getVersionCode();
        if (remote > BuildConfig.VERSION_CODE && !BuildConfig.DEBUG) {
            Intent i = new Intent(this, ForceUpdateActivity.class);
            i.putExtra(ForceUpdateActivity.EXTRA_APK_URL, manifest.getLauncher().getApkUrl());
            i.putExtra(ForceUpdateActivity.EXTRA_REMOTE_VERSION_NAME, manifest.getLauncher().getVersionName());
            i.putExtra(ForceUpdateActivity.EXTRA_REMOTE_VERSION_CODE, remote);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i); finish();
        }
    }
    private void onPlayClicked() { GameLaunchHelper.executePlayFlow(this, 1, n -> { if (tvNickname != null) tvNickname.setText(n); }); }
    private void refreshGameDataStatusAsync() {
        dataCheckExecutor.execute(() -> {
            GameDataStatus s = getGameDataStatus(); cachedStatus = s;
            cachedIsInterrupted = hasInterruptedInstall(new File(Config.GAME_PATH));
            runOnUiThread(() -> updateGameDataStatusUI(s, cachedIsInterrupted));
        });
    }
    public GameDataStatus getGameDataStatus() { return evaluateGameDataStatus(this); }
    public static boolean hasInterruptedInstall(File gameDir) {
        if (gameDir == null || !gameDir.exists()) return false;
        File tmp = new File(gameDir, ".prime_tmp");
        if (!tmp.isDirectory()) return false;
        File[] files = tmp.listFiles(); if (files == null) return false;
        for (File f : files) { String n = f.getName().toLowerCase(Locale.US);
            if (n.endsWith(".zip") || n.endsWith(".part") || n.endsWith(".tmp") || n.contains("extract")) return true; }
        return false;
    }
    public static GameDataStatus evaluateGameDataStatus(Context context) {
        String extRoot = ""; try { File ext = Environment.getExternalStorageDirectory(); if (ext != null) extRoot = ext.getAbsolutePath(); } catch (Exception ignored) {}
        String[] paths = {"/storage/emulated/0/PrimeCityRP/files/","/storage/emulated/0/PrimeCityRP/",Config.GAME_PATH,
            extRoot.isEmpty()?"":extRoot+"/PrimeCityRP/files/", extRoot.isEmpty()?"":extRoot+"/PrimeCityRP/",
            "/storage/emulated/0/GTA/files/","/storage/emulated/0/GTA/"};
        File selected = null; int max = 0; boolean interrupted = false;
        String[] folders = {"anim","data","models","texdb","SAMP"};
        for (String p : paths) {
            if (p == null || p.isEmpty()) continue; if (!p.endsWith("/")) p += "/";
            File dir = new File(p); if (!dir.isDirectory()) continue;
            int count = 0;
            for (String fn : folders) { File f = new File(dir, fn); if (f.isDirectory()) { String[] l = f.list(); if (l != null && l.length > 0) count++; } }
            boolean inter = hasInterruptedInstall(dir);
            if (count > max || (count == max && selected == null) || inter) { max = count; selected = dir; interrupted = inter; Config.setGamePath(p); }
            if (count == 5) break;
        }
        if (selected == null) { Config.setGamePath("/storage/emulated/0/PrimeCityRP/files/");
            return hasInterruptedInstall(new File(Config.GAME_PATH)) ? GameDataStatus.INCOMPLETE : GameDataStatus.MISSING; }
        Utils.prepareSampDir(selected.getAbsolutePath());
        if (max == 5) return interrupted ? GameDataStatus.INCOMPLETE : GameDataStatus.COMPLETE;
        if (max > 0) return GameDataStatus.INCOMPLETE;
        return interrupted ? GameDataStatus.INCOMPLETE : GameDataStatus.MISSING;
    }
    private void updateGameDataStatusUI(GameDataStatus status, boolean isInterrupted) {
        if (ivStatusIcon == null || tvStatusDesc == null || btnDownloadData == null) return;
        switch (status) {
            case COMPLETE:
                ivStatusIcon.setImageResource(R.drawable.ic_data_complete);
                tvStatusDesc.setText(R.string.home_data_complete);
                btnDownloadData.setVisibility(View.GONE); break;
            case INCOMPLETE:
                ivStatusIcon.setImageResource(R.drawable.ic_data_incomplete);
                if (isInterrupted) { tvStatusDesc.setText("Install not finished - continue download"); btnDownloadData.setText("Continue install"); btnDownloadData.setVisibility(View.VISIBLE); }
                else { tvStatusDesc.setText(R.string.home_data_incomplete); btnDownloadData.setVisibility(View.GONE); } break;
            default:
                ivStatusIcon.setImageResource(R.drawable.ic_data_missing);
                tvStatusDesc.setText(R.string.home_data_missing);
                btnDownloadData.setText("Download data"); btnDownloadData.setVisibility(View.VISIBLE); break;
        }
    }
    private void checkStoragePermission() {
        if (!Utils.hasStoragePermission(this)) {
            new AlertDialog.Builder(this).setTitle("Storage permission needed")
                .setMessage("To read the game data, please give this app permission to access files.").setCancelable(true)
                .setPositiveButton("Open settings", (d, w) -> {
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            Intent i = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                            i.setData(Uri.parse("package:" + getPackageName())); startActivity(i);
                        } else ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE}, 100);
                    } catch (Exception e) {
                        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        i.setData(Uri.parse("package:" + getPackageName())); startActivity(i);
                    }
                }).setNegativeButton("Later", (d, w) -> d.dismiss()).show();
        }
    }
    @Override public void onBackPressed() {
        if (doubleBackToExitPressedOnce) { super.onBackPressed(); return; }
        doubleBackToExitPressedOnce = true;
        Toasty.info(this, "Press back again to exit", Toast.LENGTH_SHORT).show();
        handler.postDelayed(() -> doubleBackToExitPressedOnce = false, 2000);
    }
    @Override protected void onDestroy() { super.onDestroy(); handler.removeCallbacksAndMessages(null); dataCheckExecutor.shutdownNow(); }
}
