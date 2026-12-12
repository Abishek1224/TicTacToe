package com.abishek.tictactoe;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // UI Components
    TextView txtStatus;
    Button btnRestart;
    Button[] buttons = new Button[9];

    // Game variables
    char[] board = new char[9];
    char currentPlayer = 'X';
    boolean gameActive = true;
    int moves = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect XML components
        txtStatus = findViewById(R.id.txtStatus);
        btnRestart = findViewById(R.id.btnRestart);

        // Connect all 9 game buttons
        int[] buttonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2,
                R.id.btn3, R.id.btn4, R.id.btn5,
                R.id.btn6, R.id.btn7, R.id.btn8
        };

        for (int i = 0; i < 9; i++) {
            final int index = i;
            buttons[i] = findViewById(buttonIds[i]);
            buttons[i].setOnClickListener(v -> playMove(index));
        }

        // Restart button
        btnRestart.setOnClickListener(v -> restartGame());

        restartGame();
    }

    // Handle player move
    private void playMove(int index) {

        // Check whether game is active
        if (!gameActive) {
            return;
        }

        // Prevent overwriting an occupied cell
        if (board[index] != '\0') {
            return;
        }

        // Place X or O
        board[index] = currentPlayer;
        buttons[index].setText(String.valueOf(currentPlayer));

        // Change player colors
        if (currentPlayer == 'X') {
            buttons[index].setTextColor(Color.CYAN);
        } else {
            buttons[index].setTextColor(Color.MAGENTA);
        }

        moves++;

        // Check winner
        int[] winPattern = getWinningPattern();
        if (winPattern != null) {
            gameActive = false;
            highlightWinningCells(winPattern);

            String winMessage = "Player " + currentPlayer + " Wins!";
            txtStatus.setText(winMessage);
            showResultDialog("🎉 Game Over", winMessage);
            return;
        }

        // Check draw
        if (moves == 9) {
            gameActive = false;
            String drawMessage = "It's a Draw!";
            txtStatus.setText(drawMessage);

            showResultDialog("🤝 Game Over", drawMessage);
            return;
        }

        // Switch player
        currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
        txtStatus.setText(getString(R.string.player_turn, String.valueOf(currentPlayer)));
    }

    // Check all winning combinations and return winning cell indices
    private int[] getWinningPattern() {

        int[][] winningPositions = {
                // Rows
                {0, 1, 2},
                {3, 4, 5},
                {6, 7, 8},
                // Columns
                {0, 3, 6},
                {1, 4, 7},
                {2, 5, 8},
                // Diagonals
                {0, 4, 8},
                {2, 4, 6}
        };

        for (int[] position : winningPositions) {
            if (board[position[0]] == currentPlayer &&
                    board[position[1]] == currentPlayer &&
                    board[position[2]] == currentPlayer) {

                return position;
            }
        }

        return null;
    }

    // Highlight the 3 winning buttons in Green
    private void highlightWinningCells(int[] pattern) {
        for (int index : pattern) {
            buttons[index].setTextColor(Color.GREEN);
        }
    }

    // Show popup AlertDialog for Win or Draw
    private void showResultDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("Play Again", (dialog, which) -> restartGame())
                .setNegativeButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }

    // Restart the game
    private void restartGame() {

        // Clear board array and buttons
        for (int i = 0; i < 9; i++) {
            board[i] = '\0';
            buttons[i].setText("");
            buttons[i].setEnabled(true);
        }

        // Reset game variables
        currentPlayer = 'X';
        moves = 0;
        gameActive = true;

        txtStatus.setText(getString(R.string.player_x_turn));
    }
}
