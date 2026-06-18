package com.example.autobook;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private TextView tvWelcome;
    private EditText etDate, etMileage, etServiceType, etCost, etNotes;
    private Button btnAddRecord, btnLogout;
    private ListView lvServices;
    private DatabaseHelper dbHelper;
    private int userId;
    private String username;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        dbHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("user_id", -1);
        username = getIntent().getStringExtra("username");

        tvWelcome = findViewById(R.id.tvWelcome);
        etDate = findViewById(R.id.etDate);
        etMileage = findViewById(R.id.etMileage);
        etServiceType = findViewById(R.id.etServiceType);
        etCost = findViewById(R.id.etCost);
        etNotes = findViewById(R.id.etNotes);
        btnAddRecord = findViewById(R.id.btnAddRecord);
        btnLogout = findViewById(R.id.btnLogout);
        lvServices = findViewById(R.id.lvServices);

        tvWelcome.setText("Добро пожаловать, " + username + "!");

        loadServices();

        btnAddRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addServiceRecord();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        lvServices.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                deleteServiceRecord((int) id);
                return true;
            }
        });
    }

    private void loadServices() {
        Cursor cursor = dbHelper.getUserServices(userId);

        if (cursor == null || cursor.getCount() == 0) {
            adapter = new SimpleCursorAdapter(
                    this,
                    android.R.layout.simple_list_item_1,
                    cursor,
                    new String[]{},
                    new int[]{},
                    0
            );
            lvServices.setAdapter(adapter);
            return;
        }

        adapter = new SimpleCursorAdapter(
                this,
                android.R.layout.simple_list_item_2,
                cursor,
                new String[]{"date", "service_type"},
                new int[]{android.R.id.text1, android.R.id.text2},
                0
        ) {
            @Override
            public void bindView(View view, android.content.Context context, Cursor cursor) {
                TextView text1 = view.findViewById(android.R.id.text1);
                TextView text2 = view.findViewById(android.R.id.text2);

                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                String serviceType = cursor.getString(cursor.getColumnIndexOrThrow("service_type"));
                int mileage = cursor.getInt(cursor.getColumnIndexOrThrow("mileage"));
                double cost = cursor.getDouble(cursor.getColumnIndexOrThrow("cost"));

                text1.setText(date + " - " + serviceType);
                text2.setText("Пробег: " + mileage + " км | Стоимость: " + cost + " ₽");
            }
        };

        lvServices.setAdapter(adapter);
    }

    private void addServiceRecord() {
        String date = etDate.getText().toString().trim();
        String mileageStr = etMileage.getText().toString().trim();
        String serviceType = etServiceType.getText().toString().trim();
        String costStr = etCost.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (date.isEmpty() || mileageStr.isEmpty() || serviceType.isEmpty()) {
            Toast.makeText(this, "Заполните дату, пробег и вид обслуживания", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int mileage = Integer.parseInt(mileageStr);
            double cost = costStr.isEmpty() ? 0 : Double.parseDouble(costStr);

            if (dbHelper.addServiceRecord(userId, date, mileage, serviceType, cost, notes)) {
                Toast.makeText(this, "Запись добавлена!", Toast.LENGTH_SHORT).show();
                clearForm();

                loadServices();
            } else {
                Toast.makeText(this, "Ошибка добавления", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Ошибка ввода чисел", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteServiceRecord(final int recordId) {
        new AlertDialog.Builder(this)
                .setTitle("Удаление записи")
                .setMessage("Вы уверены, что хотите удалить эту запись?")
                .setPositiveButton("Да", (dialog, which) -> {
                    if (dbHelper.deleteServiceRecord(recordId)) {
                        Toast.makeText(this, "Запись удалена", Toast.LENGTH_SHORT).show();
                        loadServices();
                    }
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    private void clearForm() {
        etDate.setText("");
        etMileage.setText("");
        etServiceType.setText("");
        etCost.setText("");
        etNotes.setText("");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (adapter != null && adapter.getCursor() != null) {
            adapter.getCursor().close();
        }
    }
}