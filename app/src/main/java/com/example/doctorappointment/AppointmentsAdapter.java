package com.example.doctorappointment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AppointmentsAdapter extends RecyclerView.Adapter<AppointmentsAdapter.ViewHolder> {

    private List<Appointment> appointments;
    private OnCancelClickListener cancelListener;

    // Интерфейс должен быть public
    public interface OnCancelClickListener {
        void onCancelClick(Appointment appointment);
    }

    public AppointmentsAdapter(List<Appointment> appointments, OnCancelClickListener listener) {
        this.appointments = appointments;
        this.cancelListener = listener;
    }

    public void updateList(List<Appointment> newList) {
        this.appointments = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_appointment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Appointment appointment = appointments.get(position);
        holder.bind(appointment);
    }

    @Override
    public int getItemCount() {
        return appointments.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView textDoctor, textPatientName, textDateTime, textPhone;
        Button buttonCancel;

        ViewHolder(View itemView) {
            super(itemView);
            textDoctor = itemView.findViewById(R.id.textDoctor);
            textPatientName = itemView.findViewById(R.id.textPatientName);
            textDateTime = itemView.findViewById(R.id.textDateTime);
            textPhone = itemView.findViewById(R.id.textPhone);
            buttonCancel = itemView.findViewById(R.id.buttonCancel);
        }

        void bind(Appointment appointment) {
            textDoctor.setText(appointment.getDoctor());
            textPatientName.setText("Пациент: " + appointment.getPatientName());
            textDateTime.setText(appointment.getDate() + " в " + appointment.getTime());
            textPhone.setText("тел: " + appointment.getPhone());

            buttonCancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (cancelListener != null) {
                        cancelListener.onCancelClick(appointment);
                    }
                }
            });
        }
    }
}