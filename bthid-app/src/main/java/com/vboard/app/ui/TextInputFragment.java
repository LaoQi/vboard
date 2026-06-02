package com.vboard.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.NumberPicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.vboard.app.MainActivity;
import com.vboard.app.R;
import com.vboard.app.viewmodel.HidViewModel;

public class TextInputFragment extends Fragment {

    private HidViewModel viewModel;
    private EditText textInput;
    private NumberPicker delayPicker;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_text_input, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = ((MainActivity) requireActivity()).getViewModel();

        textInput = view.findViewById(R.id.textInput);
        delayPicker = view.findViewById(R.id.delayPicker);
        Button btnSend = view.findViewById(R.id.btnSend);

        delayPicker.setMinValue(5);
        delayPicker.setMaxValue(100);
        delayPicker.setValue(20);
        delayPicker.setOnValueChangedListener((picker, oldVal, newVal) -> {
            viewModel.setStringDelayMs(newVal);
        });

        btnSend.setOnClickListener(v -> {
            String text = textInput.getText().toString();
            if (!text.isEmpty()) {
                viewModel.sendAsciiString(text);
            }
        });
    }
}