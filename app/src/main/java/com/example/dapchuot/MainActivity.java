package com.example.dapchuot;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    // ---- CONFIG ----
    private static final int TOTAL_TIME = 30;        // thời gian chơi (giây)
    private static final int MOLE_INTERVAL_MS = 800;  // chuột đổi ô mỗi 800ms

    // ---- VIEWS ----
    private Button[] moleButtons = new Button[9];
    private TextView tvScore, tvTime;
    private Button btnStart, btnPause, btnReset, btnExit;

    // ---- STATE ----
    private int score = 0;
    private int timeLeft = TOTAL_TIME;
    private int currentIndex = -1;   // ô đang có chuột, -1 = không có
    private boolean isPlaying = false;
    private boolean isPaused = false;

    private final Random random = new Random();

    // Timer 1: cho chuột xuất hiện (lặp lại bằng Handler + Runnable)
    private final Handler moleHandler = new Handler(Looper.getMainLooper());
    private Runnable moleRunnable;

    // Timer 2: đếm ngược thời gian chơi
    private CountDownTimer countDownTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupClickListeners();
        setControlsEnabled(false); // chưa bắt đầu thì chỉ cho bấm Bắt đầu
    }

    // ============ KHỞI TẠO ============

    private void initViews() {
        moleButtons[0] = findViewById(R.id.btn0);
        moleButtons[1] = findViewById(R.id.btn1);
        moleButtons[2] = findViewById(R.id.btn2);
        moleButtons[3] = findViewById(R.id.btn3);
        moleButtons[4] = findViewById(R.id.btn4);
        moleButtons[5] = findViewById(R.id.btn5);
        moleButtons[6] = findViewById(R.id.btn6);
        moleButtons[7] = findViewById(R.id.btn7);
        moleButtons[8] = findViewById(R.id.btn8);

        tvScore = findViewById(R.id.tvScore);
        tvTime = findViewById(R.id.tvTime);

        btnStart = findViewById(R.id.btnStart);
        btnPause = findViewById(R.id.btnPause);
        btnReset = findViewById(R.id.btnReset);
        btnExit = findViewById(R.id.btnExit);
    }

    private void setupClickListeners() {
        // Gắn sự kiện click cho từng ô trong bảng 3x3
        for (int i = 0; i < moleButtons.length; i++) {
            final int index = i;
            moleButtons[i].setOnClickListener(v -> onCellClicked(index));
        }

        btnStart.setOnClickListener(v -> startGame());
        btnPause.setOnClickListener(v -> togglePause());
        btnReset.setOnClickListener(v -> resetGame());
        btnExit.setOnClickListener(v -> finish());
    }

    // ============ LOGIC CHÍNH ============

    private void onCellClicked(int index) {
        if (!isPlaying || isPaused) return;

        if (index == currentIndex) {
            // Đập trúng chuột
            score++;
            tvScore.setText(String.valueOf(score));
            hideMoleAt(currentIndex);
            currentIndex = -1;
        }
        // Đập trượt: không làm gì, không trừ điểm (bạn có thể thêm phạt điểm ở đây nếu muốn)
    }

    private void startGame() {
        if (isPlaying) return;

        score = 0;
        timeLeft = TOTAL_TIME;
        tvScore.setText("0");
        tvTime.setText(String.valueOf(timeLeft));
        isPlaying = true;
        isPaused = false;

        setControlsEnabled(true);
        startMoleLoop();
        startCountDown();
    }

    private void togglePause() {
        if (!isPlaying) return;

        isPaused = !isPaused;
        if (isPaused) {
            btnPause.setText("▶ Tiếp tục");
            moleHandler.removeCallbacks(moleRunnable);
            countDownTimer.cancel();
        } else {
            btnPause.setText("⏸ Tạm dừng");
            startMoleLoop();
            startCountDown();
        }
    }

    private void resetGame() {
        stopTimers();
        hideMoleAt(currentIndex);
        currentIndex = -1;
        score = 0;
        timeLeft = TOTAL_TIME;
        tvScore.setText("0");
        tvTime.setText(String.valueOf(timeLeft));
        isPlaying = false;
        isPaused = false;
        btnPause.setText("⏸ Tạm dừng");
        setControlsEnabled(false);
    }

    private void endGame() {
        stopTimers();
        isPlaying = false;
        isPaused = false;
        hideMoleAt(currentIndex);
        currentIndex = -1;
        setControlsEnabled(false);
        Toast.makeText(this, "Hết giờ! Điểm của bạn: " + score, Toast.LENGTH_LONG).show();
    }

    // ============ TIMER: CHUỘT XUẤT HIỆN ============

    private void startMoleLoop() {
        moleRunnable = new Runnable() {
            @Override
            public void run() {
                showMoleAtRandom();
                moleHandler.postDelayed(this, MOLE_INTERVAL_MS);
            }
        };
        moleHandler.post(moleRunnable);
    }

    private void showMoleAtRandom() {
        // Ẩn chuột ở ô cũ (nếu người chơi bỏ lỡ)
        if (currentIndex != -1) {
            hideMoleAt(currentIndex);
        }

        int newIndex;
        do {
            newIndex = random.nextInt(9);
        } while (newIndex == currentIndex && moleButtons.length > 1);

        currentIndex = newIndex;
        moleButtons[currentIndex].setText("\uD83D\uDC01"); // emoji con chuột 🐁
    }

    private void hideMoleAt(int index) {
        if (index >= 0 && index < moleButtons.length) {
            moleButtons[index].setText("");
        }
    }

    // ============ TIMER: ĐẾM NGƯỢC THỜI GIAN ============

    private void startCountDown() {
        countDownTimer = new CountDownTimer(timeLeft * 1000L, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeft = (int) (millisUntilFinished / 1000);
                tvTime.setText(String.valueOf(timeLeft));
            }

            @Override
            public void onFinish() {
                tvTime.setText("0");
                endGame();
            }
        }.start();
    }

    private void stopTimers() {
        if (moleRunnable != null) moleHandler.removeCallbacks(moleRunnable);
        if (countDownTimer != null) countDownTimer.cancel();
    }

    // ============ TIỆN ÍCH ============

    private void setControlsEnabled(boolean playing) {
        btnPause.setEnabled(playing);
        btnStart.setEnabled(!playing);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimers(); // tránh rò rỉ bộ nhớ khi thoát Activity
    }
}