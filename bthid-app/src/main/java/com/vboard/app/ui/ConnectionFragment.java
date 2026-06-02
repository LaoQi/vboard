package com.vboard.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.vboard.app.MainActivity;
import com.vboard.app.R;
import com.vboard.app.viewmodel.HidViewModel;
import com.vboard.bthid.HidState;

public class ConnectionFragment extends Fragment {

    private HidViewModel viewModel;
    private TextView statusText;
    private TextView deviceNameText;
    private Button btnStart;
    private Button btnStop;
    private Button btnConnect;
    private Button btnDisconnect;
    private Button btnPermission;
    private TextView permissionNotice;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_connection, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = ((MainActivity) requireActivity()).getViewModel();

        statusText = view.findViewById(R.id.statusText);
        deviceNameText = view.findViewById(R.id.deviceNameText);
        btnStart = view.findViewById(R.id.btnStart);
        btnStop = view.findViewById(R.id.btnStop);
        btnConnect = view.findViewById(R.id.btnConnect);
        btnDisconnect = view.findViewById(R.id.btnDisconnect);
        btnPermission = view.findViewById(R.id.btnPermission);
        permissionNotice = view.findViewById(R.id.permissionNotice);

        // Observe connection state
        viewModel.getConnectionState().observe(getViewLifecycleOwner(), state -> {
            updateStatusDisplay(state);
            updateButtonVisibility(state);
        });

        // Observe connected device name
        viewModel.getConnectedDeviceName().observe(getViewLifecycleOwner(), name -> {
            deviceNameText.setText(name != null ? name : "");
            deviceNameText.setVisibility(name != null ? View.VISIBLE : View.GONE);
        });

        // Observe permission needed
        viewModel.getPermissionNeeded().observe(getViewLifecycleOwner(), needed -> {
            permissionNotice.setVisibility(needed ? View.VISIBLE : View.GONE);
            btnPermission.setVisibility(needed ? View.VISIBLE : View.GONE);
        });

        // Button click handlers
        btnStart.setOnClickListener(v -> {
            viewModel.initialize();
            viewModel.startConnectionService();
        });

        btnStop.setOnClickListener(v -> {
            viewModel.disconnect();
            // Will need to shutdown through manager eventually
        });

        btnPermission.setOnClickListener(v -> {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                requestPermissions(new String[]{"android.permission.BLUETOOTH_CONNECT"}, 100);
            }
        });

        viewModel.checkPermissions();
    }

    private void updateStatusDisplay(HidState state) {
        int textRes;
        switch (state) {
            case IDLE: textRes = R.string.state_idle; break;
            case REGISTERING: textRes = R.string.state_registering; break;
            case REGISTERED: textRes = R.string.state_registered; break;
            case CONNECTING: textRes = R.string.state_connecting; break;
            case CONNECTED: textRes = R.string.state_connected; break;
            case DISCONNECTED: textRes = R.string.state_disconnected; break;
            case ERROR: textRes = R.string.state_error; break;
            default: textRes = R.string.state_idle; break;
        }
        statusText.setText(textRes);
    }

    private void updateButtonVisibility(HidState state) {
        btnStart.setVisibility(state == HidState.IDLE ? View.VISIBLE : View.GONE);
        btnStop.setVisibility(state == HidState.CONNECTED ? View.VISIBLE : View.GONE);
        btnDisconnect.setVisibility(state == HidState.CONNECTED ? View.VISIBLE : View.GONE);
        btnConnect.setVisibility(state == HidState.REGISTERED ? View.VISIBLE : View.GONE);
    }
}