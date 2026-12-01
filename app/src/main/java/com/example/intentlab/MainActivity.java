package com.example.intentlab;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** 实验入口：两个实验各一个按钮。 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 实验一：系统照片选择器（隐式 Intent + Activity Result）
        findViewById(R.id.btn_exp1).setOnClickListener(v ->
                startActivity(new Intent(this, Exp1PhotoPickerActivity.class)));

        // 实验二：隐式 Intent 调用系统应用
        findViewById(R.id.btn_exp2).setOnClickListener(v ->
                startActivity(new Intent(this, Exp2IntentToolboxActivity.class)));
    }
}