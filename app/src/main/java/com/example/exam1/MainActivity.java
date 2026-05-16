package com.example.exam1;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText edtHeight, edtAge, edtWeight;
    private RadioButton radioMale, radioFemale;
    private Spinner spinnerActivity;
    private Button btnCalculate;
    private TextView txtResult;

    private final String[] activityItems = {
            "ออกกำลังกายน้อยมากหรือไม่ออกเลย",
            "ออกกำลังกาย 1-3 ครั้งต่อสัปดาห์",
            "ออกกำลังกาย 4-5 ครั้งต่อสัปดาห์",
            "ออกกำลังกาย 6-7 ครั้งต่อสัปดาห์",
            "ออกกำลังกายวันละ 2 ครั้งขึ้นไป"
    };

    private final double[] activityFactors = {
            1.2,
            1.375,
            1.55,
            1.7,
            1.9
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindView();
        setupSpinner();
        setupButton();
    }

    private void bindView() {
        edtHeight = findViewById(R.id.edtHeight);
        edtAge = findViewById(R.id.edtAge);
        edtWeight = findViewById(R.id.edtWeight);

        radioMale = findViewById(R.id.radioMale);
        radioFemale = findViewById(R.id.radioFemale);

        spinnerActivity = findViewById(R.id.spinnerActivity);
        btnCalculate = findViewById(R.id.btnCalculate);
        txtResult = findViewById(R.id.txtResult);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                activityItems
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerActivity.setAdapter(adapter);
    }

    private void setupButton() {
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateHealthData();
            }
        });
    }

    private void calculateHealthData() {
        String heightText = edtHeight.getText().toString().trim();
        String ageText = edtAge.getText().toString().trim();
        String weightText = edtWeight.getText().toString().trim();

        if (heightText.isEmpty() || ageText.isEmpty() || weightText.isEmpty()) {
            Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบ", Toast.LENGTH_SHORT).show();
            return;
        }

        double heightCm;
        int age;
        double weightKg;

        try {
            heightCm = Double.parseDouble(heightText);
            age = Integer.parseInt(ageText);
            weightKg = Double.parseDouble(weightText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "กรุณากรอกข้อมูลเป็นตัวเลขเท่านั้น", Toast.LENGTH_SHORT).show();
            return;
        }

        if (heightCm <= 0 || age <= 0 || weightKg <= 0) {
            Toast.makeText(this, "ค่าที่กรอกต้องมากกว่า 0", Toast.LENGTH_SHORT).show();
            return;
        }

        double heightMeter = heightCm / 100.0;
        double bmi = weightKg / (heightMeter * heightMeter);

        String bmiStatus = getBmiStatus(bmi);

        double bmr;

        if (radioMale.isChecked()) {
            bmr = 66 + (13.7 * weightKg) + (5 * heightCm) - (6.8 * age);
        } else {
            bmr = 665 + (9.6 * weightKg) + (1.8 * heightCm) - (4.7 * age);
        }

        int selectedActivityIndex = spinnerActivity.getSelectedItemPosition();
        double factor = activityFactors[selectedActivityIndex];
        double tdee = bmr * factor;

        String gender = radioMale.isChecked() ? "เพศชาย" : "เพศหญิง";

        String result =
                "ข้อมูลที่กรอก\n" +
                "เพศ: " + gender + "\n" +
                "ส่วนสูง: " + formatNumber(heightCm) + " ซม.\n" +
                "อายุ: " + age + " ปี\n" +
                "น้ำหนัก: " + formatNumber(weightKg) + " กก.\n\n" +

                "ผลการคำนวณ\n" +
                "BMI: " + String.format("%.2f", bmi) + "\n" +
                "แปลผล BMI: " + bmiStatus + "\n\n" +

                "BMR: " + String.format("%.2f", bmr) + " kcal/วัน\n" +
                "TDEE: " + String.format("%.2f", tdee) + " kcal/วัน\n\n" +

                "ระดับกิจกรรม:\n" + activityItems[selectedActivityIndex];

        txtResult.setText(result);

        Toast.makeText(this, bmiStatus, Toast.LENGTH_LONG).show();
    }

    private String getBmiStatus(double bmi) {
        if (bmi >= 40) {
            return "โรคอ้วนขั้นสูงสุด";
        } else if (bmi >= 35) {
            return "โรคอ้วนระดับ 2";
        } else if (bmi >= 28.5) {
            return "โรคอ้วนระดับ 1";
        } else if (bmi >= 23.5) {
            return "น้ำหนักเกิน";
        } else if (bmi >= 18.5) {
            return "น้ำหนักปกติ";
        } else {
            return "น้ำหนักน้อยเกินไป";
        }
    }

    private String formatNumber(double value) {
        if (value == (int) value) {
            return String.valueOf((int) value);
        }
        return String.format("%.2f", value);
    }
}