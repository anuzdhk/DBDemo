package com.example.dbdemo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private InternDBHelper dbHelper;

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

        dbHelper = new InternDBHelper(this);

        EditText etName = findViewById(R.id.etName);
        EditText etAddress = findViewById(R.id.etAddress);
        Button btnGetData = findViewById(R.id.btnGetData);
        Button btnAddCompany = findViewById(R.id.btnAddCompany);
        Button btnHome = findViewById(R.id.btnHome);
        TextView tvData = findViewById(R.id.tvData);

        btnHome.setOnClickListener(v -> startActivity(new Intent(this, HomeActivity.class)));

        btnGetData.setOnClickListener(v -> {
            String data = dbHelper.getAllData();
            tvData.setText(data.isEmpty() ? getString(R.string.no_data) : data);
        });

        btnAddCompany.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String address = etAddress.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Name is required");
                etName.requestFocus();
                return;
            }
            if (address.isEmpty()) {
                etAddress.setError("Address is required");
                etAddress.requestFocus();
                return;
            }

            long rowId = dbHelper.insertData(name, address);
            if (rowId != -1) {
                etName.setText("");
                etAddress.setText("");
                etName.requestFocus();
                Toast.makeText(this, "Added to the Database", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to add", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}