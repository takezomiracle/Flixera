package com.movielog.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.movielog.app.data.model.User;
import com.movielog.app.data.repository.UserRepository;
import com.movielog.app.databinding.ActivityLoginBinding;
import com.movielog.app.util.ThemeHelper;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private UserRepository userRepository;
    private GoogleSignInClient googleSignInClient;

    private final ActivityResultLauncher<Intent> googleSignInLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                handleGoogleSignInResult(task);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userRepository = new UserRepository(getApplication());

        SharedPreferences prefs = getSharedPreferences("movielog_prefs", MODE_PRIVATE);
        if (prefs.getInt("user_id", -1) != -1) {
            goToMain();
            return;
        }

        setupGoogleSignIn();
        setupButtons();
    }

    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void setupButtons() {
        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getEditText().getText().toString().trim();
            String password = binding.etPassword.getEditText().getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                showError(getString(R.string.err_fill_fields));
                return;
            }

            // Fail-Fast: Check format before querying database
            String emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$";
            if (!email.matches(emailPattern)) {
                showError("Invalid email format.");
                return;
            }

            userRepository.login(email, password, (success, user) -> {
                runOnUiThread(() -> {
                    if (success) {
                        saveSessionAndGoMain(user);
                    } else {
                        showError(getString(R.string.err_invalid_login));
                    }
                });
            });
        });

        binding.btnGoogleSignIn.setOnClickListener(v -> {
            googleSignInClient.signOut().addOnCompleteListener(task -> {
                Intent signInIntent = googleSignInClient.getSignInIntent();
                googleSignInLauncher.launch(signInIntent);
            });
        });

        binding.tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());

        binding.tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void handleGoogleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            String email = account.getEmail();
            String displayName = account.getDisplayName() != null ? account.getDisplayName() : "User";

            if (email == null) {
                showError(getString(R.string.err_google_email));
                return;
            }

            userRepository.login(email, "google_auth", (success, user) -> {
                if (success) {
                    runOnUiThread(() -> saveSessionAndGoMain(user));
                } else {
                    User newUser = new User(displayName, "google_auth", email);
                    userRepository.register(newUser, (regSuccess, msg) -> {
                        if (regSuccess) {
                            userRepository.login(email, "google_auth", (s2, u2) -> {
                                if (s2) runOnUiThread(() -> saveSessionAndGoMain(u2));
                            });
                        } else {
                            runOnUiThread(() -> showError(getString(R.string.err_email_registered_password)));
                        }
                    });
                }
            });

        } catch (ApiException e) {
            if (e.getStatusCode() != 12501) {
                showError(getString(R.string.err_google_failed) + e.getStatusCode());
            }
        }
    }

    private void showForgotPasswordDialog() {
        EditText etEmail = new EditText(this);
        etEmail.setHint(getString(R.string.email_hint));
        etEmail.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        LinearLayout container = new LinearLayout(this);
        container.setPadding(60, 20, 60, 0);
        container.addView(etEmail);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.reset_password_title))
                .setMessage(getString(R.string.reset_password_message))
                .setView(container)
                .setPositiveButton(getString(R.string.action_continue), (dialog, which) -> {
                    String email = etEmail.getText().toString().trim();
                    if (email.isEmpty()) return;
                    checkEmailAndResetPassword(email);
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void checkEmailAndResetPassword(String email) {
        userRepository.getUserByEmail(email, user -> {
            runOnUiThread(() -> {
                if (user != null) {
                    showNewPasswordDialog(email);
                } else {
                    showError(getString(R.string.err_no_account));
                }
            });
        });
    }

    private void showNewPasswordDialog(String email) {
        EditText etNewPass = new EditText(this);
        etNewPass.setHint(getString(R.string.new_password_hint));
        etNewPass.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout container = new LinearLayout(this);
        container.setPadding(60, 20, 60, 0);
        container.addView(etNewPass);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.new_password_title))
                .setView(container)
                .setPositiveButton(getString(R.string.action_save), (dialog, which) -> {
                    String newPass = etNewPass.getText().toString().trim();

                    // Apply the same strict regex during password reset
                    String passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$";
                    if (!newPass.matches(passwordPattern)) {
                        showError(getString(R.string.err_weak_password));
                        return;
                    }

                    userRepository.updatePassword(email, newPass, () ->
                            runOnUiThread(() -> Snackbar.make(binding.getRoot(),
                                    getString(R.string.msg_password_updated), Snackbar.LENGTH_LONG).show())
                    );
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void saveSessionAndGoMain(User user) {
        SharedPreferences.Editor editor = getSharedPreferences("movielog_prefs", MODE_PRIVATE).edit();
        editor.putInt("user_id", user.getId());
        editor.putString("username", user.getUsername());
        editor.putBoolean("is_admin", user.isAdmin());
        editor.apply();
        goToMain();
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(R.anim.activity_fade_in, R.anim.activity_fade_out);
        finish();
    }

    private void showError(String message) {
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
    }
}