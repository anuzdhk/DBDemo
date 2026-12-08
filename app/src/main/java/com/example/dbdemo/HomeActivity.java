package com.example.dbdemo;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private InternDBHelper dbHelper;
    private final List<InternDBHelper.Company> companies = new ArrayList<>();
    private ArrayAdapter<InternDBHelper.Company> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.home), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new InternDBHelper(this);

        ListView lvCompanies = findViewById(R.id.lvCompanies);
        lvCompanies.setEmptyView(findViewById(R.id.tvEmpty));

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, companies);
        lvCompanies.setAdapter(adapter);
        lvCompanies.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < companies.size()) {
                Toast.makeText(this, "ID: " + companies.get(position).id, Toast.LENGTH_SHORT).show();
            }
        });
        registerForContextMenu(lvCompanies);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCompanies();
    }

    private void loadCompanies() {
        companies.clear();
        companies.addAll(dbHelper.getAllCompanies());
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.lvCompanies && menuInfo instanceof AdapterView.AdapterContextMenuInfo) {
            int position = ((AdapterView.AdapterContextMenuInfo) menuInfo).position;
            if (position >= 0 && position < companies.size()) {
                menu.setHeaderTitle(companies.get(position).name);
                getMenuInflater().inflate(R.menu.company_context_menu, menu);
            }
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (!(item.getMenuInfo() instanceof AdapterView.AdapterContextMenuInfo)) {
            return super.onContextItemSelected(item);
        }
        int position = ((AdapterView.AdapterContextMenuInfo) item.getMenuInfo()).position;
        if (position < 0 || position >= companies.size()) {
            return super.onContextItemSelected(item);
        }

        InternDBHelper.Company company = companies.get(position);
        int id = item.getItemId();
        if (id == R.id.action_edit) {
            showEditDialog(company);
            return true;
        } else if (id == R.id.action_delete) {
            int deleted = dbHelper.deleteCompany(company.id);
            if (deleted > 0) {
                loadCompanies();
                Toast.makeText(this, getString(R.string.msg_deleted, company.id), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.msg_delete_failed, Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void showEditDialog(InternDBHelper.Company company) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_company, null);
        EditText etName = dialogView.findViewById(R.id.etEditName);
        EditText etAddress = dialogView.findViewById(R.id.etEditAddress);
        etName.setText(company.name);
        etAddress.setText(company.address);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_edit_company)
                .setView(dialogView)
                .setPositiveButton(R.string.btn_save, null)
                .setNegativeButton(R.string.btn_cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String newName = etName.getText().toString().trim();
            String newAddress = etAddress.getText().toString().trim();

            if (newName.isEmpty()) {
                etName.setError("Name is required");
                etName.requestFocus();
                return;
            }
            if (newAddress.isEmpty()) {
                etAddress.setError("Address is required");
                etAddress.requestFocus();
                return;
            }

            int updated = dbHelper.updateCompany(company.id, newName, newAddress);
            if (updated > 0) {
                loadCompanies();
                Toast.makeText(this, R.string.msg_updated, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                Toast.makeText(this, R.string.msg_update_failed, Toast.LENGTH_SHORT).show();
            }
        }));

        dialog.show();
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
