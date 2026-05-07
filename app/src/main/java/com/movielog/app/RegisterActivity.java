package com.movielog.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.movielog.app.data.model.User;
import com.movielog.app.data.repository.UserRepository;
import com.movielog.app.databinding.ActivityRegisterBinding;
import com.movielog.app.util.ThemeHelper;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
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
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userRepository = new UserRepository(getApplication());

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
        binding.btnRegister.setOnClickListener(v -> {
            String username = binding.etUsername.getEditText().getText().toString().trim();
            String email = binding.etEmail.getEditText().getText().toString().trim();
            String password = binding.etPassword.getEditText().getText().toString().trim();

            // 1. Basic Empty Check (Keep this as a quick Snackbar)
            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showSimpleError(getString(R.string.err_fill_fields));
                return;
            }

            // 2. Professional Username Validation (Alert for formatting errors)
            if (!username.matches("^[a-zA-Z0-9_]{3,15}$")) {
                showErrorDialog("Invalid Username", "Usernames must be 3-15 characters and can only contain letters, numbers, and underscores.");
                return;
            }

            // 3. Stricter Email Regex Validation
            // Only allows common professional TLDs (.com, .net, .org, .co, .tr, .edu)
            String emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.(com|net|org|co|tr|edu)$";
            if (!email.matches(emailPattern)) {
                showErrorDialog("Invalid Email", "Please enter a valid email address (e.g., example@gmail.com). We currently support .com, .net, .co, and .tr domains.");
                return;
            }

            // 4. Strict Password Regex
            String passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$";
            if (!password.matches(passwordPattern)) {
                showErrorDialog("Weak Password", getString(R.string.err_weak_password));
                return;
            }

            User user = new User(username, password, email);
            userRepository.register(user, (success, errorCode) -> {
                runOnUiThread(() -> {
                    if (success) {
                        Snackbar.make(binding.getRoot(), getString(R.string.msg_register_success), Snackbar.LENGTH_SHORT).show();
                        startActivity(new Intent(this, LoginActivity.class));
                        finish();
                    } else {
                        // Pass the errorCode to our professional handler
                        handleRegistrationError(errorCode);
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

        binding.tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    /** * Handles specific error codes from the Repository and shows professional Alert Dialogs.
     */
    private void handleRegistrationError(String errorCode) {
        switch (errorCode) {
            case "username_exists":
                showErrorDialog("Username Taken", "This username is already registered. Please choose a different one.");
                break;
            case "email_exists":
                showErrorDialog("Email Already Registered", "An account with this email already exists. Would you like to login instead?");
                break;
            default:
                showErrorDialog("Error", "An unexpected error occurred during registration. Please try again.");
                break;
        }
    }

    /** * Helper to show a professional Material Alert Dialog.
     */
    private void showErrorDialog(String title, String message) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showSimpleError(String message) {
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG).show();
    }

    private void handleGoogleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            String email = account.getEmail();
            String displayName = account.getDisplayName() != null ? account.getDisplayName() : "User";

            if (email == null) {
                showSimpleError(getString(R.string.err_google_email));
                return;
            }

            userRepository.login(email, "google_auth", (success, user) -> {
                if (success) {
                    runOnUiThread(() -> saveSessionAndGoMain(user));
                } else {
                    User newUser = new User(displayName, "google_auth", email);
                    userRepository.register(newUser, (regSuccess, errorCode) -> {
                        if (regSuccess) {
                            userRepository.login(email, "google_auth", (s2, u2) -> {
                                if (s2) runOnUiThread(() -> saveSessionAndGoMain(u2));
                            });
                        } else {
                            runOnUiThread(() -> showErrorDialog("Social Login Failed", "This email is already associated with a password-based account. Please log in with your password."));
                        }
                    });
                }
            });

        } catch (ApiException e) {
            if (e.getStatusCode() != 12501) {
                showSimpleError(getString(R.string.err_google_failed) + e.getStatusCode());
            }
        }
    }

    private void saveSessionAndGoMain(User user) {
        SharedPreferences.Editor editor = getSharedPreferences("movielog_prefs", MODE_PRIVATE).edit();
        editor.putInt("user_id", user.getId());
        editor.putString("username", user.getUsername());
        editor.putBoolean("is_admin", user.isAdmin());
        editor.apply();
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(R.anim.activity_fade_in, R.anim.activity_fade_out);
        finish();
    }
}