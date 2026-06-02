package com.vboard.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.vboard.app.MainActivity;
import com.vboard.app.R;
import com.vboard.app.viewmodel.HidViewModel;
import com.vboard.bthid.util.HidConstants;

public class KeyboardFragment extends Fragment {

    private HidViewModel viewModel;
    private boolean shiftActive = false;
    private boolean ctrlActive = false;
    private boolean altActive = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_keyboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = ((MainActivity) requireActivity()).getViewModel();
        setupKeys(view);
    }

    private void setupKeys(View view) {
        // Number row
        bindKeyRow(view,
                new int[]{R.id.key_1, R.id.key_2, R.id.key_3, R.id.key_4, R.id.key_5,
                        R.id.key_6, R.id.key_7, R.id.key_8, R.id.key_9, R.id.key_0},
                new int[]{HidConstants.KEY_1, HidConstants.KEY_2, HidConstants.KEY_3,
                        HidConstants.KEY_4, HidConstants.KEY_5, HidConstants.KEY_6,
                        HidConstants.KEY_7, HidConstants.KEY_8, HidConstants.KEY_9,
                        HidConstants.KEY_0});

        // QWERTY row
        bindKeyRow(view,
                new int[]{R.id.key_q, R.id.key_w, R.id.key_e, R.id.key_r, R.id.key_t,
                        R.id.key_y, R.id.key_u, R.id.key_i, R.id.key_o, R.id.key_p},
                new int[]{HidConstants.KEY_Q, HidConstants.KEY_W, HidConstants.KEY_E,
                        HidConstants.KEY_R, HidConstants.KEY_T, HidConstants.KEY_Y,
                        HidConstants.KEY_U, HidConstants.KEY_I, HidConstants.KEY_O,
                        HidConstants.KEY_P});

        // ASDF row
        bindKeyRow(view,
                new int[]{R.id.key_a, R.id.key_s, R.id.key_d, R.id.key_f, R.id.key_g,
                        R.id.key_h, R.id.key_j, R.id.key_k, R.id.key_l, R.id.key_semicolon},
                new int[]{HidConstants.KEY_A, HidConstants.KEY_S, HidConstants.KEY_D,
                        HidConstants.KEY_F, HidConstants.KEY_G, HidConstants.KEY_H,
                        HidConstants.KEY_J, HidConstants.KEY_K, HidConstants.KEY_L,
                        HidConstants.KEY_SEMICOLON});

        // ZXCV row
        bindKeyRow(view,
                new int[]{R.id.key_z, R.id.key_x, R.id.key_c, R.id.key_v, R.id.key_b,
                        R.id.key_n, R.id.key_m, R.id.key_comma, R.id.key_period, R.id.key_slash},
                new int[]{HidConstants.KEY_Z, HidConstants.KEY_X, HidConstants.KEY_C,
                        HidConstants.KEY_V, HidConstants.KEY_B, HidConstants.KEY_N,
                        HidConstants.KEY_M, HidConstants.KEY_COMMA, HidConstants.KEY_PERIOD,
                        HidConstants.KEY_SLASH});

        // Special keys
        bindKey(view, R.id.key_space, HidConstants.KEY_SPACE);
        bindKey(view, R.id.key_enter, HidConstants.KEY_ENTER);
        bindKey(view, R.id.key_backspace, HidConstants.KEY_BACKSPACE);
        bindKey(view, R.id.key_tab, HidConstants.KEY_TAB);
        bindKey(view, R.id.key_esc, HidConstants.KEY_ESCAPE);

        // Modifier keys
        bindModifier(view, R.id.key_shift);
        bindModifier(view, R.id.key_ctrl);
        bindModifier(view, R.id.key_alt);
    }

    private void bindKeyRow(View view, int[] viewIds, int[] hidKeyCodes) {
        for (int i = 0; i < viewIds.length; i++) {
            bindKey(view, viewIds[i], hidKeyCodes[i]);
        }
    }

    private void bindKey(View view, int viewId, int hidKeyCode) {
        Button btn = view.findViewById(viewId);
        if (btn != null) {
            btn.setOnClickListener(v -> sendKeyWithModifiers(hidKeyCode));
        }
    }

    private void bindModifier(View view, int viewId) {
        Button btn = view.findViewById(viewId);
        if (btn != null) {
            btn.setOnClickListener(v -> {
                if (viewId == R.id.key_shift) {
                    shiftActive = !shiftActive;
                    btn.setSelected(shiftActive);
                } else if (viewId == R.id.key_ctrl) {
                    ctrlActive = !ctrlActive;
                    btn.setSelected(ctrlActive);
                } else if (viewId == R.id.key_alt) {
                    altActive = !altActive;
                    btn.setSelected(altActive);
                }
            });
        }
    }

    private void sendKeyWithModifiers(int hidKeyCode) {
        int modifierMask = 0;
        if (shiftActive) modifierMask |= HidConstants.MODIFIER_LEFT_SHIFT;
        if (ctrlActive) modifierMask |= HidConstants.MODIFIER_LEFT_CTRL;
        if (altActive) modifierMask |= HidConstants.MODIFIER_LEFT_ALT;

        viewModel.sendKeyWithModifier(hidKeyCode, modifierMask);

        shiftActive = false;
        ctrlActive = false;
        altActive = false;
        View view = getView();
        if (view != null) {
            Button btnShift = view.findViewById(R.id.key_shift);
            Button btnCtrl = view.findViewById(R.id.key_ctrl);
            Button btnAlt = view.findViewById(R.id.key_alt);
            if (btnShift != null) btnShift.setSelected(false);
            if (btnCtrl != null) btnCtrl.setSelected(false);
            if (btnAlt != null) btnAlt.setSelected(false);
        }
    }
}