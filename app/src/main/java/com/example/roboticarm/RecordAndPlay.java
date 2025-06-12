package com.example.roboticarm;

import android.annotation.SuppressLint;
//import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ItemTouchHelper;

public class RecordAndPlay extends AppCompatActivity {
    boolean New_Action_Created = false;
    boolean Previous_Frame_Recorded = true;
    Robot RoboticArm = new Robot();
    int SliderMax = 285;
    int SliderMin = 15;
    List<Frame> action = new ArrayList();
    String action_name = "";
    int current_frame = 0;
    Button gripper;
    String ip;
    Button loadAction;
    Button motor1;
    Button motor2;
    Button motor3;
    Button motor4;
    Button motor5;
    SeekBar motorAngle;
    Button neutral;
    Button newAction;
    Button newFrame;
    int p1 = 180;
    int p2 = 180;
    int p3 = 180;
    int p4 = 180;
    int p5 = 180;
    int p6 = 180;
    Button playAction;
    boolean playing = false;
    boolean[] pressed = {false, false, false, false, false, false};
    Button recordFrame;
    int resolution = 1;
    RobotCom robot = new RobotCom();
    Button saveAction;
    ImageButton sb_Dec;
    ImageButton sb_Inc;
    HorizontalScrollView scrollView;
    int selected_button = 1;
    int stepSize = 1;
    TextView tv_motorNum;
    TextView tv_title;
    private List<String> frameNames = new ArrayList<>();  // Add this new variable to store frame names
    private RecyclerView recyclerView;
    private FrameAdapter frameAdapter;
    private int frameCounter = 0;  // Add this at class level with other variables

    /* access modifiers changed from: protected */
    @SuppressLint({"ClickableViewAccessibility"})
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView((int) R.layout.activity_record_and_play);
        this.sb_Dec = (ImageButton) findViewById(R.id.bt_motor1Dec);
        this.sb_Inc = (ImageButton) findViewById(R.id.bt_motor1Inc);
        this.motor1 = (Button) findViewById(R.id.bt_motor1);
        this.motor2 = (Button) findViewById(R.id.bt_motor2);
        this.motor3 = (Button) findViewById(R.id.bt_motor3);
        this.motor4 = (Button) findViewById(R.id.bt_motor4);
        this.motor5 = (Button) findViewById(R.id.bt_motor5);
        this.gripper = (Button) findViewById(R.id.bt_gripper);
        this.neutral = (Button) findViewById(R.id.bt_neutral);
        this.motorAngle = (SeekBar) findViewById(R.id.sb_motorAngle);
        this.recyclerView = (RecyclerView) findViewById(R.id.rv_frameList);
        this.tv_title = (TextView) findViewById(R.id.tv_title);
        this.tv_motorNum = (TextView) findViewById(R.id.tv_motorNumber);
        this.ip = getIntent().getStringExtra("ip_add");
        this.robot.openTcp(this.ip);
        this.robot.writeDegreesSyncAxMx(this.RoboticArm.IDs, this.RoboticArm.MotorTypes, this.RoboticArm.Neutral_Positions, this.RoboticArm.Neutral_RPMs, (long) this.RoboticArm.Baudrate);
        this.motorAngle.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int progress, boolean b) {
                SeekBar seekBar2 = seekBar;
                switch (RecordAndPlay.this.selected_button) {
                    case 1:
                        int progress2 = Math.round((float) (progress / RecordAndPlay.this.stepSize)) * RecordAndPlay.this.stepSize;
                        seekBar2.setProgress(progress2);
                        RecordAndPlay.this.p1 = progress2;
                        RecordAndPlay.this.robot.writeDegreesSyncAxMx(new byte[]{1, 2, 3, 4, 5, 6}, new byte[]{4, 4, 4, 4, 4, 4}, new double[]{(double) RecordAndPlay.this.p1, (double) RecordAndPlay.this.p2, (double) RecordAndPlay.this.p3, (double) RecordAndPlay.this.p4, (double) RecordAndPlay.this.p5, (double) RecordAndPlay.this.p6}, new double[]{20.0d, 20.0d, 20.0d, 20.0d, 20.0d, 20.0d}, 222222);
                        return;
                    case 2:
                        int progress3 = Math.round((float) (progress / RecordAndPlay.this.stepSize)) * RecordAndPlay.this.stepSize;
                        seekBar2.setProgress(progress3);
                        RecordAndPlay.this.p2 = progress3;
                        RecordAndPlay.this.robot.writeDegreesSyncAxMx(new byte[]{1, 2, 3, 4, 5, 6}, new byte[]{4, 4, 4, 4, 4, 4}, new double[]{(double) RecordAndPlay.this.p1, (double) RecordAndPlay.this.p2, (double) RecordAndPlay.this.p3, (double) RecordAndPlay.this.p4, (double) RecordAndPlay.this.p5, (double) RecordAndPlay.this.p6}, new double[]{20.0d, 20.0d, 20.0d, 20.0d, 20.0d, 20.0d}, 222222);
                        return;
                    case 3:
                        int progress4 = Math.round((float) (progress / RecordAndPlay.this.stepSize)) * RecordAndPlay.this.stepSize;
                        seekBar2.setProgress(progress4);
                        RecordAndPlay.this.p3 = progress4;
                        RecordAndPlay.this.robot.writeDegreesSyncAxMx(new byte[]{1, 2, 3, 4, 5, 6}, new byte[]{4, 4, 4, 4, 4, 4}, new double[]{(double) RecordAndPlay.this.p1, (double) RecordAndPlay.this.p2, (double) RecordAndPlay.this.p3, (double) RecordAndPlay.this.p4, (double) RecordAndPlay.this.p5, (double) RecordAndPlay.this.p6}, new double[]{20.0d, 20.0d, 20.0d, 20.0d, 20.0d, 20.0d}, 222222);
                        return;
                    case 4:
                        int progress5 = Math.round((float) (progress / RecordAndPlay.this.stepSize)) * RecordAndPlay.this.stepSize;
                        seekBar2.setProgress(progress5);
                        RecordAndPlay.this.p4 = progress5;
                        RecordAndPlay.this.robot.writeDegreesSyncAxMx(new byte[]{1, 2, 3, 4, 5, 6}, new byte[]{4, 4, 4, 4, 4, 4}, new double[]{(double) RecordAndPlay.this.p1, (double) RecordAndPlay.this.p2, (double) RecordAndPlay.this.p3, (double) RecordAndPlay.this.p4, (double) RecordAndPlay.this.p5, (double) RecordAndPlay.this.p6}, new double[]{20.0d, 20.0d, 20.0d, 20.0d, 20.0d, 20.0d}, 222222);
                        return;
                    case 5:
                        int progress6 = Math.round((float) (progress / RecordAndPlay.this.stepSize)) * RecordAndPlay.this.stepSize;
                        seekBar2.setProgress(progress6);
                        RecordAndPlay.this.p5 = progress6;
                        RecordAndPlay.this.robot.writeDegreesSyncAxMx(new byte[]{1, 2, 3, 4, 5, 6}, new byte[]{4, 4, 4, 4, 4, 4}, new double[]{(double) RecordAndPlay.this.p1, (double) RecordAndPlay.this.p2, (double) RecordAndPlay.this.p3, (double) RecordAndPlay.this.p4, (double) RecordAndPlay.this.p5, (double) RecordAndPlay.this.p6}, new double[]{20.0d, 20.0d, 20.0d, 20.0d, 20.0d, 20.0d}, 222222);
                        return;
                    case 6:
                        int progress7 = Math.round((float) (progress / RecordAndPlay.this.stepSize)) * RecordAndPlay.this.stepSize;
                        seekBar2.setProgress(progress7);
                        RecordAndPlay.this.p6 = progress7;
                        if (RecordAndPlay.this.p6 > 180) {
                            RobotCom robotCom = RecordAndPlay.this.robot;
                            RobotCom robotCom2 = robotCom;
                            RecordAndPlay.this.robot.writeDegreesSyncAxMx(new byte[]{1, 2, 3, 4, 5, 6}, new byte[]{4, 4, 4, 4, 4, 4}, new double[]{(double) RecordAndPlay.this.p1, (double) RecordAndPlay.this.p2, (double) RecordAndPlay.this.p3, (double) RecordAndPlay.this.p4, (double) RecordAndPlay.this.p5, (double) RecordAndPlay.this.p6}, new double[]{20.0d, 20.0d, 20.0d, 20.0d, 20.0d, 20.0d}, 222222);
                            return;
                        }
                        return;
                    default:
                        int i = progress;
                        return;
                }
            }

            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        findViewById(R.id.bt_motor1).setOnClickListener(this::onMotor1Click);
        findViewById(R.id.bt_motor2).setOnClickListener(this::onMotor2Click);
        findViewById(R.id.bt_motor3).setOnClickListener(this::onMotor3Click);
        findViewById(R.id.bt_motor4).setOnClickListener(this::onMotor4Click);
        findViewById(R.id.bt_motor5).setOnClickListener(this::onMotor5Click);
        findViewById(R.id.bt_gripper).setOnClickListener(this::onGripperClick);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        frameAdapter = new FrameAdapter();
        recyclerView.setAdapter(frameAdapter);
        
        // Setup drag and drop with long press
        ItemTouchHelper.Callback callback = new ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT, 0) {
            
            private boolean isDragging = false;
            
            @Override
            public boolean isLongPressDragEnabled() {
                return true;
            }
            
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                @NonNull RecyclerView.ViewHolder viewHolder,
                                @NonNull RecyclerView.ViewHolder target) {
                int fromPosition = viewHolder.getAdapterPosition();
                int toPosition = target.getAdapterPosition();
                
                if (fromPosition == 0 || toPosition == 0) {
                    Toast.makeText(RecordAndPlay.this, "Cannot move neutral frame", Toast.LENGTH_SHORT).show();
                    return false;
                }
                
                // Swap frames in action list
                Frame temp = action.get(fromPosition);
                action.set(fromPosition, action.get(toPosition));
                action.set(toPosition, temp);
                
                // Swap frame names
                String tempName = frameNames.get(fromPosition);
                frameNames.set(fromPosition, frameNames.get(toPosition));
                frameNames.set(toPosition, tempName);
                
                // Update current frame index if needed
                if (current_frame == fromPosition) {
                    current_frame = toPosition;
                } else if (current_frame == toPosition) {
                    current_frame = fromPosition;
                }
                
                frameAdapter.notifyItemMoved(fromPosition, toPosition);
                return true;
            }
            
            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                // Not used
            }
            
            @Override
            public void onSelectedChanged(RecyclerView.ViewHolder viewHolder, int actionState) {
                super.onSelectedChanged(viewHolder, actionState);
                isDragging = actionState == ItemTouchHelper.ACTION_STATE_DRAG;
            }
            
            @Override
            public void clearView(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                super.clearView(recyclerView, viewHolder);
                if (isDragging) {
                    frameAdapter.notifyDataSetChanged();
                    isDragging = false;
                }
            }
        };
        
        new ItemTouchHelper(callback).attachToRecyclerView(recyclerView);
    }

    // Separate click methods
    public void onMotor1Click(View view) {
        this.selected_button = 1;
        if (this.pressed[0]) {
            this.motorAngle.setProgress(this.p1);
        } else {
            this.motorAngle.setProgress(180);
        }
        this.pressed[0] = true;
        this.tv_motorNum.setText(R.string.motor1);
        Toast.makeText(this, "Motor 1 clicked", Toast.LENGTH_SHORT).show();
    }

    public void onMotor2Click(View view) {
        Toast.makeText(this, "Motor 2 clicked", Toast.LENGTH_SHORT).show();
        this.selected_button = 2;
        if (this.pressed[1]) {
            this.motorAngle.setProgress(this.p2);
        } else {
            this.motorAngle.setProgress(180);
        }
        this.pressed[1] = true;
        this.tv_motorNum.setText(R.string.motor2);
    }

    public void onMotor3Click(View view) {
        this.selected_button = 3;
        if (this.pressed[2]) {
            this.motorAngle.setProgress(this.p3);
        } else {
            this.motorAngle.setProgress(180);
        }
        this.pressed[2] = true;
        this.tv_motorNum.setText(R.string.motor3);
        Toast.makeText(this, "Motor 3 clicked", Toast.LENGTH_SHORT).show();
    }

    public void onMotor4Click(View view) {
        this.selected_button = 4;
        if (this.pressed[3]) {
            this.motorAngle.setProgress(this.p4);
        } else {
            this.motorAngle.setProgress(180);
        }
        this.pressed[3] = true;
        this.tv_motorNum.setText(R.string.motor4);
        Toast.makeText(this, "Motor 4 clicked", Toast.LENGTH_SHORT).show();
    }

    public void onMotor5Click(View view) {
        this.selected_button = 5;
        if (this.pressed[4]) {
            this.motorAngle.setProgress(this.p5);
        } else {
            this.motorAngle.setProgress(180);
        }
        this.pressed[4] = true;
        this.tv_motorNum.setText(R.string.motor5);
        Toast.makeText(this, "Motor 5 clicked", Toast.LENGTH_SHORT).show();
    }

    public void onGripperClick(View view) {

        Toast.makeText(this, "Gripper clicked", Toast.LENGTH_SHORT).show();
        this.selected_button = 6;
        if (this.pressed[5]) {
            this.motorAngle.setProgress(this.p6);
        } else {
            this.motorAngle.setProgress(150);
        }
        this.pressed[5] = true;
        this.tv_motorNum.setText(R.string.gripper);
    }

    public void inc_slider(View view) {
        switch (this.selected_button) {
            case 1:
                if (this.motorAngle.getProgress() < this.SliderMax) {
                    this.motorAngle.setProgress(this.motorAngle.getProgress() + this.resolution);
                    return;
                }
                return;
            case 2:
                if (this.motorAngle.getProgress() < this.SliderMax) {
                    this.motorAngle.setProgress(this.motorAngle.getProgress() + this.resolution);
                    return;
                }
                return;
            case 3:
                if (this.motorAngle.getProgress() < this.SliderMax) {
                    this.motorAngle.setProgress(this.motorAngle.getProgress() + this.resolution);
                    return;
                }
                return;
            case 4:
                if (this.motorAngle.getProgress() < this.SliderMax) {
                    this.motorAngle.setProgress(this.motorAngle.getProgress() + this.resolution);
                    return;
                }
                return;
            case 5:
                if (this.motorAngle.getProgress() < this.SliderMax) {
                    this.motorAngle.setProgress(this.motorAngle.getProgress() + this.resolution);
                    return;
                }
                return;
            case 6:
                if (this.motorAngle.getProgress() < this.SliderMax) {
                    this.motorAngle.setProgress(this.motorAngle.getProgress() + this.resolution);
                    return;
                }
                return;
            default:
                return;
        }
    }

    public void dec_slider(View view) {
        switch (this.selected_button) {
            case 1:
                if (this.motorAngle.getProgress() > this.SliderMin) {
                    this.motorAngle.setProgress(this.motorAngle.getProgress() - this.resolution);
                    return;
                }
                return;
            case 2:
                if (this.motorAngle.getProgress() > this.SliderMin) {
                    this.motorAngle.setProgress(this.motorAngle.getProgress() - this.resolution);
                    return;
                }
                return;
            case 3:
                if (this.motorAngle.getProgress() > this.SliderMin) {
                    this.motorAngle.setProgress(this.motorAngle.getProgress() - this.resolution);
                    return;
                }
                return;
            case 4:
                if (this.motorAngle.getProgress() > this.SliderMin) {
                    this.motorAngle.setProgress(this.motorAngle.getProgress() - this.resolution);
                    return;
                }
                return;
            case 5:
                if (this.motorAngle.getProgress() > this.SliderMin) {
                    this.motorAngle.setProgress(this.motorAngle.getProgress() - this.resolution);
                    return;
                }
                return;
            case 6:
                if (this.motorAngle.getProgress() > this.SliderMin) {
                    this.motorAngle.setProgress(this.motorAngle.getProgress() - this.resolution);
                    return;
                }
                return;
            default:
                return;
        }
    }

    public void motor_on_click(View view) {
        int id = view.getId(); // Get the clicked button ID

        switch (id) {
            case 2131230761:
                this.selected_button = 6;
                if (this.pressed[5]) {
                    this.motorAngle.setProgress(this.p6);
                } else {
                    this.motorAngle.setProgress(180);
                }
                this.pressed[5] = true;
                this.tv_motorNum.setText(R.string.gripper);
                return;
            case 2131230760:
                this.selected_button = 1;
                if (this.pressed[0]) {
                    this.motorAngle.setProgress(this.p1);
                } else {
                    this.motorAngle.setProgress(180);
                }
                this.pressed[0] = true;
                this.tv_motorNum.setText(R.string.motor1);
                return;
            case 2131230764:
                this.selected_button = 2;
                if (this.pressed[1]) {
                    this.motorAngle.setProgress(this.p2);
                } else {
                    this.motorAngle.setProgress(180);
                }
                this.pressed[1] = true;
                this.tv_motorNum.setText(R.string.motor2);
                return;
            case 2131230768:
                this.selected_button = 3;
                if (this.pressed[2]) {
                    this.motorAngle.setProgress(this.p3);
                } else {
                    this.motorAngle.setProgress(180);
                }
                this.pressed[2] = true;
                this.tv_motorNum.setText(R.string.motor3);
                return;
            case 2131230772:
                this.selected_button = 4;
                if (this.pressed[3]) {
                    this.motorAngle.setProgress(this.p4);
                } else {
                    this.motorAngle.setProgress(180);
                }
                this.pressed[3] = true;
                this.tv_motorNum.setText(R.string.motor4);
                return;
            case 2131230776:
                this.selected_button = 5;
                if (this.pressed[4]) {
                    this.motorAngle.setProgress(this.p5);
                } else {
                    this.motorAngle.setProgress(180);
                }
                this.pressed[4] = true;
                this.tv_motorNum.setText(R.string.motor5);
                return;
            default:
                return;
        }
    }

    public void neutral_on_click(View view) {
        this.p1 = 180;
        this.p2 = 180;
        this.p3 = 180;
        this.p4 = 180;
        this.p5 = 180;
        this.p6 = 180;
        this.motorAngle.setProgress(180);
        this.robot.writeDegreesSyncAxMx(this.RoboticArm.IDs, this.RoboticArm.MotorTypes, this.RoboticArm.Neutral_Positions, this.RoboticArm.Neutral_RPMs, (long) this.RoboticArm.Baudrate);
    }

    public void newAction_on_click(View view) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("New Action");
        final EditText input = new EditText(this);
        input.setHint("Enter action name");
        builder.setView(input);
        
        builder.setPositiveButton("Create", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                action_name = input.getText().toString().trim();
                if (action_name.isEmpty()) {
                    action_name = "New Action";
                }
                tv_title.setText("Title: " + action_name);
                action.clear();
                frameNames.clear();
                frameCounter = 0;  // Reset frame counter
                frameAdapter.notifyDataSetChanged();
                
                // Add default neutral frame
                Frame neutralFrame = new Frame(6);
                Arrays.fill(neutralFrame.positions, 180.0d);  // Set neutral positions
                action.add(neutralFrame);
                frameNames.add("N");
                frameAdapter.notifyItemInserted(0);
                recyclerView.scrollToPosition(0);
                
                New_Action_Created = true;
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    public void newFrame_on_click(View view) {
        if (!this.New_Action_Created) {
            Toast.makeText(this, "Create a new Action!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // For neutral frame
        Frame frame = new Frame(6);
        Arrays.fill(frame.positions, 180.0d);  // Set neutral positions
        action.add(frame);
        frameNames.add("N");  // Always name it as "N"
        frameAdapter.notifyItemInserted(action.size() - 1);
        recyclerView.scrollToPosition(action.size() - 1);
        Toast.makeText(this, "Neutral frame added", Toast.LENGTH_SHORT).show();
    }

    private void confirmDeleteFrame(int frameId) {
        if (frameId == 0) {
            Toast.makeText(this, "Cannot delete neutral frame", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Frame");
        builder.setMessage("Are you sure you want to delete this frame?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                action.remove(frameId);
                frameNames.remove(frameId);
                frameAdapter.notifyItemRemoved(frameId);
                frameAdapter.notifyItemRangeChanged(frameId, action.size());
                current_frame--;
                Toast.makeText(RecordAndPlay.this, "Frame deleted", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("No", null);
        builder.show();
    }

    private void changeFrameDirection(int frameId) {
        Frame frame = action.get(frameId);
        double[] newPositions = new double[frame.positions.length];
        for (int i = 0; i < frame.positions.length; i++) {
            newPositions[i] = 300 - frame.positions[i];
        }
        frame.positions = newPositions;
        frameAdapter.notifyItemChanged(frameId);
        Toast.makeText(this, "Direction reversed", Toast.LENGTH_SHORT).show();
    }

    private void editFrameName(int frameId) {
        if (frameId == 0) {
            Toast.makeText(this, "Cannot rename neutral frame", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Frame Name");
        final EditText input = new EditText(this);
        input.setText(frameNames.get(frameId));
        builder.setView(input);

        builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String newName = input.getText().toString().trim();
                if (!newName.isEmpty()) {
                    frameNames.set(frameId, newName);
                    frameAdapter.notifyItemChanged(frameId);
                    Toast.makeText(RecordAndPlay.this, "Frame name updated", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    public void edit_frame(View view) {
        try {
            final int selected_frame = view.getId();
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle((CharSequence) "Frame");
            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            
            TextView tv_duration = new TextView(this);
            tv_duration.setText("Duration (seconds)");
            final EditText et_duration = new EditText(this);
            et_duration.setText(String.format("%.2f", this.action.get(selected_frame).duration));
            et_duration.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | 
                                   android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL | 
                                   android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
            
            TextView tv_delay = new TextView(this);
            tv_delay.setText("Delay (seconds)");
            final EditText et_delay = new EditText(this);
            et_delay.setText(String.format("%.2f", this.action.get(selected_frame).pause));
            et_delay.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | 
                                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL | 
                                android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
            
            layout.addView(tv_duration);
            layout.addView(et_duration);
            layout.addView(tv_delay);
            layout.addView(et_delay);
            
            builder.setView((View) layout);
            builder.setPositiveButton((CharSequence) "Save", (DialogInterface.OnClickListener) new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    try {
                        String durationStr = et_duration.getText().toString().trim();
                        String delayStr = et_delay.getText().toString().trim();
                        
                        // Handle empty inputs
                        if (durationStr.isEmpty()) durationStr = "1.0";
                        if (delayStr.isEmpty()) delayStr = "1.0";
                        
                        double duration = Double.parseDouble(durationStr);
                        double delay = Double.parseDouble(delayStr);
                        
                        // Validate values
                        if (duration <= 0) {
                            Toast.makeText(RecordAndPlay.this, "Duration must be greater than 0", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (delay < 0) {
                            Toast.makeText(RecordAndPlay.this, "Delay cannot be negative", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        
                        // Round to 2 decimal places
                        duration = Math.round(duration * 100.0) / 100.0;
                        delay = Math.round(delay * 100.0) / 100.0;
                        
                        RecordAndPlay.this.action.get(selected_frame).duration = duration;
                        RecordAndPlay.this.action.get(selected_frame).pause = delay;
                        
                        Toast.makeText(RecordAndPlay.this, 
                            String.format("Duration: %.2f, Delay: %.2f", duration, delay), 
                            Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(RecordAndPlay.this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            builder.setNegativeButton("Cancel", null);
            builder.show();
        } catch (Exception e) {
            Toast.makeText(this, "Record frame first", Toast.LENGTH_SHORT).show();
        }
    }

    public void loadAction_on_click(View view) {
        List<File> files = getListFiles(getFilesDir());
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Action Name");
        final Spinner input = new Spinner(this);
        String[] action_names = new String[files.size()];
        for (int i = 0; i < files.size(); i++) {
            action_names[i] = files.get(i).getName();
        }
        ArrayAdapter dataAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, action_names);
        dataAdapter.setDropDownViewResource(android.R.layout.simple_list_item_1);
        input.setAdapter(dataAdapter);
        builder.setView(input);
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                try {
                    RecordAndPlay.this.action_name = input.getSelectedItem().toString().replace(".txt", "");
                    TextView textView = RecordAndPlay.this.tv_title;
                    textView.setText("title:" + RecordAndPlay.this.action_name);
                    RecordAndPlay.this.action.clear();
                    String readFile = RecordAndPlay.this.readFromFile(RecordAndPlay.this, RecordAndPlay.this.action_name.concat(".txt"));
                    RecordAndPlay.this.action = RecordAndPlay.this.get_action_from_string(readFile);
                    RecordAndPlay.this.update_scrollView_frames();
                    Toast.makeText(RecordAndPlay.this, "Action loaded", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(RecordAndPlay.this, "No Actions", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.show();
    }

    private List<File> getListFiles(File parentDir) {
        ArrayList<File> inFiles = new ArrayList<>();
        for (File file : parentDir.listFiles()) {
            if (file.isDirectory()) {
                inFiles.addAll(getListFiles(file));
            } else if (file.getName().endsWith(".txt")) {
                inFiles.add(file);
            }
        }
        return inFiles;
    }

    public void update_scrollView_frames() {
        frameAdapter.notifyDataSetChanged();
    }

    public List<Frame> get_action_from_string(String str) {
        String[] lines = str.split("E");
        List<Frame> act = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            double dur = Double.valueOf(lines[i].split("D")[0]).doubleValue();
            lines[i] = lines[i].split("D")[1];
            double pau = Double.valueOf(lines[i].split("P")[0]).doubleValue();
            lines[i] = lines[i].split("P")[1];
            String[] motorvals = lines[i].split("A");
            double[] positions = new double[motorvals.length];
            for (int j = 0; j < motorvals.length; j++) {
                positions[j] = Double.valueOf(motorvals[j]).doubleValue();
            }
            Frame f = new Frame(positions);
            f.duration = dur;
            f.pause = pau;
            act.add(f);
        }
        return act;
    }

    /* access modifiers changed from: private */
    public String readFromFile(Context context, String action_name2) {
        try {
            InputStream inputStream = context.openFileInput(action_name2);
            if (inputStream == null) {
                return "";
            }
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
            StringBuilder stringBuilder = new StringBuilder();
            while (true) {
                String readLine = bufferedReader.readLine();
                String receiveString = readLine;
                if (readLine != null) {
                    stringBuilder.append(receiveString);
                } else {
                    inputStream.close();
                    return stringBuilder.toString();
                }
            }
        } catch (FileNotFoundException e) {
            Log.e("login activity", "File not found: " + e.toString());
            return "";
        } catch (IOException e2) {
            Log.e("login activity", "Can not read file: " + e2.toString());
            return "";
        }
    }

    public void recordFrame_on_click(View view) {
        if (!this.New_Action_Created) {
            Toast.makeText(this, "Create a new Action!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        frameCounter++;
        Frame frame = new Frame(6);
        frame.positions[0] = p1;
        frame.positions[1] = p2;
        frame.positions[2] = p3;
        frame.positions[3] = p4;
        frame.positions[4] = p5;
        frame.positions[5] = p6;
        action.add(frame);
        frameNames.add("Frame " + frameCounter);
        frameAdapter.notifyItemInserted(action.size() - 1);
        recyclerView.scrollToPosition(action.size() - 1);
    }

    public void playAction_on_click(View view) {
        Toast.makeText(this, "Playing Action", Toast.LENGTH_SHORT).show();
        if (!this.playing) {
            this.playing = true;
            new PlayActionTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
        }
    }

    public void saveAction_on_click(View view) {
        if (this.action_name.compareTo("") != 0) {
            String data = "";
            for (int i = 0; i < this.action.size(); i++) {
                String data2 = data.concat(Double.toString(this.action.get(i).duration)).concat("D").concat(Double.toString(this.action.get(i).pause)).concat("P");
                for (int j = 0; j < this.action.get(i).positions.length; j++) {
                    data2 = data2.concat(Double.toString(this.action.get(i).positions[j]));
                    if (j < this.action.get(i).positions.length - 1) {
                        data2 = data2.concat("A");
                    }
                }
                data = data2.concat("E");
            }
            writeToFile(data, this);
            Toast.makeText(this, "Action Saved", Toast.LENGTH_SHORT).show();
        }
    }

    private void writeToFile(String data, Context context) {
        try {
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(context.openFileOutput(this.action_name.replace(".txt", "").concat(".txt"), 0));
            outputStreamWriter.write(data);
            outputStreamWriter.close();
        } catch (IOException e) {
            Log.e("Exception", "File write failed: " + e.toString());
        }
    }

    private class PlayActionTask extends AsyncTask<Void, Void, Void> {
        private PlayActionTask() {
        }

        /* access modifiers changed from: protected */
        public Void doInBackground(Void... voids) {
            int i;
            double[] rpms = new double[RecordAndPlay.this.RoboticArm.NumberOfMotors];
            boolean not_nuetral = false;
            int j = 0;
            while (true) {
                i = 1;
                if (j >= RecordAndPlay.this.RoboticArm.NumberOfMotors) {
                    break;
                }
                if (RecordAndPlay.this.action.get(RecordAndPlay.this.action.size() - 1).positions[j] != 180.0d) {
                    not_nuetral = true;
                }
                j++;
            }
            if (not_nuetral) {
                double[] positions = RecordAndPlay.this.action.get(RecordAndPlay.this.action.size() - 1).positions;
                for (int j2 = 0; j2 < RecordAndPlay.this.RoboticArm.NumberOfMotors; j2++) {
                    double diff = Math.abs(RecordAndPlay.this.RoboticArm.Neutral_Positions[j2] - positions[j2]);
                    if (RecordAndPlay.this.RoboticArm.MotorTypes[j2] == RecordAndPlay.this.RoboticArm.AX12 || RecordAndPlay.this.RoboticArm.MotorTypes[j2] == RecordAndPlay.this.RoboticArm.AX18) {
                        rpms[j2] = (diff / 180.0d) / 0.03333333333333333d;
                    } else {
                        rpms[j2] = (diff / 360.0d) / 0.03333333333333333d;
                    }
                }
                boolean z = not_nuetral;
                double[] dArr = positions;
                RecordAndPlay.this.robot.writeDegreesSyncAxMx(RecordAndPlay.this.RoboticArm.IDs, RecordAndPlay.this.RoboticArm.MotorTypes, RecordAndPlay.this.RoboticArm.Neutral_Positions, rpms, (long) RecordAndPlay.this.RoboticArm.Baudrate);
                try {
                    Thread.sleep((long) ((int) ((0.03333333333333333d + 0.03333333333333333d) * 60.0d * 1000.0d)));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            if (RecordAndPlay.this.action.size() > 1) {
                while (true) {
                    int i2 = i;
                    if (i2 >= RecordAndPlay.this.action.size()) {
                        break;
                    }
                    double dur = RecordAndPlay.this.action.get(i2).duration / 60.0d;
                    double pau = RecordAndPlay.this.action.get(i2).pause / 60.0d;
                    for (int j3 = 0; j3 < RecordAndPlay.this.RoboticArm.NumberOfMotors; j3++) {
                        double diff2 = Math.abs(RecordAndPlay.this.action.get(i2).positions[j3] - RecordAndPlay.this.action.get(i2 - 1).positions[j3]);
                        if (RecordAndPlay.this.RoboticArm.MotorTypes[j3] == RecordAndPlay.this.RoboticArm.AX12 || RecordAndPlay.this.RoboticArm.MotorTypes[j3] == RecordAndPlay.this.RoboticArm.AX18) {
                            rpms[j3] = (diff2 / 180.0d) / dur;
                        } else {
                            rpms[j3] = (diff2 / 360.0d) / dur;
                        }
                    }
                    RecordAndPlay.this.robot.writeDegreesSyncAxMx(RecordAndPlay.this.RoboticArm.IDs, RecordAndPlay.this.RoboticArm.MotorTypes, RecordAndPlay.this.action.get(i2).positions, rpms, (long) RecordAndPlay.this.RoboticArm.Baudrate);
                    try {
                        Thread.sleep((long) ((int) ((dur + pau) * 60.0d * 1000.0d)));
                    } catch (InterruptedException e2) {
                        e2.printStackTrace();
                    }
                    i = i2 + 1;
                }
            }
            RecordAndPlay.this.playing = false;
            return null;
        }
    }

    public void delete_on_click(View view) {
        action.clear();
        frameNames.clear();
        frameCounter = 0;  // Reset frame counter
        frameAdapter.notifyDataSetChanged();
        
        // Add neutral frame
        Frame neutralFrame = new Frame(6);
        Arrays.fill(neutralFrame.positions, 180.0d);  // Set neutral positions
        action.add(neutralFrame);
        frameNames.add("N");
        frameAdapter.notifyItemInserted(0);
        recyclerView.scrollToPosition(0);
        
        Toast.makeText(this, "Frame list cleared", Toast.LENGTH_SHORT).show();
    }

    private class FrameAdapter extends RecyclerView.Adapter<FrameAdapter.FrameViewHolder> {
        class FrameViewHolder extends RecyclerView.ViewHolder {
            Button frameButton;
            
            FrameViewHolder(View itemView) {
                super(itemView);
                frameButton = (Button) itemView;
            }
        }
        
        @NonNull
        @Override
        public FrameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            Button frameButton = new Button(parent.getContext());
            frameButton.setTextSize(10);
            frameButton.setTextColor(getResources().getColor(R.color.buttonTextColor));
            frameButton.setBackgroundResource(R.drawable.framelist_button_background);
            
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 4, 8, 4);
            frameButton.setLayoutParams(params);
            
            return new FrameViewHolder(frameButton);
        }
        
        @Override
        public void onBindViewHolder(@NonNull FrameViewHolder holder, int position) {
            final int frameId = position;
            String frameName = frameNames.get(position);
            holder.frameButton.setText(frameName);
            
            // Single click to select frame
            holder.frameButton.setOnClickListener(new DoubleClickListener() {
                @Override
                public void onSingleClick(View v) {
                    current_frame = frameId;
                    Frame frame = action.get(frameId);
                    p1 = (int) frame.positions[0];
                    p2 = (int) frame.positions[1];
                    p3 = (int) frame.positions[2];
                    p4 = (int) frame.positions[3];
                    p5 = (int) frame.positions[4];
                    p6 = (int) frame.positions[5];
                    robot.writeDegreesSyncAxMx(RoboticArm.IDs, RoboticArm.MotorTypes, 
                        frame.positions, RoboticArm.Neutral_RPMs, RoboticArm.Baudrate);
                }

                @Override
                public void onDoubleClick(View v) {
                    if (frameId == 0) {
                        Toast.makeText(RecordAndPlay.this, "Cannot modify neutral frame", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    AlertDialog.Builder builder = new AlertDialog.Builder(RecordAndPlay.this);
                    builder.setTitle("Frame Options");
                    String[] options = {"Delete Frame", "Rename Frame"};
                    builder.setItems(options, (dialog, which) -> {
                        switch (which) {
                            case 0:
                                RecordAndPlay.this.confirmDeleteFrame(frameId);
                                break;
                            case 1:
                                RecordAndPlay.this.editFrameName(frameId);
                                break;
                        }
                    });
                    builder.show();
                }
            });
        }
        
        @Override
        public int getItemCount() {
            return action.size();
        }
    }

    // Helper class for detecting double taps
    public abstract class DoubleClickListener implements View.OnClickListener {
        private static final long DOUBLE_CLICK_TIME_DELTA = 300; // milliseconds
        private long lastClickTime = 0;

        @Override
        public void onClick(View v) {
            long clickTime = System.currentTimeMillis();
            if (clickTime - lastClickTime < DOUBLE_CLICK_TIME_DELTA) {
                onDoubleClick(v);
                lastClickTime = 0;
            } else {
                onSingleClick(v);
            }
            lastClickTime = clickTime;
        }

        public abstract void onSingleClick(View v);
        public abstract void onDoubleClick(View v);
    }
}
