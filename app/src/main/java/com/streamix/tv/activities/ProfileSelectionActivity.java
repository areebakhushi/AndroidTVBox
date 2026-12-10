package com.streamix.tv.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.streamix.tv.R;
import com.streamix.tv.adapters.ProfileAdapter;
import com.streamix.tv.database.StreamixRepository;
import com.streamix.tv.models.Profile;
import com.streamix.tv.utils.TvFocusHelper;

public class ProfileSelectionActivity extends AppCompatActivity {

    private final StreamixRepository repo = StreamixRepository.getInstance();
    private ProfileAdapter adapter;
    private boolean editMode = false;
    private TextView tvEditProfiles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_selection);

        tvEditProfiles = findViewById(R.id.tvEditProfiles);
        View btnEditProfiles = findViewById(R.id.btnEditProfiles);
        TvFocusHelper.attachFocusScale(btnEditProfiles, 1.04f);

        RecyclerView rvProfiles = findViewById(R.id.rvProfiles);
        rvProfiles.setLayoutManager(new GridLayoutManager(this, 2));

        adapter = new ProfileAdapter(repo.getProfiles(), repo.getActiveProfile().getId(), this::onProfileClicked);
        rvProfiles.setAdapter(adapter);

        btnEditProfiles.setOnClickListener(v -> {
            editMode = !editMode;
            tvEditProfiles.setText(editMode ? R.string.done_editing : R.string.edit_profiles);
            adapter.setEditMode(editMode);
        });
    }

    private void onProfileClicked(Profile profile) {
        if (profile.isAddSlot()) {
            showAddProfileDialog();
            return;
        }
        if (editMode) {
            showRenameProfileDialog(profile);
            return;
        }
        repo.setActiveProfile(profile.getId());
        startActivity(new Intent(this, MainTvActivity.class));
        finish();
    }

    private void showAddProfileDialog() {
        EditText input = new EditText(this);
        input.setHint("Profile name");
        new AlertDialog.Builder(this)
                .setTitle("Add Profile")
                .setView(input)
                .setPositiveButton("Create", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        repo.addProfile(name);
                        adapter.updateProfiles(repo.getProfiles(), repo.getActiveProfile().getId());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRenameProfileDialog(Profile profile) {
        EditText input = new EditText(this);
        input.setText(profile.getName());
        new AlertDialog.Builder(this)
                .setTitle("Rename Profile")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    String updated = input.getText().toString().trim();
                    if (!updated.isEmpty()) {
                        profile.setName(updated);
                        repo.updateProfileName(profile.getId(), updated);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
