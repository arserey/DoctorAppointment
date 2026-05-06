package com.example.doctorappointment;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    private EditText editPatientName, editPhone;
    private Spinner spinnerDoctor;
    private Button buttonSelectDate, buttonSelectTime, buttonBook;
    private TextView textSelectedDate, textSelectedTime;
    private RecyclerView recyclerViewAppointments;

    private List<Appointment> appointmentsList = new ArrayList<>();
    private AppointmentsAdapter adapter;

    private String selectedDate = "";
    private String selectedTime = "";

    private Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupDoctorSpinner();
        setupRecyclerView();
        setupButtons();
        loadAppointments();
    }

    private void initViews() {
        editPatientName = findViewById(R.id.editPatientName);
        editPhone = findViewById(R.id.editPhone);
        spinnerDoctor = findViewById(R.id.spinnerDoctor);
        buttonSelectDate = findViewById(R.id.buttonSelectDate);
        buttonSelectTime = findViewById(R.id.buttonSelectTime);
        buttonBook = findViewById(R.id.buttonBook);
        textSelectedDate = findViewById(R.id.textSelectedDate);
        textSelectedTime = findViewById(R.id.textSelectedTime);
        recyclerViewAppointments = findViewById(R.id.recyclerViewAppointments);
    }

    private void setupDoctorSpinner() {
        String[] doctors = {
                "Терапевт - Иванова А.А.",
                "Кардиолог - Петров Б.В.",
                "Невролог - Сидорова В.Г.",
                "Окулист - Кузнецов Д.Е.",
                "Хирург - Попова Е.М."
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                doctors
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDoctor.setAdapter(adapter);
    }

    private void setupRecyclerView() {
        adapter = new AppointmentsAdapter(appointmentsList, new AppointmentsAdapter.OnCancelClickListener() {
            @Override
            public void onCancelClick(Appointment appointment) {
                cancelAppointment(appointment);
            }
        });
        recyclerViewAppointments.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewAppointments.setAdapter(adapter);
    }

    private void setupButtons() {
        buttonSelectDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        buttonSelectTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!selectedDate.isEmpty()) {
                    showTimePicker();
                } else {
                    Toast.makeText(MainActivity.this, "Сначала выберите дату", Toast.LENGTH_SHORT).show();
                }
            }
        });

        buttonBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bookAppointment();
            }
        });
    }

    private void showDatePicker() {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        selectedDate = String.format("%02d.%02d.%d", dayOfMonth, month + 1, year);
                        textSelectedDate.setText("Дата: " + selectedDate);
                    }
                }, year, month, day);

        datePickerDialog.show();
    }

    private void showTimePicker() {
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        selectedTime = String.format("%02d:%02d", hourOfDay, minute);
                        textSelectedTime.setText("Время: " + selectedTime);
                    }
                }, hour, minute, true);

        timePickerDialog.show();
    }

    private void bookAppointment() {
        String doctor = spinnerDoctor.getSelectedItem().toString();
        String patientName = editPatientName.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();

        if (patientName.isEmpty()) {
            editPatientName.setError("Введите имя");
            return;
        }
        if (phone.isEmpty()) {
            editPhone.setError("Введите телефон");
            return;
        }
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Выберите дату", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedTime.isEmpty()) {
            Toast.makeText(this, "Выберите время", Toast.LENGTH_SHORT).show();
            return;
        }

        Appointment appointment = new Appointment(
                System.currentTimeMillis(),
                doctor,
                patientName,
                phone,
                selectedDate,
                selectedTime
        );

        appointmentsList.add(0, appointment);
        adapter.updateList(appointmentsList);
        saveAppointments();
        clearForm();

        Toast.makeText(this, "Запись успешно создана!", Toast.LENGTH_LONG).show();
    }

    private void cancelAppointment(Appointment appointment) {
        appointmentsList.remove(appointment);
        adapter.updateList(appointmentsList);
        saveAppointments();
        Toast.makeText(this, "Запись отменена", Toast.LENGTH_SHORT).show();
    }

    private void clearForm() {
        editPatientName.setText("");
        editPhone.setText("");
        selectedDate = "";
        selectedTime = "";
        textSelectedDate.setText("Дата: не выбрана");
        textSelectedTime.setText("Время: не выбрано");
        spinnerDoctor.setSelection(0);
    }

    private void saveAppointments() {
        StringBuilder sb = new StringBuilder();
        for (Appointment a : appointmentsList) {
            if (sb.length() > 0) sb.append("|");
            sb.append(a.getId()).append(",")
                    .append(a.getDoctor()).append(",")
                    .append(a.getPatientName()).append(",")
                    .append(a.getPhone()).append(",")
                    .append(a.getDate()).append(",")
                    .append(a.getTime());
        }

        getSharedPreferences("appointments", MODE_PRIVATE)
                .edit()
                .putString("list", sb.toString())
                .apply();
    }

    private void loadAppointments() {
        String saved = getSharedPreferences("appointments", MODE_PRIVATE)
                .getString("list", "");

        if (saved != null && !saved.isEmpty()) {
            String[] parts = saved.split("\\|");
            for (String part : parts) {
                String[] data = part.split(",");
                if (data.length == 6) {
                    Appointment a = new Appointment(
                            Long.parseLong(data[0]),
                            data[1], data[2], data[3], data[4], data[5]
                    );
                    appointmentsList.add(a);
                }
            }
            adapter.updateList(appointmentsList);
        }
    }
}