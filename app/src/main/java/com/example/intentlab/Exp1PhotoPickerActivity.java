package com.example.intentlab;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * 实验一：Photo Picker 图片选择与预览。
 *
 * 1. 用 Activity Result API（registerForActivityResult）代替旧的 startActivityForResult；
 * 2. ActivityResultContracts.PickVisualMedia 由系统照片选择器处理，
 *    设备没有该选择器时自动回退到 ACTION_OPEN_DOCUMENT，全程不需要 READ_MEDIA_IMAGES 权限；
 * 3. 返回的 Uri 是授权过的 content:// URI，直接 setImageURI 即可加载；
 * 4. 同一个 launcher 可重复 launch，实现“重新选择”并刷新预览。
 */
public class Exp1PhotoPickerActivity extends AppCompatActivity {

    private ImageView imagePreview;
    private TextView tvPlaceholder;
    private TextView tvStatus;
    private Button btnPick;

    /** 系统照片选择器启动器：字段初始化时注册，早于 Activity 进入 STARTED 状态 */
    private final ActivityResultLauncher<PickVisualMediaRequest> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    showImage(uri);                    // 用户选了图片
                } else {
                    toast(R.string.msg_pick_cancel);   // 用户直接返回，未选择
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_exp1_photo_picker);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        imagePreview = findViewById(R.id.image_preview);
        tvPlaceholder = findViewById(R.id.tv_placeholder);
        tvStatus = findViewById(R.id.tv_status);
        btnPick = findViewById(R.id.btn_pick);

        btnPick.setOnClickListener(v -> launchPhotoPicker());
    }

    /** 启动系统照片选择器：只显示图片 */
    private void launchPhotoPicker() {
        PickVisualMediaRequest request = new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build();
        pickImageLauncher.launch(request);
    }

    /** 把选中的图片显示到预览区，并更新界面状态 */
    private void showImage(Uri uri) {
        imagePreview.setImageURI(uri);
        imagePreview.setVisibility(View.VISIBLE);
        tvPlaceholder.setVisibility(View.GONE);
        tvStatus.setText(R.string.status_selected);
        btnPick.setText(R.string.pick_again);
    }

    private void toast(int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show();
    }
}