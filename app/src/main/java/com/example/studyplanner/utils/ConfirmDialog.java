package com.example.studyplanner.utils;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.example.studyplanner.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ConfirmDialog {

    public interface OnConfirmListener {
        void onConfirm();
    }

    public static void show(Context context, String title, String message, String positiveLabel, boolean isDanger, OnConfirmListener listener) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_confirm, null);
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = view.findViewById(R.id.tvDialogMessage);
        Button btnCancel = view.findViewById(R.id.btnCancel);
        Button btnPositive = view.findViewById(R.id.btnPositive);

        tvTitle.setText(title);
        tvMessage.setText(message);
        btnPositive.setText(positiveLabel);

        if (isDanger) {
            btnPositive.setBackgroundColor(context.getResources().getColor(R.color.sm_error, null));
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setView(view)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnPositive.setOnClickListener(v -> {
            dialog.dismiss();
            listener.onConfirm();
        });

        dialog.show();
    }
}
