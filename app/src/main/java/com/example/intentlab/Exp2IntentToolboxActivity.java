package com.example.intentlab;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * 实验二：使用隐式 Intent 调用系统应用（Intent 工具箱）。
 *
 * 隐式 Intent 三要素：
 *   action  —— 要做什么：ACTION_VIEW / ACTION_DIAL / ACTION_SENDTO / ACTION_SEND
 *   data    —— 数据 + MIME 类型：https: / tel: / smsto: / geo: / mailto:
 *   category —— 额外限定，如 CATEGORY_DEFAULT（startActivity 自动带上）
 * 系统按 action + data + category 匹配目标组件；没有任何应用能匹配时抛
 * ActivityNotFoundException，必须捕获，否则应用崩溃。
 */
public class Exp2IntentToolboxActivity extends AppCompatActivity {

    /** 演示用电话号码 */
    private static final String PHONE_NUMBER = "10086";
    /** 演示用邮箱 */
    private static final String EMAIL_ADDRESS = "teacher@example.com";
    /** 演示用天安门坐标（纬度,经度），geo: 的 q 参数是地点名称 */
    private static final String MAP_LAT_LNG = "39.9087,116.3975";
    private static final String MAP_LABEL = "天安门广场";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_exp2_intent_toolbox);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btn_web).setOnClickListener(v -> openWeb());
        findViewById(R.id.btn_dial).setOnClickListener(v -> openDialer());
        findViewById(R.id.btn_sms).setOnClickListener(v -> editSms());
        findViewById(R.id.btn_map).setOnClickListener(v -> openMap());
        findViewById(R.id.btn_email).setOnClickListener(v -> editEmail());
        findViewById(R.id.btn_share).setOnClickListener(v -> shareText());
        findViewById(R.id.btn_settings).setOnClickListener(v -> openSettings());
    }

    /** 1. 打开网页：ACTION_VIEW + http(s) 数据 */
    private void openWeb() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.android.com"));
        startSafely(intent);
    }

    /** 2. 打开拨号界面：ACTION_DIAL + tel:，只填号码，不直接拨出（无需权限） */
    private void openDialer() {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + PHONE_NUMBER));
        startSafely(intent);
    }

    /** 3. 编辑短信：ACTION_SENDTO + smsto:，预填收件人与内容，不直接发送（无需权限） */
    private void editSms() {
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + PHONE_NUMBER));
        intent.putExtra("sms_body", getString(R.string.sms_body));
        startSafely(intent);
    }

    /** 4. 打开地图：ACTION_VIEW + geo:，按坐标搜索地点（中文名称先 Uri.encode） */
    private void openMap() {
        Uri uri = Uri.parse("geo:" + MAP_LAT_LNG + "?q=" + Uri.encode(MAP_LABEL));
        startSafely(new Intent(Intent.ACTION_VIEW, uri));
    }

    /** 5. 编辑邮件：ACTION_SENDTO + mailto:，预填收件人、主题与正文 */
    private void editEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + EMAIL_ADDRESS));
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject));
        intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.email_body));
        startSafely(intent);
    }

    /** 6. 分享文本：ACTION_SEND + text/plain，用 createChooser 弹系统分享面板 */
    private void shareText() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_subject));
        intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text));
        startSafely(Intent.createChooser(intent, getString(R.string.share_chooser)));
    }

    /** 7. 打开系统设置：ACTION_SETTINGS，不需要数据 */
    private void openSettings() {
        startSafely(new Intent(Settings.ACTION_SETTINGS));
    }

    /**
     * 统一启动封装：目标是系统应用，设备上不一定存在，
     * 必须捕获 ActivityNotFoundException（隐式 Intent 的“目标应用缺失”处理）。
     */
    private void startSafely(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.msg_no_app, Toast.LENGTH_SHORT).show();
        }
    }
}